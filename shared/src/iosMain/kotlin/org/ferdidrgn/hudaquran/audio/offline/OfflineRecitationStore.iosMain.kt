package org.ferdidrgn.hudaquran.audio.offline

actual val offlineRecitationDownloadsSupported: Boolean = false
actual fun isOfflineRecitationPlaybackBlocked(): Boolean = false
actual fun listOfflineRecitations(): List<OfflineRecitationFile> = emptyList()
actual suspend fun downloadOfflineRecitation(id: String, title: String, reciter: String, sourceUrl: String): OfflineRecitationFile =
    throw UnsupportedOperationException("Çevrimdışı kayıt indirme bu platformda desteklenmiyor.")
actual fun deleteOfflineRecitation(id: String): Boolean = false
