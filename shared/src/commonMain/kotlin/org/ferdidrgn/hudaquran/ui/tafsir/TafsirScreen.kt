package org.ferdidrgn.hudaquran.ui.tafsir

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalUriHandler
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.PageMotif
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.ui.components.AdBannerCard
import org.ferdidrgn.hudaquran.ui.components.BackButton
import org.ferdidrgn.hudaquran.ui.components.adsSupported
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily
import org.ferdidrgn.hudaquran.domain.model.Tafsir
import org.ferdidrgn.hudaquran.domain.model.Surah

private enum class AyahStudySection { MEAL, TAFSIR, NUZUL }

@Composable
private fun AyahStudySection.label(): String {
    val strings = LocalStrings.current
    return when (this) {
        AyahStudySection.MEAL -> strings.translationLabel
        AyahStudySection.TAFSIR -> strings.tafsirLabel
        AyahStudySection.NUZUL -> strings.studyContextTitle
    }
}

/**
 * Shows a single tafsir edition's commentary for one ayah. The tafsir edition list and text both
 * come from the provider-backed catalogue. If the reader hasn't picked a tafsir yet, the first
 * Turkish-first available edition is auto-selected and remembered.
 */
@Composable
fun TafsirScreen(
    globalAyahNumber: Int,
    surahNumber: Int,
    surahName: String,
    numberInSurah: Int,
    arabicText: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onChangeTafsir: () -> Unit,
) {
    val repository = AppContainer.repository
    val preferences = AppContainer.preferences
    val strings = LocalStrings.current

    var tafsirEditionLabel by remember { mutableStateOf("") }
    var tafsirInfo by remember { mutableStateOf<Tafsir?>(null) }
    var tafsirText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var mealText by remember(globalAyahNumber) { mutableStateOf("") }
    var mealLoading by remember(globalAyahNumber) { mutableStateOf(true) }
    var showSourceDetails by remember(globalAyahNumber) { mutableStateOf(false) }
    val reducedMotion by preferences.reducedMotion.collectAsState()
    val uriHandler = LocalUriHandler.current
    var surahInfo by remember(surahNumber) { mutableStateOf<Surah?>(null) }
    var selectedSection by remember { mutableStateOf(AyahStudySection.MEAL) }

    LaunchedEffect(globalAyahNumber, preferences.selectedTranslation, reloadKey) {
        mealLoading = true
        try {
            mealText = repository.getMealForAyah(globalAyahNumber, preferences.selectedTranslation)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Technical infrastructure messages stay out of the reading experience.
        } finally {
            mealLoading = false
        }
    }

    LaunchedEffect(globalAyahNumber, preferences.selectedTafsir, reloadKey) {
        isLoading = true
        loadError = false
        tafsirText = ""
        tafsirInfo = null
        tafsirEditionLabel = ""
        runCatching {
            val editions = repository.getTafsirs()
            val selected = selectTafsirEdition(editions, preferences.selectedTafsir)
                ?: throw IllegalStateException("No tafsir editions available")
            val edition = selected.identifier
            preferences.selectedTafsir = edition
            tafsirInfo = selected
            tafsirEditionLabel = "${selected.displayName} (${selected.language})"
            repository.getTafsirForAyah(globalAyahNumber, edition, surahNumber, numberInSurah)
        }.onSuccess { text ->
            if (text.isBlank()) loadError = true else tafsirText = text
        }.onFailure { if (it is CancellationException) throw it; loadError = true }
        isLoading = false
    }

    LaunchedEffect(surahNumber) {
        runCatching { repository.getSurahList().firstOrNull { it.number == surahNumber } }
            .onSuccess { surahInfo = it }
            .onFailure { if (it is CancellationException) throw it }
    }

    Box(modifier = modifier.fillMaxSize().screenBackground()) {
        IslamicMotifBackground(
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary,
            alpha = 0.035f,
        )
        Column(modifier = Modifier.fillMaxSize()) {
        PageHeader(title = strings.tafsirLabel, onBack = onBack, motif = PageMotif.GIRIH)

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        ) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "$surahName • $numberInSurah",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    arabicText,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = LocalArabicFontFamily.current,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                AyahStudySection.entries.forEach { section ->
                    FilterChip(
                        selected = selectedSection == section,
                        onClick = { selectedSection = section },
                        label = { Text(section.label()) },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Crossfade(
                targetState = selectedSection,
                animationSpec = tween(if (reducedMotion) 100 else 220),
                label = "ayahStudySection",
            ) { section ->
                when (section) {
                    AyahStudySection.MEAL -> GlassSurface(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                        Text(strings.translationLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        if (mealLoading) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                        }
                        if (mealText.isNotBlank()) {
                            SelectionContainer { Text(mealText, style = MaterialTheme.typography.bodyLarge) }
                        } else if (!mealLoading) {
                            Text(strings.studyMealUnavailable, style = MaterialTheme.typography.bodyLarge)
                            TextButton(onClick = { reloadKey++ }) { Text(strings.retry) }
                        }
                    }
                    AyahStudySection.TAFSIR -> Column {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tafsirEditionLabel.ifBlank { strings.tafsirLabel },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(onClick = onChangeTafsir) { Text(strings.changeTafsirLabel) }
                        }
                        Spacer(Modifier.height(8.dp))
                        when {
                            isLoading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                            loadError -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                                Text(strings.tafsirUnavailable, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { reloadKey++ }) { Text(strings.retry) }
                            }
                            else -> GlassSurface(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                                SelectionContainer { Text(tafsirText, style = MaterialTheme.typography.bodyLarge) }
                            }
                        }
                        tafsirInfo?.let { info ->
                            TextButton(onClick = { showSourceDetails = !showSourceDetails }) {
                                Text(if (showSourceDetails) strings.studyHideSourceDetails else strings.studySourceDetails)
                            }
                            AnimatedVisibility(visible = showSourceDetails, enter = fadeIn(), exit = fadeOut()) {
                                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                    Text("${strings.studySourceLabel}: ${info.source ?: strings.studyProviderFallback}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    info.author?.let { Text("${strings.studyAuthorLabel}: $it", style = MaterialTheme.typography.bodySmall) }
                                    Text("${strings.studyLicenseLabel}: ${info.licenseNotice ?: strings.studyLicenseUnavailable}", style = MaterialTheme.typography.bodySmall)
                                    info.sourceUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }?.let { url ->
                                        TextButton(onClick = { runCatching { uriHandler.openUri(url) } }) { Text(url) }
                                    }
                                }
                            }
                        }
                    }
                    AyahStudySection.NUZUL -> GlassSurface(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                        Text(strings.studyContextTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        surahInfo?.let { surah ->
                            val place = when (surah.revelationType.lowercase()) {
                                "meccan" -> strings.meccan
                                "medinan" -> strings.medinan
                                else -> null
                            }
                            place?.let {
                                Text("$surahName • $it", style = MaterialTheme.typography.titleMedium)
                                Text(strings.revelationPeriodHint, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                        Text(strings.revelationContextHint, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (adsSupported && !preferences.isAdFree() && !isLoading) {
                Spacer(Modifier.height(16.dp))
                AdBannerCard()
            }
        }
    }
}
}

