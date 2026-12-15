package org.ferdidrgn.hudaquran.ui.tv

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.ferdidrgn.hudaquran.audio.PlaybackMode
import org.ferdidrgn.hudaquran.audio.PlaybackStatus
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.localizedSurahName

/** TV player surface; all actions use the app's existing common PlaybackManager session. */
@Composable
fun TvPlayerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = AppContainer.playbackManager
    val preferences = AppContainer.preferences
    val nowPlaying by playback.nowPlaying.collectAsState()
    val playerState by playback.playerState.collectAsState()
    val repeatOne by playback.repeatOne.collectAsState()
    val speed by playback.speed.collectAsState()
    val sleepSeconds by playback.sleepSeconds.collectAsState()
    val language by preferences.appLanguage.collectAsState()
    val turkish = language.code == "tr"
    val compact = LocalConfiguration.current.screenHeightDp < 500
    val playPauseFocus = remember { FocusRequester() }
    val backFocus = remember { FocusRequester() }
    val sleepTimerFocus = remember { FocusRequester() }
    var timerDialogOpen by remember { mutableStateOf(false) }
    var restoreTimerFocus by remember { mutableStateOf(false) }
    val current = nowPlaying
    val statusNeedsBackFocus = current == null ||
        playerState.status == PlaybackStatus.LOADING ||
        playerState.status == PlaybackStatus.ERROR

    LaunchedEffect(current?.surahNumber, statusNeedsBackFocus) {
        runCatching {
            if (statusNeedsBackFocus) {
                backFocus.requestFocus()
            } else {
                playPauseFocus.requestFocus()
            }
        }
    }
    LaunchedEffect(timerDialogOpen) {
        if (!timerDialogOpen && restoreTimerFocus && current != null) {
            sleepTimerFocus.requestFocus()
            restoreTimerFocus = false
        }
    }

    if (current == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    if (turkish) "Şu anda çalan bir sure yok." else "No surah is playing.",
                    style = MaterialTheme.typography.headlineMedium,
                )
                TvFocusButton(
                    label = if (turkish) "Geri dön" else "Back",
                    onClick = onBack,
                    modifier = Modifier.focusRequester(backFocus),
                )
            }
        }
        return
    }

    val ayah = if (current.mode == PlaybackMode.AYAH_QUEUE) current.queue.getOrNull(current.currentIndex) else null
    val title = ayah?.let {
        "${localizedSurahName(it.surahNumber, it.surahName, language)} \u00B7 Ayet ${it.numberInSurah}"
    } ?: localizedSurahName(current.surahNumber, current.surahName, language)
    val isPlaying = playerState.status == PlaybackStatus.PLAYING
    val duration = playerState.durationMs.coerceAtLeast(0L)
    val position = playerState.positionMs.coerceIn(0L, duration.takeIf { it > 0 } ?: Long.MAX_VALUE)
    val progress = if (duration > 0L) position.toFloat() / duration.toFloat() else 0f
    val timerLabel = if (turkish) "Uyku zamanlayıcısı" else "Sleep timer"
    val remaining = sleepSeconds
    val remainingMinutes = remaining?.let { (it + 59) / 60 }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = if (compact) 24.dp else 64.dp, vertical = if (compact) 12.dp else 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Keep the transport row narrow enough for a 720p TV. Secondary controls belong
        // in the top bar, where D-pad navigation remains a simple left-to-right sequence.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TvFocusButton(
                label = if (compact) { if (turkish) "Geri" else "Back" }
                    else if (turkish) "←  Geri" else "←  Back",
                onClick = onBack,
                modifier = Modifier.width(if (compact) 88.dp else 150.dp).height(if (compact) 48.dp else 64.dp).focusRequester(backFocus),
            )
            TvFocusButton(
                label = if (compact) {
                    if (remainingMinutes == null) { if (turkish) "Uyku" else "Sleep" }
                    else "${remainingMinutes} dk"
                } else if (remainingMinutes == null) timerLabel else {
                    if (turkish) "Uyku · $remainingMinutes dk" else "Sleep · $remainingMinutes min"
                },
                onClick = {
                    restoreTimerFocus = true
                    timerDialogOpen = true
                },
                selected = remaining != null,
                modifier = Modifier.width(if (compact) 190.dp else 260.dp).height(if (compact) 48.dp else 64.dp).focusRequester(sleepTimerFocus),
            )
            TvFocusButton(
                label = if (compact) {
                    if (turkish) "Tekrar" else "Repeat"
                } else if (repeatOne) {
                    if (turkish) "Tekrar açık" else "Repeat on"
                } else {
                    if (turkish) "Tekrar kapalı" else "Repeat off"
                },
                onClick = { playback.toggleRepeatOne() },
                selected = repeatOne,
                modifier = Modifier.width(if (compact) 120.dp else 170.dp).height(if (compact) 48.dp else 64.dp),
            )
            TvFocusButton(
                label = if (compact) "${speed}×" else if (turkish) "Hız ${speed}×" else "Speed ${speed}×",
                onClick = {
                    val options = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
                    val next = options[(options.indexOf(speed).coerceAtLeast(0) + 1) % options.size]
                    playback.setSpeed(next)
                },
                modifier = Modifier.width(if (compact) 90.dp else 128.dp).height(if (compact) 48.dp else 64.dp),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.82f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
        ) {
            Text(
                text = title,
                style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (playerState.status == PlaybackStatus.LOADING) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                }
                val statusMessage = when (playerState.status) {
                    PlaybackStatus.LOADING -> "Ses y\u00FCkleniyor\u2026"
                    PlaybackStatus.ERROR -> "Ses a\u00E7\u0131lamad\u0131. Geri d\u00F6n\u00FCp sureyi yeniden se\u00E7in."
                    PlaybackStatus.PAUSED -> "Duraklat\u0131ld\u0131"
                    PlaybackStatus.PLAYING -> "Dinleniyor"
                    PlaybackStatus.COMPLETED -> "Tamamland\u0131"
                    PlaybackStatus.IDLE -> "Haz\u0131r"
                }
                Text(
                    text = statusMessage,
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = if (playerState.status == PlaybackStatus.ERROR) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.9f),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (duration > 0L) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).semantics {
                        contentDescription = "${formatTime(position)} / ${formatTime(duration)}"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(formatTime(position), style = MaterialTheme.typography.titleLarge)
                    Text(formatTime(duration), style = MaterialTheme.typography.titleLarge)
                }
            } else {
                Text("S\u00FCre bilgisi bekleniyor", style = MaterialTheme.typography.titleMedium)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvFocusButton(
                    label = if (compact) "\u221215" else "\u221215 sn",
                    onClick = { playback.seekTo((position - 15_000L).coerceAtLeast(0L)) },
                    modifier = Modifier.width(if (compact) 96.dp else 150.dp).height(if (compact) 52.dp else 72.dp),
                    enabled = duration > 0L,
                )
                TvFocusButton(
                    label = if (isPlaying) "Duraklat" else "Oynat",
                    onClick = { playback.togglePlayPause() },
                    modifier = Modifier.width(if (compact) 160.dp else 220.dp).height(if (compact) 60.dp else 84.dp).focusRequester(playPauseFocus),
                    prominent = true,
                    enabled = playerState.status != PlaybackStatus.LOADING && playerState.status != PlaybackStatus.ERROR,
                )
                TvFocusButton(
                    label = if (compact) "+15" else "+15 sn",
                    onClick = { playback.seekTo((position + 15_000L).coerceAtMost(duration.takeIf { it > 0 } ?: Long.MAX_VALUE)) },
                    modifier = Modifier.width(if (compact) 96.dp else 150.dp).height(if (compact) 52.dp else 72.dp),
                    enabled = duration > 0L,
                )
            }
            if (current.mode == PlaybackMode.AYAH_QUEUE) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TvFocusButton(
                        label = if (turkish) "Önceki ayet" else "Previous verse",
                        onClick = playback::skipPrevious,
                        modifier = Modifier.width(if (compact) 160.dp else 220.dp).height(if (compact) 48.dp else 64.dp),
                        enabled = current.currentIndex > 0,
                    )
                    TvFocusButton(
                        label = if (turkish) "Sonraki ayet" else "Next verse",
                        onClick = playback::skipNext,
                        modifier = Modifier.width(if (compact) 160.dp else 220.dp).height(if (compact) 48.dp else 64.dp),
                        enabled = current.currentIndex < current.queue.lastIndex || current.pageFlow != null,
                    )
                }
            }
        }
    }

    if (timerDialogOpen) {
        TvSleepTimerDialog(
            title = timerLabel,
            secondsRemaining = remaining,
            turkish = turkish,
            onStart = { minutes ->
                playback.startSleepTimer(minutes)
                timerDialogOpen = false
            },
            onCancel = {
                playback.cancelSleepTimer()
                timerDialogOpen = false
            },
            onDismiss = { timerDialogOpen = false },
        )
    }
}

@Composable
private fun TvSleepTimerDialog(
    title: String,
    secondsRemaining: Int?,
    turkish: Boolean,
    onStart: (Int) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
) {
    val activeButton = remember { FocusRequester() }
    Dialog(onDismissRequest = onDismiss) {
        LaunchedEffect(secondsRemaining != null) {
            activeButton.requestFocus()
        }
        Surface(shape = MaterialTheme.shapes.large) {
            Column(
                modifier = Modifier.width(320.dp).verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                if (secondsRemaining != null) {
                    Text(
                        formatTime(secondsRemaining * 1_000L),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    TvFocusButton(
                        label = if (turkish) "Zamanlayıcıyı iptal et" else "Cancel timer",
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth().height(64.dp).focusRequester(activeButton),
                    )
                } else {
                    listOf(15, 30, 60).forEach { minutes ->
                        TvFocusButton(
                            label = if (turkish) "$minutes dakika" else "$minutes minutes",
                            onClick = { onStart(minutes) },
                            modifier = Modifier.fillMaxWidth().height(64.dp)
                                .then(if (minutes == 30) Modifier.focusRequester(activeButton) else Modifier),
                        )
                    }
                }
                TvFocusButton(
                    label = if (turkish) "Kapat" else "Close",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                )
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1_000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes}:${seconds.toString().padStart(2, '0')}"
}
