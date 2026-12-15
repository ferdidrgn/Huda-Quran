package org.ferdidrgn.hudaquran.ui.mosques

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.data.remote.OpenStreetMapMosqueApi
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import org.ferdidrgn.hudaquran.domain.model.NearbyMosque
import org.ferdidrgn.hudaquran.domain.model.PrayerLocations
import org.ferdidrgn.hudaquran.domain.model.qiblaCoordinatesFor
import org.ferdidrgn.hudaquran.platform.requestDeviceLocation
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.util.shareText

@Composable
fun NearbyMosquesScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var mosques by remember { mutableStateOf<List<NearbyMosque>>(emptyList()) }
    var origin by remember { mutableStateOf<GeoPoint?>(null) }
    var originDescription by remember { mutableStateOf<String?>(null) }
    var radius by remember { mutableStateOf(3_000) }
    var displayedRadius by remember { mutableStateOf(3_000) }
    var loading by remember { mutableStateOf(false) }
    var lastSearchUsedDeviceLocation by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var mosqueToShare by remember { mutableStateOf<NearbyMosque?>(null) }
    var mosqueToPlan by remember { mutableStateOf<NearbyMosque?>(null) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val strings = LocalStrings.current
    val appLanguage by AppContainer.preferences.appLanguage.collectAsState()
    val turkish = appLanguage == AppLanguage.TURKISH
    fun label(tr: String, en: String): String = if (turkish) tr else en

    fun searchNearby(useDeviceLocation: Boolean) {
        if (loading) return
        val searchRadiusMeters = radius
        lastSearchUsedDeviceLocation = useDeviceLocation
        loading = true
        failed = false
        message = null
        mosques = emptyList()
        origin = null
        originDescription = null
        searched = false
        scope.launch {
            val devicePoint = if (useDeviceLocation) try {
                requestDeviceLocation()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            } else null
            var searchDescription = label("Arama merkezi: cihaz konumu", "Search center: device location")
            val searchPoint = if (devicePoint != null) {
                devicePoint
            } else {
                val preferences = AppContainer.preferences
                val location = PrayerLocations.all.firstOrNull {
                    it.city.equals(preferences.prayerCity, ignoreCase = true) &&
                        it.country.equals(preferences.prayerCountry, ignoreCase = true)
                }
                // Prayer APIs sometimes return placeholder coordinates in their metadata. Use
                // the app's checked city-center table so a denied browser/device permission does
                // not send the search to (0, 0) or an unrelated location.
                val fallbackPoint = qiblaCoordinatesFor(preferences.prayerCity, preferences.prayerCountry)
                if (fallbackPoint != null) {
                    searchDescription = if (useDeviceLocation) {
                        label("Cihaz konumu yok; seçili namaz konumu kullanılıyor: ", "Device location unavailable; using prayer city: ") +
                            (location?.displayName ?: preferences.prayerCity)
                    } else {
                        label("Arama merkezi: seçili namaz konumu (", "Search center: selected prayer city (") +
                            (location?.displayName ?: preferences.prayerCity) + ")"
                    }
                    fallbackPoint
                } else {
                    message = label(
                        "Seçili şehir için koordinat bulunamadı. Vakit ayarlarından şehir seçip tekrar dene.",
                        "Could not locate the selected city. Choose a city in prayer settings and try again.",
                    )
                    failed = true
                    loading = false
                    return@launch
                }
            }
            try {
                val results = OpenStreetMapMosqueApi().nearby(searchPoint, searchRadiusMeters)
                // Keep directions useful for city-based searches too.
                origin = searchPoint
                originDescription = searchDescription
                mosques = results
                displayedRadius = searchRadiusMeters
                searched = true
                if (results.isEmpty()) message = label(
                    "Bu mesafede OpenStreetMap kaydı bulunamadı. Daha geniş bir alan deneyin.",
                    "No OpenStreetMap records found within this distance. Try a wider search.",
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
                message = label(
                    "Cami verisi alınamadı. Bağlantını kontrol edip tekrar dene.",
                    "Mosque data could not be loaded. Check your connection and try again.",
                )
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().screenBackground().verticalScroll(rememberScrollState())) {
        PageHeader(title = label("Yakındaki Camiler", "Nearby mosques"), onBack = onBack)
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Text(
                    label(
                        "Cihaz konumuyla ararsan koordinatların OpenStreetMap sunucusuna gönderilir; uygulama kısa süreli belleğe alır, kalıcı olarak kaydetmez. İstersen namaz ayarlarında seçili şehirle ara.",
                        "A device-location search sends your coordinates to OpenStreetMap; the app keeps them briefly in memory, without saving them permanently. You can search around your selected prayer city instead.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                originDescription?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Spacer(Modifier.height(10.dp))
                Text(label("Arama mesafesi", "Search radius"), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1_000, 3_000, 5_000).forEach { meters ->
                        FilterChip(
                            selected = radius == meters,
                            onClick = {
                                if (meters != radius) {
                                    radius = meters
                                    mosques = emptyList()
                                    message = null
                                    originDescription = null
                                    searched = false
                                    failed = false
                                }
                            },
                            enabled = !loading,
                            label = { Text("${meters / 1000} km") },
                        )
                    }
                }
                Button(onClick = { searchNearby(useDeviceLocation = true) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                    if (loading) CircularProgressIndicator(
                        modifier = Modifier.height(20.dp).semantics { contentDescription = label("Camiler aranıyor", "Searching for mosques") },
                        strokeWidth = 2.dp,
                    )
                    else Text(label("Cihaz konumumla ara", "Search near me"))
                }
                OutlinedButton(onClick = { searchNearby(useDeviceLocation = false) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                    Text(label("Seçili namaz şehriyle ara", "Search near prayer city"))
                }
            }

            message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (loading) {
                Text(
                    label("Camiler aranıyor…", "Searching for mosques…"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            if (failed) {
                OutlinedButton(
                    onClick = { searchNearby(lastSearchUsedDeviceLocation) },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(label("Aramayı tekrar dene", "Retry search")) }
            } else if (searched && mosques.isEmpty() && radius < 5_000) {
                OutlinedButton(
                    onClick = {
                        radius = 5_000
                        searchNearby(lastSearchUsedDeviceLocation)
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(label("5 km içinde tekrar ara", "Search within 5 km")) }
            }

            if (mosques.isNotEmpty()) {
                Text(
                    label(
                        "${mosques.size} cami kaydı · ${displayedRadius / 1_000} km",
                        "${mosques.size} mosque results · ${displayedRadius / 1_000} km",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            mosques.forEach { mosque ->
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Text(mosque.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        mosque.address ?: mosque.point.let { "${shortCoordinate(it.latitude)}, ${shortCoordinate(it.longitude)}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(formatDistance(mosque.distanceMeters), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    mosque.openingHours?.let {
                        Text(label("Harita kaydındaki açık saatler: $it", "Hours in map record: $it"), style = MaterialTheme.typography.bodySmall)
                    }
                    mosque.serviceTimes?.let {
                        Text(label("Harita kaydındaki ibadet saatleri: $it", "Prayer times in map record: $it"), style = MaterialTheme.typography.bodySmall)
                    }
                    mosque.wheelchair?.let {
                        val accessibility = when (it) {
                            "yes" -> label("erişilebilir", "accessible")
                            "limited" -> label("kısmen erişilebilir", "partially accessible")
                            else -> label("erişilebilir değil olarak işaretlenmiş", "marked inaccessible")
                        }
                        Text(label("Tekerlekli sandalye: $accessibility", "Wheelchair access: $accessibility"), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { mosqueToPlan = mosque }) {
                            Text(label("Gidiş planı", "Departure plan"))
                        }
                        OutlinedButton(onClick = {
                            val from = origin
                            val url = if (from == null) {
                                mosqueMapLink(mosque.point)
                            } else {
                                "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=${from.latitude}%2C${from.longitude}%3B${mosque.point.latitude}%2C${mosque.point.longitude}"
                            }
                            runCatching { uriHandler.openUri(url) }
                        }) { Text(if (origin == null) label("Haritada aç", "Open map") else label("Yol tarifi", "Directions")) }
                        IconButton(onClick = { mosqueToShare = mosque }) {
                            Icon(Icons.Outlined.Share, contentDescription = "${strings.shareTextAction} — ${mosque.name}")
                        }
                    }
                    mosqueSourceLink(mosque.id)?.let { source ->
                        TextButton(onClick = { runCatching { uriHandler.openUri(source) } }) {
                            Text(label("Harita kaydını incele", "View map record"))
                        }
                    }
                }
            }

            TextButton(onClick = {
                runCatching { uriHandler.openUri("https://wiki.openstreetmap.org/wiki/Notes#Adding_notes") }
            }) {
                Text(label("Eksik veya hatalı cami kaydını bildirme", "Report a missing or incorrect mosque"))
            }

            Text(
                label(
                    "Veri: © OpenStreetMap contributors · En yakın 100 kayıt gösterilir. Veriler topluluk tarafından güncellenir; eksik veya güncel olmayan yerler olabilir.",
                    "Data: © OpenStreetMap contributors · Up to 100 nearby records are shown. Community data may be missing or outdated.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp).clickable {
                    runCatching { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
                },
            )
        }
    }
    mosqueToShare?.let { mosque ->
        MosqueShareDialog(mosque = mosque, onDismiss = { mosqueToShare = null })
    }
    mosqueToPlan?.let { mosque ->
        DeparturePlannerDialog(mosque = mosque, onDismiss = { mosqueToPlan = null })
    }
}

@Composable
private fun DeparturePlannerDialog(mosque: NearbyMosque, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val appLanguage by AppContainer.preferences.appLanguage.collectAsState()
    val turkish = appLanguage == AppLanguage.TURKISH
    fun label(tr: String, en: String): String = if (turkish) tr else en
    var congregationTime by remember(mosque.id) { mutableStateOf("") }
    var preparationMinutes by remember(mosque.id) { mutableStateOf("10") }
    var walkingMinutes by remember(mosque.id) { mutableStateOf("") }

    val congregation = parseClockMinutes(congregationTime)
    val preparation = preparationMinutes.toIntOrNull()?.takeIf { it in 0..600 }
    val walking = walkingMinutes.toIntOrNull()?.takeIf { it in 0..600 }
    val plan = if (congregation != null && preparation != null && walking != null) {
        val leave = congregation - walking
        val prepareAt = leave - preparation
        DeparturePlan(
            preparationAt = describeClockTime(prepareAt, turkish),
            leaveAt = describeClockTime(leave, turkish),
            congregationAt = formatClockMinutes(congregation),
        )
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label("Gidiş planı", "Departure plan") + " · ${mosque.name}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    label(
                        "Camiden teyit ettiğin cemaat saatini gir. Bu saat otomatik alınmaz; yürüyüş ve hazırlık sürelerini sen belirlersin.",
                        "Enter the congregation time confirmed with the mosque. It is not fetched automatically; you set your walking and preparation times.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                mosque.address?.let {
                    Text(label("Konum: $it", "Location: $it"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedTextField(
                    value = congregationTime,
                    onValueChange = { congregationTime = it.filter { ch -> ch.isDigit() || ch == ':' }.take(5) },
                    label = { Text(label("Cemaat saati (SS:DD)", "Congregation time (HH:MM)")) },
                    placeholder = { Text("19:30") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = preparationMinutes,
                    onValueChange = { preparationMinutes = it.filter(Char::isDigit).take(3) },
                    label = { Text(label("Hazırlık süresi (dakika)", "Preparation time (minutes)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = walkingMinutes,
                    onValueChange = { walkingMinutes = it.filter(Char::isDigit).take(3) },
                    label = { Text(label("Yürüyüş süresi (dakika)", "Walking time (minutes)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                when {
                    congregationTime.isNotBlank() && congregation == null -> Text(label("Saati 00:00–23:59 biçiminde gir.", "Enter a time from 00:00 to 23:59."), color = MaterialTheme.colorScheme.error)
                    preparationMinutes.isNotBlank() && preparation == null -> Text(label("Hazırlık süresi 0–600 dakika arasında olmalı.", "Preparation time must be 0–600 minutes."), color = MaterialTheme.colorScheme.error)
                    walkingMinutes.isNotBlank() && walking == null -> Text(label("Yürüyüş süresi 0–600 dakika arasında olmalı.", "Walking time must be 0–600 minutes."), color = MaterialTheme.colorScheme.error)
                }
                plan?.let {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Text(label("Planın", "Your plan"), style = MaterialTheme.typography.titleSmall)
                        Text(label("Hazırlanmaya başla: ${it.preparationAt}", "Start preparing: ${it.preparationAt}"))
                        Text(label("Yola çık: ${it.leaveAt}", "Leave at: ${it.leaveAt}"))
                        Text(label("Cemaat: ${it.congregationAt}", "Congregation: ${it.congregationAt}"))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.cdClose) } },
    )
}

private data class DeparturePlan(
    val preparationAt: String,
    val leaveAt: String,
    val congregationAt: String,
)

private fun parseClockMinutes(value: String): Int? {
    val parts = value.split(':')
    if (parts.size != 2 || parts[0].length != 2 || parts[1].length != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}

private fun describeClockTime(minutes: Int, turkish: Boolean): String {
    val dayLabel = if (minutes < 0) {
        if (turkish) "cemaat saatinden önceki gün " else "previous day "
    } else ""
    return dayLabel + formatClockMinutes(minutes)
}

private fun formatClockMinutes(minutes: Int): String {
    val normalized = ((minutes % (24 * 60)) + (24 * 60)) % (24 * 60)
    val hour = normalized / 60
    val minute = normalized % 60
    return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

@Suppress("DEPRECATION")
@Composable
private fun MosqueShareDialog(mosque: NearbyMosque, onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val strings = LocalStrings.current
    val appLanguage by AppContainer.preferences.appLanguage.collectAsState()
    val url = mosqueMapLink(mosque.point)
    var status by remember(mosque.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(mosque.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                mosque.address?.let { Text(it) }
                SelectionContainer {
                    Text(url, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
                }
                OutlinedButton(onClick = {
                    status = runCatching { clipboard.setText(AnnotatedString(url)) }
                        .fold(
                            onSuccess = { strings.shareLinkCopied },
                            onFailure = {
                                if (appLanguage == AppLanguage.TURKISH) "Bağlantıyı seçerek kopyalayabilirsin."
                                else "Select the link to copy it."
                            },
                        )
                }) { Text(strings.shareCopyLink) }
                status?.let {
                    Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val details = listOfNotNull(mosque.name, mosque.address, url).joinToString("\n")
                shareText(details)
            }) { Text(strings.shareTextAction) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cdClose) } },
    )
}

private fun mosqueMapLink(point: GeoPoint): String =
    "https://www.openstreetmap.org/?mlat=${point.latitude}&mlon=${point.longitude}#map=17/${point.latitude}/${point.longitude}"

private fun mosqueSourceLink(id: String): String? {
    val type = id.substringBefore('/')
    val number = id.substringAfter('/', "").toLongOrNull() ?: return null
    if (number <= 0 || type !in setOf("node", "way", "relation")) return null
    return "https://www.openstreetmap.org/$type/$number"
}

private fun formatDistance(meters: Int): String =
    if (meters < 1_000) "$meters m" else {
        val tenths = (meters + 50) / 100
        "${tenths / 10}.${tenths % 10} km"
    }

private fun shortCoordinate(value: Double): String {
    val text = value.toString()
    val decimal = text.indexOf('.')
    return if (decimal < 0) text else text.take((decimal + 6).coerceAtMost(text.length))
}
