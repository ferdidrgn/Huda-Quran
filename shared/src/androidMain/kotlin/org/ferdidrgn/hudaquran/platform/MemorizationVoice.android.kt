package org.ferdidrgn.hudaquran.platform

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import org.ferdidrgn.hudaquran.data.local.AppContextHolder
import org.ferdidrgn.hudaquran.data.local.CurrentActivityHolder
import java.io.File
import kotlin.coroutines.resume

private const val RECORD_PERMISSION_REQUEST_CODE = 7523
private const val MAX_DURATION_MILLIS = 45_000
private const val SAMPLE_FILE = "memorization-voice.3gp"

private var permissionContinuation: CancellableContinuation<Boolean>? = null
private var recorder: MediaRecorder? = null
private var player: MediaPlayer? = null
private var recordingFile: File? = null
private var savedAtDurationLimit = false

private fun sampleFile(): File = File(AppContextHolder.context.cacheDir, SAMPLE_FILE)

actual fun isMemorizationVoiceAvailable(): Boolean = runCatching {
    val context = AppContextHolder.context
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE) &&
        context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(Manifest.permission.RECORD_AUDIO) == true
}.getOrDefault(false)

actual fun hasMemorizationVoicePermission(): Boolean {
    val context = AppContextHolder.context
    return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
}

actual suspend fun requestMemorizationVoicePermission(): Boolean {
    if (hasMemorizationVoicePermission()) return true
    val activity = CurrentActivityHolder.activity ?: return false
    return suspendCancellableCoroutine { continuation ->
        permissionContinuation = continuation
        continuation.invokeOnCancellation { if (permissionContinuation === continuation) permissionContinuation = null }
        ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.RECORD_AUDIO), RECORD_PERMISSION_REQUEST_CODE)
    }
}

fun deliverMemorizationVoicePermissionResult(requestCode: Int, grantResults: IntArray) {
    if (requestCode != RECORD_PERMISSION_REQUEST_CODE) return
    val continuation = permissionContinuation
    if (continuation?.isActive == true) {
        continuation.resume(grantResults.any { it == PackageManager.PERMISSION_GRANTED })
    }
    permissionContinuation = null
}

private fun releasePlayer() {
    player?.let { mediaPlayer ->
        runCatching { mediaPlayer.stop() }
        runCatching { mediaPlayer.reset() }
        runCatching { mediaPlayer.release() }
    }
    player = null
}

actual fun startMemorizationVoice(): Boolean {
    if (!hasMemorizationVoicePermission() || recorder != null) return false
    releasePlayer()
    savedAtDurationLimit = false
    val sample = sampleFile()
    val file = File(sample.parentFile, "${sample.name}.part")
    val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(AppContextHolder.context)
    } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
    }
    val started = runCatching {
        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setMaxDuration(MAX_DURATION_MILLIS)
            setOutputFile(file.absolutePath)
            setOnInfoListener { current, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED && recorder === current) {
                    savedAtDurationLimit = stopMemorizationVoice()
                }
            }
            prepare()
            start()
        }
    }.isSuccess
    if (!started) {
        runCatching { mediaRecorder.reset() }
        runCatching { mediaRecorder.release() }
        runCatching { file.delete() }
        return false
    }
    recorder = mediaRecorder
    recordingFile = file
    return true
}

actual fun stopMemorizationVoice(): Boolean {
    val activeRecorder = recorder ?: return savedAtDurationLimit.also { savedAtDurationLimit = false }
    recorder = null
    runCatching { activeRecorder.setOnInfoListener(null) }
    val stopped = runCatching { activeRecorder.stop() }.isSuccess
    runCatching { activeRecorder.reset() }
    runCatching { activeRecorder.release() }
    val file = recordingFile
    recordingFile = null
    if (file == null) return false
    if (!stopped || file.length() == 0L || !file.renameTo(sampleFile())) {
        runCatching { file.delete() }
        return false
    }
    return true
}

actual fun hasMemorizationVoiceSample(): Boolean = sampleFile().let { it.exists() && it.length() > 0L }

actual fun playMemorizationVoice(onComplete: () -> Unit): Boolean {
    if (recorder != null) return false
    releasePlayer()
    val file = sampleFile()
    if (!file.exists() || file.length() == 0L) return false
    val mediaPlayer = runCatching { MediaPlayer() }.getOrNull() ?: return false
    val started = runCatching {
        mediaPlayer.apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener { completed ->
                if (player === completed) {
                    player = null
                    runCatching { completed.release() }
                    onComplete()
                }
            }
            prepare()
            start()
        }
    }.isSuccess
    if (!started) {
        runCatching { mediaPlayer.release() }
        return false
    }
    player = mediaPlayer
    return true
}

actual fun stopMemorizationVoicePlayback() = releasePlayer()

actual fun deleteMemorizationVoiceSample(): Boolean {
    releasePlayer()
    val file = sampleFile()
    return !file.exists() || file.delete()
}
