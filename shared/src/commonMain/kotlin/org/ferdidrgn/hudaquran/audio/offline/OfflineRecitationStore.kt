package org.ferdidrgn.hudaquran.audio.offline

/** A recitation file in this app's private offline-audio store. */
data class OfflineRecitationFile(
    val id: String,
    val title: String,
    val reciter: String,
    val sourceUrl: String,
    val sizeBytes: Long,
    /** Private local playback URI; never shown or shared outside the app. */
    val playbackUri: String,
)

/** Stable playback identity shared by the app and Android Auto for the downloaded Fâtiha. */
const val OFFLINE_FATIHA_RECITER_ID: String = "huda.offline.recitation:fatiha-alafasy"

expect val offlineRecitationDownloadsSupported: Boolean
expect fun isOfflineRecitationPlaybackBlocked(): Boolean
expect fun listOfflineRecitations(): List<OfflineRecitationFile>
expect suspend fun downloadOfflineRecitation(
    id: String,
    title: String,
    reciter: String,
    sourceUrl: String,
): OfflineRecitationFile
expect fun deleteOfflineRecitation(id: String): Boolean
