package org.ferdidrgn.hudaquran.data.local

import com.russhwolf.settings.Settings

/** Self-assessed verse practice, kept on this device. It does not grade pronunciation. */
class FatihaPracticeStore(private val settings: Settings = createSettings()) {
    private val key = "fatiha_practice_verses_v1"

    fun practicedVerses(): Set<Int> = runCatching {
        settings.getStringOrNull(key).orEmpty().split(',')
            .mapNotNull { it.toIntOrNull()?.takeIf { number -> number in 1..7 } }
            .toSet()
    }.getOrDefault(emptySet())

    fun markPracticed(verseNumber: Int): Set<Int>? {
        if (verseNumber !in 1..7) return null
        val updated = practicedVerses() + verseNumber
        return runCatching {
            settings.putString(key, updated.sorted().joinToString(","))
            updated
        }.getOrNull()
    }
}
