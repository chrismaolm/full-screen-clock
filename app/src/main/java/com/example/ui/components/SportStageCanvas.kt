package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.domain.model.SportPalette
import com.example.domain.model.SportType

/**
 * Decoupled curve-first athletic animation stage.
 * Accepts ONLY [sportType] (`basketball | soccer | boxing | racing`), [variant] (0 or 1),
 * and [reducedMotion] (plus optional night [isAmbientMode]). Never reads weather/temp/wind fields.
 *
 * Uses 500ms Crossfade on sport/variant transitions and throttles to ~30fps when [reducedMotion].
 */
@Composable
fun SportStageCanvas(
    sportType: SportType,
    variant: Int,
    reducedMotion: Boolean = false,
    isAmbientMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    val throttle30fps = reducedMotion || isAmbientMode

    LaunchedEffect(throttle30fps) {
        val startMs = withInfiniteAnimationFrameMillis { it }
        var lastTickMs = startMs
        while (true) {
            val nowMs = withInfiniteAnimationFrameMillis { it }
            if (!throttle30fps || nowMs - lastTickMs >= 32L) {
                timeSec = (nowMs - startMs) / 1000f
                lastTickMs = nowMs
            }
        }
    }

    Box(modifier = modifier) {
        Crossfade(
            targetState = sportType to (variant % 2),
            animationSpec = tween(durationMillis = 500),
            modifier = Modifier.fillMaxSize(),
            label = "sport_stage_crossfade"
        ) { (activeSport, activeVariant) ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val horizonY = (size.height - 2f).coerceAtLeast(1f)
                val unitH = (size.height * 0.31f).coerceIn(28f * density, 46f * density)

                // Ultra-thin soft horizon glow line touching the screen bottom edge
                val lineColor = SportPalette.adapt(SportPalette.OatWhite, isAmbientMode, 0.24f)
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, lineColor, Color.Transparent)
                    ),
                    start = Offset(0f, horizonY),
                    end = Offset(size.width, horizonY),
                    strokeWidth = 1.4f
                )

                drawSportScenario(
                    sportType = activeSport,
                    variant = activeVariant,
                    t = timeSec,
                    horizonY = horizonY,
                    unitH = unitH,
                    isAmbient = isAmbientMode
                )

                // Soft top/left/right feathered vignette blending aerial stage into clock backdrop
                val featherW = size.width * 0.08f
                val bgTint = Color(0xFF0A121C).copy(alpha = if (isAmbientMode) 0.48f else 0.24f)
                drawRect(
                    brush = Brush.verticalGradient(listOf(bgTint, Color.Transparent), 0f, size.height * 0.24f),
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height * 0.24f)
                )
                drawRect(
                    brush = Brush.horizontalGradient(listOf(bgTint, Color.Transparent), 0f, featherW),
                    topLeft = Offset.Zero,
                    size = Size(featherW, size.height)
                )
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, bgTint), size.width - featherW, size.width),
                    topLeft = Offset(size.width - featherW, 0f),
                    size = Size(featherW, size.height)
                )
            }
        }
    }
}
