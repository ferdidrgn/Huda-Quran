package org.ferdidrgn.hudaquran.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.ferdidrgn.hudaquran.di.AppContainer
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Subtle "I felt that" feedback: shrinks the element to [pressedScale] while [interactionSource]
 * reports a press. Share the same source with the element's `clickable`.
 */
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.96f): Modifier {
    val reducedMotion by AppContainer.preferences.reducedMotion.collectAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale.coerceIn(0.85f, 1f) else 1f,
        animationSpec = tween(120),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = if (reducedMotion) 1f else scale
        scaleY = if (reducedMotion) 1f else scale
    }
}
