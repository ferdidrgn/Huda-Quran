package org.ferdidrgn.hudaquran.ads

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.pm.ApplicationInfo
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.ferdidrgn.hudaquran.billing.BillingManager
import kotlinx.coroutines.flow.collect
import org.ferdidrgn.hudaquran.data.local.AppContextHolder
import org.ferdidrgn.hudaquran.data.local.CurrentActivityHolder
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.operations.OperationalConfigStore

private const val TAG = "HudaAds"
private val mainHandler = Handler(Looper.getMainLooper())

/** Debuggable builds always use demo inventory, regardless of production opt-in. */
private val isDebuggableBuild: Boolean
    get() = (AppContextHolder.context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

private fun bannerUnitId(): String =
    if (!liveAdsEnabled) AdUnitIds.TEST_ANDROID_BANNER else AdUnitIds.ANDROID_BANNER

private fun nativeUnitId(): String =
    if (!liveAdsEnabled) AdUnitIds.TEST_ANDROID_NATIVE else AdUnitIds.ANDROID_NATIVE

private fun interstitialUnitId(): String =
    if (!liveAdsEnabled) AdUnitIds.TEST_ANDROID_INTERSTITIAL else AdUnitIds.ANDROID_INTERSTITIAL

/** Production is an explicit build option; release test packages keep demo inventory. */
private val liveAdsEnabled: Boolean
    get() {
        if (isDebuggableBuild) return false
        val context = AppContextHolder.context
        val metadata = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA).metaData
        return metadata?.getBoolean("org.ferdidrgn.hudaquran.LIVE_ADS", false) == true
    }

private fun mayLoadAds(): Boolean = OperationalConfigStore.state.value.let { it.adsEnabled && !it.maintenanceEnabled } &&
    AdAvailability.canRequestAds.value && !AppContainer.preferences.isAdFree()

actual object AdManager {
    private var interstitial: InterstitialAd? = null
    private var initialized = false
    private var initializing = false
    private var consentStarted = false
    private var observingEntitlement = false
    private var observingOperationalConfig = false
    private var loadingInterstitial = false
    private var interstitialRetryAt = 0L
    private var interstitialLoadedAt = 0L
    private var showingInterstitial = false
    private var generation = 0
    private var entitlementReady = false
    private var consentResolved = false
    private var consentFormDeferred = false
    private var privacyFormShowing = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    actual fun initialize() {
        if ((AppContextHolder.context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION) return
        val activity = CurrentActivityHolder.activity ?: return // Retried by onActivityResumed.
        if (!observingOperationalConfig) {
            observingOperationalConfig = true
            scope.launch {
                var previousAllowed: Boolean? = null
                OperationalConfigStore.state.collect { config ->
                    AdPresentationPolicy.updateListAdInterval(config.listAdInterval)
                    val allowed = config.adsEnabled && !config.maintenanceEnabled
                    if (previousAllowed != allowed) {
                        val wasAllowed = previousAllowed
                        previousAllowed = allowed
                        if (!allowed) {
                            AdAvailability.update(false, AdAvailability.privacyOptionsRequired.value)
                            clearInventory()
                        } else if (consentResolved) {
                            applyConsent(UserMessagingPlatform.getConsentInformation(AppContextHolder.context))
                        } else if (wasAllowed != null) {
                            initialize()
                        }
                    }
                }
            }
        }
        if (!observingEntitlement) {
            observingEntitlement = true
            scope.launch {
                // Use the last known entitlement if the store is offline; avoid flashing an ad
                // while a fresh purchase/restore status is still being fetched at startup.
                withTimeoutOrNull(5_000L) { BillingManager.refresh() }
                entitlementReady = true
                initialize() // The active activity now starts consent using the resolved entitlement.
            }
            scope.launch {
                AppContainer.preferences.adFree.collect { adFree ->
                    if (entitlementReady && !adFree && consentFormDeferred) {
                        consentFormDeferred = false
                        consentStarted = false
                        initialize()
                    } else if (consentResolved) {
                        applyConsent(UserMessagingPlatform.getConsentInformation(AppContextHolder.context))
                    }
                }
            }
        }
        AdAvailability.privacyOptionsAction = {
            CurrentActivityHolder.activity?.let { showPrivacyOptions(it) }
        }
        if (!OperationalConfigStore.state.value.adsEnabled || OperationalConfigStore.state.value.maintenanceEnabled || !entitlementReady || consentStarted) return
        consentStarted = true
        val info = UserMessagingPlatform.getConsentInformation(activity)
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), success@{
            if (AppContainer.preferences.isAdFree()) {
                // Keep privacy options available, but do not interrupt an active subscriber
                // with an advertising form they do not need in this session.
                consentFormDeferred = true
                applyConsent(info)
                return@success
            }
            val host = CurrentActivityHolder.activity
            if (host == null || host.isFinishing || host.isDestroyed) {
                consentStarted = false // A recreated activity retries rather than showing on a dead one.
                return@success
            }
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(host) { error ->
                if (error != null) Log.w(TAG, "Consent form unavailable: ${error.errorCode}")
                applyConsent(info)
            }
        }, { error ->
            Log.w(TAG, "Consent update unavailable: ${error.errorCode}")
            applyConsent(info) // UMP may allow a valid previous session's decision.
        })
    }

    private fun showPrivacyOptions(activity: Activity) {
        if (privacyFormShowing || activity.isFinishing || activity.isDestroyed) return
        privacyFormShowing = true
        // Invalidate outstanding requests while the user is changing their choice.
        val info = UserMessagingPlatform.getConsentInformation(activity)
        AdAvailability.update(false, true)
        clearInventory()
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            privacyFormShowing = false
            if (error != null) Log.w(TAG, "Privacy options unavailable: ${error.errorCode}")
            applyConsent(info)
        }
    }

    private fun applyConsent(info: ConsentInformation) {
        consentResolved = true
        val privacyRequired = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (!OperationalConfigStore.state.value.adsEnabled || OperationalConfigStore.state.value.maintenanceEnabled || !entitlementReady || privacyFormShowing || !info.canRequestAds() || AppContainer.preferences.isAdFree()) {
            AdAvailability.update(false, privacyRequired)
            clearInventory()
            return
        }
        if (initialized) {
            AdAvailability.update(true, privacyRequired)
            if (mayLoadAds()) NativeAdPool.fill()
        } else if (!initializing) {
            initializing = true
            Thread {
                MobileAds.initialize(AppContextHolder.context) {
                    mainHandler.post {
                        initializing = false
                        initialized = true
                        // Read current consent again: a callback can arrive after a privacy change.
                        val current = UserMessagingPlatform.getConsentInformation(AppContextHolder.context)
                        applyConsent(current)
                    }
                }
            }.start()
        }
        // Interstitials are loaded lazily at an eligible natural break, not at every startup.
    }

    private fun clearInventory() {
        generation++
        interstitial = null
        loadingInterstitial = false
        NativeAdPool.clear()
    }

    actual fun loadInterstitial() {
        if (!mayLoadAds() || loadingInterstitial || interstitial != null || showingInterstitial || SystemClock.elapsedRealtime() < interstitialRetryAt) return
        loadingInterstitial = true
        val requestGeneration = generation
        InterstitialAd.load(AppContextHolder.context, interstitialUnitId(), AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    if (requestGeneration != generation) return
                    loadingInterstitial = false
                    if (mayLoadAds()) {
                        interstitial = ad
                        interstitialLoadedAt = SystemClock.elapsedRealtime()
                        interstitialRetryAt = 0L
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (requestGeneration != generation) return
                    loadingInterstitial = false
                    interstitialRetryAt = SystemClock.elapsedRealtime() + 60_000L
                    Log.w(TAG, "Interstitial unavailable: ${error.code}")
                }
            })
    }

    actual fun showInterstitialIfReady() {
        if (!mayLoadAds() || showingInterstitial) return
        val activity = CurrentActivityHolder.activity ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        if (SystemClock.elapsedRealtime() - interstitialLoadedAt >= 55 * 60_000L) interstitial = null
        val ad = interstitial ?: run { loadInterstitial(); return }
        interstitial = null // A loaded instance is single-use, even if showing fails.
        showingInterstitial = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() { AdGate.recordShown() }
            override fun onAdDismissedFullScreenContent() { showingInterstitial = false }
            override fun onAdFailedToShowFullScreenContent(error: AdError) { showingInterstitial = false }
        }
        ad.show(activity)
    }
}

/**
 * Preloaded native ads, handed out to on-screen slots. Everything runs on the main thread (the
 * SDK delivers AdLoader callbacks there).
 *
 * - [ready] holds a few loaded-but-unused ads so a slot scrolling into view is filled instantly.
 * - [bound] remembers which ad each slot shows (LRU), so scrolling back reuses it rather than
 *   destroying and reloading — the old per-card loader did exactly that, which is why ads popped
 *   in late and every scroll fired new requests.
 * - Ads older than ~55 minutes are dropped (AdMob native ads expire after an hour).
 */
internal object NativeAdPool {
    private const val TARGET_READY = 1
    private const val MAX_BOUND = 12
    private const val TTL_MS = 55 * 60_000L

    private class Entry(val ad: NativeAd, val loadedAt: Long = SystemClock.elapsedRealtime())

    private val ready = ArrayDeque<Entry>()
    private val bound = RetainedAdCache<Entry>(MAX_BOUND, { it.isFresh() }, { it.ad.destroy() })
    private class Waiter(val slotKey: String, val callback: (NativeAd?) -> Unit)
    private val waiters = LinkedHashMap<Any, Waiter>()
    private val attachedOwners = mutableSetOf<Any>()
    private var loading = false
    private var generation = 0

    private fun Entry.isFresh() = SystemClock.elapsedRealtime() - loadedAt < TTL_MS

    fun acquire(slotKey: String, owner: Any, callback: (NativeAd?) -> Unit) {
        if (!mayLoadAds()) { callback(null); return }
        bound.acquire(slotKey, owner)?.let { callback(it.ad); return }
        while (ready.isNotEmpty()) {
            val entry = ready.removeFirst()
            if (entry.isFresh()) {
                bound.put(slotKey, owner, entry)
                callback(entry.ad)
                fill()
                return
            }
            entry.ad.destroy()
        }
        waiters[owner] = Waiter(slotKey, callback)
        fill()
    }

    fun attach(owner: Any) { attachedOwners.add(owner) }

    /** Detach the SDK view before allowing its leased ad to be destroyed or reused. */
    fun releaseView(owner: Any) {
        attachedOwners.remove(owner)
        bound.release(owner)
    }

    fun cancel(owner: Any) {
        waiters.remove(owner)
        if (owner !in attachedOwners) bound.release(owner)
    }

    fun clear() {
        generation++
        ready.forEach { it.ad.destroy() }
        bound.invalidate()
        ready.clear()
        val pending = waiters.values.toList()
        waiters.clear()
        loading = false
        pending.forEach { it.callback(null) }
    }

    fun fill() {
        if (loading || !mayLoadAds()) return
        val wanted = (maxOf(TARGET_READY, waiters.size) - ready.size).coerceAtMost(3)
        if (wanted <= 0) return
        loading = true
        val requestGeneration = generation
        var outstanding = wanted
        // A multi-ad request can come back with fewer ads than asked for and no failure callback;
        // never let that leave the pool stuck in "loading".
        val unstick = Runnable {
            if (requestGeneration == generation) {
                generation++ // Expired requests must not bind into a later batch's slots.
                loading = false
                val pending = waiters.values.toList()
                waiters.clear()
                pending.forEach { it.callback(null) }
            }
        }
        mainHandler.postDelayed(unstick, 30_000L)
        lateinit var loader: AdLoader
        loader = AdLoader.Builder(AppContextHolder.context, nativeUnitId())
            .forNativeAd { ad ->
                if (requestGeneration != generation || !mayLoadAds()) { ad.destroy(); return@forNativeAd }
                val waiter = waiters.entries.firstOrNull()
                if (waiter != null) {
                    waiters.remove(waiter.key)
                    bound.put(waiter.value.slotKey, waiter.key, Entry(ad))
                    waiter.value.callback(ad)
                } else {
                    ready.addLast(Entry(ad))
                }
                outstanding--
                if (outstanding <= 0 || !loader.isLoading) {
                    loading = false
                    mainHandler.removeCallbacks(unstick)
                }
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (requestGeneration != generation) return
                    Log.w(TAG, "Native unavailable: ${error.code}")
                    loading = false
                    mainHandler.removeCallbacks(unstick)
                    val pending = waiters.values.toList()
                    waiters.clear()
                    pending.forEach { it.callback(null) }
                    // A later visible slot can request again; no background retry loop.
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build(),
            )
            .build()
        // Several ads in one request (AdMob-only units support up to 5).
        loader.loadAds(AdRequest.Builder().build(), wanted)
    }
}

@Composable
actual fun BannerAdView(modifier: Modifier, onResult: (Boolean) -> Unit) {
    if (!mayLoadAds()) { LaunchedEffect(Unit) { onResult(false) }; return }
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val callbackLease = remember(context) { AdCallbackLease() }
    DisposableEffect(callbackLease) {
        onDispose { callbackLease.active = false }
    }
    key(callbackLease) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = {
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = bannerUnitId()
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            if (callbackLease.active && mayLoadAds()) currentOnResult(true)
                        }
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            if (!callbackLease.active) return
                            Log.w(TAG, "Banner unavailable: ${error.code}")
                            currentOnResult(false)
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            },
            onRelease = {
                callbackLease.active = false
                it.adListener = object : AdListener() {}
                it.destroy()
            },
        )
    }
}

private class AdCallbackLease { var active = true }

@Composable
actual fun NativeAdCard(slotKey: String, modifier: Modifier, onResult: (Boolean) -> Unit) {
    if (!mayLoadAds()) { LaunchedEffect(Unit) { onResult(false) }; return }
    val currentOnResult by rememberUpdatedState(onResult)
    val owner = remember(slotKey) { Any() }
    var nativeAd by remember(owner) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(owner) {
        var active = true
        NativeAdPool.acquire(slotKey, owner) { ad ->
            if (active) {
                if (ad == null) currentOnResult(false) else nativeAd = ad
            } else {
                NativeAdPool.cancel(owner)
            }
        }
        onDispose {
            active = false
            NativeAdPool.cancel(owner)
        }
    }

    val ad = nativeAd ?: return
    LaunchedEffect(ad) { currentOnResult(true) }
    val colors = MaterialTheme.colorScheme
    val palette = NativeAdPalette(
        text = colors.onSurface.toArgb(),
        secondary = colors.onSurface.copy(alpha = 0.7f).toArgb(),
        accent = colors.primary.toArgb(),
        onAccent = colors.onPrimary.toArgb(),
    )
    key(owner) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { ctx ->
                NativeAdPool.attach(owner)
                buildNativeAdView(ctx)
            },
            update = { view -> bindNativeAd(view, ad, palette) },
            onRelease = { view ->
                view.destroy()
                NativeAdPool.releaseView(owner)
            },
        )
    }
}

private class NativeAdPalette(val text: Int, val secondary: Int, val accent: Int, val onAccent: Int)

private fun dp(context: Context, value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

/**
 * The ad's own view, transparent so it sits inside the app's glass card: an "Reklam" chip, icon +
 * headline + body, and a rounded call-to-action in the theme accent — the same shapes as the app's
 * own buttons instead of a stock grey Android button.
 */
private fun buildNativeAdView(context: Context): NativeAdView {
    val badge = TextView(context).apply {
        id = ViewGroup.generateViewId()
        text = "Reklam"
        textSize = 10f
        setTypeface(typeface, Typeface.BOLD)
        setPadding(dp(context, 8), dp(context, 2), dp(context, 8), dp(context, 2))
    }
    val iconImageView = ImageView(context).apply {
        id = ViewGroup.generateViewId()
        layoutParams = LinearLayout.LayoutParams(dp(context, 48), dp(context, 48))
        scaleType = ImageView.ScaleType.CENTER_CROP
        clipToOutline = true
        background = GradientDrawable().apply { cornerRadius = dp(context, 12).toFloat() }
    }
    val headlineTextView = TextView(context).apply {
        id = ViewGroup.generateViewId()
        textSize = 15f
        maxLines = 2
        setTypeface(typeface, Typeface.BOLD)
    }
    val bodyTextView = TextView(context).apply {
        id = ViewGroup.generateViewId()
        textSize = 13f
        maxLines = 2
    }
    val textColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(context, 12)
        }
        addView(headlineTextView)
        addView(bodyTextView)
    }
    val topRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(context, 8)
        }
        addView(iconImageView)
        addView(textColumn)
    }
    val ctaView = TextView(context).apply {
        id = ViewGroup.generateViewId()
        gravity = Gravity.CENTER
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        minHeight = dp(context, 44)
        setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10))
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(context, 12)
        }
    }
    val media = MediaView(context).apply {
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 120)).apply { topMargin = dp(context, 8) }
        minimumWidth = dp(context, 120)
        minimumHeight = dp(context, 120)
    }
    val column = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4))
        addView(badge, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        addView(topRow)
        addView(media)
        addView(ctaView)
    }
    return NativeAdView(context).apply {
        setBackgroundColor(AndroidColor.TRANSPARENT)
        addView(column)
        tag = badge
        this.mediaView = media
        this.iconView = iconImageView
        this.headlineView = headlineTextView
        this.bodyView = bodyTextView
        this.callToActionView = ctaView
    }
}

private fun bindNativeAd(view: NativeAdView, ad: NativeAd, palette: NativeAdPalette) {
    val context = view.context
    (view.tag as? TextView)?.apply {
        setTextColor(palette.accent)
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 50).toFloat()
            setColor((palette.accent and 0x00FFFFFF) or 0x26000000)
        }
    }
    (view.headlineView as? TextView)?.apply {
        text = ad.headline
        setTextColor(palette.text)
    }
    (view.bodyView as? TextView)?.apply {
        if (ad.body.isNullOrBlank()) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = ad.body
            setTextColor(palette.secondary)
        }
    }
    (view.iconView as? ImageView)?.apply {
        val icon = ad.icon
        if (icon == null) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            setImageDrawable(icon.drawable)
        }
    }
    (view.callToActionView as? TextView)?.apply {
        if (ad.callToAction.isNullOrBlank()) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = ad.callToAction
            setTextColor(palette.onAccent)
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 50).toFloat()
                setColor(palette.accent)
            }
        }
    }
    view.mediaView?.apply {
        mediaContent = ad.mediaContent
        visibility = if (ad.mediaContent == null) View.GONE else View.VISIBLE
    }
    view.setNativeAd(ad)
}
