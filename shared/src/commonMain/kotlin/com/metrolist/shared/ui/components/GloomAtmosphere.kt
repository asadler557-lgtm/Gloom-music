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
import androidx.compose.ui.graphics.lerp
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
            8_000,
            running = motionEnabled,
            ignoreContentObscured = player,
            minimumInterval = 50.milliseconds,
        )
    val accent = MaterialTheme.colorScheme.primary
    val starlight = lerp(accent, Color.White, 0.55f)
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
        for (index in 0 until 64) {
            val x = ((index * 73 + 19) % 101) / 100f * size.width
            val y = ((index * 47 + 13) % 103) / 102f * size.height
            val cycles = if (index % 3 == 0) 2f else 1f
            val twinkle = 0.5f + 0.5f * sin((phase.value * cycles * 2f * PI + index * 1.7).toFloat())
            val alpha = 0.25f + twinkle * 0.6f
            val brightStar = index % 5 == 0
            val radius = if (brightStar) 1.8.dp.toPx() else 1.1.dp.toPx()
            val center = Offset(x, y)
            if (brightStar) {
                drawCircle(accent.copy(alpha = alpha * 0.15f), 4.5.dp.toPx(), center)
            }
            drawCircle(starlight.copy(alpha = alpha), radius, center)
            if (brightStar) {
                val length = (3.5f + twinkle * 1.5f).dp.toPx()
                drawLine(starlight.copy(alpha = alpha * 0.7f), Offset(x - length, y), Offset(x + length, y), 0.8.dp.toPx())
                drawLine(starlight.copy(alpha = alpha * 0.7f), Offset(x, y - length), Offset(x, y + length), 0.8.dp.toPx())
            }
        }
    }
}
