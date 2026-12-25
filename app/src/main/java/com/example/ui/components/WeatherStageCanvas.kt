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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.domain.model.WeatherPalettes
import com.example.domain.model.WeatherScenario
import com.example.domain.model.WeatherType
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Decoupled 60fps Jetpack Compose Canvas micro-landscape stage (~34% screen height).
 *
 * - Supports either scoping to a specific [weatherType] or pulling randomly across ALL 20
 *   scenarios when [randomizeAllScenarios] is true (cross-fading 600ms every 18-25s).
 * - Naturally feathers its top & side edges into the sky/night backdrop gradient so there are
 *   never any hard borders or boxy cutoffs.
 * - Automatically throttles to ~30fps when [isLowPower] or [isAmbientMode] is enabled.
 */
@Composable
fun WeatherStageCanvas(
    weatherType: WeatherType,
    modifier: Modifier = Modifier,
    isLowPower: Boolean = false,
    isAmbientMode: Boolean = false,
    randomizeAllScenarios: Boolean = true,
    forcedScenario: WeatherScenario? = null,
    rotationSeed: Int = 0,
    onScenarioChanged: ((WeatherScenario) -> Unit)? = null
) {
    fun pickNext(exclude: WeatherScenario?): WeatherScenario {
        val pool = if (randomizeAllScenarios) {
            WeatherScenario.entries
        } else {
            WeatherScenario.forType(weatherType)
        }
        val filtered = if (exclude != null && pool.size > 1) pool.filter { it != exclude } else pool
        return filtered[Random.nextInt(filtered.size)]
    }

    var activeScenario by remember(weatherType, rotationSeed, randomizeAllScenarios) {
        mutableStateOf(
            forcedScenario ?: pickNext(null)
        )
    }

    LaunchedEffect(forcedScenario, weatherType, rotationSeed, randomizeAllScenarios) {
        if (forcedScenario != null) {
            activeScenario = forcedScenario
            onScenarioChanged?.invoke(forcedScenario)
            return@LaunchedEffect
        }
        onScenarioChanged?.invoke(activeScenario)
        while (true) {
            val dwellMs = Random.nextLong(18_000L, 25_001L)
            delay(dwellMs)
            activeScenario = pickNext(activeScenario)
            onScenarioChanged?.invoke(activeScenario)
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    val throttle30fps = isLowPower || isAmbientMode
    LaunchedEffect(throttle30fps) {
        val startMs = withInfiniteAnimationFrameMillis { it }
        var lastTickMs = startMs
        while (true) {
            val frameMs = withInfiniteAnimationFrameMillis { it }
            if (!throttle30fps || frameMs - lastTickMs >= 32L) {
                timeSec = (frameMs - startMs) / 1000f
                lastTickMs = frameMs
            }
        }
    }

    Box(modifier = modifier) {
        Crossfade(
            targetState = activeScenario,
            animationSpec = tween(durationMillis = 600),
            modifier = Modifier.fillMaxSize(),
            label = "weather_stage_scenario"
        ) { scenario ->
            val palette = remember(scenario.weatherType, isAmbientMode) {
                WeatherPalettes.forType(scenario.weatherType, isAmbientMode)
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val horizonY = (size.height - 2f).coerceAtLeast(1f)
                // Character height sits comfortably around ~28dp-42dp elastically
                val unitH = (size.height * 0.30f).coerceIn(28f * density, 44f * density)

                // Soft vertical sky veil dissolving seamlessly upward into the clock backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.skyBottom.copy(alpha = if (isAmbientMode) 0.14f else 0.26f),
                            palette.skyBottom.copy(alpha = if (isAmbientMode) 0.18f else 0.30f)
                        )
                    ),
                    size = size
                )

                // Delicate full-width horizon line & soft ground glow
                drawStageHorizon(horizonY = horizonY, palette = palette)

                // Scenario-specific procedural Canvas choreography spanning full edge-to-edge width
                when (scenario.weatherType) {
                    WeatherType.SUNNY, WeatherType.CLOUDY -> {
                        drawSunnyCloudyScenario(scenario, timeSec, horizonY, unitH, palette, isAmbientMode)
                    }
                    WeatherType.RAIN_SNOW, WeatherType.WINDY, WeatherType.STORM -> {
                        drawRainWindStormScenario(scenario, timeSec, horizonY, unitH, palette, isAmbientMode)
                    }
                }

                // Subtle feathered edge vignette blending sides gently into the sky/night backdrop
                val featherW = size.width * 0.08f
                val featherColor = palette.skyBottom.copy(alpha = if (isAmbientMode) 0.45f else 0.28f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(featherColor, Color.Transparent),
                        startX = 0f,
                        endX = featherW
                    ),
                    topLeft = Offset.Zero,
                    size = Size(featherW, size.height)
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, featherColor),
                        startX = size.width - featherW,
                        endX = size.width
                    ),
                    topLeft = Offset(size.width - featherW, 0f),
                    size = Size(featherW, size.height)
                )
            }
        }
    }
}
