package org.ferdidrgn.hudaquran.audio.offline

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.ferdidrgn.hudaquran.audio.cast.CastPlaybackController
import org.ferdidrgn.hudaquran.audio.PlaybackNotificationService
import org.ferdidrgn.hudaquran.data.local.AppContextHolder
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

private const val RECITATION_ID = "fatiha-alafasy"
private const val RECITATION_URL = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3"
private const val MIN_AUDIO_BYTES = 32L * 1024L
private const val MAX_AUDIO_BYTES = 80L * 1024L * 1024L
private val downloadLock = Any()
private var downloading = false

actual val offlineRecitationDownloadsSupported: Boolean = true
actual fun isOfflineRecitationPlaybackBlocked(): Boolean = CastPlaybackController.isCasting()

actual fun listOfflineRecitations(): List<OfflineRecitationFile> = synchronized(downloadLock) {
    listOfNotNull(savedRecitation())
}

private fun savedRecitation(): OfflineRecitationFile? {
    val file = audioFile(RECITATION_ID)
    if (!file.isFile || file.length() !in MIN_AUDIO_BYTES..MAX_AUDIO_BYTES || !hasMp3Header(file)) return null
    return OfflineRecitationFile(
        id = RECITATION_ID,
        title = "Fâtiha sûresi",
        reciter = "Mişari Raşid el-Afasi",
        sourceUrl = RECITATION_URL,
        sizeBytes = file.length(),
        playbackUri = file.toURI().toString(),
    )
}

actual suspend fun downloadOfflineRecitation(
    id: String,
    title: String,
    reciter: String,
    sourceUrl: String,
): OfflineRecitationFile {
    requireAllowedTarget(id, sourceUrl)
    return withContext(Dispatchers.IO) {
        synchronized(downloadLock) {
            savedRecitation()?.let { return@withContext it }
            check(!downloading) { "Fâtiha zaten indiriliyor." }
            downloading = true
        }
        val temporary = File(storageDirectory(), "$id.part")
        try {
            val directory = storageDirectory().apply { if (!exists()) mkdirs() }
            check(directory.isDirectory) { "Özel çevrimdışı klasör oluşturulamadı." }
            fetchPrivateAudio(sourceUrl, temporary)
            coroutineContext.ensureActive()
            val saved = synchronized(downloadLock) {
                check(temporary.renameTo(audioFile(id))) { "Ses dosyası kaydedilemedi." }
                checkNotNull(savedRecitation()) { "Ses dosyası okunamadı." }
            }
            PlaybackNotificationService.notifyOfflineRecitationsChanged()
            saved
        } finally {
            temporary.delete()
            synchronized(downloadLock) { downloading = false }
        }
    }
}

actual fun deleteOfflineRecitation(id: String): Boolean {
    val deleted = synchronized(downloadLock) {
        if (id != RECITATION_ID || downloading) return@synchronized false
        val audioDeleted = !audioFile(id).exists() || audioFile(id).delete()
        val partDeleted = runCatching { File(storageDirectory(), "$id.part").delete() }.getOrDefault(false)
        audioDeleted && (partDeleted || !File(storageDirectory(), "$id.part").exists())
    }
    if (deleted) PlaybackNotificationService.notifyOfflineRecitationsChanged()
    return deleted
}

private fun requireAllowedTarget(id: String, sourceUrl: String) {
    require(id == RECITATION_ID && sourceUrl == RECITATION_URL) { "Bu kayıt çevrimdışı indirme için onaylı değil." }
    validateUrl(URL(sourceUrl))
}

private suspend fun fetchPrivateAudio(sourceUrl: String, temporary: File) {
    var current = URL(sourceUrl)
    repeat(4) { redirectCount ->
        validateUrl(current)
        val connection = current.openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 15_000
        connection.readTimeout = 45_000
        connection.setRequestProperty("User-Agent", "HudaQuran/1.0 (+https://hudaquran.web.app)")
        connection.setRequestProperty("Accept", "audio/mpeg")
        try {
            val status = connection.responseCode
            if (status in 300..399) {
                check(redirectCount < 3) { "Ses kaynağı çok fazla yönlendirme yaptı." }
                val location = connection.getHeaderField("Location") ?: error("Ses kaynağı yönlendirmesi geçersiz.")
                current = URL(current, location)
                validateUrl(current)
                return@repeat
            }
            check(status == HttpURLConnection.HTTP_OK) { "Ses kaynağı indirilemedi (HTTP $status)." }
            val declaredLength = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L
            check(declaredLength in MIN_AUDIO_BYTES..MAX_AUDIO_BYTES) {
                "Ses sunucusu beklenen dosya boyutunu bildirmedi."
            }
            val contentType = connection.contentType.orEmpty().substringBefore(';').lowercase()
            check(contentType == "audio/mpeg" || contentType == "application/octet-stream") {
                "Ses sunucusu beklenmeyen bir dosya türü döndürdü."
            }
            var total = 0L
            connection.inputStream.use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        coroutineContext.ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        check(total <= MAX_AUDIO_BYTES) { "Ses dosyası izin verilen boyuttan büyük." }
                        output.write(buffer, 0, count)
                    }
                }
            }
            check(total == declaredLength && hasMp3Header(temporary)) {
                "Ses indirmesi tamamlanamadı. Tekrar dene."
            }
            return
        } finally {
            connection.disconnect()
        }
    }
    check(temporary.isFile && temporary.length() > 0L) { "Ses indirmesi tamamlanamadı." }
}

private fun validateUrl(url: URL) {
    require(url.protocol.equals("https", ignoreCase = true)) { "Yalnızca güvenli HTTPS ses adresleri kabul edilir." }
    require(url.host.equals("cdn.islamic.network", ignoreCase = true)) { "Ses kaynağı izin verilen sunucu değil." }
    require(url.userInfo == null && url.port in setOf(-1, 443)) { "Ses adresi geçersiz." }
    require(url.path == "/quran/audio-surah/128/ar.alafasy/1.mp3") { "Ses yolu izin verilen kayıt değil." }
}

private fun hasMp3Header(file: File): Boolean = runCatching {
    file.inputStream().use { input ->
        val first = input.read()
        val second = input.read()
        val third = input.read()
        (first == 'I'.code && second == 'D'.code && third == '3'.code) ||
            (first == 0xff && (second and 0xe0) == 0xe0)
    }
}.getOrDefault(false)

private fun storageDirectory(): File = File(AppContextHolder.context.noBackupFilesDir, "offline_recitations")
private fun audioFile(id: String): File = File(storageDirectory(), "$id.mp3")
