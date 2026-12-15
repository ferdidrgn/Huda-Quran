package org.ferdidrgn.hudaquran.ui.localization

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.ferdidrgn.hudaquran.data.local.AppLanguage

class StringsTest {

    @Test
    fun everySupportedLanguageBuildsACompleteBundle() {
        AppLanguage.entries.forEach { language ->
            val strings = stringsFor(language)

            assertFalse(strings.revelationPeriodHint.isBlank(), "Missing revelation period for $language")
            assertFalse(strings.revelationContextHint.isBlank(), "Missing revelation context for $language")
            assertFalse(strings.adPrivacyOptionsTitle.isBlank(), "Missing ad privacy title for $language")
            assertFalse(strings.adPrivacyOptionsHint.isBlank(), "Missing ad privacy hint for $language")
            assertFalse(strings.studyContextTitle.isBlank(), "Missing studyContextTitle for $language")
            assertFalse(strings.studySourceDetails.isBlank(), "Missing studySourceDetails for $language")
            assertFalse(strings.studyHideSourceDetails.isBlank(), "Missing studyHideSourceDetails for $language")
            assertFalse(strings.studySourceLabel.isBlank(), "Missing studySourceLabel for $language")
            assertFalse(strings.studyAuthorLabel.isBlank(), "Missing studyAuthorLabel for $language")
            assertFalse(strings.studyLicenseLabel.isBlank(), "Missing studyLicenseLabel for $language")
            assertFalse(strings.studyProviderFallback.isBlank(), "Missing studyProviderFallback for $language")
            assertFalse(strings.studyLicenseUnavailable.isBlank(), "Missing studyLicenseUnavailable for $language")
            assertFalse(strings.studyMealUnavailable.isBlank(), "Missing studyMealUnavailable for $language")
            assertFalse(strings.navHome.isBlank(), "Missing navHome for $language")
            assertFalse(strings.search.isBlank(), "Missing search for $language")
            assertFalse(strings.offlineContentTitle.isBlank(), "Missing offline title for $language")
            assertFalse(strings.shareImageFailed.isBlank(), "Missing share error for $language")
        }
    }

    @Test
    fun publicPropertiesAndDefaultsRemainStable() {
        val turkish = stringsFor(AppLanguage.TURKISH)

        assertEquals("Ana Sayfa", turkish.navHome)
        assertEquals("Bugün", turkish.todayTitle)
        assertEquals("Çevrim dışı içerik", turkish.offlineContentTitle)
        assertEquals("Pusula sensörü bulunamadı", turkish.qiblaSensorNoSensor)
        assertTrue(turkish.offlineProgressTemplate.contains("{done}"))
    }
}
