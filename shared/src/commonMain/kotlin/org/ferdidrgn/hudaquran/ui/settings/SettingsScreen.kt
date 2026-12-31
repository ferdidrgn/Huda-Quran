package org.ferdidrgn.hudaquran.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.ferdidrgn.hudaquran.billing.BillingManager
import org.ferdidrgn.hudaquran.billing.BillingProduct
import org.ferdidrgn.hudaquran.billing.PurchaseOutcome
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.data.local.LauncherIconChoice
import org.ferdidrgn.hudaquran.data.local.PrayerNotificationSound
import org.ferdidrgn.hudaquran.data.local.SurahNameSource
import org.ferdidrgn.hudaquran.data.local.TextSizeOption
import org.ferdidrgn.hudaquran.data.local.ThemeMode
import org.ferdidrgn.hudaquran.data.local.appVersionName
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.PrayerLocations
import org.ferdidrgn.hudaquran.notifications.ReminderPlanner
import org.ferdidrgn.hudaquran.notifications.PrayerNotificationScheduler
import org.ferdidrgn.hudaquran.platform.Platform
import org.ferdidrgn.hudaquran.platform.currentPlatform
import org.ferdidrgn.hudaquran.platform.deleteMemorizationVoiceSample
import org.ferdidrgn.hudaquran.platform.hasMemorizationVoiceSample
import org.ferdidrgn.hudaquran.platform.isMemorizationVoiceAvailable
import org.ferdidrgn.hudaquran.ui.components.AdBannerCard
import org.ferdidrgn.hudaquran.ui.components.FilterPill
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.OrnamentRule
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.SiteFooter
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.util.shareText
import hudaquran.shared.generated.resources.Res
import hudaquran.shared.generated.resources.logo_dark
import hudaquran.shared.generated.resources.logo_green
import hudaquran.shared.generated.resources.logo_light
import hudaquran.shared.generated.resources.logo_sakura
import org.jetbrains.compose.resources.painterResource

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onOpenReciterPicker: () -> Unit,
    onOpenTranslationPicker: () -> Unit,
    onOpenTafsirPicker: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenZakatCalculator: () -> Unit,
    onOpenDuaList: () -> Unit,
    onOpenIslamicCalendar: () -> Unit,
    onOpenOfflineContent: () -> Unit,
    onOpenAdditiveGuide: () -> Unit,
    onOpenEsmaList: () -> Unit,
    onOpenMosques: () -> Unit,
    onOpenBarcodeLookup: () -> Unit,
) {
    val preferences = AppContainer.preferences
    val repository = AppContainer.repository
    val prayerRepository = AppContainer.prayerRepository
    val selectedTheme by preferences.themeMode.collectAsState()
    val selectedLauncherIcon by preferences.launcherIconChoice.collectAsState()
    val selectedTextSize by preferences.textSize.collectAsState()
    val recitationSpeed by preferences.recitationSpeed.collectAsState()
    val elderlyProfile by preferences.elderlyProfile.collectAsState()
    val highContrast by preferences.highContrast.collectAsState()
    val largeTouchTargets by preferences.largeTouchTargets.collectAsState()
    val reducedMotion by preferences.reducedMotion.collectAsState()
    val showMushafTranslation by preferences.mushafShowTranslation.collectAsState()
    val showSurahTranslation by preferences.surahShowTranslation.collectAsState()
    val notificationsEnabled by preferences.prayerNotificationsEnabled.collectAsState()
    val appLanguage by preferences.appLanguage.collectAsState()
    val surahNameSource by preferences.surahNameSource.collectAsState()
    val strings = LocalStrings.current
    val adFree by preferences.adFree.collectAsState()
    val uriHandler = LocalUriHandler.current
    fun openLink(url: String) {
        runCatching { uriHandler.openUri(url) }
    }
    val billingScope = rememberCoroutineScope()
    var purchaseBusy by remember { mutableStateOf(false) }
    var purchaseMessage by remember { mutableStateOf<String?>(null) }
    var hasPracticeRecording by remember { mutableStateOf(false) }
    var confirmDeletePracticeRecording by remember { mutableStateOf(false) }
    var displayExpanded by rememberSaveable { mutableStateOf(true) }
    var quranExpanded by rememberSaveable { mutableStateOf(false) }
    var prayerExpanded by rememberSaveable { mutableStateOf(false) }
    var supportExpanded by rememberSaveable { mutableStateOf(false) }
    var moreExpanded by rememberSaveable { mutableStateOf(false) }
    var practiceRecordingMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { BillingManager.refresh() }
    LaunchedEffect(Unit) { hasPracticeRecording = hasMemorizationVoiceSample() }
    fun buy(product: BillingProduct) {
        if (purchaseBusy) return
        purchaseBusy = true
        billingScope.launch {
            purchaseMessage = when (BillingManager.purchase(product)) {
                PurchaseOutcome.SUCCESS -> strings.purchaseSuccessMessage
                PurchaseOutcome.CANCELLED -> strings.purchaseCancelledMessage
                PurchaseOutcome.UNAVAILABLE -> strings.purchaseUnavailableMessage
                PurchaseOutcome.NOT_ACTIVE, PurchaseOutcome.ERROR -> strings.purchaseErrorMessage
            }
            purchaseBusy = false
        }
    }

    var reciterName by remember { mutableStateOf(preferences.selectedReciter) }
    var translationName by remember { mutableStateOf(preferences.selectedTranslation) }
    var tafsirName by remember { mutableStateOf(preferences.selectedTafsir) }
    val city = preferences.prayerCity
    val country = preferences.prayerCountry
    val locationDisplayName = PrayerLocations.all.firstOrNull { it.city == city && it.country == country }
        ?.displayName ?: "$city, $country"
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val reciter = runCatching { repository.getReciters() }
            .getOrNull()
            ?.firstOrNull { it.identifier == preferences.selectedReciter }
        if (reciter != null) reciterName = reciter.displayName
        val translation = runCatching { repository.getTranslations() }
            .getOrNull()
            ?.firstOrNull { it.identifier == preferences.selectedTranslation }
        if (translation != null) translationName = "${translation.displayName} (${translation.language})"
        val tafsirs = runCatching { repository.getTafsirs() }.getOrNull().orEmpty()
        val tafsir = tafsirs.firstOrNull { it.identifier == preferences.selectedTafsir }
        tafsirName = when {
            tafsir != null -> "${tafsir.displayName} (${tafsir.language})"
            preferences.selectedTafsir.isBlank() -> strings.tafsirNotSelected
            else -> preferences.selectedTafsir
        }
    }

    val reminderLead by preferences.prayerReminderLeadMinutes.collectAsState()
    val reminderAtTime by preferences.prayerAtTimeEnabled.collectAsState()
    val occasionReminders by preferences.occasionRemindersEnabled.collectAsState()
    val notificationSound by preferences.prayerNotificationSound.collectAsState()
    val notificationVibration by preferences.prayerNotificationVibration.collectAsState()
    val bootReschedule by preferences.prayerBootReschedule.collectAsState()
    var prayerEnabled by remember {
        mutableStateOf(
            listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
                .associateWith(preferences::isPrayerEnabled),
        )
    }

    fun rescheduleNotifications() {
        scope.launch { ReminderPlanner.reschedule() }
    }

    // Capped at readable-line-width and centered so a wide desktop browser window reads like a
    // page, not the same phone column stretched full-bleed across the screen. A no-op on mobile,
    // where the available width is always under the cap.
    Box(
        modifier = modifier.fillMaxSize().screenBackground(),
        contentAlignment = Alignment.TopCenter,
    ) {
    org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground(
        modifier = Modifier.matchParentSize(),
        tint = MaterialTheme.colorScheme.primary,
        alpha = 0.035f,
    )
    Column(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
    ) {
        PageHeader(title = strings.settingsTitle)

        SettingsGroupHeader(settingsGroupTitle(appLanguage, SettingsGroup.DISPLAY), displayExpanded) { displayExpanded = !displayExpanded }
        if (displayExpanded) {
        SectionTitle(strings.language)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            NavigationRow(
                title = "${appLanguage.flag} ${appLanguage.nativeName}",
                value = strings.languagePickerSubtitleTemplate.replace("{n}", AppLanguage.entries.size.toString()),
                onClick = onOpenLanguagePicker,
            )
        }

        SectionTitle(strings.appearance)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ThemeSegmentedControl(selected = selectedTheme, onSelect = { preferences.setThemeMode(it) })
        }

        SectionTitle(strings.launcherIconTitle)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            LauncherIconPicker(
                selected = selectedLauncherIcon,
                theme = selectedTheme,
                onSelect = preferences::setLauncherIconChoice,
            )
        }

        SectionTitle(strings.elderlyProfileTitle)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ReminderSwitchRow(strings.elderlyProfileTitle, elderlyProfile) {
                preferences.setElderlyProfile(it)
            }
            Text(
                strings.elderlyProfileSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ReminderSwitchRow(strings.highContrastTitle, highContrast) {
                preferences.setHighContrast(it)
            }
            Text(
                strings.highContrastSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
            ReminderSwitchRow(strings.largeTouchTargetsTitle, largeTouchTargets) {
                preferences.setLargeTouchTargets(it)
            }
            Text(
                strings.largeTouchTargetsSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
            ReminderSwitchRow(strings.reducedMotionTitle, reducedMotion) {
                preferences.setReducedMotion(it)
            }
            Text(
                strings.reducedMotionSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }

        SectionTitle(strings.textSizeLabel)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(
                strings.textSizeHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp),
            )
            TextSizeSegmentedControl(selected = selectedTextSize, onSelect = { preferences.setTextSize(it) })
        }
        }

        SettingsGroupHeader(settingsGroupTitle(appLanguage, SettingsGroup.QURAN), quranExpanded) { quranExpanded = !quranExpanded }
        if (quranExpanded) {
        SectionTitle(strings.recitationAndTranslation)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            NavigationRow(title = strings.reciterLabel, value = reciterName, onClick = onOpenReciterPicker)
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(title = strings.translationLabel, value = translationName, onClick = onOpenTranslationPicker)
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(title = strings.tafsirLabel, value = tafsirName, onClick = onOpenTafsirPicker)
            Text(
                strings.tafsirVsMealHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                if (appLanguage == AppLanguage.TURKISH) "Varsayılan kıraat hızı" else "Default recitation speed",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                if (appLanguage == AppLanguage.TURKISH) "Yeni dinlemeler bu hızda başlar. Oynatıcıdaki değişiklik burada saklanır."
                else "New listening starts at this speed. Changes in the player are saved here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { speed ->
                    FilterPill(
                        label = "${speed}×".replace(".0×", "×"),
                        selected = recitationSpeed == speed,
                        onClick = { AppContainer.playbackManager.setSpeed(speed) },
                    )
                }
            }
        }

        if (appLanguage == AppLanguage.TURKISH) {
            SectionTitle("Sure adları")
            GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text(
                    "Sureler listesinde gösterilecek Türkçe adlandırma kaynağını seçin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill(
                        "Standart",
                        surahNameSource == SurahNameSource.STANDARD,
                        { preferences.setSurahNameSource(SurahNameSource.STANDARD) },
                    )
                    FilterPill(
                        "İlham Koleksiyonu",
                        surahNameSource == SurahNameSource.VAKTELYA,
                        { preferences.setSurahNameSource(SurahNameSource.VAKTELYA) },
                    )
                }
            }
        }

        SectionTitle(strings.mushafModeLabel)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ReminderSwitchRow("${strings.mushafModeLabel}: ${strings.toggleTranslationLabel}", showMushafTranslation) {
                preferences.setMushafShowTranslation(it)
            }
            Text(
                strings.mushafStartSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.padding(top = 4.dp),
            )
            ReminderSwitchRow("${strings.surahFallback}: ${strings.toggleTranslationLabel}", showSurahTranslation) {
                preferences.setSurahShowTranslation(it)
            }
        }

        if (!preferences.isAdFree()) {
            AdBannerCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }
        }

        SettingsGroupHeader(settingsGroupTitle(appLanguage, SettingsGroup.PRAYER), prayerExpanded) { prayerExpanded = !prayerExpanded }
        if (prayerExpanded) {
        SectionTitle(strings.prayerNotifications)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.notificationsToggleTitle, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        strings.notificationsToggleSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { enabled ->
                        preferences.setPrayerNotificationsEnabled(enabled)
                        rescheduleNotifications()
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            NavigationRow(title = strings.locationLabel, value = locationDisplayName, onClick = onOpenLocationPicker)

            if (notificationsEnabled) {
                OrnamentRule(modifier = Modifier.padding(vertical = 10.dp))
                Text(strings.prayerReminderLeadLabel, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0, 5, 10, 15, 30).forEach { minutes ->
                        FilterPill(
                            label = if (minutes == 0) strings.reminderOffLabel else strings.minutesShortTemplate.replace("{n}", minutes.toString()),
                            selected = reminderLead == minutes,
                            onClick = {
                                preferences.setPrayerReminderLeadMinutes(minutes)
                                rescheduleNotifications()
                            },
                        )
                    }
                }
                ReminderSwitchRow(strings.prayerAtTimeLabel, reminderAtTime) {
                    preferences.setPrayerAtTimeEnabled(it)
                    rescheduleNotifications()
                }
                ReminderSwitchRow(strings.occasionRemindersLabel, occasionReminders) {
                    preferences.setOccasionRemindersEnabled(it)
                    rescheduleNotifications()
                }
                Text("Bildirim sesi", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val names = notificationSoundNames(preferences.appLanguage.collectAsState().value)
                    val soundChoices = listOf(
                        PrayerNotificationSound.SILENT to names[0],
                        PrayerNotificationSound.DEFAULT to names[1],
                        PrayerNotificationSound.ADHAN_1 to "${names[2]} 1",
                        PrayerNotificationSound.ADHAN_2 to "${names[2]} 2",
                        PrayerNotificationSound.ADHAN_3 to "${names[2]} 3",
                        PrayerNotificationSound.NOTIFICATION_TONE to names[3],
                        PrayerNotificationSound.BEEP to names[4],
                        PrayerNotificationSound.DOUBLE_BEEP to names[5],
                    )
                    val availableSounds = if (currentPlatform == Platform.ANDROID) {
                        soundChoices + (PrayerNotificationSound.ADHAN_COMMONS to "${names[2]} · Wikimedia")
                    } else soundChoices
                    availableSounds.forEach { (sound, label) ->
                        FilterPill(label = label, selected = notificationSound == sound, onClick = {
                            preferences.setPrayerNotificationSound(sound)
                            rescheduleNotifications()
                        })
                    }
                }
                if (notificationSound == PrayerNotificationSound.ADHAN_COMMONS) {
                    TextButton(onClick = { uriHandler.openUri("https://commons.wikimedia.org/wiki/File:Adhan.ogg") }) {
                        Text("Kayıt: Aishatu98 · CC0 1.0")
                    }
                }
                ReminderSwitchRow("Titreşim", notificationVibration) {
                    preferences.setPrayerNotificationVibration(it)
                    rescheduleNotifications()
                }
                ReminderSwitchRow("Telefon yeniden başlayınca bildirimleri kur", bootReschedule) {
                    preferences.setPrayerBootReschedule(it)
                }
                Text("Vakit bazlı bildirimler", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
                Text(
                    "İstemediğin vakitleri kapatabilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                )
                listOf("Fajr" to "Sabah", "Dhuhr" to "Öğle", "Asr" to "İkindi", "Maghrib" to "Akşam", "Isha" to "Yatsı")
                    .forEach { (key, label) ->
                        ReminderSwitchRow(label, prayerEnabled[key] ?: true) { enabled ->
                            preferences.setPrayerEnabled(key, enabled)
                            prayerEnabled = prayerEnabled + (key to enabled)
                            rescheduleNotifications()
                        }
                    }
                OutlinedButton(
                    onClick = {
                        PrayerNotificationScheduler().preview(
                            "Huda Quran bildirim önizlemesi",
                            "Bildirim sesi ve titreşim ayarların böyle çalışacak.",
                        )
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                ) { Text("Test bildirimi gönder") }
                Text(
                    strings.notificationSoundHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    strings.locationAutoUpdateNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                )
            }
        }
        }

        SettingsGroupHeader(settingsGroupTitle(appLanguage, SettingsGroup.SUPPORT), supportExpanded) { supportExpanded = !supportExpanded }
        if (supportExpanded) {
        SectionTitle(strings.supportUsTitle)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), ornament = true) {
            val adFreeUntil = preferences.adsRemovedUntilMillis
            Text(
                when {
                    !adFree -> strings.supportUsMessage
                    adFreeUntil < AD_FREE_DATE_DISPLAY_LIMIT -> strings.adFreeUntilTemplate.replace("{date}", formatDate(adFreeUntil))
                    else -> strings.adFreeActiveMessage
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (adFree) 0.9f else 0.7f),
            )
            // Always useful, with or without billing: rate, share and write to the developer.
            Spacer(modifier = Modifier.height(8.dp))
            if (currentPlatform != Platform.WEB) {
                NavigationRow(
                    title = strings.supportRateApp,
                    value = strings.supportRateAppHint,
                    icon = Icons.Filled.Star,
                    onClick = { openLink(rateAppUrl()) },
                )
            }
            NavigationRow(
                title = strings.supportShareApp,
                value = strings.supportShareAppHint,
                icon = Icons.Outlined.Share,
                onClick = { shareText(strings.shareAppMessage.replace("{url}", shareAppUrl())) },
            )
            if (FEEDBACK_EMAIL.isNotBlank()) {
                NavigationRow(
                    title = strings.supportFeedback,
                    value = strings.supportFeedbackHint,
                    icon = Icons.Outlined.Email,
                    onClick = { openLink(feedbackMailto()) },
                )
            }
            NavigationRow(
                title = strings.supportPrivacyPolicy,
                value = strings.supportPrivacyPolicyHint,
                icon = Icons.Outlined.PrivacyTip,
                onClick = { openLink(PRIVACY_POLICY_URL) },
            )
            NavigationRow(
                title = strings.supportTermsOfService,
                value = strings.supportTermsOfServiceHint,
                icon = Icons.Outlined.Description,
                onClick = { openLink(TERMS_OF_SERVICE_URL) },
            )
            if (BillingManager.isSupported) {
                OrnamentRule(modifier = Modifier.padding(vertical = 10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { buy(BillingProduct.DONATION_SMALL) },
                        enabled = !purchaseBusy,
                        modifier = Modifier.weight(1f),
                    ) { Text(strings.smallDonationButton) }
                    OutlinedButton(
                        onClick = { buy(BillingProduct.DONATION_MEDIUM) },
                        enabled = !purchaseBusy,
                        modifier = Modifier.weight(1f),
                    ) { Text(strings.mediumDonationButton) }
                }
                if (!adFree) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { buy(BillingProduct.NO_ADS_6_MONTHS) },
                        enabled = !purchaseBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        if (purchaseBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(strings.sixMonthAdFreeButton)
                        }
                    }
                }
                // Required by the App Store, and how a reinstall or a new phone gets the purchase back.
                TextButton(
                    onClick = {
                        if (!purchaseBusy) {
                            purchaseBusy = true
                            billingScope.launch {
                                purchaseMessage = when (BillingManager.restore()) {
                                    PurchaseOutcome.SUCCESS -> strings.purchaseSuccessMessage
                                    PurchaseOutcome.NOT_ACTIVE -> strings.restoreNothingMessage
                                    else -> strings.purchaseErrorMessage
                                }
                                purchaseBusy = false
                            }
                        }
                    },
                    enabled = !purchaseBusy,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text(strings.restorePurchasesButton) }
            }
            purchaseMessage?.let { message ->
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
        }

        SettingsGroupHeader(settingsGroupTitle(appLanguage, SettingsGroup.MORE), moreExpanded) { moreExpanded = !moreExpanded }
        if (moreExpanded) {
        if (isMemorizationVoiceAvailable()) {
            SectionTitle(if (appLanguage == AppLanguage.TURKISH) "Yerel ses kaydı" else "Local voice recording")
            GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text(
                    if (hasPracticeRecording) {
                        if (appLanguage == AppLanguage.TURKISH) "Ezber çalışmasındaki ses kaydın bu cihazda saklanıyor."
                        else "Your memorization practice recording is stored on this device."
                    } else {
                        if (appLanguage == AppLanguage.TURKISH) "Bu cihazda kayıtlı ezber sesin yok."
                        else "There is no saved memorization recording on this device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (hasPracticeRecording) {
                    OutlinedButton(
                        onClick = { confirmDeletePracticeRecording = true },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp),
                    ) {
                        Text(if (appLanguage == AppLanguage.TURKISH) "Ses kaydımı sil" else "Delete my recording")
                    }
                }
                practiceRecordingMessage?.let { message ->
                    Text(
                        message,
                        modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        SectionTitle(strings.moreTitle)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            NavigationRow(
                title = "Yakındaki Camiler",
                value = "Konum izninle çevrendeki camileri bul",
                icon = Icons.Outlined.LocationOn,
                onClick = onOpenMosques,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = "Esmâü’l-Hüsnâ ve sesli okuma",
                value = "99 ismin toplu Arapça kaydı · CC0",
                icon = Icons.Outlined.AutoStories,
                onClick = onOpenEsmaList,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = "Katkı Maddesi Rehberi",
                value = "601 katkı maddesi kaydı",
                icon = Icons.Outlined.Description,
                onClick = onOpenAdditiveGuide,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = "Barkodla ürün bilgisi",
                value = "Ürün içeriğini ve kayıtlı etiketleri tara",
                icon = Icons.Outlined.Description,
                onClick = onOpenBarcodeLookup,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = strings.fitreZakatRowTitle,
                value = strings.fitreZakatRowHint,
                icon = Icons.Outlined.Calculate,
                onClick = onOpenZakatCalculator,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = strings.duaListTitle,
                value = "",
                icon = Icons.Outlined.AutoStories,
                onClick = onOpenDuaList,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = strings.islamicCalendarTitle,
                value = "",
                icon = Icons.Outlined.Event,
                onClick = onOpenIslamicCalendar,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = strings.offlineContentTitle,
                value = strings.offlineContentSubtitle,
                icon = Icons.Outlined.Description,
                onClick = onOpenOfflineContent,
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationRow(
                title = strings.hacKuraLabel,
                value = "hacumre.diyanet.gov.tr",
                icon = Icons.Outlined.Language,
                onClick = { openLink("https://hacumre.diyanet.gov.tr/") },
            )
        }
        }

        if (!preferences.isAdFree()) {
            AdBannerCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        Text(
            "Huda Qur'an v${appVersionName()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            modifier = Modifier.padding(16.dp),
        )
        SiteFooter()
    }
    if (confirmDeletePracticeRecording) {
        AlertDialog(
            onDismissRequest = { confirmDeletePracticeRecording = false },
            title = { Text(if (appLanguage == AppLanguage.TURKISH) "Ses kaydı silinsin mi?" else "Delete recording?") },
            text = {
                Text(
                    if (appLanguage == AppLanguage.TURKISH) "Bu cihazdaki ezber ses kaydı kalıcı olarak silinecek."
                    else "The memorization recording on this device will be permanently deleted.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val deleted = deleteMemorizationVoiceSample()
                    hasPracticeRecording = hasMemorizationVoiceSample()
                    practiceRecordingMessage = if (deleted) {
                        if (appLanguage == AppLanguage.TURKISH) "Ses kaydı silindi." else "Recording deleted."
                    } else {
                        if (appLanguage == AppLanguage.TURKISH) "Ses kaydı silinemedi." else "Recording could not be deleted."
                    }
                    confirmDeletePracticeRecording = false
                }) {
                    Text(if (appLanguage == AppLanguage.TURKISH) "Sil" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeletePracticeRecording = false }) {
                    Text(if (appLanguage == AppLanguage.TURKISH) "Vazgeç" else "Cancel")
                }
            },
        )
    }
    }
}

private enum class SettingsGroup { DISPLAY, QURAN, PRAYER, SUPPORT, MORE }

private fun settingsGroupTitle(language: AppLanguage, group: SettingsGroup): String = when (language) {
    AppLanguage.TURKISH -> when (group) {
        SettingsGroup.DISPLAY -> "Görünüm ve erişilebilirlik"
        SettingsGroup.QURAN -> "Kur’an okuma tercihleri"
        SettingsGroup.PRAYER -> "Namaz vakitleri ve bildirimler"
        SettingsGroup.SUPPORT -> "Destek ve yasal bilgiler"
        SettingsGroup.MORE -> "Diğer özellikler"
    }
    AppLanguage.ENGLISH -> when (group) {
        SettingsGroup.DISPLAY -> "Appearance and accessibility"
        SettingsGroup.QURAN -> "Quran reading"
        SettingsGroup.PRAYER -> "Prayer times and notifications"
        SettingsGroup.SUPPORT -> "Support and legal"
        SettingsGroup.MORE -> "More features"
    }
    AppLanguage.ARABIC -> when (group) {
        SettingsGroup.DISPLAY -> "المظهر وإمكانية الوصول"
        SettingsGroup.QURAN -> "إعدادات قراءة القرآن"
        SettingsGroup.PRAYER -> "مواقيت الصلاة والإشعارات"
        SettingsGroup.SUPPORT -> "الدعم والمعلومات القانونية"
        SettingsGroup.MORE -> "المزيد من الميزات"
    }
    AppLanguage.GERMAN -> when (group) {
        SettingsGroup.DISPLAY -> "Darstellung und Barrierefreiheit"
        SettingsGroup.QURAN -> "Koran-Leseeinstellungen"
        SettingsGroup.PRAYER -> "Gebetszeiten und Benachrichtigungen"
        SettingsGroup.SUPPORT -> "Hilfe und rechtliche Hinweise"
        SettingsGroup.MORE -> "Weitere Funktionen"
    }
    AppLanguage.FRENCH -> when (group) {
        SettingsGroup.DISPLAY -> "Affichage et accessibilité"
        SettingsGroup.QURAN -> "Lecture du Coran"
        SettingsGroup.PRAYER -> "Horaires de prière et notifications"
        SettingsGroup.SUPPORT -> "Assistance et mentions légales"
        SettingsGroup.MORE -> "Autres fonctionnalités"
    }
    AppLanguage.UZBEK -> when (group) {
        SettingsGroup.DISPLAY -> "Ko‘rinish va qulaylik"
        SettingsGroup.QURAN -> "Qur’on o‘qish sozlamalari"
        SettingsGroup.PRAYER -> "Namoz vaqtlari va bildirishnomalar"
        SettingsGroup.SUPPORT -> "Yordam va huquqiy ma’lumotlar"
        SettingsGroup.MORE -> "Boshqa imkoniyatlar"
    }
    AppLanguage.KYRGYZ -> when (group) {
        SettingsGroup.DISPLAY -> "Көрүнүш жана жеткиликтүүлүк"
        SettingsGroup.QURAN -> "Куран окуу жөндөөлөрү"
        SettingsGroup.PRAYER -> "Намаз убакыттары жана эскертмелер"
        SettingsGroup.SUPPORT -> "Колдоо жана укуктук маалымат"
        SettingsGroup.MORE -> "Башка мүмкүнчүлүктөр"
    }
    AppLanguage.TURKMEN -> when (group) {
        SettingsGroup.DISPLAY -> "Görünüş we elýeterlilik"
        SettingsGroup.QURAN -> "Gurhan okalyş sazlamalary"
        SettingsGroup.PRAYER -> "Namaz wagtlary we bildirişler"
        SettingsGroup.SUPPORT -> "Goldaw we hukuk maglumatlary"
        SettingsGroup.MORE -> "Goşmaça aýratynlyklar"
    }
}

@Composable
private fun SettingsGroupHeader(title: String, expanded: Boolean, onToggle: () -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        onClick = onToggle,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (expanded) "⌃" else "⌄", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ThemeSegmentedControl(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val strings = LocalStrings.current
    val options = listOf(
        ThemeMode.SAKURA to strings.themeSakura,
        ThemeMode.SYSTEM to strings.themeSystem,
        ThemeMode.LIGHT to strings.themeLight,
        ThemeMode.DARK to strings.themeDark,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                rowOptions.forEach { (mode, label) ->
                    val isSelected = selected == mode
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .selectable(
                                selected = isSelected,
                                onClick = { onSelect(mode) },
                                role = Role.RadioButton,
                            )
                            .heightIn(min = 48.dp)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherIconPicker(
    selected: LauncherIconChoice,
    theme: ThemeMode,
    onSelect: (LauncherIconChoice) -> Unit,
) {
    val strings = LocalStrings.current
    val autoIcon = when (theme) {
        ThemeMode.SAKURA -> Res.drawable.logo_sakura
        ThemeMode.DARK -> Res.drawable.logo_dark
        ThemeMode.LIGHT, ThemeMode.SYSTEM -> Res.drawable.logo_light
    }
    val options = listOf(
        Triple(LauncherIconChoice.AUTO, strings.launcherIconAuto, autoIcon),
        Triple(LauncherIconChoice.SAKURA, strings.themeSakura, Res.drawable.logo_sakura),
        Triple(LauncherIconChoice.LIGHT, strings.themeLight, Res.drawable.logo_light),
        Triple(LauncherIconChoice.DARK, strings.themeDark, Res.drawable.logo_dark),
        Triple(LauncherIconChoice.GREEN, strings.themeGreen, Res.drawable.logo_green),
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        options.forEach { (choice, label, resource) ->
            val isSelected = selected == choice
            Column(
                modifier = Modifier
                    .width(70.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .selectable(selected = isSelected, onClick = { onSelect(choice) }, role = Role.RadioButton)
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(resource),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                            else Modifier,
                        ),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun TextSizeSegmentedControl(selected: TextSizeOption, onSelect: (TextSizeOption) -> Unit) {
    val strings = LocalStrings.current
    val options = listOf(
        TextSizeOption.NORMAL to strings.textSizeNormal,
        TextSizeOption.LARGE to strings.textSizeLarge,
        TextSizeOption.EXTRA_LARGE to strings.textSizeExtraLarge,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (option, label) ->
            val isSelected = selected == option
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton,
                    )
                    .heightIn(min = 48.dp)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    org.ferdidrgn.hudaquran.ui.components.SectionHeader(
        title = text,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    )
}

/**
 * A tappable settings row: optional leading icon, title + optional hint, chevron. Presses sink the
 * row slightly with a ripple; on the web it shows the hand cursor and a hover tint.
 */
@Composable
private fun NavigationRow(title: String, value: String, onClick: () -> Unit, icon: ImageVector? = null) {
    val largeTouchTargets by AppContainer.preferences.largeTouchTargets.collectAsState()
    val reducedMotion by AppContainer.preferences.reducedMotion.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = if (reducedMotion) snap() else tween(120),
        label = "settingsRowScale",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
            .heightIn(min = if (largeTouchTargets) 64.dp else 48.dp)
            .padding(horizontal = 4.dp, vertical = if (largeTouchTargets) 14.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.size(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (value.isNotBlank()) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
    }
}

private const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=org.ferdidrgn.hudaquran"
private const val WEBSITE_URL = "https://hudaquran.web.app/"

/** Set to the numeric App Store ID (e.g. "6478123456") once the iOS app is published. */
private const val IOS_APP_STORE_ID = ""

/** Developer inbox for the "send feedback" row; the row stays hidden while this is blank. */
private const val FEEDBACK_EMAIL = "ferdidurgun34@gmail.com"

/** Static (non-canvas) page so it stays crawlable and readable without the app ever loading. */
private const val PRIVACY_POLICY_URL = "https://hudaquran.web.app/privacy.html"
private const val TERMS_OF_SERVICE_URL = "https://hudaquran.web.app/terms.html"

private fun rateAppUrl(): String = when (currentPlatform) {
    Platform.IOS ->
        if (IOS_APP_STORE_ID.isBlank()) WEBSITE_URL
        else "https://apps.apple.com/app/id$IOS_APP_STORE_ID?action=write-review"
    Platform.ANDROID -> PLAY_STORE_URL
    Platform.WEB -> WEBSITE_URL
}

private fun shareAppUrl(): String = when (currentPlatform) {
    Platform.IOS ->
        if (IOS_APP_STORE_ID.isBlank()) "$WEBSITE_URL?src=app_share" else "https://apps.apple.com/app/id$IOS_APP_STORE_ID"
    // Play's `referrer` carries the attribution through the install (utm_source=app_share).
    Platform.ANDROID -> "$PLAY_STORE_URL&referrer=utm_source%3Dapp_share"
    Platform.WEB -> "$WEBSITE_URL?src=app_share"
}

private fun feedbackMailto(): String =
    "mailto:$FEEDBACK_EMAIL?subject=Huda%20Quran%20feedback%20v${appVersionName()}"

/** Expiries beyond this (a lifetime grant) show the plain "ad-free" message instead of a date. */
private const val AD_FREE_DATE_DISPLAY_LIMIT = 4_102_444_800_000L // 2100-01-01

private fun formatDate(epochMillis: Long): String {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.currentSystemDefault()).date
    return "${date.dayOfMonth.toString().padStart(2, '0')}.${date.monthNumber.toString().padStart(2, '0')}.${date.year}"
}

@Composable
private fun ReminderSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val largeTouchTargets by AppContainer.preferences.largeTouchTargets.collectAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (largeTouchTargets) 64.dp else 48.dp)
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            modifier = Modifier.semantics { contentDescription = label },
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
        )
    }
}

/** Silent, default, adhan, notification tone, short beep, double beep. */
private fun notificationSoundNames(language: AppLanguage): List<String> = when (language) {
    AppLanguage.TURKISH -> listOf("Sessiz", "Varsayılan", "Ezan", "Bildirim tonu", "Kısa bip", "Çift bip")
    AppLanguage.ENGLISH -> listOf("Silent", "Default", "Adhan", "Notification tone", "Short beep", "Double beep")
    AppLanguage.ARABIC -> listOf("صامت", "افتراضي", "أذان", "نغمة الإشعار", "صفير قصير", "صفير مزدوج")
    AppLanguage.GERMAN -> listOf("Stumm", "Standard", "Adhan", "Benachrichtigungston", "Kurzer Piepton", "Doppelter Piepton")
    AppLanguage.FRENCH -> listOf("Silencieux", "Par défaut", "Adhan", "Son de notification", "Bip court", "Double bip")
    AppLanguage.UZBEK -> listOf("Ovozsiz", "Standart", "Azon", "Bildirishnoma ohangi", "Qisqa signal", "Ikki marta signal")
    AppLanguage.KYRGYZ -> listOf("Үнсүз", "Демейки", "Азан", "Билдирме үнү", "Кыска сигнал", "Кош сигнал")
    AppLanguage.TURKMEN -> listOf("Sessiz", "Adaty", "Azan", "Duýduryş sesi", "Gysga signal", "Goşa signal")
}
