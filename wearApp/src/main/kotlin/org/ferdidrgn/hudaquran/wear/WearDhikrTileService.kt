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

class WearDhikrTileService : Material3TileService() {
    private val store by lazy { WearDhikrStore(this) }

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): Tile {
        val progress = store.read()
        return tile(
            timeline = Timeline.fromLayoutElement(
                primaryLayout(
                    titleSlot = { text(getString(R.string.wear_dhikr_title).layoutString) },
                    mainSlot = {
                        text(
                            getString(R.string.wear_dhikr_count, progress.count, progress.goal).layoutString,
                            typography = Typography.DISPLAY_SMALL,
                        )
                    },
                    bottomSlot = {
                        textEdgeButton(
                            labelContent = { text(getString(R.string.wear_dhikr_tile_action).layoutString) },
                            onClick = clickable(launchAction(ComponentName(packageName, WearDhikrActivity::class.java.name))),
                        )
                    },
                ),
            ),
        )
    }
}
