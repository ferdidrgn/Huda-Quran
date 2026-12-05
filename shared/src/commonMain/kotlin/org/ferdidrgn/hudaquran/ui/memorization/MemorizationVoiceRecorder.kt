package org.ferdidrgn.hudaquran.ui.memorization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.platform.deleteMemorizationVoiceSample
import org.ferdidrgn.hudaquran.platform.hasMemorizationVoicePermission
import org.ferdidrgn.hudaquran.platform.hasMemorizationVoiceSample
import org.ferdidrgn.hudaquran.platform.isMemorizationVoiceAvailable
import org.ferdidrgn.hudaquran.platform.playMemorizationVoice
import org.ferdidrgn.hudaquran.platform.requestMemorizationVoicePermission
import org.ferdidrgn.hudaquran.platform.startMemorizationVoice
import org.ferdidrgn.hudaquran.platform.stopMemorizationVoice
import org.ferdidrgn.hudaquran.platform.stopMemorizationVoicePlayback

private const val MAX_RECORDING_SECONDS = 45

@Composable
fun MemorizationVoiceRecorder(modifier: Modifier = Modifier) {
    if (!isMemorizationVoiceAvailable()) return
    val language by AppContainer.preferences.appLanguage.collectAsState()
    val useTurkish = language == AppLanguage.TURKISH
    fun label(turkish: String, english: String) = if (useTurkish) turkish else english
    var permissionGranted by remember { mutableStateOf(hasMemorizationVoicePermission()) }
    var requestingPermission by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var hasSample by remember { mutableStateOf(hasMemorizationVoiceSample()) }
    var elapsed by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    fun stopRecording() {
        if (!recording) return
        recording = false
        val saved = stopMemorizationVoice()
        hasSample = saved || hasMemorizationVoiceSample()
        status = if (saved) label("Kayıt bu cihazda saklandı.", "Recording saved on this device.")
        else label("Kayıt tamamlanamadı. Mikrofon iznini ve cihazı kontrol et.", "Recording could not be saved. Check microphone access and your device.")
    }

    fun beginRecording() {
        if (playing) {
            stopMemorizationVoicePlayback()
            playing = false
        }
        elapsed = 0
        recording = startMemorizationVoice()
        status = if (recording) label("Kayıt başladı. En fazla 45 saniye kaydedilir.", "Recording started. You can record for up to 45 seconds.")
        else label("Kayıt başlatılamadı. Başka bir uygulama mikrofonu kullanıyor olabilir.", "Recording could not start. Another app may be using the microphone.")
    }

    LaunchedEffect(recording) {
        while (recording && elapsed < MAX_RECORDING_SECONDS) {
            delay(1_000)
            elapsed += 1
        }
        if (recording && elapsed >= MAX_RECORDING_SECONDS) stopRecording()
    }

    val stopActiveMedia by rememberUpdatedState {
        if (recording) stopMemorizationVoice()
        if (playing) stopMemorizationVoicePlayback()
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                val wasRecording = recording
                val wasPlaying = playing
                stopActiveMedia()
                recording = false
                playing = false
                hasSample = hasMemorizationVoiceSample()
                if (wasRecording) status = label("Uygulama arka plana geçti; kayıt durdurulup bu cihazda saklandı.", "App moved to the background; recording stopped and was saved on this device.")
                else if (wasPlaying) status = label("Uygulama arka plana geçti; dinleme durduruldu.", "App moved to the background; playback stopped.")
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            stopActiveMedia()
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label("Sesli ezber kontrolü", "Voice memorization practice"), style = MaterialTheme.typography.titleSmall)
        Text(
            label("İsteğe bağlı: ayetini en fazla 45 saniye kaydet, kendin dinle ve örnek okuyuşunla karşılaştır. Ses yalnızca bu cihazda kalır; kayıt yenilenince önceki örnek değiştirilir.",
                "Optional: record your recitation for up to 45 seconds, listen back, and compare it with the sample. Audio stays on this device; a new recording replaces the previous one."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (recording) {
            Text(label("Kayıt: $elapsed / $MAX_RECORDING_SECONDS sn", "Recording: $elapsed / $MAX_RECORDING_SECONDS sec"), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Button(onClick = { stopRecording() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Icon(Icons.Outlined.Stop, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(label("Kaydı durdur", "Stop recording"))
            }
        } else {
            Button(
                onClick = {
                    if (!requestingPermission) {
                        requestingPermission = true
                        scope.launch {
                            try {
                                if (!permissionGranted) {
                                    permissionGranted = requestMemorizationVoicePermission()
                                    if (!permissionGranted) {
                                        status = label("Kayıt için mikrofon izni gerekir. İzin vermezsen ezber ekranını kullanmaya devam edebilirsin.", "Microphone access is needed to record. You can continue practicing without it.")
                                        return@launch
                                    }
                                }
                                beginRecording()
                            } finally {
                                requestingPermission = false
                            }
                        }
                    }
                },
                enabled = !playing && !requestingPermission,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Icon(Icons.Outlined.Mic, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (hasSample) label("Yeni kayıt al", "Record again") else label("Sesimi kaydet", "Record my voice"))
            }
        }
        if (hasSample) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (playing) {
                            stopMemorizationVoicePlayback()
                            playing = false
                            status = label("Dinleme durduruldu.", "Playback stopped.")
                        } else {
                            playing = playMemorizationVoice {
                                playing = false
                                status = label("Dinleme tamamlandı.", "Playback finished.")
                            }
                            status = if (playing) label("Kendi kaydın çalıyor.", "Playing your recording.")
                            else label("Kayıt açılamadı. Yeniden kayıt alabilir veya silebilirsin.", "Recording could not be opened. Record again or delete it.")
                        }
                    },
                    enabled = !recording,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Icon(if (playing) Icons.Outlined.Stop else Icons.Outlined.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (playing) label("Dinlemeyi durdur", "Stop playback") else label("Kaydı dinle", "Listen to recording"))
                }
                OutlinedButton(
                    onClick = {
                        stopMemorizationVoicePlayback()
                        playing = false
                        hasSample = !deleteMemorizationVoiceSample() && hasMemorizationVoiceSample()
                        status = if (hasSample) label("Kayıt silinemedi.", "Recording could not be deleted.")
                        else label("Kayıt bu cihazdan silindi.", "Recording deleted from this device.")
                    },
                    enabled = !recording,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(label("Kaydı sil", "Delete recording"))
                }
            }
        }
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    }
}
