package org.ferdidrgn.hudaquran.ui.reciters

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.audio.PlaybackMode
import org.ferdidrgn.hudaquran.audio.PlaybackStatus
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.QuranEditions
import org.ferdidrgn.hudaquran.domain.model.Reciter
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.HudaSearchField
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.ListAdCard
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.PageMotif
import org.ferdidrgn.hudaquran.ui.components.SiteFooter
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.components.showListAdAfter
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.ui.localization.Strings

private const val PREVIEW_SURAH_NUMBER = 1
private const val PREVIEW_SURAH_NAME = "Al-Faatiha"

private enum class ReciterRecording {
    ALL,
    CHAPTER,
    VERSE;

    fun accepts(reciter: Reciter): Boolean = when (this) {
        ALL -> true
        CHAPTER -> !reciter.identifier.startsWith("qf.ayah.")
        VERSE -> reciter.identifier.startsWith("qf.ayah.")
    }
}

private data class RecordingLabels(val all: String, val chapter: String, val verse: String, val empty: String)

private fun recordingLabels(language: AppLanguage): RecordingLabels = when (language) {
    AppLanguage.TURKISH -> RecordingLabels("Tümü", "Tam sure", "Ayet ayet", "Bu türde erişilebilir kayıt bulunamadı.")
    AppLanguage.ENGLISH -> RecordingLabels("All", "Whole surah", "Verse by verse", "No recordings of this type are available.")
    AppLanguage.ARABIC -> RecordingLabels("الكل", "السورة كاملة", "آية آية", "لا توجد تسجيلات متاحة من هذا النوع.")
    AppLanguage.GERMAN -> RecordingLabels("Alle", "Ganze Sure", "Vers für Vers", "Keine Aufnahmen dieses Typs verfügbar.")
    AppLanguage.FRENCH -> RecordingLabels("Tous", "Sourate entière", "Verset par verset", "Aucun enregistrement de ce type n’est disponible.")
    AppLanguage.UZBEK -> RecordingLabels("Hammasi", "To‘liq sura", "Oyatma-oyat", "Bu turdagi yozuvlar mavjud emas.")
    AppLanguage.KYRGYZ -> RecordingLabels("Баары", "Толук сүрө", "Аят-аят", "Бул түрдөгү жаздыруулар жеткиликсиз.")
    AppLanguage.TURKMEN -> RecordingLabels("Ählisi", "Doly süre", "Aýat-aýat", "Bu görnüşde ýazgy ýok.")
}

private fun normalizeReciterSearch(value: String): String = buildString {
    for (character in value.lowercase()) {
        when (character) {
            'ı' -> append('i')
            'ç' -> append('c')
            'ğ' -> append('g')
            'ö' -> append('o')
            'ş' -> append('s')
            'ü' -> append('u')
            'â', 'ā' -> append('a')
            'î', 'ī' -> append('i')
            'û', 'ū' -> append('u')
            '\u0307', '\u0640', in '\u064B'..'\u065F' -> Unit
            else -> append(if (character.isLetterOrDigit()) character else ' ')
        }
    }
}

@Composable
fun RecitersScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val repository = AppContainer.repository
    val preferences = AppContainer.preferences
    val playback = AppContainer.playbackManager
    val scope = rememberCoroutineScope()

    var reciters by remember { mutableStateOf<List<Reciter>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var recording by rememberSaveable { mutableStateOf(ReciterRecording.ALL) }
    var selectedReciter by remember { mutableStateOf(preferences.selectedReciter) }
    var reloadKey by remember { mutableStateOf(0) }
    var unavailableReciters by remember { mutableStateOf<Set<String>>(emptySet()) }

    val nowPlaying by playback.nowPlaying.collectAsState()
    val playerState by playback.playerState.collectAsState()
    val lastFailure by playback.lastFailure.collectAsState()
    val largeTouchTargets by preferences.largeTouchTargets.collectAsState()
    val appLanguage by preferences.appLanguage.collectAsState()
    val strings = LocalStrings.current
    val labels = recordingLabels(appLanguage)

    LaunchedEffect(reloadKey) {
        isLoading = true
        loadError = false
        runCatching {
            withTimeoutOrNull(15_000L) { repository.getReciters() }
                ?: error("reciter catalogue timeout")
        }
            .onSuccess { reciters = it }
            .onFailure { loadError = true }
        isLoading = false
    }

    val searchTerms = remember(query) { normalizeReciterSearch(query).split(' ').filter { it.isNotBlank() } }
    val filtered = remember(reciters, recording, searchTerms, unavailableReciters) {
        reciters.filter { reciter ->
            if (reciter.identifier in unavailableReciters || !recording.accepts(reciter)) {
                false
            } else if (searchTerms.isEmpty()) {
                true
            } else {
                val name = normalizeReciterSearch(reciter.displayName)
                searchTerms.all { name.contains(it) }
            }
        }
    }

    LaunchedEffect(lastFailure) {
        val failedId = lastFailure?.reciterId
        if (failedId != null && reciters.any { it.identifier == failedId }) {
            unavailableReciters = unavailableReciters + failedId
            playback.clearLastFailure()
        }
    }

    Box(modifier = modifier.fillMaxSize().screenBackground()) {
        IslamicMotifBackground(
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary,
            alpha = 0.035f,
        )
        Column(modifier = Modifier.fillMaxSize()) {
        PageHeader(
            title = strings.reciters,
            motif = PageMotif.SHAMSA,
            subtitle = if (!isLoading && !loadError) {
                strings.recitersCountSubtitleTemplate.replace("{n}", filtered.size.toString())
            } else null,
            onBack = onBack,
        )
        HudaSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = strings.searchReciterPlaceholder,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp).widthIn(max = 640.dp),
        )
        if (reciters.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ReciterRecording.ALL to labels.all,
                    ReciterRecording.CHAPTER to labels.chapter,
                    ReciterRecording.VERSE to labels.verse,
                ).forEach { (option, label) ->
                    FilterChip(
                        selected = recording == option,
                        onClick = { recording = option },
                        label = { Text(label) },
                    )
                }
            }
        }

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            loadError && reciters.isEmpty() -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        strings.recitersLoadErrorFull,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { reloadKey++ }) { Text(strings.retry) }
                }
            }
            else -> {
                val showAds = !preferences.isAdFree()
                LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (unavailableReciters.isNotEmpty()) {
                    item(key = "audio_warning") {
                        Text(
                            "Bazı kıraatçıların örnek sesi erişilemediği için listeden çıkarıldı. Başka bir kıraatçı deneyebilirsiniz.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    item(key = "no_reciters") {
                        Text(
                            if (searchTerms.isEmpty()) labels.empty
                            else strings.searchNoResultsTemplate.replace("{query}", query.trim()),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                itemsIndexed(filtered, key = { _, reciter -> reciter.identifier }) { index, reciter ->
                    val isThisPreviewing = nowPlaying != null &&
                        nowPlaying?.reciterId == reciter.identifier &&
                        nowPlaying?.surahNumber == PREVIEW_SURAH_NUMBER
                    ReciterRow(
                        reciter = reciter,
                        isSelected = selectedReciter == reciter.identifier,
                        isPreviewPlaying = isThisPreviewing && playerState.status == PlaybackStatus.PLAYING,
                        isPreviewLoading = isThisPreviewing && playerState.status == PlaybackStatus.LOADING,
                        largeTouchTargets = largeTouchTargets,
                        strings = strings,
                        onSelect = {
                            selectedReciter = reciter.identifier
                            preferences.selectedReciter = reciter.identifier
                        },
                        onPreviewToggle = {
                            if (isThisPreviewing) {
                                playback.togglePlayPause()
                            } else if (reciter.identifier.startsWith("qf.chapter.")) {
                                scope.launch {
                                    runCatching {
                                        repository.getQuranFoundationChapterAudioUrl(reciter.identifier, PREVIEW_SURAH_NUMBER)
                                            ?: error("Sure sesi bulunamadı")
                                    }.onSuccess { url ->
                                        playback.playWholeSurah(
                                            PREVIEW_SURAH_NUMBER,
                                            PREVIEW_SURAH_NAME,
                                            url,
                                            reciter.identifier,
                                            persistResume = false,
                                        )
                                    }.onFailure {
                                        unavailableReciters = unavailableReciters + reciter.identifier
                                    }
                                }
                            } else if (reciter.identifier.startsWith("qf.ayah.") ||
                                !QuranEditions.hasCompleteSurahRecording(reciter.identifier)) {
                                scope.launch {
                                    runCatching {
                                        repository.getSurahDetail(
                                            PREVIEW_SURAH_NUMBER,
                                            preferences.selectedTranslation,
                                            reciter.identifier,
                                        )
                                    }.onSuccess { detail ->
                                        playback.playQueue(
                                            detail.ayahs,
                                            0,
                                            PREVIEW_SURAH_NUMBER,
                                            PREVIEW_SURAH_NAME,
                                            reciter.identifier,
                                        )
                                    }.onFailure {
                                        unavailableReciters = unavailableReciters + reciter.identifier
                                    }
                                }
                            } else {
                                playback.playWholeSurah(
                                    PREVIEW_SURAH_NUMBER,
                                    PREVIEW_SURAH_NAME,
                                    QuranEditions.surahAudioUrl(PREVIEW_SURAH_NUMBER, reciter.identifier),
                                    reciter.identifier,
                                    persistResume = false,
                                )
                            }
                        },
                    )
                    if (showAds && showListAdAfter(index, filtered.size)) ListAdCard(modifier = Modifier.padding(top = 10.dp))
                }
                    item(key = "site_footer") { SiteFooter() }
                }
            }
        }
    }
    }
}

@Composable
private fun ReciterRow(
    reciter: Reciter,
    isSelected: Boolean,
    isPreviewPlaying: Boolean,
    isPreviewLoading: Boolean,
    largeTouchTargets: Boolean,
    strings: Strings,
    onSelect: () -> Unit,
    onPreviewToggle: () -> Unit,
) {
    GlassSurface(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    CircleShape,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    reciter.displayName.take(1).uppercase(),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            ) {
                Text(
                    reciter.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    when {
                        reciter.identifier.startsWith("qf.chapter.") -> "Sure bazlı kayıt · Tam sure dinle"
                        reciter.identifier.startsWith("qf.ayah.") -> "Ayet ayet kıraat · Tam sureyi sırayla dinle"
                        isSelected -> strings.selectedReciterLabel
                        else -> strings.tapToSelectLabel
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
            if (isSelected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Box(modifier = Modifier.size(8.dp))
            }
            IconButton(
                onClick = onPreviewToggle,
                modifier = Modifier.size(if (largeTouchTargets) 60.dp else 48.dp),
            ) {
                when {
                    isPreviewLoading -> CircularProgressIndicator(
                        modifier = Modifier.size(if (largeTouchTargets) 24.dp else 20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    isPreviewPlaying -> Icon(
                        Icons.Filled.Pause,
                        contentDescription = strings.cdPause,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(if (largeTouchTargets) 24.dp else 20.dp),
                    )
                    else -> Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = strings.cdPlay,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(if (largeTouchTargets) 24.dp else 20.dp),
                    )
                }
            }
        }
    }
}
