package org.ferdidrgn.hudaquran.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** False on unsupported targets and until the platform completes its privacy/SDK checks. */
object AdAvailability {
    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds = _canRequestAds.asStateFlow()
    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired = _privacyOptionsRequired.asStateFlow()
    internal var privacyOptionsAction: () -> Unit = {}
    fun showPrivacyOptions() = privacyOptionsAction()
    internal fun update(canRequest: Boolean, privacyRequired: Boolean) {
        _canRequestAds.value = canRequest
        _privacyOptionsRequired.value = privacyRequired
    }
}

/**
 * Compact catalogues with 11–29 content rows can use five-row spacing. Long catalogues use
 * ten-row spacing to keep overall ad volume down. Reading/text-heavy lists keep ten by default.
 */
/** At most two native slots in a reading destination, after complete groups of ten verses. */
fun shouldInsertReadingAd(index: Int, total: Int): Boolean =
    shouldInsertFeedAd(index, total, requestedInterval = 10) && (index + 1) / 10 <= 2

fun feedAdInterval(total: Int, denseContent: Boolean = false): Int =
    if (denseContent && total in 11..29) 5 else 10

/** Content count excludes ad rows. Short lists and the final content boundary stay clear. */
fun shouldInsertFeedAd(
    index: Int,
    total: Int,
    requestedInterval: Int? = null,
    denseContent: Boolean = false,
): Boolean {
    val interval = when (requestedInterval) {
        null -> feedAdInterval(total, denseContent)
        5 -> 5
        else -> 10
    }
    return total > 10 && index >= 0 && index < total - 1 && (index + 1) % interval == 0
}
