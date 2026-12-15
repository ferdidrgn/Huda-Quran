package org.ferdidrgn.hudaquran.operations

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OperationalConfigTest {
    @Test fun absentRemoteFieldsKeepSafeDefaults() {
        val config = OperationalConfig.fromRemoteValues(emptyMap())
        assertTrue(config.adsEnabled)
        assertFalse(config.maintenanceEnabled)
        assertEquals(10, config.listAdInterval)
        assertEquals(300_000L, config.interstitialCooldownMillis)
        assertFalse(config.requiresUpdate(425))
    }
    @Test fun validRemoteSwitchesAndUpdateBoundaryAreApplied() {
        val config = OperationalConfig.fromRemoteValues(mapOf(
            "ads_enabled" to "false", "list_ad_interval" to "5",
            "interstitial_cooldown_seconds" to "600", "maintenance_enabled" to "true",
            "minimum_supported_version_code" to "425",
        ))
        assertFalse(config.adsEnabled)
        assertTrue(config.maintenanceEnabled)
        assertEquals(5, config.listAdInterval)
        assertEquals(600_000L, config.interstitialCooldownMillis)
        assertTrue(config.requiresUpdate(424))
        assertFalse(config.requiresUpdate(425))
        assertFalse(config.requiresUpdate(426))
    }
    @Test fun malformedFieldsPreserveLastValidConfiguration() {
        val previous = OperationalConfig.fromRemoteValues(mapOf("ads_enabled" to "false", "list_ad_interval" to "5", "interstitial_cooldown_seconds" to "600", "maintenance_enabled" to "true", "minimum_supported_version_code" to "425"))
        val config = OperationalConfig.fromRemoteValues(mapOf("ads_enabled" to "yes", "list_ad_interval" to "7", "interstitial_cooldown_seconds" to "-1", "maintenance_enabled" to "1", "minimum_supported_version_code" to "999999999999999999999"), previous)
        assertFalse(config.adsEnabled)
        assertEquals(5, config.listAdInterval)
        assertEquals(600L, config.interstitialCooldownSeconds)
        assertTrue(config.maintenanceEnabled)
        assertEquals(425L, config.minimumSupportedVersionCode)
    }
    @Test fun remoteCannotReduceCooldownBelowFiveMinutesOrOverflowMillis() {
        for (value in listOf("0", "299", "86401", Long.MAX_VALUE.toString())) {
            assertEquals(300L, OperationalConfig.fromRemoteValues(mapOf("interstitial_cooldown_seconds" to value)).interstitialCooldownSeconds)
        }
        assertEquals(86_400_000L, OperationalConfig.fromRemoteValues(mapOf("interstitial_cooldown_seconds" to "86400")).interstitialCooldownMillis)
    }
    @Test fun unsupportedIntervalsAndInvalidVersionCodesAreRejected() {
        for (value in listOf("-5", "0", "6", "11", "5.0", "five")) {
            assertEquals(10, OperationalConfig.fromRemoteValues(mapOf("list_ad_interval" to value)).listAdInterval)
        }
        for (value in listOf("-1", "2100000001", "NaN")) {
            assertEquals(0L, OperationalConfig.fromRemoteValues(mapOf("minimum_supported_version_code" to value)).minimumSupportedVersionCode)
        }
    }
}
