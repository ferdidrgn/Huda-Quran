package org.ferdidrgn.hudaquran.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun platformDynamicColorScheme(dark: Boolean, fallback: ColorScheme): ColorScheme {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return fallback
    val context = LocalContext.current
    return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
