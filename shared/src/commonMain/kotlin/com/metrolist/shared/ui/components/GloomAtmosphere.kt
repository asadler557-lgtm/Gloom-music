package com.metrolist.shared.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.rememberReducedMotion
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

/** A quiet layer behind content; it never intercepts input. */
@Composable
fun GloomAtmosphere(
    modifier: Modifier = Modifier,
    player: Boolean = false,
) {
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f || Settings.shared.isPureBlackTheme()) return
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val motionEnabled = Settings.shared.animatedGradient && motionScale > 0f && !rememberReducedMotion()
    val phase =
        rememberDecorativeAnimationPhase(
            14_000,
            running = motionEnabled,
            ignoreContentObscured = player,
            minimumInterval = 50.milliseconds,
        )
    val accent = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val drift = sin((phase.value * 2f * PI).toFloat())
        val glow = accent.copy(alpha = 0.10f)
        drawRect(
            Brush.radialGradient(
                colors = listOf(glow, Color.Transparent),
                center = Offset(size.width * (0.78f + drift * 0.04f), size.height * 0.12f),
                radius = size.maxDimension * 0.8f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.055f), Color.Transparent),
                center = Offset(size.width * (0.08f - drift * 0.03f), size.height * 0.82f),
                radius = size.maxDimension * 0.65f,
            ),
        )
        for (index in 0 until 38) {
            val x = ((index * 73 + 19) % 101) / 100f * size.width
            val y = ((index * 47 + 13) % 103) / 102f * size.height
            val twinkle = (0.5f + 0.5f * sin((phase.value * 2f * PI + index * 1.7).toFloat()))
            val alpha = 0.12f + twinkle * 0.23f
            val radius = if (index % 9 == 0) 1.5.dp.toPx() else 0.7.dp.toPx()
            drawCircle(accent.copy(alpha = alpha), radius, Offset(x, y))
            if (index % 9 == 0) {
                val length = 4.dp.toPx()
                drawLine(accent.copy(alpha = alpha * 0.65f), Offset(x - length, y), Offset(x + length, y), 0.7.dp.toPx())
                drawLine(accent.copy(alpha = alpha * 0.65f), Offset(x, y - length), Offset(x, y + length), 0.7.dp.toPx())
            }
        }
    }
}
