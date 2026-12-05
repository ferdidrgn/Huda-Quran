package org.ferdidrgn.hudaquran.data.local

import com.russhwolf.settings.Settings
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class MemorizationRecall { HARD, EASY }

@Serializable
data class MemorizationReviewProgress(
    val intervalDays: Int = 0,
    val nextReviewAtMillis: Long = 0L,
    val lastRecall: String = MemorizationRecall.HARD.name,
)

/** Device-local, versioned review schedule for the memorization screen's curated verse cards. */
class MemorizationReviewStore(private val settings: Settings = createSettings()) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private const val KEY = "memorization_review_progress_v1"
        private const val DAY_MILLIS = 86_400_000L
    }

    fun dueCardIds(cardIds: Collection<String>, nowMillis: Long): List<String> {
        val progress = read()
        return cardIds.asSequence()
            .mapNotNull { id -> progress[id]?.takeIf { it.nextReviewAtMillis <= nowMillis }?.let { id to it } }
            .sortedWith(compareByDescending<Pair<String, MemorizationReviewProgress>> { it.second.lastRecall == MemorizationRecall.HARD.name }
                .thenBy { it.second.nextReviewAtMillis })
            .map { it.first }
            .toList()
    }

    fun canRate(cardId: String, nowMillis: Long): Boolean =
        read()[cardId]?.nextReviewAtMillis?.let { it <= nowMillis } ?: true

    fun recordRecall(cardId: String, recall: MemorizationRecall, nowMillis: Long): Boolean {
        if (cardId.isBlank()) return false
        val progress = read().toMutableMap()
        val previous = progress[cardId] ?: MemorizationReviewProgress()
        if (previous.nextReviewAtMillis > nowMillis) return false
        val interval = when (recall) {
            MemorizationRecall.HARD -> 1
            MemorizationRecall.EASY -> when {
                previous.intervalDays <= 0 -> 2
                previous.intervalDays < 4 -> 4
                else -> (previous.intervalDays * 2).coerceAtMost(60)
            }
        }
        progress[cardId] = MemorizationReviewProgress(
            intervalDays = interval,
            nextReviewAtMillis = nowMillis + interval * DAY_MILLIS,
            lastRecall = recall.name,
        )
        return runCatching { settings.putString(KEY, json.encodeToString(progress)) }.isSuccess
    }

    private fun read(): Map<String, MemorizationReviewProgress> = runCatching {
        settings.getStringOrNull(KEY)?.let { json.decodeFromString<Map<String, MemorizationReviewProgress>>(it) }
    }.getOrNull().orEmpty()
}
