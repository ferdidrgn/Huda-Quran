package org.ferdidrgn.hudaquran.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp

/**
 * A restrained illuminated-manuscript border. Paths are cached by size and the reveal is read
 * only while drawing, so the hero's text and actions never recompose on animation frames.
 * The existing screen entrance clock keeps this from replaying when a lazy item is recycled.
 */
@Composable
fun IlluminatedHeroBackdrop(
    color: Color,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
) {
    val entrance = LocalScreenEntranceStart.current
    val revealOnEntry = remember(entrance) {
        entrance != null && entrance.elapsedNow().inWholeMilliseconds < 700L
    }
    val progress = remember { Animatable(if (revealOnEntry && !reducedMotion) 0f else 1f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion || !revealOnEntry) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(1f, tween(850, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)))
        }
    }
    Canvas(modifier.drawWithCache {
        val inset = 12.dp.toPx()
        val notch = 12.dp.toPx()
        val top = Path().apply {
            moveTo(inset, inset + notch)
            lineTo(inset, inset)
            lineTo(size.width * 0.42f - notch, inset)
            lineTo(size.width * 0.42f, inset + notch / 2f)
            lineTo(size.width * 0.42f + notch, inset)
            lineTo(size.width - inset, inset)
            lineTo(size.width - inset, inset + notch)
        }
        val bottom = Path().apply {
            moveTo(inset, size.height - inset - notch)
            lineTo(inset, size.height - inset)
            lineTo(size.width - inset, size.height - inset)
            lineTo(size.width - inset, size.height - inset - notch)
        }
        val stroke = Stroke(1.dp.toPx())
        val sealCenter = Offset(size.width * 0.42f, inset + notch / 2f)
        val seal = eightPointStarPath(sealCenter, 3.dp.toPx(), 1.4.dp.toPx(), 0f)
        onDrawBehind {
            clipRect(right = size.width * progress.value) {
                drawPath(top, color.copy(alpha = color.alpha * 0.26f), style = stroke)
                drawPath(bottom, color.copy(alpha = color.alpha * 0.14f), style = stroke)
                drawPath(seal, color.copy(alpha = color.alpha * 0.5f))
            }
        }
    }) {}
}