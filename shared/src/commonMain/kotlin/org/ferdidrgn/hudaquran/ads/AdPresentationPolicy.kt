package org.ferdidrgn.hudaquran.ads

import androidx.compose.runtime.mutableIntStateOf
import org.ferdidrgn.hudaquran.operations.OperationalConfigStore

/** Presentation-only snapshot read by lazy-list content builders; the domain store stays pure. */
internal object AdPresentationPolicy {
    private val interval = mutableIntStateOf(OperationalConfigStore.state.value.listAdInterval)
    val listAdInterval: Int get() = interval.intValue

    fun updateListAdInterval(value: Int) {
        // Defense in depth for callers other than the validated Remote Config adapter.
        if (value == 5 || value == 10) interval.intValue = value
    }
}
