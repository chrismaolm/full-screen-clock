package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.MicroAnimKind
import com.example.domain.model.WeatherType
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Decoupled lightweight micro-animation layer strictly positioned BELOW the main clock digits.
 *
 * Accepts [weatherType], [clockTheme], [isCharging], and [seed].
 * Independently rotates randomly across 5 subtle styles every 30 seconds or whenever
 * waking / reconnecting power ([seed] changes), cross-fading smoothly (600ms).
 * Throttles to ~30fps in [isAmbientMode] / [isLowPower].
 */
@Composable
fun ClockBottomMicroAnim(
    weatherType: WeatherType,
    clockTheme: ClockDisplayStyle,
    isCharging: Boolean,
    tintColor: Color,
    seed: Int = 0,
    isAmbientMode: Boolean = false,
    isLowPower: Boolean = false,
    modifier: Modifier = Modifier
) {
    var activeKind by remember(seed, weatherType) {
        mutableStateOf(MicroAnimKind.randomExcept(null))
    }

    LaunchedEffect(seed, weatherType) {
        while (true) {
            delay(30_000L)
            activeKind = MicroAnimKind.randomExcept(activeKind)
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    val throttle30fps = isAmbientMode || isLowPower
    LaunchedEffect(throttle30fps) {
        val startMs = withInfiniteAnimationFrameMillis { it }
        var lastTick = startMs
        while (true) {
            val now = withInfiniteAnimationFrameMillis { it }
            if (!throttle30fps || now - lastTick >= 33L) {
                timeSec = (now - startMs) / 1000f
                lastTick = now
            }
        }
    }

    val effectiveAlpha = if (isAmbientMode) 0.40f else 0.72f
    val paceMultiplier = when (clockTheme) {
        ClockDisplayStyle.ANALOG -> 0.85f
        ClockDisplayStyle.FLIP -> 1.08f
        else -> 1.0f
    }

    Box(
        modifier = modifier
            .width(124.dp)
            .height(22.dp)
    ) {
        Crossfade(
            targetState = activeKind,
            animationSpec = tween(durationMillis = 600),
            modifier = Modifier.fillMaxSize(),
            label = "clock_bottom_micro_anim"
        ) { kind ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val color = tintColor.copy(alpha = effectiveAlpha)
                val t = timeSec * paceMultiplier
                when (kind) {
                    MicroAnimKind.BREATHING_ORBS -> drawBreathingOrbs(t, color)
                    MicroAnimKind.MINI_TICK_DIAL -> drawMiniTickDial(t, color)
                    MicroAnimKind.CHARGE_RIPPLE -> drawChargeRipple(t, color, isCharging)
                    MicroAnimKind.STAR_TWINKLE -> drawStarTwinkle(t, color)
                    MicroAnimKind.HORIZON_WAVE -> drawHorizonWave(t, color)
                }
            }
        }
    }
}

private fun DrawScope.drawBreathingOrbs(t: Float, color: Color) {
    val cy = size.height * 0.5f
    val cx = size.width * 0.5f
    val spacing = size.width * 0.14f
    for (i in -2..2) {
        val phase = sin(t * 2.1f - i * 0.55f) * 0.5f + 0.5f
        val r = (1.5f + phase * 2.0f) * density * 0.45f
        drawCircle(
            color = color.copy(alpha = color.alpha * (0.28f + 0.72f * phase)),
            radius = r,
            center = Offset(cx + i * spacing, cy)
        )
    }
}

private fun DrawScope.drawMiniTickDial(t: Float, color: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.height * 0.40f
    drawCircle(color.copy(alpha = color.alpha * 0.34f), r, Offset(cx, cy), style = Stroke(1.1f))
    val angle = (t * (PI / 3.0) - PI / 2.0).toFloat()
    drawLine(
        color = color,
        start = Offset(cx, cy),
        end = Offset(cx + cos(angle) * r * 0.78f, cy + sin(angle) * r * 0.78f),
        strokeWidth = 1.4f,
        cap = StrokeCap.Round
    )
    drawCircle(color, 1.8f, Offset(cx, cy))
}

private fun DrawScope.drawChargeRipple(t: Float, color: Color, isCharging: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val speed = if (isCharging) 0.85f else 0.45f
    for (k in 0 until 2) {
        val age = (t * speed + k * 0.5f) % 1f
        val rx = 6f + age * (size.width * 0.34f)
        val ry = 2.4f + age * (size.height * 0.30f)
        drawOval(
            color = color.copy(alpha = (1f - age) * color.alpha * 0.70f),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(1.1f)
        )
    }
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - 2.5f, cy - 2.5f),
        size = Size(5f, 5f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )
}

private fun DrawScope.drawStarTwinkle(t: Float, color: Color) {
    val positions = listOf(0.24f to 0.56f, 0.40f to 0.38f, 0.50f to 0.54f, 0.62f to 0.42f, 0.76f to 0.56f)
    positions.forEachIndexed { idx, (fx, fy) ->
        val twinkle = sin(t * (2.2f + idx * 0.3f) + idx * 1.4f) * 0.5f + 0.5f
        val rad = (2.0f + twinkle * 3.6f) * density * 0.42f
        val c = Offset(size.width * fx, size.height * fy)
        val inner = rad * 0.28f
        val p = Path().apply {
            moveTo(c.x, c.y - rad)
            lineTo(c.x + inner, c.y - inner)
            lineTo(c.x + rad, c.y)
            lineTo(c.x + inner, c.y + inner)
            lineTo(c.x, c.y + rad)
            lineTo(c.x - inner, c.y + inner)
            lineTo(c.x - rad, c.y)
            lineTo(c.x - inner, c.y - inner)
            close()
        }
        drawPath(p, color.copy(alpha = color.alpha * (0.28f + 0.72f * twinkle)))
    }
}

private fun DrawScope.drawHorizonWave(t: Float, color: Color) {
    val path = Path()
    val midY = size.height * 0.5f
    val amp = size.height * 0.20f
    val startX = size.width * 0.14f
    val endX = size.width * 0.86f
    val steps = 28
    for (i in 0..steps) {
        val f = i.toFloat() / steps
        val x = startX + (endX - startX) * f
        val envelope = sin(f * PI.toFloat())
        val y = midY + sin(f * 3f * PI.toFloat() + t * 2.4f) * amp * envelope
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color.copy(alpha = color.alpha * 0.70f), style = Stroke(width = 1.4f, cap = StrokeCap.Round))
}
