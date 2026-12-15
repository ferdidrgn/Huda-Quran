package org.ferdidrgn.hudaquran.ads

import kotlin.time.TimeSource
import org.ferdidrgn.hudaquran.operations.OperationalConfigStore

/** Checking eligibility never consumes a display: only the SDK show callback commits it. */
internal class InterstitialGate(
    private val nowMillis: () -> Long,
    private val actionsThreshold: Int = 8,
    private val cooldownMillis: Long = 300_000L,
    private val sessionLimit: Int = 2,
    private val cooldownProvider: () -> Long = { cooldownMillis },
) {
    private val startedAt = nowMillis()
    private var actions = 0
    private var lastShownAt = startedAt
    private var displays = 0

    fun recordActionAndCheck(): Boolean {
        actions = (actions + 1).coerceAtMost(actionsThreshold)
        return displays < sessionLimit && actions >= actionsThreshold &&
            nowMillis() - lastShownAt >= cooldownProvider()
    }

    fun recordShown() {
        actions = 0
        lastShownAt = nowMillis()
        displays++
    }
}

object AdGate {
    private val sessionStart = TimeSource.Monotonic.markNow()
    private val gate = InterstitialGate(
        nowMillis = { sessionStart.elapsedNow().inWholeMilliseconds },
        cooldownProvider = { OperationalConfigStore.state.value.interstitialCooldownMillis },
    )
    fun recordActionAndCheck(): Boolean =
        OperationalConfigStore.state.value.let { it.adsEnabled && !it.maintenanceEnabled } && gate.recordActionAndCheck()
    fun recordShown() = gate.recordShown()
}
