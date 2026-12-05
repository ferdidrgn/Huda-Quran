package org.ferdidrgn.hudaquran.wear

import android.content.Context

internal const val SHORT_DHIKR_GOAL = 33
internal const val LONG_DHIKR_GOAL = 99
internal const val MAX_DHIKR_COUNT = 9_999

internal data class WearDhikrProgress(val count: Int, val goal: Int)

internal class WearDhikrStore(context: Context) {
    private val preferences = context.getSharedPreferences("wear_dhikr", Context.MODE_PRIVATE)

    fun read(): WearDhikrProgress {
        val count = preferences.getInt("count", 0).coerceIn(0, MAX_DHIKR_COUNT)
        val goal = if (preferences.getInt("goal", SHORT_DHIKR_GOAL) == LONG_DHIKR_GOAL) {
            LONG_DHIKR_GOAL
        } else {
            SHORT_DHIKR_GOAL
        }
        return WearDhikrProgress(count, goal)
    }

    fun write(progress: WearDhikrProgress) {
        preferences.edit().putInt("count", progress.count).putInt("goal", progress.goal).apply()
    }
}
