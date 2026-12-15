package org.ferdidrgn.hudaquran.ui.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import org.ferdidrgn.hudaquran.audio.PlaybackStatus
import org.ferdidrgn.hudaquran.data.local.FatihaPracticeStore
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.QuranEditions
import org.ferdidrgn.hudaquran.domain.model.SurahDetail
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.memorization.MemorizationVoiceRecorder
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

/** Guided verse-by-verse practice with the repository's matching Quran audio. */
@Composable
internal fun FatihaListenRepeat(useTurkish: Boolean) {
    var chapter by remember { mutableStateOf<SurahDetail?>(null) }
    var failed by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val practiceStore = remember { FatihaPracticeStore() }
    var practiced by remember { mutableStateOf(practiceStore.practicedVerses()) }
    var recallHidden by remember { mutableStateOf(false) }
    var recallRevealed by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val player by AppContainer.playbackManager.playerState.collectAsState()
    val translationEdition = AppContainer.preferences.selectedTranslation
    var translationName by remember(translationEdition) {
        mutableStateOf(
            if (translationEdition == QuranEditions.DEFAULT_TRANSLATION) "Diyanet İşleri Başkanlığı"
            else translationEdition,
        )
    }

    fun changeVerse(next: Int) {
        val currentVerse = chapter?.ayahs?.getOrNull(selected)
        if (currentVerse != null && player.currentUrl == currentVerse.audioUrl) {
            AppContainer.playbackManager.stop()
        }
        selected = next
        recallHidden = false
        recallRevealed = false
        saveFailed = false
    }

    LaunchedEffect(retry, translationEdition) {
        failed = false
        chapter = null
        selected = 0
        recallHidden = false
        recallRevealed = false
        saveFailed = false
        try {
            chapter = AppContainer.repository.getSurahDetail(
                surahNumber = 1,
                translationEdition = translationEdition,
                reciterEdition = QuranEditions.DEFAULT_RECITER,
            )
            try {
                translationName = AppContainer.repository.getTranslations()
                    .firstOrNull { it.identifier == translationEdition }
                    ?.displayName ?: translationName
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the known publisher or selected edition identifier when the catalogue is offline.
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (useTurkish) "Fâtiha’yı dinle ve tekrar et" else "Listen and repeat Al-Fatihah",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            when {
                failed -> {
                    Text(
                        if (useTurkish) "Ayetler yüklenemedi." else "Verses could not be loaded.",
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    OutlinedButton(onClick = { retry++ }) {
                        Text(if (useTurkish) "Yeniden dene" else "Try again")
                    }
                }
                chapter == null -> Text(
                    if (useTurkish) "Ayetler yükleniyor…" else "Loading verses…",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                chapter?.ayahs?.isEmpty() == true -> {
                    Text(
                        if (useTurkish) "Bu ders için ayet bulunamadı." else "No verses are available for this lesson.",
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    OutlinedButton(onClick = { retry++ }) {
                        Text(if (useTurkish) "Yeniden dene" else "Try again")
                    }
                }
                else -> {
                    val loaded = chapter ?: return@Column
                    val verse = loaded.ayahs.getOrNull(selected) ?: return@Column
                    val current = player.currentUrl == verse.audioUrl
                    Text(
                        (if (useTurkish) "Ayet " else "Verse ") + verse.numberInSurah + " / " + loaded.ayahs.size,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(
                        if (useTurkish) "${practiced.size} / ${loaded.ayahs.size} ayeti kendi değerlendirmenle çalıştın"
                        else "${practiced.size} of ${loaded.ayahs.size} verses practiced by self-assessment",
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.labelMedium,
                    )
                    if (!recallHidden || recallRevealed) {
                        Text(
                            verse.arabicText,
                            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = LocalArabicFontFamily.current,
                        )
                        Text(verse.translationText, style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text(
                            if (useTurkish) "Ayet gizli. Hatırlayıp sesli oku, sonra metni aç."
                            else "Verse hidden. Recite from memory, then reveal the text.",
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Button(
                        onClick = {
                            when {
                                current && player.status == PlaybackStatus.PLAYING -> AppContainer.playbackManager.pause()
                                current && player.status == PlaybackStatus.PAUSED -> AppContainer.playbackManager.resume()
                                else -> AppContainer.playbackManager.playQueue(
                                    listOf(verse), 0, 1, loaded.surah.name, QuranEditions.DEFAULT_RECITER,
                                )
                            }
                        },
                        enabled = verse.audioUrl.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(when {
                            current && player.status == PlaybackStatus.PLAYING -> if (useTurkish) "Duraklat" else "Pause"
                            current && player.status == PlaybackStatus.PAUSED -> if (useTurkish) "Devam et" else "Resume"
                            else -> if (useTurkish) "Ayeti dinle" else "Listen to verse"
                        })
                    }
                    when {
                        !recallHidden -> OutlinedButton(
                            onClick = {
                                recallHidden = true
                                recallRevealed = false
                                saveFailed = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (useTurkish) "Metni gizle ve hatırla" else "Hide text and recall")
                        }
                        !recallRevealed -> OutlinedButton(
                            onClick = { recallRevealed = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (useTurkish) "Metni göster" else "Reveal text")
                        }
                        else -> {
                            Text(
                                if (useTurkish) "Okuyuşunu metinle karşılaştır. Telaffuz puanı verilmez."
                                else "Compare your recitation with the text. Pronunciation is not graded.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        recallHidden = true
                                        recallRevealed = false
                                        saveFailed = false
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text(if (useTurkish) "Tekrar dene" else "Try again") }
                                Button(
                                    onClick = {
                                        val updated = practiceStore.markPracticed(verse.numberInSurah)
                                        saveFailed = updated == null
                                        if (updated != null) {
                                            practiced = updated
                                            recallHidden = false
                                            recallRevealed = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text(if (useTurkish) "Çalıştım" else "Practiced") }
                            }
                            if (saveFailed) Text(
                                if (useTurkish) "İlerleme kaydedilemedi. Tekrar dene."
                                else "Progress could not be saved. Try again.",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { changeVerse(selected - 1) },
                            enabled = selected > 0,
                            modifier = Modifier.weight(1f),
                        ) { Text(if (useTurkish) "Önceki" else "Previous") }
                        OutlinedButton(
                            onClick = { changeVerse(selected + 1) },
                            enabled = selected < loaded.ayahs.lastIndex,
                            modifier = Modifier.weight(1f),
                        ) { Text(if (useTurkish) "Sonraki" else "Next") }
                    }
                    MemorizationVoiceRecorder()
                    Text(
                        if (useTurkish) "Arapça ayet ve Abdullah Basfar kıraati: AlQuran Cloud. Meal: $translationName. Telaffuzunu öğretmenle kontrol et."
                        else "Arabic verses and Abdullah Basfar recitation: AlQuran Cloud. Translation: $translationName. Check pronunciation with a teacher.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
