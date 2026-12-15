package org.ferdidrgn.hudaquran.wear

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.Text
import androidx.wear.tiles.TileService

class WearDhikrActivity : ComponentActivity() {
    private val store by lazy { WearDhikrStore(this) }
    private var progress by mutableStateOf(WearDhikrProgress(0, SHORT_DHIKR_GOAL))
    private var tileNeedsRefresh = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WearDhikrScreen(
                    count = progress.count,
                    goal = progress.goal,
                    onIncrease = {
                        if (progress.count < MAX_DHIKR_COUNT) {
                            saveProgress(progress.copy(count = progress.count + 1))
                            if (progress.count == progress.goal) {
                                window.decorView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            }
                        }
                    },
                    onDecrease = {
                        if (progress.count > 0) saveProgress(progress.copy(count = progress.count - 1))
                    },
                    onChangeGoal = {
                        val goal = if (progress.goal == SHORT_DHIKR_GOAL) LONG_DHIKR_GOAL else SHORT_DHIKR_GOAL
                        saveProgress(progress.copy(goal = goal))
                    },
                    onReset = { saveProgress(progress.copy(count = 0)) },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        progress = store.read()
    }

    override fun onStop() {
        super.onStop()
        if (tileNeedsRefresh) {
            tileNeedsRefresh = false
            TileService.getUpdater(this).requestUpdate(WearDhikrTileService::class.java)
        }
    }

    private fun saveProgress(updated: WearDhikrProgress) {
        store.write(updated)
        progress = updated
        tileNeedsRefresh = true
    }
}

@Composable
private fun WearDhikrScreen(
    count: Int,
    goal: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onChangeGoal: () -> Unit,
    onReset: () -> Unit,
) {
    var confirmingReset by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .requestFocusOnHierarchyActive()
                .focusRequester(focusRequester)
                .focusable()
                .verticalScroll(scrollState)
                .rotaryScrollable(
                    behavior = RotaryScrollableDefaults.behavior(scrollableState = scrollState),
                    focusRequester = focusRequester,
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
        Text(
            text = stringResource(R.string.wear_dhikr_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.wear_dhikr_count, count, goal),
            style = MaterialTheme.typography.displaySmall,
        )
        if (count >= goal) {
            Text(
                text = stringResource(R.string.wear_dhikr_goal_reached),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                textAlign = TextAlign.Center,
            )
        }

        Button(onClick = onIncrease, enabled = count < MAX_DHIKR_COUNT && !confirmingReset) {
            Text(stringResource(R.string.wear_dhikr_add))
        }
        if (confirmingReset) {
            Text(stringResource(R.string.wear_dhikr_reset_question), textAlign = TextAlign.Center)
            Button(onClick = {
                onReset()
                confirmingReset = false
            }) { Text(stringResource(R.string.wear_dhikr_reset)) }
            Button(onClick = { confirmingReset = false }) {
                Text(stringResource(R.string.wear_dhikr_cancel))
            }
        } else {
            Button(onClick = onDecrease, enabled = count > 0) {
                Text(stringResource(R.string.wear_dhikr_undo))
            }
            Button(onClick = onChangeGoal) {
                Text(stringResource(R.string.wear_dhikr_goal, if (goal == SHORT_DHIKR_GOAL) LONG_DHIKR_GOAL else SHORT_DHIKR_GOAL))
            }
            Button(onClick = { confirmingReset = true }, enabled = count > 0) {
                Text(stringResource(R.string.wear_dhikr_reset))
            }
        }
        }
        if (scrollState.maxValue > 0) {
            ScrollIndicator(state = scrollState, modifier = Modifier.align(Alignment.CenterEnd))
        }
    }
}
