package org.ferdidrgn.hudaquran.wear

import android.content.ComponentName
import androidx.wear.protolayout.ActionBuilders.launchAction
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.Material3TileService
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tile
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

class WearPrayerTimesTileService : Material3TileService() {
    private val store by lazy { WearPrayerTimesStore(this) }

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): Tile {
        val snapshot = store.read()
        val location = snapshot?.city?.takeIf(String::isNotBlank) ?: getString(R.string.wear_prayer_title)
        val now = Instant.now()
        val current = snapshot?.takeUnless { it.isStale(now) }
        val next = current?.nextPrayer(now)
        val refreshAt = next?.second?.toInstant() ?: current?.let {
            now.atZone(it.zone).toLocalDate().plusDays(1).atStartOfDay(it.zone).toInstant()
        }
        val content = if (snapshot == null) {
            getString(R.string.wear_prayer_no_sync)
        } else {
            val prayerLine = next?.first?.let { getString(R.string.wear_prayer_next, it.name, it.time) }
                ?: getString(R.string.wear_prayer_unavailable)
            val ageLabel = freshness(snapshot.syncedAtMillis, now.toEpochMilli())
            val freshnessLine = if (current == null) {
                getString(R.string.wear_prayer_stale, ageLabel)
            } else {
                ageLabel
            }
            "$prayerLine\n$freshnessLine"
        }
        return tile(
            freshness = refreshAt?.let { (it.toEpochMilli() - now.toEpochMilli()).coerceAtLeast(60_000L).milliseconds },
            timeline = Timeline.fromLayoutElement(
                primaryLayout(
                    titleSlot = { text(location.layoutString) },
                    mainSlot = { text(content.layoutString, typography = Typography.TITLE_MEDIUM) },
                    bottomSlot = {
                        textEdgeButton(
                            labelContent = { text(getString(R.string.wear_prayer_tile_action).layoutString) },
                            onClick = clickable(launchAction(ComponentName(packageName, WearPrayerTimesActivity::class.java.name))),
                        )
                    },
                ),
            ),
        )
    }

    private fun freshness(syncedAt: Long, now: Long): String {
        val ageMillis = (now - syncedAt).coerceAtLeast(0L)
        val ageMinutes = ageMillis / 60_000L
        return when {
            ageMinutes < 1 -> getString(R.string.wear_prayer_just_now)
            ageMinutes < 60 -> getString(R.string.wear_prayer_minutes_ago, ageMinutes.toInt())
            ageMinutes < 24 * 60 -> getString(R.string.wear_prayer_hours_ago, (ageMinutes / 60).toInt())
            else -> getString(R.string.wear_prayer_days_ago, (ageMinutes / (24 * 60)).toInt())
        }
    }
}
