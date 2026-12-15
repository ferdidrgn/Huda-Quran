package org.ferdidrgn.hudaquran.ads

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.ferdidrgn.hudaquran.ui.navigation.Screen
import org.ferdidrgn.hudaquran.domain.model.SectionKind

class AdBreakPolicyTest {
    @Test fun openingOrChangingAVerseDoesNotInterruptReading() {
        assertFalse(isNaturalAdBreak(null, Screen.SurahDetail(1)))
        assertFalse(isNaturalAdBreak(Screen.SurahList, Screen.SurahDetail(1)))
        assertFalse(isNaturalAdBreak(Screen.SurahDetail(1), Screen.SurahDetail(2)))
        assertFalse(isNaturalAdBreak(Screen.Home, Screen.LanguagePicker))
    }
    @Test fun returningToBrowseAfterReadingIsEligible() {
        assertTrue(isNaturalAdBreak(Screen.SurahDetail(1), Screen.SurahList))
        assertTrue(isNaturalAdBreak(Screen.SurahDetail(1), Screen.Home))
        assertTrue(isNaturalAdBreak(Screen.SectionDetail(SectionKind.JUZ, 1), Screen.SectionList(SectionKind.JUZ)))
    }
    @Test fun openingStudyOrSettingsDuringReadingIsNotABreak() {
        assertFalse(isNaturalAdBreak(Screen.SurahDetail(1), Screen.Settings))
        assertFalse(isNaturalAdBreak(Screen.SurahDetail(1), Screen.ReciterPicker))
    }
}
