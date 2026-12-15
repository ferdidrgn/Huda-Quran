package org.ferdidrgn.hudaquran.ads

import kotlin.test.Test
import kotlin.test.assertEquals
import androidx.compose.runtime.snapshots.SnapshotStateObserver
import org.ferdidrgn.hudaquran.ui.components.showListAdAfter
import org.ferdidrgn.hudaquran.ui.components.showFeedAdAfter
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OperationalAdPolicyTest {
    @Test fun remoteIntervalInvalidatesObservedLazyContentWithoutAConsentChange() {
        val previous = AdPresentationPolicy.listAdInterval
        var invalidations = 0
        val observer = SnapshotStateObserver { it() }
        observer.start()
        try {
            AdPresentationPolicy.updateListAdInterval(10)
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            observer.observeReads(Any(), { _: Any -> invalidations++ }) {
                assertFalse(showListAdAfter(4, 21))
                assertTrue(showListAdAfter(9, 21))
            }
            AdPresentationPolicy.updateListAdInterval(5)
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            assertTrue(invalidations > 0)
            assertTrue(showListAdAfter(4, 21))
            assertTrue(showFeedAdAfter(4, 21))
            assertFalse(showListAdAfter(4, 21, requestedInterval = 10))
            assertFalse(shouldInsertReadingAd(4, 100))
            assertFalse(shouldInsertReadingAd(29, 100))
            AdPresentationPolicy.updateListAdInterval(1)
            assertEquals(5, AdPresentationPolicy.listAdInterval)
        } finally {
            observer.stop()
            observer.clear()
            AdPresentationPolicy.updateListAdInterval(previous)
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        }
    }

    @Test fun cooldownUpdatesWithoutResettingActionsOrShownState() {
        var now = 0L
        var cooldown = 300_000L
        val gate = InterstitialGate(nowMillis = { now }, cooldownProvider = { cooldown })
        repeat(8) { assertFalse(gate.recordActionAndCheck()) }
        now = 300_000L
        cooldown = 600_000L
        assertFalse(gate.recordActionAndCheck())
        cooldown = 300_000L
        assertTrue(gate.recordActionAndCheck())
        gate.recordShown()
        repeat(8) { assertFalse(gate.recordActionAndCheck()) }
        now = 600_000L
        cooldown = 600_000L
        assertFalse(gate.recordActionAndCheck())
        now = 900_000L
        assertTrue(gate.recordActionAndCheck())
        gate.recordShown()
        now = 10_000_000L
        repeat(20) { assertFalse(gate.recordActionAndCheck()) }
    }
}
