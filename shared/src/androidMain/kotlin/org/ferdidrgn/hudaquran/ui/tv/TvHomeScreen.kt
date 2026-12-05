package org.ferdidrgn.hudaquran.ui.tv

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.audio.PlaybackStatus
import hudaquran.shared.generated.resources.Res
import org.ferdidrgn.hudaquran.data.local.VaktelyaCatalog
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.Reciter
import org.ferdidrgn.hudaquran.domain.model.QuranEditions
import org.ferdidrgn.hudaquran.domain.model.Surah
import org.ferdidrgn.hudaquran.domain.model.localizedSurahName

/** TV-oriented entry screen; the Android host owns activity and route selection. */
@Composable
fun TvHomeScreen(
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preferences = AppContainer.preferences
    val repository = AppContainer.repository
    val playback = AppContainer.playbackManager
    val lastRead by preferences.lastRead.collectAsState()
    val nowPlaying by playback.nowPlaying.collectAsState()
    val playerState by playback.playerState.collectAsState()
    val audioState by AppContainer.audioPlayer.state.collectAsState()
    val appLanguage by preferences.appLanguage.collectAsState()
    val turkish = appLanguage == AppLanguage.TURKISH
    val compact = LocalConfiguration.current.screenHeightDp < 500
    val scope = rememberCoroutineScope()
    val resumeFocus = remember { FocusRequester() }
    val firstSurahFocus = remember { FocusRequester() }

    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var reciters by remember { mutableStateOf<List<Reciter>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var catalogError by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var selectedReciterId by remember { mutableStateOf(preferences.selectedReciter) }
    val esmaAudioUri = remember { Res.getUri(VaktelyaCatalog.esmaLocalResourcePath) }
    val esmaPlaying = audioState.currentUrl == esmaAudioUri && audioState.status == PlaybackStatus.PLAYING
    var esmaFocused by remember { mutableStateOf(false) }

    LaunchedEffect(loadAttempt, appLanguage) {
        loading = true
        catalogError = false
        error = null
        runCatching {
            surahs = repository.getSurahList()
            reciters = repository.getReciters()
        }.onFailure {
            catalogError = true
            error = if (turkish) "Kur’an listesi yüklenemedi. Bağlantını kontrol edip yeniden dene."
            else "Qur'an catalogue could not be loaded. Check your connection and try again."
        }
        loading = false
    }
    LaunchedEffect(Unit) {
        runCatching { resumeFocus.requestFocus() }
    }

    fun playSurah(surah: Surah, startAyah: Int = 1) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            runCatching {
                val detail = repository.getSurahDetail(
                    surahNumber = surah.number,
                    reciterEdition = selectedReciterId,
                )
                if (!selectedReciterId.startsWith("qf.chapter.") &&
                    !QuranEditions.hasCompleteSurahRecording(selectedReciterId)) {
                    playback.playQueue(
                        queue = detail.ayahs,
                        startIndex = (startAyah - 1).coerceIn(0, detail.ayahs.lastIndex.coerceAtLeast(0)),
                        surahNumber = surah.number,
                        surahName = detail.surah.englishName,
                        reciterId = selectedReciterId,
                    )
                } else {
                    playback.playWholeSurah(
                        surahNumber = surah.number,
                        surahName = detail.surah.englishName,
                        url = detail.surahAudioUrl,
                        reciterId = selectedReciterId,
                    )
                }
                onOpenPlayer()
            }.onFailure {
                error = if (turkish) "Ses açılamadı. Daha sonra tekrar dene."
                else "Audio could not be opened. Try again later."
            }
            busy = false
        }
    }

    fun continueListening() {
        val current = nowPlaying
        if (current != null) {
            when (playerState.status) {
                PlaybackStatus.PAUSED -> playback.resume()
                PlaybackStatus.PLAYING, PlaybackStatus.LOADING -> Unit
                else -> {
                    val currentSurah = surahs.firstOrNull { it.number == current.surahNumber }
                    if (currentSurah != null) {
                        selectedReciterId = current.reciterId
                        preferences.selectedReciter = current.reciterId
                        playSurah(currentSurah, playback.currentAyah()?.numberInSurah ?: 1)
                        return
                    }
                }
            }
            onOpenPlayer()
            return
        }
        val saved = lastRead
        val surah = saved?.let { item -> surahs.firstOrNull { it.number == item.surahNumber } }
        if (surah != null) {
            playSurah(surah, saved?.numberInSurah ?: 1)
        } else if (surahs.isNotEmpty()) {
            firstSurahFocus.requestFocus()
        } else {
            error = if (turkish) "Henüz devam edilecek bir yer yok. Aşağıdan bir sure seç."
            else "There is no listening position yet. Choose a surah below."
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = if (compact) 24.dp else 44.dp, vertical = if (compact) 12.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Huda Kur\u2019an", style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(
                    if (turkish) "Televizyonda dinle ve kaldığın yerden sürdür"
                    else "Listen on TV and resume where you left off",
                    style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TvFocusButton(
                label = when {
                    busy -> if (turkish) "Hazırlanıyor…" else "Preparing…"
                    nowPlaying != null -> if (turkish) "Dinlemeye devam et" else "Continue listening"
                    lastRead != null -> if (compact) { if (turkish) "Devam et" else "Resume" }
                        else if (turkish) "Son kaldığın yerden başla" else "Resume last position"
                    else -> if (turkish) "Bir sure seç" else "Choose a surah"
                },
                onClick = ::continueListening,
                modifier = Modifier.width(if (compact) 220.dp else 330.dp).height(if (compact) 52.dp else 76.dp).focusRequester(resumeFocus),
                prominent = true,
                enabled = !busy,
            )
            if (nowPlaying != null) {
                Spacer(Modifier.width(12.dp))
                TvFocusButton(
                    label = if (turkish) "Oynatıcıyı aç" else "Open player",
                    onClick = onOpenPlayer,
                    modifier = Modifier.height(if (compact) 52.dp else 76.dp),
                )
            }
        }

        TvFocusButton(
            label = if (esmaPlaying) {
                if (turkish) "Esmâü’l-Hüsnâ dinletisini duraklat" else "Pause the 99 Names of Allah"
            } else {
                if (turkish) "Esmâü’l-Hüsnâ’nın 99 ismini dinle" else "Listen to the 99 Names of Allah"
            },
            supporting = if (compact) null else if (turkish) "Toplu Arapça kayıt · CC0" else "Complete Arabic recording · CC0",
            onClick = {
                when {
                    esmaPlaying -> AppContainer.audioPlayer.pause()
                    audioState.currentUrl == esmaAudioUri && audioState.status == PlaybackStatus.PAUSED ->
                        AppContainer.audioPlayer.resume()
                    else -> AppContainer.audioPlayer.play(esmaAudioUri)
                }
            },
            modifier = Modifier.fillMaxWidth(if (compact) 1f else 0.72f).height(if (compact) 52.dp else 76.dp).onFocusChanged { esmaFocused = it.isFocused },
            prominent = esmaFocused,
        )

        error?.let { message ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    message,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (catalogError) {
                    TvFocusButton(
                        label = if (loading) {
                            if (turkish) "Yükleniyor…" else "Loading…"
                        } else {
                            if (turkish) "Yeniden dene" else "Try again"
                        },
                        onClick = { loadAttempt++ },
                        enabled = !loading,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
            Text(if (turkish) "Kıraatçı" else "Reciter", style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            if (reciters.isEmpty() && loading) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(if (compact) 56.dp else 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = if (compact) 2.dp else 4.dp),
                ) {
                    items(reciters, key = { it.identifier }) { reciter ->
                        TvFocusButton(
                            label = reciter.displayName,
                            onClick = {
                                selectedReciterId = reciter.identifier
                                preferences.selectedReciter = reciter.identifier
                            },
                            selected = reciter.identifier == selectedReciterId,
                            modifier = Modifier.height(if (compact) 52.dp else 72.dp),
                        )
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (turkish) "Sureler" else "Surahs", style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            if (busy) {
                Spacer(Modifier.width(12.dp))
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }

        when {
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            surahs.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(error ?: if (turkish) "Sure listesi bulunamadı." else "No surahs found.", style = MaterialTheme.typography.titleLarge)
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (compact) 2 else 4),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(surahs, key = { it.number }) { surah ->
                    TvFocusButton(
                        label = "${surah.number}. ${localizedSurahName(surah.number, surah.name, appLanguage)}",
                        supporting = if (turkish) "${surah.numberOfAyahs} ayet" else "${surah.numberOfAyahs} verses",
                        onClick = { playSurah(surah) },
                        modifier = Modifier.fillMaxWidth().height(if (compact) 64.dp else 76.dp)
                            .then(if (surah.number == surahs.first().number) Modifier.focusRequester(firstSurahFocus) else Modifier),
                    )
                }
            }
        }
    }
}

@Composable
internal fun TvFocusButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    selected: Boolean = false,
    prominent: Boolean = false,
    enabled: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val background = when {
        selected || prominent -> MaterialTheme.colorScheme.primaryContainer
        focused -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val foreground = if (selected || prominent) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface

    Card(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = if (focused) 3.dp else 1.dp,
                color = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            // clickable is itself focusable and handles Enter/center activation; a second
            // focusable node here would create two focus targets for one TV control.
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = background),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().defaultMinSize(minHeight = if (prominent) 76.dp else 64.dp).padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                color = foreground,
                fontSize = if (prominent) 22.sp else 20.sp,
                fontWeight = if (focused || selected || prominent) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            supporting?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 17.sp) }
        }
    }
}
