package org.ferdidrgn.hudaquran.ui.nowplaying

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import org.ferdidrgn.hudaquran.audio.PlaybackMode
import org.ferdidrgn.hudaquran.audio.PlaybackStatus
import org.ferdidrgn.hudaquran.audio.cast.CastRouteButton
import org.ferdidrgn.hudaquran.data.repository.RecitationVerseTiming
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.Ayah
import org.ferdidrgn.hudaquran.domain.model.localizedSurahName
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.ShamsaRosette
import org.ferdidrgn.hudaquran.ui.components.StarNumberBadge
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

private val speedOptions = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)

@Composable
fun NowPlayingScreen(modifier: Modifier = Modifier, onClose: () -> Unit) {
    val playback = AppContainer.playbackManager
    val repository = AppContainer.repository
    val preferences = AppContainer.preferences
    val nowPlaying by playback.nowPlaying.collectAsState()
    val playerState by playback.playerState.collectAsState()
    val repeatOne by playback.repeatOne.collectAsState()
    val speed by playback.speed.collectAsState()
    val appLanguage by preferences.appLanguage.collectAsState()
    val reducedMotion by preferences.reducedMotion.collectAsState()
    val loop by playback.recitationLoop.collectAsState()
    val sleepSeconds by playback.sleepSeconds.collectAsState()
    val turkish = appLanguage.code == "tr"
    val strings = LocalStrings.current

    val current = nowPlaying
    LaunchedEffect(current) {
        if (current == null) onClose()
    }
    if (current == null) return

    var reciterName by remember(current.reciterId) { mutableStateOf(current.reciterId) }
    LaunchedEffect(current.reciterId) {
        val reciter = runCatching { repository.getReciters() }.getOrNull()
            ?.firstOrNull { it.identifier == current.reciterId }
        if (reciter != null) reciterName = reciter.displayName
    }

    val trackUrl = playerState.currentUrl
    val translation = preferences.selectedTranslation
    var showVersePicker by remember(trackUrl) { mutableStateOf(false) }
    val timedChapter by produceState<TimedChapter?>(
        null, current.mode, current.reciterId, current.surahNumber, trackUrl,
    ) {
        value = null
        if (current.mode != PlaybackMode.WHOLE_SURAH || trackUrl == null ||
            !current.reciterId.startsWith("qf.chapter.")
        ) return@produceState
        try {
            value = withTimeoutOrNull(8_000) {
                val timings = repository.getChapterTimings(current.reciterId, current.surahNumber, trackUrl)
                if (timings.isEmpty()) return@withTimeoutOrNull null
                TimedChapter(trackUrl, current.surahNumber, timings)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Playback remains usable when timestamps or text are unavailable.
        }
    }
    val timeline = timedChapter?.takeIf {
        it.url == trackUrl && it.chapter == current.surahNumber && current.mode == PlaybackMode.WHOLE_SURAH
    }
    val verseText by produceState<Map<Int, Ayah>>(emptyMap(), timeline?.chapter, translation) {
        value = emptyMap()
        val chapter = timeline?.chapter ?: return@produceState
        try {
            value = withTimeoutOrNull(8_000) {
                repository.getSurahDetail(chapter, translation).ayahs.associateBy { it.numberInSurah }
            }.orEmpty()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The seek controls still work when the fallback verse text cannot load.
        }
    }
    val timelineIndex = timeline?.indexAt(playerState.positionMs) ?: -1
    val activeTiming = timeline?.timings?.getOrNull(timelineIndex)
        ?.takeIf { playerState.positionMs < it.endMs }
    val timedAyah = activeTiming?.let { verseText[it.verse] }?.takeIf { it.surahNumber == current.surahNumber }
    val wordPage = timeline?.timings?.getOrNull(timelineIndex)
        ?.takeIf { it.words.isNotEmpty() }?.let { (it.verse - 1) / 50 + 1 }
    val chapterWordPage by produceState<Pair<Int, Map<Int, Map<Int, String>>>?>(
        null, current.surahNumber, wordPage, trackUrl,
    ) {
        value = null
        if (wordPage == null) return@produceState
        try {
            value = withTimeoutOrNull(8_000) {
                current.surahNumber to repository.getChapterWordPage(current.surahNumber, wordPage)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // An unavailable word page leaves the verse display active.
        }
    }
    val activeWords = remember(chapterWordPage, activeTiming, current.surahNumber) {
        activeTiming?.let { timing ->
            chapterWordPage?.takeIf { it.first == current.surahNumber }?.second?.get(timing.verse)
                ?.takeIf { words -> words.isNotEmpty() && words.keys == timing.words.map { it.position }.toSet() }
        }
    }
    val activeWord = activeTiming?.words?.lastOrNull {
        playerState.positionMs >= it.startMs && playerState.positionMs < it.endMs
    }?.position
    val ayah = if (current.mode == PlaybackMode.AYAH_QUEUE) current.queue.getOrNull(current.currentIndex) else timedAyah
    val title = ayah?.let { "${localizedSurahName(it.surahNumber, it.surahName, appLanguage)} • ${strings.ayahWord} ${it.numberInSurah}" }
        ?: "${localizedSurahName(current.surahNumber, current.surahName, appLanguage)} • ${strings.wholeSurahSuffix}"
    val isPlaying = playerState.status == PlaybackStatus.PLAYING
    val previousTiming = timeline?.timings?.getOrNull(timelineIndex - 1)
    val nextTiming = timeline?.timings?.getOrNull(timelineIndex + 1)
    val hasNext = nextTiming != null || (current.mode == PlaybackMode.AYAH_QUEUE && current.currentIndex + 1 < current.queue.size)
    val hasPrevious = previousTiming != null || (current.mode == PlaybackMode.AYAH_QUEUE && current.currentIndex > 0)

    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableStateOf(0f) }

    // The rosette turns slowly only while audio is actually playing and holds its angle on pause,
    // so the artwork itself tells you whether the recitation is running.
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying, reducedMotion) {
        if (isPlaying && !reducedMotion) {
            while (true) {
                rotation.animateTo(rotation.value + 360f, tween(durationMillis = 90_000, easing = LinearEasing))
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize().screenBackground(),
        contentAlignment = Alignment.TopCenter,
    ) {
        IslamicMotifBackground(
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary,
            alpha = 0.035f,
        )
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()
                .verticalScroll(rememberScrollState()).padding(20.dp),
        ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = strings.cdClose, modifier = Modifier.size(26.dp))
            }
            Text(strings.nowPlayingTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (repeatOne) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { playback.toggleRepeatOne() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Repeat,
                    contentDescription = strings.cdRepeat,
                    tint = if (repeatOne) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.8f)
                .align(Alignment.CenterHorizontally)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            ShamsaRosette(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxSize().padding(8.dp).graphicsLayer { rotationZ = rotation.value },
            )
            StarNumberBadge(number = ayah?.surahNumber ?: current.surahNumber, size = 64.dp)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            reciterName,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (playerState.currentUrl?.let {
                it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
            } == true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CastRouteButton(
                    streamUrl = playerState.currentUrl,
                    title = title,
                    artist = reciterName,
                    positionMs = playerState.positionMs,
                    durationMs = playerState.durationMs,
                    isPlaying = isPlaying,
                    modifier = Modifier.size(48.dp),
                )
            }
        }

        if (activeWords != null || (ayah != null && ayah.arabicText.isNotBlank())) {
            Spacer(Modifier.height(16.dp))
            val highlight = MaterialTheme.colorScheme.primaryContainer
            val highlightText = MaterialTheme.colorScheme.onPrimaryContainer
            val arabic = remember(activeWords, activeWord, ayah, highlight, highlightText) {
                buildAnnotatedString {
                    if (activeWords == null) {
                        append(ayah?.arabicText.orEmpty())
                    } else {
                        activeWords.entries.sortedBy { it.key }.forEachIndexed { index, word ->
                            if (index > 0) append(' ')
                            if (word.key == activeWord) {
                                withStyle(SpanStyle(color = highlightText, background = highlight, fontWeight = FontWeight.Bold)) {
                                    append(word.value)
                                }
                            } else {
                                append(word.value)
                            }
                        }
                    }
                }
            }
            GlassSurface(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
                Text(
                    arabic,
                    fontFamily = LocalArabicFontFamily.current,
                    fontSize = 22.sp,
                    lineHeight = 42.sp,
                    textAlign = TextAlign.Right,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    maxLines = if (timeline != null) Int.MAX_VALUE else 4,
                    overflow = if (timeline != null) TextOverflow.Clip else TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (timeline != null) {
            Text(
                if (turkish) "Kıraat zamanları · Quran Foundation" else "Recitation timings · Quran Foundation",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            OutlinedButton(onClick = { showVersePicker = true }) {
                Text(if (turkish) "Ayete git" else "Go to verse")
            }
            if (showVersePicker) {
                val verseListState = rememberLazyListState(timelineIndex.coerceAtLeast(0))
                AlertDialog(
                    onDismissRequest = { showVersePicker = false },
                    title = { Text(if (turkish) "Ayete git" else "Go to verse") },
                    text = {
                        LazyColumn(Modifier.heightIn(max = 320.dp), state = verseListState) {
                            items(timeline.timings, key = { it.verse }) { timing ->
                                TextButton(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        playback.clearRecitationLoop()
                                        playback.seekTo(timing.startMs)
                                        showVersePicker = false
                                    },
                                ) {
                                    Text("${strings.ayahWord} ${timing.verse} · ${formatMillis(timing.startMs)}")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showVersePicker = false }) {
                            Text(if (turkish) "Kapat" else "Close")
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        val hasDuration = playerState.durationMs > 0
        val durationMs = playerState.durationMs.coerceAtLeast(1L)
        val positionFraction = if (isDragging) dragPosition else (playerState.positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
        val shownPositionMs = if (isDragging) (dragPosition * durationMs).toLong() else playerState.positionMs

        // A large "elapsed / total" readout while scrubbing, so the target minute is readable
        // under the thumb instead of only in the small labels below the bar.
        Box(modifier = Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
            if (isDragging && hasDuration) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        "${formatMillis(shownPositionMs)} / ${formatMillis(playerState.durationMs)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }

        Slider(
            value = positionFraction,
            enabled = hasDuration,
            onValueChange = {
                isDragging = true
                dragPosition = it
            },
            onValueChangeFinished = {
                playback.seekTo((dragPosition * durationMs).toLong())
                isDragging = false
            },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatMillis(shownPositionMs), style = MaterialTheme.typography.bodyMedium)
            Text(if (hasDuration) formatMillis(playerState.durationMs) else "--:--", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransportButton(size = 48.dp, enabled = hasPrevious, onClick = {
                if (previousTiming != null) playback.seekTo(previousTiming.startMs) else playback.skipPrevious()
            }) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = strings.cdPrevious, modifier = Modifier.size(24.dp))
            }
            TransportButton(
                size = 72.dp,
                filled = true,
                isLoading = playerState.status == PlaybackStatus.LOADING,
                onClick = { playback.togglePlayPause() },
            ) {
                if (isPlaying) {
                    Icon(Icons.Filled.Pause, contentDescription = strings.cdPause, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = strings.cdPlay, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                }
            }
            TransportButton(size = 48.dp, enabled = hasNext, onClick = {
                if (nextTiming != null) playback.seekTo(nextTiming.startMs) else playback.skipNext()
            }) {
                Icon(Icons.Filled.SkipNext, contentDescription = strings.cdNext, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        GlassSurface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
            Text(strings.playbackSpeedTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                speedOptions.forEach { option ->
                    val selected = speed == option
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { playback.setSpeed(option) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "${option}x".replace(".0x", "x"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        if (current.mode == PlaybackMode.WHOLE_SURAH && playerState.durationMs >= 3_000) {
            val currentLoop = loop
            val activeEnd = currentLoop?.endMs
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Text(if (turkish) "Bölüm tekrarı (A–B)" else "Repeat a section (A–B)", style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        activeEnd != null -> "A  ${formatMillis(currentLoop.startMs)}    B  ${formatMillis(activeEnd)}"
                        currentLoop != null -> if (turkish) "A  ${formatMillis(currentLoop.startMs)} · B için ileri sar veya dinlemeye devam et." else "A  ${formatMillis(currentLoop.startMs)} · Seek or keep listening to set B."
                        else -> if (turkish) "Tekrarlamak istediğin bölümün başlangıcını ve bitişini işaretle." else "Mark the start and end of the section you want to repeat."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (currentLoop == null) {
                    OutlinedButton(
                        onClick = playback::markRecitationLoopStart,
                        enabled = !isDragging && playerState.positionMs < playerState.durationMs - 2_000,
                    ) { Text(if (turkish) "Başlangıcı işaretle (A)" else "Mark start (A)") }
                } else {
                    if (activeEnd == null) {
                        OutlinedButton(
                            onClick = playback::markRecitationLoopEnd,
                            enabled = !isDragging && playerState.positionMs in
                                (currentLoop.startMs + 1_000)..(playerState.durationMs - 1_000),
                        ) { Text(if (turkish) "Bitişi işaretle (B)" else "Mark end (B)") }
                    }
                    OutlinedButton(onClick = playback::clearRecitationLoop) {
                        Text(if (turkish) "İşaretleri temizle" else "Clear markers")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Text(if (turkish) "Uyku zamanlayıcısı" else "Sleep timer", style = MaterialTheme.typography.titleMedium)
            val remaining = sleepSeconds
            if (remaining != null) {
                Text(formatMillis(remaining * 1_000L), style = MaterialTheme.typography.bodyLarge)
                OutlinedButton(onClick = playback::cancelSleepTimer) {
                    Text(if (turkish) "Zamanlayıcıyı iptal et" else "Cancel timer")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60).forEach { minutes ->
                        OutlinedButton(onClick = { playback.startSleepTimer(minutes) }) {
                            Text(if (turkish) "$minutes dk" else "$minutes min")
                        }
                    }
                }
            }
        }

    }
    }
}

private data class TimedChapter(
    val url: String,
    val chapter: Int,
    val timings: List<RecitationVerseTiming>,
) {
    fun indexAt(positionMs: Long): Int {
        val found = timings.binarySearchBy(positionMs) { it.startMs }
        return if (found >= 0) found else -found - 2
    }
}

@Composable
private fun TransportButton(
    size: Dp,
    enabled: Boolean = true,
    filled: Boolean = false,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                when {
                    filled -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }.let { if (!enabled) it.copy(alpha = 0.35f) else it },
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(size * 0.4f),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            icon()
        }
    }
}

private fun formatMillis(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
