package org.ferdidrgn.hudaquran.wear

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.Text
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import org.json.JSONArray
import org.json.JSONObject
import kotlin.concurrent.thread

private const val QURAN_REQUEST_PATH = "/huda/quran/request"
private const val QURAN_RESPONSE_PATH = "/huda/quran/response"
private const val WATCH_PAGE_SIZE = 4
private const val PHONE_TIMEOUT_MS = 6_000L

private enum class QuranScreen { HOME, SURAHS, JUZZES, RECITERS, READER }
private data class WearSurah(val number: Int, val name: String, val englishName: String, val ayahCount: Int)
private data class WearReciter(val id: String, val name: String)
private data class WearAyah(
    val surahNumber: Int,
    val surahName: String,
    val number: Int,
    val arabic: String,
    val translation: String,
)
private data class WearQuranState(
    val screen: QuranScreen = QuranScreen.HOME,
    val loading: Boolean = false,
    val message: String = "",
    val surahs: List<WearSurah> = emptyList(),
    val reciters: List<WearReciter> = emptyList(),
    val selectedReciterId: String = "ar.abdullahbasfar",
    val selectedReciterName: String = "Abdullah Basfar",
    val returnScreen: QuranScreen = QuranScreen.HOME,
    val kind: String = "surah",
    val number: Int = 1,
    val title: String = "",
    val offset: Int = 0,
    val total: Int = 0,
    val ayahs: List<WearAyah> = emptyList(),
)

class WearQuranActivity : ComponentActivity(), MessageClient.OnMessageReceivedListener {
    private val messageClient by lazy { Wearable.getMessageClient(this) }
    private val nodeClient by lazy { Wearable.getNodeClient(this) }
    private var requestSequence = 0L
    private var pendingRequestId = 0L
    private var state by mutableStateOf(WearQuranState())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WearQuranScreen(
                    state = state,
                    onRefresh = ::loadCatalog,
                    onBrowseSurahs = { state = state.copy(screen = QuranScreen.SURAHS) },
                    onBrowseJuz = { state = state.copy(screen = QuranScreen.JUZZES) },
                    onBrowseReciters = {
                        state = state.copy(screen = QuranScreen.RECITERS, returnScreen = state.screen)
                    },
                    onOpenSurah = { openReader("surah", it.number) },
                    onOpenJuz = { openReader("juz", it) },
                    onChooseReciter = ::chooseReciter,
                    onNextPage = { loadPage(state.offset + WATCH_PAGE_SIZE) },
                    onPreviousPage = { loadPage((state.offset - WATCH_PAGE_SIZE).coerceAtLeast(0)) },
                    onPlay = ::startPlayback,
                    onBack = ::goBack,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        messageClient.addListener(this)
        if (state.surahs.isEmpty()) loadCatalog()
    }

    override fun onStop() {
        messageClient.removeListener(this)
        super.onStop()
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != QURAN_RESPONSE_PATH) return
        val response = runCatching { JSONObject(String(event.data, Charsets.UTF_8)) }.getOrNull() ?: return
        if (response.optLong("requestId") != pendingRequestId) return
        runOnUiThread {
            if (response.optLong("requestId") == pendingRequestId) {
                pendingRequestId = 0L
                applyResponse(response)
            }
        }
    }

    private fun loadCatalog() {
        state = state.copy(screen = QuranScreen.HOME, loading = true, message = "")
        sendRequest(JSONObject().put("action", "catalog"))
    }

    private fun openReader(kind: String, number: Int) {
        state = state.copy(
            screen = QuranScreen.READER,
            kind = kind,
            number = number,
            offset = 0,
            ayahs = emptyList(),
            title = if (kind == "juz") "Cüz $number" else "",
            message = "",
        )
        loadPage(0)
    }

    private fun loadPage(offset: Int) {
        state = state.copy(loading = true, message = "")
        sendRequest(
            JSONObject()
                .put("action", "page")
                .put("kind", state.kind)
                .put("number", state.number)
                .put("offset", offset),
        )
    }

    private fun chooseReciter(reciter: WearReciter) {
        state = state.copy(
            selectedReciterId = reciter.id,
            selectedReciterName = reciter.name,
            screen = state.returnScreen,
            message = "",
        )
    }

    private fun startPlayback() {
        state = state.copy(loading = true, message = "")
        sendRequest(
            JSONObject()
                .put("action", "play")
                .put("kind", state.kind)
                .put("number", state.number)
                .put("reciterId", state.selectedReciterId),
        )
    }

    private fun goBack() {
        state = when (state.screen) {
            QuranScreen.HOME -> state
            QuranScreen.READER -> state.copy(screen = if (state.kind == "juz") QuranScreen.JUZZES else QuranScreen.SURAHS)
            QuranScreen.SURAHS, QuranScreen.JUZZES, QuranScreen.RECITERS -> state.copy(screen = state.returnScreen.takeIf { it != state.screen } ?: QuranScreen.HOME)
        }
    }

    private fun sendRequest(payload: JSONObject) {
        val requestId = ++requestSequence
        pendingRequestId = requestId
        payload.put("requestId", requestId)
        // No answer (no phone, or an older phone app): load on the watch instead.
        Handler(Looper.getMainLooper()).postDelayed({ loadDirect(requestId, payload) }, PHONE_TIMEOUT_MS)
        nodeClient.connectedNodes
            .addOnSuccessListener { nodes ->
                val phone = nodes.firstOrNull { it.isNearby } ?: nodes.firstOrNull()
                if (phone == null) {
                    loadDirect(requestId, payload)
                    return@addOnSuccessListener
                }
                messageClient.sendMessage(phone.id, QURAN_REQUEST_PATH, payload.toString().toByteArray(Charsets.UTF_8))
                    .addOnFailureListener { loadDirect(requestId, payload) }
            }
            .addOnFailureListener { loadDirect(requestId, payload) }
    }

    private fun loadDirect(requestId: Long, payload: JSONObject) {
        if (pendingRequestId != requestId) return
        pendingRequestId = 0L
        val action = payload.optString("action")
        val kind = payload.optString("kind")
        val number = payload.optInt("number")
        thread {
            val result = runCatching {
                when (action) {
                    "catalog" -> WearQuranDirect.catalog() to null
                    "page" -> WearQuranDirect.page(kind, number, payload.optInt("offset")) to null
                    else -> null to WearQuranDirect.audioUrls(kind, number, payload.optString("reciterId"))
                }
            }
            runOnUiThread {
                result.onSuccess { (response, urls) ->
                    if (response != null) applyResponse(response)
                    if (urls != null) {
                        startForegroundService(
                            Intent(this, WearAudioService::class.java)
                                .putStringArrayListExtra(WearAudioService.EXTRA_URLS, urls),
                        )
                        state = state.copy(loading = false, message = getString(R.string.wear_playing_on_watch))
                    }
                }.onFailure {
                    state = state.copy(loading = false, message = getString(R.string.wear_quran_load_failed))
                }
            }
        }
    }

    private fun applyResponse(response: JSONObject) {
        if (!response.optBoolean("ok")) {
            state = state.copy(loading = false, message = response.optString("message").ifBlank { getString(R.string.wear_quran_load_failed) })
            return
        }
        if (response.optString("action") == "play") {
            state = state.copy(loading = false, message = response.optString("message"))
            startActivity(Intent(this, WearPlaybackActivity::class.java))
            return
        }
        when {
            response.has("surahs") -> {
                state = state.copy(
                    loading = false,
                    message = "",
                    surahs = response.optJSONArray("surahs").toSurahs(),
                    reciters = response.optJSONArray("reciters").toReciters(),
                )
                if (state.reciters.none { it.id == state.selectedReciterId }) {
                    state = state.copy(reciters = state.reciters, selectedReciterId = state.reciters.firstOrNull()?.id ?: "ar.abdullahbasfar", selectedReciterName = state.reciters.firstOrNull()?.name ?: "Abdullah Basfar")
                }
            }
            response.has("ayahs") -> {
                state = state.copy(
                    loading = false,
                    screen = QuranScreen.READER,
                    kind = response.optString("kind", state.kind),
                    number = response.optInt("number", state.number),
                    title = response.optString("title", state.title),
                    offset = response.optInt("offset", state.offset),
                    total = response.optInt("total", state.total),
                    ayahs = response.optJSONArray("ayahs").toAyahs(),
                )
            }
            else -> state = state.copy(loading = false, message = response.optString("message"))
        }
    }
}

@Composable
private fun WearQuranScreen(
    state: WearQuranState,
    onRefresh: () -> Unit,
    onBrowseSurahs: () -> Unit,
    onBrowseJuz: () -> Unit,
    onBrowseReciters: () -> Unit,
    onOpenSurah: (WearSurah) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onChooseReciter: (WearReciter) -> Unit,
    onNextPage: () -> Unit,
    onPreviousPage: () -> Unit,
    onPlay: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val focusRequester = androidx.compose.runtime.remember { FocusRequester() }
    Box(Modifier.fillMaxSize()) {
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
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Text(stringResource(R.string.wear_quran_title), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (state.loading) Text(stringResource(R.string.wear_loading_state), style = MaterialTheme.typography.labelSmall)
            if (state.message.isNotBlank()) Text(state.message, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)

            if (WearAudioService.playing) {
                val context = LocalContext.current
                Button(onClick = { context.stopService(Intent(context, WearAudioService::class.java)) }) {
                    Text(stringResource(R.string.wear_stop))
                }
            }

            when (state.screen) {
                QuranScreen.HOME -> {
                    Text(stringResource(R.string.wear_quran_reader_intro), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    Button(onClick = onBrowseSurahs, enabled = state.surahs.isNotEmpty()) { Text(stringResource(R.string.wear_quran_surahs)) }
                    Button(onClick = onBrowseJuz, enabled = state.surahs.isNotEmpty()) { Text(stringResource(R.string.wear_quran_juz)) }
                    Button(onClick = onBrowseReciters, enabled = state.reciters.isNotEmpty()) { Text(stringResource(R.string.wear_quran_choose_reciter)) }
                    Text(stringResource(R.string.wear_quran_selected_reciter, state.selectedReciterName), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    Button(onClick = onRefresh) { Text(stringResource(R.string.wear_quran_refresh)) }
                }
                QuranScreen.SURAHS -> {
                    Button(onClick = onBack) { Text(stringResource(R.string.wear_quran_back)) }
                    state.surahs.forEach { surah ->
                        Button(onClick = { onOpenSurah(surah) }) {
                            Text("${surah.number}. ${surah.englishName}", textAlign = TextAlign.Center)
                        }
                    }
                }
                QuranScreen.JUZZES -> {
                    Button(onClick = onBack) { Text(stringResource(R.string.wear_quran_back)) }
                    (1..30).forEach { number ->
                        Button(onClick = { onOpenJuz(number) }) { Text(stringResource(R.string.wear_quran_juz_number, number)) }
                    }
                }
                QuranScreen.RECITERS -> {
                    Button(onClick = onBack) { Text(stringResource(R.string.wear_quran_back)) }
                    state.reciters.forEach { reciter ->
                        Button(onClick = { onChooseReciter(reciter) }) {
                            Text(
                                text = if (reciter.id == state.selectedReciterId) "✓ ${reciter.name}" else reciter.name,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                QuranScreen.READER -> {
                    Text(state.title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                    Text(
                        stringResource(R.string.wear_quran_page_position, state.offset + 1, (state.offset + state.ayahs.size).coerceAtLeast(state.offset + 1), state.total),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    state.ayahs.forEach { ayah ->
                        Text(
                            text = "${ayah.arabic}  ۞ ${ayah.number}",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${ayah.surahName} ${ayah.surahNumber}:${ayah.number}",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(ayah.translation, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Button(onClick = onPreviousPage, enabled = state.offset > 0) { Text(stringResource(R.string.wear_quran_previous)) }
                        Button(onClick = onNextPage, enabled = state.offset + state.ayahs.size < state.total) { Text(stringResource(R.string.wear_quran_next)) }
                    }
                    Button(onClick = onBrowseReciters) { Text(stringResource(R.string.wear_quran_choose_reciter)) }
                    Text(stringResource(R.string.wear_quran_selected_reciter, state.selectedReciterName), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    Button(onClick = onPlay, enabled = !state.loading) { Text(stringResource(R.string.wear_quran_play_in_background)) }
                    Button(onClick = onBack) { Text(stringResource(R.string.wear_quran_back)) }
                }
            }
        }
        if (scrollState.maxValue > 0) {
            ScrollIndicator(state = scrollState, modifier = Modifier.align(Alignment.CenterEnd))
        }
    }
}

private fun JSONArray?.toSurahs(): List<WearSurah> =
    (0 until (this?.length() ?: 0)).mapNotNull { index ->
        val item = this?.optJSONObject(index) ?: return@mapNotNull null
        WearSurah(item.optInt("number"), item.optString("name"), item.optString("englishName"), item.optInt("ayahCount"))
    }

private fun JSONArray?.toReciters(): List<WearReciter> =
    (0 until (this?.length() ?: 0)).mapNotNull { index ->
        val item = this?.optJSONObject(index) ?: return@mapNotNull null
        WearReciter(item.optString("id"), item.optString("name"))
    }

private fun JSONArray?.toAyahs(): List<WearAyah> =
    (0 until (this?.length() ?: 0)).mapNotNull { index ->
        val item = this?.optJSONObject(index) ?: return@mapNotNull null
        WearAyah(
            surahNumber = item.optInt("surah"),
            surahName = item.optString("surahName"),
            number = item.optInt("number"),
            arabic = item.optString("arabic"),
            translation = item.optString("translation"),
        )
    }
