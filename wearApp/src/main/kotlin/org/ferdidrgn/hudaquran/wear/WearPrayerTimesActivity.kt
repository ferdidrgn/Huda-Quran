package org.ferdidrgn.hudaquran.wear

import androidx.compose.ui.platform.LocalContext
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay

private const val PRAYER_REQUEST_PATH = "/huda/prayer/times-request"
private const val PRAYER_STATE_PATH = "/huda/prayer/times-state"
private const val PRAYER_REQUEST_TIMEOUT_MILLIS = 20_000L

class WearPrayerTimesActivity : ComponentActivity(), MessageClient.OnMessageReceivedListener {
    private val messageClient by lazy { Wearable.getMessageClient(this) }
    private val nodeClient by lazy { Wearable.getNodeClient(this) }
    private val store by lazy { WearPrayerTimesStore(this) }
    private var snapshot by mutableStateOf<WearPrayerSnapshot?>(null)
    private var refreshing by mutableStateOf(false)
    private var message by mutableStateOf("")
    private val handler = Handler(Looper.getMainLooper())
    private var requestId = 0
    private var activePhoneNode: String? = null
    private var screenStarted = false
    private val requestTimeout = Runnable { finishRequest(R.string.wear_prayer_sync_failed) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        snapshot = store.read()
        setContent {
            MaterialTheme {
                PrayerTimesScreen(
                    snapshot = snapshot,
                    refreshing = refreshing,
                    message = message,
                    onRefresh = ::requestPhoneSnapshot,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        screenStarted = true
        messageClient.addListener(this)
        requestPhoneSnapshot()
    }

    override fun onStop() {
        messageClient.removeListener(this)
        screenStarted = false
        requestId += 1
        activePhoneNode = null
        handler.removeCallbacks(requestTimeout)
        refreshing = false
        super.onStop()
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != PRAYER_STATE_PATH) return
        val response = runCatching { JSONObject(String(event.data, Charsets.UTF_8)) }.getOrNull() ?: return
        runOnUiThread {
            if (!screenStarted || !refreshing || event.sourceNodeId != activePhoneNode) return@runOnUiThread
            val receivedAt = response.optLong("syncedAtMillis")
            if (response.optBoolean("ok") && receivedAt > 0L &&
                receivedAt < (snapshot?.syncedAtMillis ?: 0L)
            ) return@runOnUiThread
            handler.removeCallbacks(requestTimeout)
            requestId += 1
            activePhoneNode = null
            refreshing = false
            if (response.optBoolean("ok")) {
                val entries = response.optJSONArray("prayers") ?: JSONArray()
                val prayers = (0 until entries.length()).mapNotNull { index ->
                    val item = entries.optJSONObject(index) ?: return@mapNotNull null
                    val name = item.optString("name").takeIf(String::isNotBlank) ?: return@mapNotNull null
                    val time = item.optString("time").takeIf { it.matches(Regex("\\d{1,2}:\\d{2}")) }
                        ?: return@mapNotNull null
                    WearPrayerEntry(name, time)
                }
                val received = WearPrayerSnapshot(
                    city = response.optString("city"),
                    country = response.optString("country"),
                    timeZoneId = response.optString("timeZoneId").takeIf(String::isNotBlank),
                    syncedAtMillis = response.optLong("syncedAtMillis").takeIf { it > 0L } ?: System.currentTimeMillis(),
                    prayers = prayers,
                )
                if (received.prayers.isNotEmpty()) {
                    store.write(received)
                    snapshot = received
                    message = getString(R.string.wear_prayer_synced)
                } else {
                    message = getString(R.string.wear_prayer_invalid_response)
                }
            } else {
                message = getString(R.string.wear_prayer_sync_failed)
            }
        }
    }

    private fun requestPhoneSnapshot() {
        val id = ++requestId
        activePhoneNode = null
        refreshing = true
        message = getString(R.string.wear_prayer_refreshing)
        handler.removeCallbacks(requestTimeout)
        handler.postDelayed(requestTimeout, PRAYER_REQUEST_TIMEOUT_MILLIS)
        nodeClient.connectedNodes
            .addOnSuccessListener { nodes ->
                if (id != requestId) return@addOnSuccessListener
                if (nodes.isEmpty()) {
                    finishRequest(R.string.wear_prayer_phone_required)
                    return@addOnSuccessListener
                }
                val phone = nodes.firstOrNull { it.isNearby } ?: nodes.first()
                activePhoneNode = phone.id
                messageClient.sendMessage(phone.id, PRAYER_REQUEST_PATH, byteArrayOf())
                    .addOnFailureListener {
                        if (id == requestId) finishRequest(R.string.wear_prayer_sync_failed)
                    }
            }
            .addOnFailureListener {
                if (id == requestId) finishRequest(R.string.wear_prayer_phone_required)
            }
    }

    private fun finishRequest(messageId: Int) {
        requestId += 1
        activePhoneNode = null
        handler.removeCallbacks(requestTimeout)
        refreshing = false
        message = getString(messageId)
    }
}

@Composable
private fun PrayerTimesScreen(
    snapshot: WearPrayerSnapshot?,
    refreshing: Boolean,
    message: String,
    onRefresh: () -> Unit,
) {
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(snapshot) {
        while (true) {
            now = Instant.now()
            delay(30_000L)
        }
    }
    val nextPrayer = snapshot?.nextPrayer(now)
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    AppScaffold {
    ScreenScaffold(scrollState = scrollState) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .requestFocusOnHierarchyActive()
                .focusRequester(focusRequester)
                .focusable()
                .verticalScroll(scrollState)
                .rotaryScrollable(
                    behavior = RotaryScrollableDefaults.behavior(scrollableState = scrollState),
                    focusRequester = focusRequester,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
        Text(stringResource(R.string.wear_prayer_title), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        if (snapshot == null) {
            Text(stringResource(R.string.wear_prayer_no_sync), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        } else {
            Text(
                "${snapshot.city}${snapshot.country.takeIf(String::isNotBlank)?.let { ", $it"}.orEmpty()}",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            if (nextPrayer != null) {
                val remainingMinutes = ((Duration.between(now, nextPrayer.second.toInstant()).seconds + 59) / 60)
                    .coerceAtLeast(1)
                Text(
                    stringResource(R.string.wear_prayer_next_countdown, nextPrayer.first.name, nextPrayer.first.time, remainingMinutes),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
            }
            snapshot.prayers.forEach { prayer ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(prayer.name, style = MaterialTheme.typography.bodySmall)
                    Text(prayer.time, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.wear_prayer_synced_at, LocalContext.current.freshness(snapshot.syncedAtMillis)),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
            )
            if (snapshot.isStale(now)) {
                Text(stringResource(R.string.wear_prayer_old_data), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
            }
        }
        if (message.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRefresh, enabled = !refreshing) {
            Text(stringResource(if (refreshing) R.string.wear_prayer_refreshing_button else R.string.wear_prayer_refresh))
        }
        }
    }
    }
}

private fun android.content.Context.freshness(syncedAt: Long): String {
    val minutes = ((System.currentTimeMillis() - syncedAt).coerceAtLeast(0L)) / 60_000L
    return when {
        minutes < 1 -> getString(R.string.wear_prayer_just_now)
        minutes < 60 -> getString(R.string.wear_prayer_minutes_ago, minutes.toInt())
        minutes < 24 * 60 -> getString(R.string.wear_prayer_hours_ago, (minutes / 60).toInt())
        else -> getString(R.string.wear_prayer_days_ago, (minutes / (24 * 60)).toInt())
    }
}
