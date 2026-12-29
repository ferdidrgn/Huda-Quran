package org.ferdidrgn.hudaquran.ui.learn

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ferdidrgn.hudaquran.audio.LetterPronouncer
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.TajwidExample
import org.ferdidrgn.hudaquran.domain.model.tajwidCourse
import org.ferdidrgn.hudaquran.platform.Platform
import org.ferdidrgn.hudaquran.platform.currentPlatform
import org.ferdidrgn.hudaquran.ui.components.AdBannerCard
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.SiteFooter
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.ui.navigation.AppBackHandler
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

@Composable
fun TajwidLessonDetailScreen(
    lessonId: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onComplete: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val preferences = AppContainer.preferences
    val completedLessonIds by preferences.completedTajwidLessons.collectAsState()
    val language by preferences.appLanguage.collectAsState()
    val useTurkish = language == AppLanguage.TURKISH
    val canPronounce = currentPlatform != Platform.WEB
    val lesson = tajwidCourse.firstOrNull { it.id == lessonId }
    var showPractice by remember(lessonId) { mutableStateOf(false) }
    AppBackHandler(enabled = showPractice) { showPractice = false }
    var hideReadings by remember(lessonId) { mutableStateOf(false) }
    val pronouncer = remember { LetterPronouncer() }
    DisposableEffect(Unit) {
        onDispose { pronouncer.release() }
    }

    Box(modifier = modifier.fillMaxSize().screenBackground()) {
        IslamicMotifBackground(
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary,
            alpha = 0.035f,
        )
        Column(modifier = Modifier.fillMaxSize()) {
            PageHeader(
                title = lesson?.title ?: strings.lessonFallback,
                subtitle = lesson?.summary,
                onBack = { if (showPractice) showPractice = false else onBack() },
            )

            if (lesson == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(strings.lessonNotFound, color = MaterialTheme.colorScheme.error)
                }
            } else {
                val complete = lesson.id in completedLessonIds
                val showAds = !preferences.isAdFree()
                val examples = lesson.examples
                val midCount = examples.size / 2
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showPractice) {
                        item(key = "practice", span = { GridItemSpan(maxLineSpan) }) {
                            TajwidPractice(examples, complete, useTurkish, onComplete) { showPractice = false }
                        }
                    } else {
                        item(key = "practice_intro", span = { GridItemSpan(maxLineSpan) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    when {
                                        canPronounce && useTurkish -> "Sesler cihazın metin okuma özelliğiyle üretilir. Telaffuz ve tecvidi bir öğretmenle çalışabilirsin."
                                        canPronounce -> "Your device generates these audio examples. A teacher can help you practice pronunciation and tajwid."
                                        useTurkish -> "Bu derste tarayıcıda yazılı örneklerle alıştırma yapabilirsin."
                                        else -> "Use the written examples to practice in your browser."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { showPractice = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (useTurkish) "Alıştırmaya başla" else "Start practice")
                                }
                                if (complete) {
                                    Text(
                                        if (useTurkish) "Ders tamamlandı" else "Lesson complete",
                                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                    )
                                } else {
                                    OutlinedButton(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
                                        Text(if (useTurkish) "Dersi tamamla" else "Mark lesson complete")
                                    }
                                }
                            }
                        }
                        item(key = "memorize_toggle", span = { GridItemSpan(maxLineSpan) }) {
                            OutlinedButton(onClick = { hideReadings = !hideReadings }, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    when {
                                        hideReadings && useTurkish -> "Ezber modunu kapat"
                                        hideReadings -> "Turn off memorize mode"
                                        useTurkish -> "Ezber modu: okunuşları gizle, karta dokunup kontrol et"
                                        else -> "Memorize mode: hide readings, tap a card to check"
                                    },
                                )
                            }
                        }
                        if (lesson.order == 1) {
                            item(key = "fatiha_listen_repeat", span = { GridItemSpan(maxLineSpan) }) {
                                FatihaListenRepeat(useTurkish)
                            }
                        }
                        items(examples.subList(0, midCount), key = { it.arabic + it.transliteration }) { example ->
                            ExampleCard(example, strings.pronounceContentDescription, canPronounce, hideReadings) { pronouncer.speak(example.arabic) }
                        }
                        if (showAds) {
                            item(span = { GridItemSpan(maxLineSpan) }) { AdBannerCard(modifier = Modifier.padding(vertical = 4.dp)) }
                        }
                        items(examples.subList(midCount, examples.size), key = { it.arabic + it.transliteration }) { example ->
                            ExampleCard(example, strings.pronounceContentDescription, canPronounce, hideReadings) { pronouncer.speak(example.arabic) }
                        }
                        if (showAds) {
                            item(span = { GridItemSpan(maxLineSpan) }) { AdBannerCard(modifier = Modifier.padding(top = 4.dp)) }
                        }
                        item(span = { GridItemSpan(maxLineSpan) }, key = "site_footer") { SiteFooter() }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExampleCard(
    example: TajwidExample,
    pronounceDescription: String,
    canPronounce: Boolean,
    hideReading: Boolean,
    onPronounce: () -> Unit,
) {
    var revealed by remember(example, hideReading) { mutableStateOf(!hideReading) }
    var taps by remember(example) { mutableStateOf(0) }
    val scale = remember(example) { Animatable(1f) }
    LaunchedEffect(taps) {
        if (taps > 0) {
            scale.animateTo(1.18f, tween(durationMillis = 120))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp),
        onClick = {
            taps++
            revealed = true
            if (canPronounce) onPronounce()
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                example.arabic,
                modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
                fontSize = 34.sp,
                lineHeight = 52.sp,
                fontFamily = LocalArabicFontFamily.current,
                color = MaterialTheme.colorScheme.primary,
            )
            if (revealed) {
                Text(example.transliteration, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    example.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text("؟", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (canPronounce) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (revealed) "$pronounceDescription: ${example.transliteration}" else pronounceDescription,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
