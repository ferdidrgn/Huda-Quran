package org.ferdidrgn.hudaquran.operations

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Public operational switches only. Remote Config must never hold server credentials. */
object OperationalConfigKeys {
    const val ADS_ENABLED = "ads_enabled"
    const val LIST_AD_INTERVAL = "list_ad_interval"
    const val INTERSTITIAL_COOLDOWN_SECONDS = "interstitial_cooldown_seconds"
    const val MAINTENANCE_ENABLED = "maintenance_enabled"
    const val MINIMUM_SUPPORTED_VERSION_CODE = "minimum_supported_version_code"
    val defaults: Map<String, Any> = mapOf(
        ADS_ENABLED to true,
        LIST_AD_INTERVAL to 10L,
        INTERSTITIAL_COOLDOWN_SECONDS to 300L,
        MAINTENANCE_ENABLED to false,
        MINIMUM_SUPPORTED_VERSION_CODE to 0L,
    )
}

/** Values enter through validation; malformed remote fields retain their last valid value. */
class OperationalConfig private constructor(
    val adsEnabled: Boolean,
    val listAdInterval: Int,
    val interstitialCooldownSeconds: Long,
    val maintenanceEnabled: Boolean,
    val minimumSupportedVersionCode: Long,
) {
    val interstitialCooldownMillis: Long get() = interstitialCooldownSeconds * 1_000L

    fun requiresUpdate(installedVersionCode: Long): Boolean =
        installedVersionCode >= 0L && installedVersionCode < minimumSupportedVersionCode

    companion object {
        val Default = OperationalConfig(true, 10, 300L, false, 0L)

        fun fromRemoteValues(values: Map<String, String>, fallback: OperationalConfig = Default): OperationalConfig {
            fun bool(key: String, previous: Boolean): Boolean = when (values[key]?.trim()?.lowercase()) {
                "true" -> true
                "false" -> false
                else -> previous
            }
            fun long(key: String, allowed: LongRange, previous: Long): Long =
                values[key]?.trim()?.toLongOrNull()?.takeIf { it in allowed } ?: previous
            val interval = values[OperationalConfigKeys.LIST_AD_INTERVAL]?.trim()?.toIntOrNull()
                ?.takeIf { it == 5 || it == 10 } ?: fallback.listAdInterval
            return OperationalConfig(
                adsEnabled = bool(OperationalConfigKeys.ADS_ENABLED, fallback.adsEnabled),
                listAdInterval = interval,
                interstitialCooldownSeconds = long(OperationalConfigKeys.INTERSTITIAL_COOLDOWN_SECONDS, 300L..86_400L, fallback.interstitialCooldownSeconds),
                maintenanceEnabled = bool(OperationalConfigKeys.MAINTENANCE_ENABLED, fallback.maintenanceEnabled),
                minimumSupportedVersionCode = long(OperationalConfigKeys.MINIMUM_SUPPORTED_VERSION_CODE, 0L..2_100_000_000L, fallback.minimumSupportedVersionCode),
            )
        }
    }
}

/** Shared snapshot; iOS/web keep defaults until a platform provider is explicitly integrated. */
object OperationalConfigStore {
    private val mutableState = MutableStateFlow(OperationalConfig.Default)
    val state = mutableState.asStateFlow()

    fun applyRemoteValues(values: Map<String, String>) {
        mutableState.value = OperationalConfig.fromRemoteValues(values, mutableState.value)
    }
}
