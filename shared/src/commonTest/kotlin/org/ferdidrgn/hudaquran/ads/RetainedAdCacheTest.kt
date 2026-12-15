package org.ferdidrgn.hudaquran.ads

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RetainedAdCacheTest {
    @Test fun overflowNeverDestroysAVisibleAd() {
        val destroyed = mutableListOf<Int>()
        val cache = RetainedAdCache<Int>(1, { true }, { destroyed.add(it) })
        val firstOwner = Any()
        val secondOwner = Any()
        cache.put("first", firstOwner, 1)
        cache.put("second", secondOwner, 2)
        assertEquals(emptyList(), destroyed)
        cache.release(firstOwner)
        assertEquals(listOf(1), destroyed)
        cache.release(secondOwner)
        assertEquals(2, cache.acquire("second", Any()))
    }

    @Test fun sameSlotNeverSharesOneSdkObjectAcrossVisibleViews() {
        val cache = RetainedAdCache<Int>(12, { true }, {})
        val owner = Any()
        cache.put("slot", owner, 1)
        assertNull(cache.acquire("slot", Any()))
        cache.release(owner)
        assertEquals(1, cache.acquire("slot", Any()))
    }

    @Test fun invalidationDefersVisibleDestructionUntilViewRelease() {
        val destroyed = mutableListOf<Int>()
        val cache = RetainedAdCache<Int>(12, { true }, { destroyed.add(it) })
        val owner = Any()
        cache.put("slot", owner, 1)
        cache.invalidate()
        assertEquals(emptyList(), destroyed)
        assertNull(cache.acquire("slot", Any()))
        cache.release(owner)
        assertEquals(listOf(1), destroyed)
        cache.release(owner)
        assertEquals(listOf(1), destroyed)
    }

    @Test fun staleIdleAdIsDestroyedAndCannotBeReacquired() {
        var fresh = true
        val destroyed = mutableListOf<Int>()
        val cache = RetainedAdCache<Int>(12, { fresh }, { destroyed.add(it) })
        val owner = Any()
        cache.put("slot", owner, 1)
        fresh = false
        assertEquals(emptyList(), destroyed)
        cache.release(owner)
        assertEquals(listOf(1), destroyed)
        assertNull(cache.acquire("slot", Any()))
    }
}
