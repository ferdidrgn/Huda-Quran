package org.ferdidrgn.hudaquran.audio

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.QuranEditions
import org.ferdidrgn.hudaquran.domain.model.SectionKind
import org.json.JSONObject
import org.json.JSONArray

/**
 * Phone-side bridge for the Wear OS controller.
 *
 * The watch cannot bind directly to the phone's MediaSessionCompat across devices. It sends
 * small control messages through the Wearable Data Layer; this service forwards them to the
 * existing PlaybackManager and returns the current session summary. It does not create a player.
 */
class WearablePlaybackListenerService : WearableListenerService() {
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    override fun onMessageReceived(event: MessageEvent) {
        when (event.path) {
            STATE_REQUEST_PATH -> sendState(event.sourceNodeId)
            CONTROL_PATH -> handleControl(event)
            PRAYER_REQUEST_PATH -> sendPrayerTimes(event.sourceNodeId)
            QURAN_REQUEST_PATH -> handleQuranRequest(event)
            else -> super.onMessageReceived(event)
        }
    }

    /** Serves compact watch reading pages and starts recitation through the phone's media service. */
    private fun handleQuranRequest(event: MessageEvent) {
        val request = runCatching { JSONObject(String(event.data, Charsets.UTF_8)) }.getOrNull() ?: return
        val requestId = request.optLong("requestId")
        scope.launch {
            val response = runCatching {
                val repository = AppContainer.repository
                val translation = AppContainer.preferences.selectedTranslation
                when (request.optString("action")) {
                    "catalog" -> {
                        val surahs = repository.getSurahList()
                        val reciters = runCatching { repository.getReciters() }
                            .getOrDefault(QuranEditions.reciters)
                        JSONObject()
                            .put("ok", true)
                            .put("surahs", JSONArray().apply {
                                surahs.forEach { surah ->
                                    put(JSONObject()
                                        .put("number", surah.number)
                                        .put("name", surah.name)
                                        .put("englishName", surah.englishName)
                                        .put("ayahCount", surah.numberOfAyahs))
                                }
                            })
                            .put("reciters", JSONArray().apply {
                                reciters.forEach { reciter ->
                                    put(JSONObject()
                                        .put("id", reciter.identifier)
                                        .put("name", reciter.displayName))
                                }
                            })
                    }
                    "page" -> {
                        val kind = request.optString("kind")
                        val number = request.optInt("number")
                        val offset = request.optInt("offset").coerceAtLeast(0)
                        val verses: List<org.ferdidrgn.hudaquran.domain.model.Ayah>
                        val title: String
                        if (kind == "surah") {
                            val detail = repository.getSurahDetail(number, translation, AppContainer.preferences.selectedReciter)
                            verses = detail.ayahs
                            title = "${detail.surah.number}. ${detail.surah.englishName}"
                        } else {
                            val detail = repository.getSectionDetail(
                                SectionKind.JUZ,
                                number,
                                translation,
                                AppContainer.preferences.selectedReciter,
                            )
                            verses = detail.ayahs
                            title = "Cüz $number"
                        }
                        val page = verses.drop(offset).take(QURAN_PAGE_SIZE)
                        JSONObject()
                            .put("ok", true)
                            .put("kind", kind)
                            .put("number", number)
                            .put("title", title)
                            .put("offset", offset)
                            .put("total", verses.size)
                            .put("ayahs", JSONArray().apply {
                                page.forEach { ayah ->
                                    put(JSONObject()
                                        .put("surah", ayah.surahNumber)
                                        .put("surahName", ayah.surahName)
                                        .put("number", ayah.numberInSurah)
                                        .put("arabic", ayah.arabicText)
                                        .put("translation", ayah.translationText))
                                }
                            })
                    }
                    "play" -> {
                        val kind = request.optString("kind")
                        val number = request.optInt("number")
                        val reciterId = request.optString("reciterId")
                            .ifBlank { AppContainer.preferences.selectedReciter }
                        val detail = if (kind == "surah") {
                            repository.getSurahDetail(number, translation, reciterId).let { surah ->
                                surah.ayahs to surah.surah.englishName
                            }
                        } else {
                            repository.getSectionDetail(SectionKind.JUZ, number, translation, reciterId).let { section ->
                                section.ayahs to "Cüz $number"
                            }
                        }
                        check(detail.first.isNotEmpty()) { "Bu bölümde çalınacak ayet bulunamadı." }
                        val first = detail.first.first()
                        AppContainer.playbackManager.playQueue(
                            queue = detail.first,
                            startIndex = 0,
                            surahNumber = first.surahNumber,
                            surahName = detail.second,
                            reciterId = reciterId,
                        )
                        JSONObject().put("ok", true).put("action", "play").put("message", "Çalma telefonda başlatıldı.")
                    }
                    else -> JSONObject().put("ok", false).put("message", "İstek tanınmadı.")
                }
            }.getOrElse { error ->
                Log.w(TAG, "Wear Quran request failed.", error)
                JSONObject().put("ok", false).put("message", "Kur'an içeriği yüklenemedi. Bağlantınızı kontrol edip tekrar deneyin.")
            }
            response.put("requestId", requestId)
            Wearable.getMessageClient(this@WearablePlaybackListenerService)
                .sendMessage(event.sourceNodeId, QURAN_RESPONSE_PATH, response.toString().toByteArray(Charsets.UTF_8))
                .addOnFailureListener { error -> Log.w(TAG, "Could not send Quran content to Wear OS.", error) }
        }
    }

    /** Sends the phone's selected prayer-time provider result only after the watch explicitly asks. */
    private fun sendPrayerTimes(nodeId: String) {
        val preferences = AppContainer.preferences
        val city = preferences.prayerCity
        val country = preferences.prayerCountry
        scope.launch {
            val payload = runCatching {
                val requestedAt = System.currentTimeMillis()
                val timings = AppContainer.prayerRepository.getTodayTimings(city, country)
                JSONObject()
                    .put("ok", true)
                    .put("city", city)
                    .put("country", country)
                    .put("timeZoneId", timings.timeZoneId)
                    .put("syncedAtMillis", requestedAt)
                    .put("prayers", org.json.JSONArray().apply {
                        timings.prayers.forEach { prayer ->
                            put(JSONObject().put("name", prayer.label).put("time", prayer.time))
                        }
                    })
            }.getOrElse {
                Log.w(TAG, "Could not load selected prayer times for Wear OS.", it)
                JSONObject().put("ok", false)
            }
            Wearable.getMessageClient(this@WearablePlaybackListenerService)
                .sendMessage(nodeId, PRAYER_STATE_PATH, payload.toString().toByteArray(Charsets.UTF_8))
                .addOnFailureListener { error ->
                    Log.w(TAG, "Could not send prayer times to Wear OS node.", error)
                }
        }
    }

    private fun handleControl(event: MessageEvent) {
        val request = runCatching { JSONObject(String(event.data, Charsets.UTF_8)) }.getOrNull()
            ?: return
        val playback = AppContainer.playbackManager
        val action = request.optString("action")

        scope.launch {
            when (action) {
                "play" -> playback.resume()
                "pause" -> playback.pause()
                "previous" -> playback.skipPrevious()
                "next" -> playback.skipNext()
                "seek" -> {
                    val delta = request.optString("value").toLongOrNull() ?: 0L
                    val state = playback.playerState.value
                    val target = (state.positionMs + delta).coerceAtLeast(0L)
                    playback.seekTo(
                        if (state.durationMs > 0L) target.coerceAtMost(state.durationMs) else target,
                    )
                }
            }
            delay(250L)
            sendState(event.sourceNodeId)
        }
    }

    private fun sendState(nodeId: String) {
        val playback = AppContainer.playbackManager
        val nowPlaying = playback.nowPlaying.value
        val playerState = playback.playerState.value
        val currentAyah = nowPlaying?.queue?.getOrNull(nowPlaying.currentIndex)
        val title = if (nowPlaying == null) {
            "Şu an çalan yok"
        } else if (nowPlaying.mode == PlaybackMode.AYAH_QUEUE && currentAyah != null) {
            nowPlaying.surahName + " • Ayet " + currentAyah.numberInSurah
        } else {
            nowPlaying.surahName
        }
        val actions = JSONObject()
            .put("hasSession", nowPlaying != null)
            .put("title", title)
            .put("reciter", nowPlaying?.reciterId.orEmpty())
            .put("isPlaying", playerState.status == PlaybackStatus.PLAYING)
            .put("positionMs", playerState.positionMs)
            .put("durationMs", playerState.durationMs)
            .put("canPrevious", nowPlaying?.currentIndex?.let { it > 0 } == true)
            .put(
                "canNext",
                nowPlaying?.let {
                    it.currentIndex + 1 < it.queue.size || it.pageFlow != null
                } == true,
            )
            .put("canSeek", playerState.durationMs > 0L)
            .toString()
            .toByteArray(Charsets.UTF_8)

        Wearable.getMessageClient(this)
            .sendMessage(nodeId, STATE_PATH, actions)
            .addOnFailureListener { error ->
                Log.w(TAG, "Could not send playback state to Wear OS node.", error)
            }
    }

    override fun onDestroy() {
        scope.coroutineContext[kotlinx.coroutines.Job]?.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "HudaWearBridge"
        const val CONTROL_PATH = "/huda/audio/control"
        const val STATE_PATH = "/huda/audio/state"
        const val STATE_REQUEST_PATH = "/huda/audio/state-request"
        const val PRAYER_REQUEST_PATH = "/huda/prayer/times-request"
        const val PRAYER_STATE_PATH = "/huda/prayer/times-state"
        const val QURAN_REQUEST_PATH = "/huda/quran/request"
        const val QURAN_RESPONSE_PATH = "/huda/quran/response"
        const val QURAN_PAGE_SIZE = 4
    }
}
