package org.ferdidrgn.hudaquran.ui.memorization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Clock
import org.ferdidrgn.hudaquran.data.local.MemorizationRecall
import org.ferdidrgn.hudaquran.data.local.MemorizationReviewStore
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.PageMotif
import org.ferdidrgn.hudaquran.ui.components.screenBackground
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

private data class MemorizationCard(val id: String, val title: String, val arabic: String, val meaning: String)

private val cards = listOf(
    MemorizationCard("ikhlas-1", "İhlâs 1", "قُلْ هُوَ اللَّهُ أَحَدٌ", "De ki: O Allah birdir."),
    MemorizationCard("fatiha-1", "Fâtiha 1", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Hamd, âlemlerin Rabbi Allah'a mahsustur."),
    MemorizationCard("baqara-255-start", "Bakara 255 · Ayetin başlangıcı", "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", "Allah, O'ndan başka ilâh yoktur; diridir, kayyumdur."),
    MemorizationCard("kawthar-1", "Kevser 1", "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Şüphesiz biz sana Kevser'i verdik."),
    MemorizationCard("falaq-1", "Felak 1", "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "De ki: Sabahın Rabbine sığınırım."),
)

@Composable
fun MemorizationScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val preferences = AppContainer.preferences
    val repeats by preferences.memorizationRepeatCount.collectAsState()
    val completed by preferences.memorizationCompleted.collectAsState()
    val textSize by preferences.textSize.collectAsState()
    val largeTouchTargets by preferences.largeTouchTargets.collectAsState()
    val day = Clock.System.now().toEpochMilliseconds() / 86_400_000L
    val todayCard = cards[(day % cards.size).toInt()]
    val reviewStore = androidx.compose.runtime.remember { MemorizationReviewStore() }
    val cardIds = androidx.compose.runtime.remember { cards.map { it.id } }
    var selectedCardId by rememberSaveable(day) {
        mutableStateOf(reviewStore.dueCardIds(cardIds, Clock.System.now().toEpochMilliseconds()).firstOrNull() ?: todayCard.id)
    }
    val card = cards.firstOrNull { it.id == selectedCardId } ?: todayCard
    var arabicHidden by rememberSaveable(card.id) { mutableStateOf(false) }
    var meaningHidden by rememberSaveable(card.id) { mutableStateOf(false) }
    var recallMessage by rememberSaveable(day) { mutableStateOf<String?>(null) }
    val canRate = reviewStore.canRate(card.id, Clock.System.now().toEpochMilliseconds())

    fun rate(recall: MemorizationRecall) {
        val now = Clock.System.now().toEpochMilliseconds()
        if (!reviewStore.recordRecall(card.id, recall, now)) {
            recallMessage = "Bu kartı tekrar zamanı geldiğinde derecelendirebilirsin."
            return
        }
        recallMessage = if (recall == MemorizationRecall.HARD) "Bu ayet bir gün sonra tekrar çıkacak."
            else "Bu ayetin yeni tekrar aralığı kaydedildi."
        arabicHidden = false
        meaningHidden = false
        selectedCardId = reviewStore.dueCardIds(cardIds, now).firstOrNull() ?: todayCard.id
    }

    LaunchedEffect(day) { preferences.refreshMemorizationDay() }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize().screenBackground()) {
        IslamicMotifBackground(Modifier.fillMaxSize(), MaterialTheme.colorScheme.primary, 0.035f)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            PageHeader(title = "Günlük ezber", onBack = onBack, motif = PageMotif.SHAMSA)
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Aralıklı tekrar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    if (card.id == todayCard.id) "Bugünün ayetini çalış. Hatırlamakta zorlandığın ayetler zamanı gelince önce gösterilir."
                    else "Tekrar zamanı gelen ayetlerden biri. Zor/kolay seçimin sonraki tekrar zamanını belirler.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                recallMessage?.let { Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                GlassSurface(modifier = Modifier.fillMaxWidth(), ornament = true) {
                    Text(card.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        OutlinedButton(
                            onClick = { arabicHidden = !arabicHidden },
                            modifier = Modifier.fillMaxWidth().heightIn(min = if (largeTouchTargets) 60.dp else 48.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = if (arabicHidden) "Arapça ayeti göster" else "Arapça ayeti gizle ve ezberden oku"
                                    stateDescription = if (arabicHidden) "Arapça ayet gizli" else "Arapça ayet görünür"
                                },
                        ) {
                            Text(if (arabicHidden) "Arapça ayeti göster" else "Arapça ayeti gizle")
                        }
                        if (arabicHidden) {
                            Text(
                                "Arapça ayeti ezberinden oku; hazır olduğunda kontrol etmek için göster.",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                card.arabic,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontFamily = LocalArabicFontFamily.current,
                                fontSize = (28f * textSize.scale).sp,
                                lineHeight = (44f * textSize.scale).sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { rate(MemorizationRecall.HARD) },
                                enabled = canRate && (arabicHidden || meaningHidden),
                                modifier = Modifier.weight(1f).heightIn(min = if (largeTouchTargets) 60.dp else 48.dp),
                            ) { Text("Zorlandım · yarın tekrar") }
                            OutlinedButton(
                                onClick = { rate(MemorizationRecall.EASY) },
                                enabled = canRate && (arabicHidden || meaningHidden),
                                modifier = Modifier.weight(1f).heightIn(min = if (largeTouchTargets) 60.dp else 48.dp),
                            ) { Text("Kolaydı · sonra tekrar") }
                        }
                        OutlinedButton(
                            onClick = { meaningHidden = !meaningHidden },
                            modifier = Modifier.fillMaxWidth().heightIn(min = if (largeTouchTargets) 60.dp else 48.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = if (meaningHidden) "Meali göster" else "Meali gizle ve hatırla"
                                    stateDescription = if (meaningHidden) "Meal gizli" else "Meal görünür"
                                },
                        ) {
                            Text(if (meaningHidden) "Meali göster" else "Meali gizle")
                        }
                        if (meaningHidden) {
                            Text(
                                "Meali hatırlamaya çalış; sonra gösterip karşılaştır.",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                card.meaning,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    LinearProgressIndicator(progress = { repeats.coerceIn(0, 5) / 5f }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text("Tekrar: $repeats / 5", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary)
                }
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    MemorizationVoiceRecorder()
                }
                if (completed) {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Bugünkü kart tamamlandı. Yarın yeni bir tekrar kartı hazır olacak.", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Button(
                        onClick = { preferences.addMemorizationRepeat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (largeTouchTargets) 60.dp else 48.dp)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Ezber kartını tekrar ettim"
                                stateDescription = "${repeats.coerceIn(0, 5)} / 5 tekrar"
                            },
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = "Tekrar")
                        Spacer(Modifier.width(8.dp))
                        Text("Bir tekrar yaptım")
                    }
                    OutlinedButton(
                        onClick = { preferences.completeMemorizationForToday() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (largeTouchTargets) 60.dp else 48.dp)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Bugünkü ezber kartını tamamla"
                            },
                        enabled = repeats > 0,
                    ) { Text("Bugünü tamamla") }
                }
            }
        }
    }
}
