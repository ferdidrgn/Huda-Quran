package org.ferdidrgn.hudaquran.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.data.local.AppLanguage
import org.ferdidrgn.hudaquran.domain.model.Surah
import org.ferdidrgn.hudaquran.domain.model.localizedSurahName
import org.ferdidrgn.hudaquran.domain.model.localizedSurahMeaning
import org.ferdidrgn.hudaquran.ui.components.screenBackground

private enum class GameMode { NUMBER, NAME, ORDER, VERSE_COUNT }

private data class GameQuestion(
    val baseSurahNumber: Int,
    val choices: List<Surah>,
    val answerNumber: Int,
)

@Composable
fun GameHubScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val language by AppContainer.preferences.appLanguage.collectAsState()
    val copy = gameCopy(language)
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var translatedNames by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var retryKey by remember { mutableStateOf(0) }
    var mode by remember { mutableStateOf(GameMode.NUMBER) }
    var question by remember { mutableStateOf<GameQuestion?>(null) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    var streak by remember { mutableStateOf(0) }
    var bestStreak by remember { mutableStateOf(0) }
    var round by remember { mutableStateOf(1) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(language) {
        translatedNames = AppContainer.repository.getLocalizedSurahMeanings(language)
    }

    LaunchedEffect(retryKey) {
        loading = true
        runCatching { AppContainer.repository.getSurahList() }
            .onSuccess { surahs = it }
            .onFailure { loadError = true }
        loading = false
    }

    fun newQuestion() {
        val pool = surahs
        if (pool.size < 4) return
        val base = when (mode) {
            GameMode.ORDER -> pool.filter { it.number < 114 }.random()
            else -> pool.random()
        }
        val answer = when (mode) {
            GameMode.ORDER -> pool.firstOrNull { it.number == base.number + 1 } ?: pool.first()
            else -> base
        }
        val eligible = pool.filter { it.number != answer.number &&
            (mode != GameMode.VERSE_COUNT || it.numberOfAyahs != answer.numberOfAyahs) }
        val distractors = eligible.shuffled().take(3)
        question = GameQuestion(base.number, (distractors + answer).shuffled(), answer.number)
        selected = null
    }

    fun startGame() {
        score = 0
        streak = 0
        round = 1
        finished = false
        newQuestion()
    }

    Column(modifier.fillMaxSize().screenBackground()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = copy.back) }
            Column(Modifier.weight(1f)) {
                Text(copy.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(copy.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
        }

        when {
            loading -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(copy.loading)
            }
            loadError || surahs.isEmpty() -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(copy.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { loadError = false; retryKey += 1 }) { Text(copy.retry) }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(copy.chooseMode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            GameMode.entries.forEach { option ->
                                val active = option == mode
                                val modeLabel = copy.modeTitle(option)
                                val modeHint = copy.modeHint(option)
                                if (active) FilledTonalButton(onClick = { mode = option; startGame() }, modifier = Modifier.fillMaxWidth()) {
                                    Text("$modeLabel  ·  $modeHint", textAlign = TextAlign.Center)
                                } else OutlinedButton(onClick = { mode = option; startGame() }, modifier = Modifier.fillMaxWidth()) {
                                    Text("$modeLabel  ·  $modeHint", textAlign = TextAlign.Center)
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard(copy.score, "$score", Icons.Filled.EmojiEvents, Modifier.weight(1f))
                        StatCard(copy.streak, "$streak", Icons.Filled.Stars, Modifier.weight(1f))
                        StatCard(copy.round, if (finished) "10/10" else "$round/10", Icons.Filled.CheckCircle, Modifier.weight(1f))
                    }
                }

                item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (finished) copy.completed
                                else question?.let { gameQuestionText(it, mode, surahs, language, translatedNames, copy) } ?: copy.ready,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (finished) {
                                Spacer(Modifier.height(8.dp))
                                Text(copy.summary.replace("{score}", score.toString()).replace("{streak}", bestStreak.toString()), textAlign = TextAlign.Center)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = ::startGame) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(copy.playAgain)
                                }
                            }
                        }
                    }
                }

                if (!finished && question != null) {
                    items(question!!.choices, key = { it.number }) { option ->
                        val answered = selected != null
                        val correct = option.number == question!!.answerNumber
                        val isSelected = selected == option.number
                        val label = when (mode) {
                            GameMode.NUMBER -> option.number.toString()
                            GameMode.NAME, GameMode.ORDER, GameMode.VERSE_COUNT -> "${option.number}.  ${gameSurahName(option, language, translatedNames)}"
                        }
                        val container = when {
                            answered && correct -> MaterialTheme.colorScheme.tertiaryContainer
                            answered && isSelected -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (selected == null) {
                                    selected = option.number
                                    if (correct) { score += 10; streak += 1; bestStreak = maxOf(bestStreak, streak) }
                                    else streak = 0
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = container),
                        ) {
                            Text(label, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                if (selected != null && !finished) {
                    item {
                        val wasCorrect = selected == question?.answerNumber
                        Text(
                            if (wasCorrect) copy.correct
                            else copy.correctAnswer.replace("{answer}", question?.choices?.firstOrNull { it.number == question?.answerNumber }
                                ?.let { "${it.number}. ${gameSurahName(it, language, translatedNames)}" }.orEmpty()),
                            color = if (wasCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                        Button(onClick = { if (round >= 10) finished = true else { round += 1; newQuestion() } }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (round >= 10) copy.showResults else copy.nextQuestion)
                        }
                    }
                }
            }
        }
    }
}

private fun gameSurahName(surah: Surah, language: AppLanguage, translatedNames: Map<Int, String>): String =
    when (language) {
        AppLanguage.ARABIC -> surah.name
        AppLanguage.TURKISH -> localizedSurahName(surah.number, surah.englishName, language)
        else -> localizedSurahMeaning(surah.number, surah.englishNameTranslation, language, translatedNames)
    }

private fun gameQuestionText(
    question: GameQuestion,
    mode: GameMode,
    surahs: List<Surah>,
    language: AppLanguage,
    translatedNames: Map<Int, String>,
    copy: GameCopy,
): String {
    val base = surahs.firstOrNull { it.number == question.baseSurahNumber } ?: return copy.ready
    return when (mode) {
        GameMode.NUMBER -> copy.promptNumber.replace("{name}", gameSurahName(base, language, translatedNames))
        GameMode.NAME -> copy.promptName.replace("{number}", base.number.toString())
        GameMode.ORDER -> copy.promptOrder.replace("{name}", gameSurahName(base, language, translatedNames))
        GameMode.VERSE_COUNT -> copy.promptVerseCount.replace("{count}", base.numberOfAyahs.toString())
    }
}

private data class GameCopy(
    val back: String, val title: String, val subtitle: String, val loading: String, val error: String,
    val retry: String, val chooseMode: String, val score: String, val streak: String, val round: String,
    val completed: String, val summary: String, val playAgain: String, val ready: String, val correct: String,
    val correctAnswer: String, val showResults: String, val nextQuestion: String,
    val numberTitle: String, val numberHint: String, val nameTitle: String, val nameHint: String,
    val orderTitle: String, val orderHint: String, val countTitle: String, val countHint: String,
    val promptNumber: String, val promptName: String, val promptOrder: String, val promptVerseCount: String,
) {
    fun modeTitle(mode: GameMode) = when (mode) {
        GameMode.NUMBER -> numberTitle
        GameMode.NAME -> nameTitle
        GameMode.ORDER -> orderTitle
        GameMode.VERSE_COUNT -> countTitle
    }
    fun modeHint(mode: GameMode) = when (mode) {
        GameMode.NUMBER -> numberHint
        GameMode.NAME -> nameHint
        GameMode.ORDER -> orderHint
        GameMode.VERSE_COUNT -> countHint
    }
}

private fun gameCopy(language: AppLanguage): GameCopy = when (language) {
    AppLanguage.TURKISH -> GameCopy(
        "Geri", "Kur'an Oyunları", "Kısa turlar, gerçek sure bilgisi", "Sureler hazırlanıyor…",
        "Oyun soruları yüklenemedi. İnternet bağlantını kontrol edip yeniden dene.", "Yeniden dene", "Bir tur seç",
        "Puan", "Seri", "Tur", "Tur tamamlandı!", "10 soruda {score} puan · En iyi seri {streak}", "Tekrar oyna",
        "Başlamak için bir tur seç", "Doğru! Güzel gidiyorsun.", "Doğru cevap: {answer}", "Sonuçları gör", "Sonraki soru",
        "Sure numarası", "Sure adını gör, numarasını bul.", "Sureyi bul", "Sure numarasını gör, adını seç.",
        "Sure sırası", "Sonraki sureyi bul.", "Ayet sayısı", "Ayet sayısına göre sureyi bul.",
        "{name} suresi kaçıncı sırada?", "{number}. sure hangisidir?", "{name} suresinden sonra hangisi gelir?",
        "{count} ayeti olan sure hangisidir?",
    )
    AppLanguage.ENGLISH -> GameCopy(
        "Back", "Quran Games", "Quick rounds, real surah knowledge", "Preparing surahs…",
        "Could not load the questions. Check your connection and try again.", "Try again", "Choose a game",
        "Score", "Streak", "Round", "Round complete!", "{score} points in 10 questions · Best streak {streak}", "Play again",
        "Choose a game to begin", "Correct! Keep it up.", "Correct answer: {answer}", "See results", "Next question",
        "Surah number", "See a surah name and find its number.", "Name the surah", "See a number and choose its surah.",
        "Surah order", "Find the surah that comes next.", "Verse count", "Identify a surah by its verse count.",
        "What is the number of {name}?", "Which surah is number {number}?", "Which surah follows {name}?",
        "Which surah has {count} verses?",
    )
    AppLanguage.ARABIC -> GameCopy(
        "رجوع", "ألعاب القرآن", "جولات قصيرة لاختبار معرفتك بالسور", "جارٍ تجهيز السور…",
        "تعذر تحميل الأسئلة. تحقق من اتصالك وحاول مجددًا.", "حاول مجددًا", "اختر لعبة",
        "النقاط", "الإجابات المتتالية", "الجولة", "اكتملت الجولة!", "{score} نقطة في ١٠ أسئلة · أفضل سلسلة {streak}", "العب مجددًا",
        "اختر لعبة للبدء", "إجابة صحيحة! أحسنت.", "الإجابة الصحيحة: {answer}", "عرض النتيجة", "السؤال التالي",
        "رقم السورة", "اعرف اسم السورة واختر رقمها.", "اختر السورة", "اختر السورة المطابقة للرقم.",
        "ترتيب السور", "اختر السورة التالية.", "عدد الآيات", "اعرف السورة من عدد آياتها.",
        "ما رقم سورة {name}؟", "ما السورة رقم {number}؟", "ما السورة التي تأتي بعد {name}؟",
        "أي سورة فيها {count} آية؟",
    )
    AppLanguage.GERMAN -> GameCopy(
        "Zurück", "Koran-Spiele", "Kurze Runden mit echtem Surah-Wissen", "Suren werden vorbereitet…",
        "Fragen konnten nicht geladen werden. Prüfe die Verbindung und versuche es erneut.", "Erneut versuchen", "Spiel auswählen",
        "Punkte", "Serie", "Runde", "Runde abgeschlossen!", "{score} Punkte in 10 Fragen · Beste Serie {streak}", "Nochmal spielen",
        "Wähle ein Spiel zum Starten", "Richtig! Weiter so.", "Richtige Antwort: {answer}", "Ergebnis ansehen", "Nächste Frage",
        "Surah-Nummer", "Finde die Nummer zum Namen der Sure.", "Sure erkennen", "Wähle die Sure zur Nummer.",
        "Surah-Reihenfolge", "Finde die folgende Sure.", "Versanzahl", "Erkenne die Sure an ihrer Versanzahl.",
        "Welche Nummer hat {name}?", "Welche Sure ist Nummer {number}?", "Welche Sure folgt auf {name}?",
        "Welche Sure hat {count} Verse?",
    )
    AppLanguage.FRENCH -> GameCopy(
        "Retour", "Jeux du Coran", "Des manches rapides pour apprendre les sourates", "Préparation des sourates…",
        "Impossible de charger les questions. Vérifiez la connexion puis réessayez.", "Réessayer", "Choisir un jeu",
        "Score", "Série", "Manche", "Manche terminée !", "{score} points en 10 questions · Meilleure série {streak}", "Rejouer",
        "Choisissez un jeu pour commencer", "Bonne réponse ! Continuez.", "Bonne réponse : {answer}", "Voir le résultat", "Question suivante",
        "Numéro de sourate", "Trouvez le numéro à partir du nom.", "Nom de la sourate", "Choisissez la sourate correspondant au numéro.",
        "Ordre des sourates", "Trouvez la sourate suivante.", "Nombre de versets", "Reconnaissez la sourate à son nombre de versets.",
        "Quel est le numéro de {name} ?", "Quelle sourate porte le numéro {number} ?", "Quelle sourate vient après {name} ?",
        "Quelle sourate compte {count} versets ?",
    )
    AppLanguage.UZBEK -> GameCopy(
        "Orqaga", "Qur'on o‘yinlari", "Qisqa raundlarda suralar haqidagi bilimingizni sinang", "Suralar tayyorlanmoqda…",
        "Savollarni yuklab bo‘lmadi. Internetni tekshirib, qayta urinib ko‘ring.", "Qayta urinish", "O‘yin turini tanlang",
        "Ball", "Ketma-ket", "Raund", "Raund tugadi!", "10 savolda {score} ball · Eng yaxshi ketma-ketlik {streak}", "Qayta o‘ynash",
        "Boshlash uchun o‘yin tanlang", "To‘g‘ri! Davom eting.", "To‘g‘ri javob: {answer}", "Natijani ko‘rish", "Keyingi savol",
        "Sura raqami", "Sura nomidan uning raqamini toping.", "Surani toping", "Raqamga mos surani tanlang.",
        "Suralar tartibi", "Keyingi surani toping.", "Oyatlar soni", "Oyatlar sonidan surani aniqlang.",
        "{name} surasi nechanchi?", "{number}-sura qaysi?", "{name} surasidan keyin qaysi sura keladi?",
        "Qaysi surada {count} ta oyat bor?",
    )
    AppLanguage.KYRGYZ -> GameCopy(
        "Артка", "Куран оюндары", "Кыска оюндарда сүрөлөр боюнча билимиңизди сынаңыз", "Сүрөлөр даярдалууда…",
        "Суроолор жүктөлгөн жок. Интернетти текшерип, кайра аракет кылыңыз.", "Кайра аракет кылуу", "Оюнду тандаңыз",
        "Упай", "Катарынан", "Раунд", "Раунд аяктады!", "10 суроодо {score} упай · Эң мыкты катар {streak}", "Кайра ойноо",
        "Баштоо үчүн оюн тандаңыз", "Туура! Улантыңыз.", "Туура жооп: {answer}", "Жыйынтыкты көрүү", "Кийинки суроо",
        "Сүрөнүн номери", "Сүрөнүн атынан номерин табыңыз.", "Сүрөнү табыңыз", "Номерге туура келген сүрөнү тандаңыз.",
        "Сүрөлөрдүн ирети", "Кийинки сүрөнү табыңыз.", "Аяттардын саны", "Аяттардын саны боюнча сүрөнү табыңыз.",
        "{name} сүрөсү канчанчы?", "{number}-сүрө кайсы?", "{name} сүрөсүнөн кийин кайсы сүрө келет?",
        "Кайсы сүрөдө {count} аят бар?",
    )
    AppLanguage.TURKMEN -> GameCopy(
        "Yza", "Gurhan oýunlary", "Gysga tapgyrlarda süreler baradaky bilimiňizi synaň", "Süreler taýýarlanýar…",
        "Soraglary ýükläp bolmady. Interneti barlap, gaýtadan synanyşyň.", "Gaýtadan synanyş", "Oýun saýlaň",
        "Bal", "Yzygiderli", "Tapgyr", "Tapgyr tamamlandy!", "10 soragda {score} bal · Iň gowy tapgyr {streak}", "Gaýtadan oýna",
        "Başlamak üçin oýun saýlaň", "Dogry! Dowam ediň.", "Dogry jogap: {answer}", "Netijäni gör", "Indiki sorag",
        "Süre belgisi", "Süre adyndan belgisini tapyň.", "Süreni tap", "Belgä laýyk süreni saýlaň.",
        "Süreleriň tertibi", "Indiki süreni tapyň.", "Aýat sany", "Aýat sany boýunça süreni anyklaň.",
        "{name} süresi näçenji?", "{number}-nji süre haýsy?", "{name} süresinden soň haýsy süre gelýär?",
        "Haýsy sürede {count} aýat bar?",
    )
}

@Composable
private fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
