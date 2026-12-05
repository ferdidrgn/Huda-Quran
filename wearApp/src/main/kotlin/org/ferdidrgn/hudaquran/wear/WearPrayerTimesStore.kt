package org.ferdidrgn.hudaquran.wear

import android.content.Context
import androidx.wear.tiles.TileService
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import org.json.JSONArray
import org.json.JSONObject

internal data class WearPrayerEntry(val name: String, val time: String)

internal data class WearPrayerSnapshot(
    val city: String,
    val country: String,
    val timeZoneId: String?,
    val syncedAtMillis: Long,
    val prayers: List<WearPrayerEntry>,
) {
    val zone: ZoneId
        get() = timeZoneId?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()

    fun isStale(now: Instant = Instant.now()): Boolean {
        val syncedDate = Instant.ofEpochMilli(syncedAtMillis).atZone(zone).toLocalDate()
        return now.atZone(zone).toLocalDate() != syncedDate
    }

    fun nextPrayer(now: Instant = Instant.now()): Pair<WearPrayerEntry, ZonedDateTime>? {
        if (isStale(now)) return null
        val localNow = now.atZone(zone)
        return prayers.mapNotNull { prayer ->
            val parts = prayer.time.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull()?.takeIf { it in 0..23 } ?: return@mapNotNull null
            val minute = parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 0..59 } ?: return@mapNotNull null
            prayer to localNow.toLocalDate().atTime(hour, minute).atZone(zone)
        }.filter { it.second.isAfter(localNow) }.minByOrNull { it.second }
    }
}

internal class WearPrayerTimesStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read(): WearPrayerSnapshot? = runCatching {
        val json = prefs.getString(KEY_SNAPSHOT, null)?.let { JSONObject(it) } ?: return null
        val entries = json.optJSONArray("prayers") ?: JSONArray()
        val prayers = (0 until entries.length()).mapNotNull { index ->
            val item = entries.optJSONObject(index) ?: return@mapNotNull null
            val name = item.optString("name").takeIf(String::isNotBlank) ?: return@mapNotNull null
            val time = item.optString("time").takeIf { it.matches(Regex("\\d{1,2}:\\d{2}")) }
                ?: return@mapNotNull null
            WearPrayerEntry(name, time)
        }
        if (prayers.isEmpty()) return null
        WearPrayerSnapshot(
            city = json.optString("city"),
            country = json.optString("country"),
            timeZoneId = json.optString("timeZoneId").takeIf(String::isNotBlank),
            syncedAtMillis = json.optLong("syncedAtMillis").takeIf { it > 0L } ?: return null,
            prayers = prayers,
        )
    }.getOrNull()

    fun write(snapshot: WearPrayerSnapshot) {
        val json = JSONObject()
            .put("city", snapshot.city)
            .put("country", snapshot.country)
            .put("timeZoneId", snapshot.timeZoneId)
            .put("syncedAtMillis", snapshot.syncedAtMillis)
            .put("prayers", JSONArray().apply {
                snapshot.prayers.forEach { entry ->
                    put(JSONObject().put("name", entry.name).put("time", entry.time))
                }
            })
        prefs.edit().putString(KEY_SNAPSHOT, json.toString()).apply()
        TileService.getUpdater(context).requestUpdate(WearPrayerTimesTileService::class.java)
    }

    companion object {
        private const val PREFS_NAME = "wear_prayer_times"
        private const val KEY_SNAPSHOT = "last_synced_snapshot_v1"
    }
}
