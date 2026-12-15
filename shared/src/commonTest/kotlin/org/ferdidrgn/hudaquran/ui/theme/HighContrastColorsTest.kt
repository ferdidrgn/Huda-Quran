package org.ferdidrgn.hudaquran.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class HighContrastColorsTest {
    private val palettes get() = listOf(LightColors, DarkColors, SakuraColors)

    @Test fun disabledPreferencePreservesEveryExistingPalette() {
        palettes.forEach { assertSame(it, applyHighContrast(it, false)) }
    }

    @Test fun realReadingPalettesMeetTextTargetsWithoutChangingSurfaces() {
        palettes.forEach { base ->
            assertTrue(contrastRatio(base.onSurface, base.surface) >= 4.5f)
            assertTrue(contrastRatio(base.onBackground, base.background) >= 4.5f)
            val high = applyHighContrast(base, true)
            assertTrue(contrastRatio(high.onSurface, high.surface) >= 6.999f)
            assertTrue(contrastRatio(high.onBackground, high.background) >= 6.999f)
            assertTrue(contrastRatio(high.onSurfaceVariant, high.surfaceVariant) >= 6.999f)
            assertTrue(contrastRatio(high.outline, high.surface) >= 2.999f)
            assertTrue(contrastRatio(high.outlineVariant, high.surface) >= 2.999f)
            assertEquals(base.background, high.background)
            assertEquals(base.surface, high.surface)
            assertEquals(base.primary, high.primary)
        }
    }

    @Test fun dynamicMidtoneUsesTheStrongestAvailableTextInsteadOfPromisingImpossibleContrast() {
        val midtone = Color(0xFF777777)
        val high = applyHighContrast(lightColorScheme(surface = midtone, onSurface = midtone), true)
        val strongest = maxOf(contrastRatio(Color.Black, midtone), contrastRatio(Color.White, midtone))
        assertTrue(contrastRatio(high.onSurface, midtone) >= strongest - 0.001f)
    }
}
