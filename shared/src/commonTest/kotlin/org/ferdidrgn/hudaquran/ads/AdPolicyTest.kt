package org.ferdidrgn.hudaquran.ads

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class AdPolicyTest {
    @Test fun shortListsAndFinalRowsHaveNoAds() {
        for (total in 0..10) {
            assertTrue((0 until total).none { shouldInsertFeedAd(it, total) })
        }
        assertFalse(shouldInsertFeedAd(-1, 30))
        assertFalse(shouldInsertFeedAd(29, 30))
        assertFalse(shouldInsertFeedAd(30, 30))
    }

    @Test fun slotsCountOnlyCompleteContentGroups() {
        assertEquals(listOf(9), (0 until 11).filter { shouldInsertFeedAd(it, 11) })
        assertEquals(listOf(9, 19), (0 until 21).filter { shouldInsertFeedAd(it, 21) })
        assertEquals(listOf(4, 9), (0 until 11).filter { shouldInsertFeedAd(it, 11, 5) })
        assertEquals(listOf(9), (0 until 11).filter { shouldInsertFeedAd(it, 11, 1) })
    }


    @Test fun denseCatalogueUsesFiveOnlyAtModerateCounts() {
        assertEquals(10, feedAdInterval(10, denseContent = true))
        assertEquals(5, feedAdInterval(11, denseContent = true))
        assertEquals(5, feedAdInterval(29, denseContent = true))
        assertEquals(10, feedAdInterval(30, denseContent = true))
        assertEquals(10, feedAdInterval(20, denseContent = false))
        assertEquals(listOf(4, 9), (0 until 11).filter {
            shouldInsertFeedAd(it, 11, denseContent = true)
        })
        assertEquals(listOf(9), (0 until 11).filter {
            shouldInsertFeedAd(it, 11, requestedInterval = 10, denseContent = true)
        })
        for (total in 0..10) {
            assertTrue((0 until total).none { shouldInsertFeedAd(it, total, requestedInterval = 5, denseContent = true) })
        }
    }

    @Test fun unfilledOpportunityDoesNotConsumeCooldown() {
        var now = 0L
        val gate = InterstitialGate({ now })
        repeat(8) { assertFalse(gate.recordActionAndCheck()) }
        now = 300_000L
        assertTrue(gate.recordActionAndCheck())
        assertTrue(gate.recordActionAndCheck()) // No fill: eligibility is retained.
        gate.recordShown()
        repeat(8) { assertFalse(gate.recordActionAndCheck()) }
        now += 300_000L
        assertTrue(gate.recordActionAndCheck())
    }

    @Test fun sessionCapSurvivesFurtherActionsAndElapsedTime() {
        var now = 0L
        val gate = InterstitialGate({ now })
        repeat(2) {
            now += 300_000L
            repeat(7) { assertFalse(gate.recordActionAndCheck()) }
            assertTrue(gate.recordActionAndCheck())
            gate.recordShown()
        }
        now += 1_000_000L
        repeat(50) { assertFalse(gate.recordActionAndCheck()) }
    }
}
