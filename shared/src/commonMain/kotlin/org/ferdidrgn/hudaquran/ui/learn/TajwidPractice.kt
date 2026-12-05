package org.ferdidrgn.hudaquran.ui.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ferdidrgn.hudaquran.domain.model.TajwidExample
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

private data class PracticeQuestion(
    val example: TajwidExample,
    val choices: List<String>,
)

private fun makeQuestions(examples: List<TajwidExample>): List<PracticeQuestion> {
    // Different examples can use the same reading. Never show duplicate choices.
    val distinct = examples
        .filter { it.arabic.isNotBlank() && it.transliteration.isNotBlank() }
        .groupBy { it.arabic }
        .values
        .filter { group -> group.map { it.transliteration }.distinct().size == 1 }
        .map { it.first() }
    val readings = distinct.map { it.transliteration }.distinct()
    if (readings.size < 2) return emptyList()

    return distinct.shuffled().take(5).map { example ->
        val incorrect = readings.filter { it != example.transliteration }.shuffled().take(2)
        PracticeQuestion(example, (incorrect + example.transliteration).shuffled())
    }
}

@Composable
internal fun TajwidPractice(
    examples: List<TajwidExample>,
    complete: Boolean,
    useTurkish: Boolean,
    onComplete: () -> Unit,
    onClose: () -> Unit,
) {
    var questions by remember(examples) { mutableStateOf(makeQuestions(examples)) }
    var questionIndex by remember(examples) { mutableIntStateOf(0) }
    var score by remember(examples) { mutableIntStateOf(0) }
    var answer by remember(examples) { mutableStateOf<String?>(null) }
    val question = questions.getOrNull(questionIndex)
    val announcement = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    val nextControl = remember { FocusRequester() }

    if (questions.isNotEmpty()) {
        LaunchedEffect(questionIndex, answer, complete) {
            nextControl.requestFocus()
        }
    }

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (useTurkish) "Ders alıştırması" else "Lesson practice",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            when {
                questions.isEmpty() -> Text(
                    if (useTurkish) "Bu ders için henüz yeterli örnek yok."
                    else "There are too few examples for this exercise.",
                )
                question == null -> {
                    val result = if (useTurkish) "${questions.size} soruda $score doğru."
                        else "$score of ${questions.size} answers correct."
                    Text(result, modifier = announcement, style = MaterialTheme.typography.titleMedium)
                    if (!complete) {
                        Button(
                            onClick = onComplete,
                            modifier = Modifier.fillMaxWidth().focusRequester(nextControl),
                        ) {
                            Text(if (useTurkish) "Dersi tamamla" else "Mark lesson complete")
                        }
                    } else {
                        Text(
                            if (useTurkish) "Ders tamamlandı" else "Lesson complete",
                            modifier = announcement,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            questions = makeQuestions(examples)
                            questionIndex = 0
                            score = 0
                            answer = null
                        },
                        modifier = if (complete) {
                            Modifier.fillMaxWidth().focusRequester(nextControl)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                    ) {
                        Text(if (useTurkish) "Yeni tur" else "Start another round")
                    }
                }
                else -> {
                    Text(
                        if (useTurkish) "Soru ${questionIndex + 1} / ${questions.size}"
                        else "Question ${questionIndex + 1} of ${questions.size}",
                        modifier = announcement,
                    )
                    Text(
                        if (useTurkish) "Bu örneğin dersteki karşılığını seç."
                        else "Choose the reading shown in this lesson.",
                    )
                    Text(
                        question.example.arabic,
                        modifier = announcement,
                        fontFamily = LocalArabicFontFamily.current,
                        fontSize = 40.sp,
                        lineHeight = 56.sp,
                    )
                    val selected = answer
                    if (selected == null) {
                        question.choices.forEachIndexed { index, choice ->
                            OutlinedButton(
                                onClick = {
                                    if (answer == null) {
                                        answer = choice
                                        if (choice == question.example.transliteration) score += 1
                                    }
                                },
                                modifier = if (index == 0) {
                                    Modifier.fillMaxWidth().focusRequester(nextControl)
                                } else {
                                    Modifier.fillMaxWidth()
                                },
                            ) {
                                Text(choice)
                            }
                        }
                    } else {
                        val correct = question.example.transliteration
                        val feedback = when {
                            selected == correct && useTurkish -> "Doğru: $correct"
                            selected == correct -> "Correct: $correct"
                            useTurkish -> "Seçtiğin: $selected. Doğru cevap: $correct"
                            else -> "You chose $selected. Correct answer: $correct"
                        }
                        Text(feedback, modifier = announcement, style = MaterialTheme.typography.titleMedium)
                        Text(question.example.explanation, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = {
                                if (answer != null) {
                                    answer = null
                                    questionIndex += 1
                                }
                            },
                            modifier = Modifier.fillMaxWidth().focusRequester(nextControl),
                        ) {
                            val lastQuestion = questionIndex == questions.lastIndex
                            Text(
                                when {
                                    lastQuestion && useTurkish -> "Sonucu gör"
                                    lastQuestion -> "View result"
                                    useTurkish -> "Sonraki soru"
                                    else -> "Next question"
                                },
                            )
                        }
                    }
                }
            }
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text(if (useTurkish) "Alıştırmayı kapat" else "Close practice")
            }
        }
    }
}
