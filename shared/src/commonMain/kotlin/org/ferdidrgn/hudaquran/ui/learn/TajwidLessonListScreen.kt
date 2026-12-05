package org.ferdidrgn.hudaquran.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.domain.model.TajwidLesson
import org.ferdidrgn.hudaquran.domain.model.tajwidCourse
import org.ferdidrgn.hudaquran.ui.components.AdBannerCard
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.PageMotif
import org.ferdidrgn.hudaquran.ui.components.SiteFooter
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings

@Composable
fun TajwidLessonListScreen(modifier: Modifier = Modifier, onBack: () -> Unit, onOpenLesson: (String) -> Unit) {
    val strings = LocalStrings.current
    val preferences = AppContainer.preferences
    val showAds = !preferences.isAdFree()
    val completedLessonIds by preferences.completedTajwidLessons.collectAsState()
    val language by preferences.appLanguage.collectAsState()
    val useTurkish = language == AppLanguage.TURKISH
    val midIndex = tajwidCourse.size / 2
    val completedCount = tajwidCourse.count { it.id in completedLessonIds }
    val nextLesson = tajwidCourse.firstOrNull { it.id !in completedLessonIds }

    Box(modifier = modifier.fillMaxSize().screenBackground()) {
        IslamicMotifBackground(
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary,
            alpha = 0.035f,
        )
        Column(modifier = Modifier.fillMaxSize()) {
            PageHeader(
                title = strings.readingLessonsTitle,
                motif = PageMotif.GIRIH,
                subtitle = strings.lessonsSubtitleTemplate.replace("{n}", tajwidCourse.size.toString()),
                onBack = onBack,
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (tajwidCourse.isNotEmpty()) {
                    item(key = "course_progress") {
                        CourseProgressCard(
                            completedCount = completedCount,
                            totalCount = tajwidCourse.size,
                            nextLesson = nextLesson,
                            useTurkish = useTurkish,
                            onOpenLesson = onOpenLesson,
                        )
                    }
                }
                item(key = "diyanet_learning_sources") {
                    DiyanetLearningSources(useTurkish)
                }
                itemsIndexed(tajwidCourse, key = { _, lesson -> lesson.id }) { index, lesson ->
                    LessonCard(lesson, completed = lesson.id in completedLessonIds, useTurkish = useTurkish) {
                        onOpenLesson(lesson.id)
                    }
                    if (showAds && index == midIndex) AdBannerCard(modifier = Modifier.padding(top = 4.dp))
                }
                if (showAds) item { AdBannerCard() }
                item(key = "site_footer") { SiteFooter() }
            }
        }
    }
}

@Composable
private fun DiyanetLearningSources(useTurkish: Boolean) {
    val uriHandler = LocalUriHandler.current
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (useTurkish) "Diyanet Elif-Bâ dersleri" else "Diyanet Alif-Ba lessons",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                if (useTurkish) "Harfleri sesli dinle ve resmî tecvid anlatımlarını izle."
                else "Listen to the letters and watch official Tajwid lessons in Turkish.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(
                onClick = { uriHandler.openUri("https://kuran.diyanet.gov.tr/elifba/") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (useTurkish) "Sesli Elif-Bâ’yı aç" else "Open the Alif-Ba audio lessons")
            }
            OutlinedButton(
                onClick = { uriHandler.openUri("https://egitimhizmetleri.diyanet.gov.tr/Detay/1052/") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (useTurkish) "Ders videolarını aç" else "Open the lesson videos")
            }
        }
    }
}

@Composable
private fun CourseProgressCard(
    completedCount: Int,
    totalCount: Int,
    nextLesson: TajwidLesson?,
    useTurkish: Boolean,
    onOpenLesson: (String) -> Unit,
) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (useTurkish) "Öğrenme ilerlemen" else "Your progress",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            val progressLabel = if (nextLesson == null) {
                if (useTurkish) "Tüm dersleri tamamladın." else "All lessons complete."
            } else {
                if (useTurkish) "$totalCount dersten $completedCount tanesi tamamlandı."
                else "$completedCount of $totalCount lessons complete."
            }
            Text(
                progressLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { completedCount.toFloat() / totalCount },
                modifier = Modifier.fillMaxWidth(),
            )
            if (nextLesson != null) {
                val buttonLabel = if (completedCount == 0) {
                    if (useTurkish) "İlk derse başla" else "Start the first lesson"
                } else {
                    if (useTurkish) "Sıradaki derse geç" else "Continue to the next lesson"
                }
                Button(
                    onClick = { onOpenLesson(nextLesson.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(buttonLabel)
                        Text(nextLesson.title, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: TajwidLesson, completed: Boolean, useTurkish: Boolean, onClick: () -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(lesson.order.toString(), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    lesson.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (completed) {
                    Text(
                        if (useTurkish) "Tamamlandı" else "Complete",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
