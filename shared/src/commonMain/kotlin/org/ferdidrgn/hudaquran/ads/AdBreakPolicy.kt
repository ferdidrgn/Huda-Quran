package org.ferdidrgn.hudaquran.ads

import org.ferdidrgn.hudaquran.ui.navigation.Screen

/** Only returning from reading to a browse destination is eligible, never entry or verse changes. */
internal fun isNaturalAdBreak(previous: Screen?, current: Screen): Boolean = when (previous) {
    is Screen.SurahDetail -> current == Screen.SurahList || current == Screen.Home
    is Screen.SectionDetail -> current is Screen.SectionList || current == Screen.Home
    else -> false
}
