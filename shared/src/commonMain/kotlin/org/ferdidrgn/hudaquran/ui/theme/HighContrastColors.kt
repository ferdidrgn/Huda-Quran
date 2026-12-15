package org.ferdidrgn.hudaquran.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Ratios here concern opaque theme roles, not screen-specific translucent text or imagery. */
internal fun contrastRatio(foreground: Color, background: Color): Float {
    val a = foreground.luminance()
    val b = background.luminance()
    return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
}

/** Keep the palette's hue where possible, moving only as far as the requested contrast needs. */
private fun strongerForeground(original: Color, background: Color, minimum: Float): Color {
    val opaque = original.copy(alpha = 1f)
    if (contrastRatio(opaque, background) >= minimum) return opaque
    val end = if (contrastRatio(Color.Black, background) > contrastRatio(Color.White, background)) Color.Black else Color.White
    if (contrastRatio(end, background) < minimum) return end
    var low = 0f
    var high = 1f
    repeat(20) {
        val mid = (low + high) / 2f
        if (contrastRatio(lerp(opaque, end, mid), background) >= minimum) high = mid else low = mid
    }
    return lerp(opaque, end, high)
}

/** Preserve surfaces and brand accents; strengthen text, icon and boundary roles when opted in. */
internal fun applyHighContrast(colors: ColorScheme, enabled: Boolean): ColorScheme {
    if (!enabled) return colors
    return colors.copy(
        onBackground = strongerForeground(colors.onBackground, colors.background, 7f),
        onSurface = strongerForeground(colors.onSurface, colors.surface, 7f),
        onSurfaceVariant = strongerForeground(colors.onSurfaceVariant, colors.surfaceVariant, 7f),
        onPrimary = strongerForeground(colors.onPrimary, colors.primary, 7f),
        onPrimaryContainer = strongerForeground(colors.onPrimaryContainer, colors.primaryContainer, 7f),
        onSecondary = strongerForeground(colors.onSecondary, colors.secondary, 7f),
        onSecondaryContainer = strongerForeground(colors.onSecondaryContainer, colors.secondaryContainer, 7f),
        onTertiary = strongerForeground(colors.onTertiary, colors.tertiary, 7f),
        onTertiaryContainer = strongerForeground(colors.onTertiaryContainer, colors.tertiaryContainer, 7f),
        onError = strongerForeground(colors.onError, colors.error, 7f),
        onErrorContainer = strongerForeground(colors.onErrorContainer, colors.errorContainer, 7f),
        outline = strongerForeground(colors.outline, colors.surface, 3f),
        outlineVariant = strongerForeground(colors.outlineVariant, colors.surface, 3f),
    )
}
