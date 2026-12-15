package org.ferdidrgn.hudaquran.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Wallpaper palette in system mode; platforms without dynamic color keep the brand palette. */
@Composable
internal actual fun platformDynamicColorScheme(dark: Boolean, fallback: ColorScheme): ColorScheme = fallback
