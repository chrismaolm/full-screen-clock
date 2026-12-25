package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.BatteryState
import com.example.domain.model.ClockSettings
import com.example.domain.model.SportScenario
import com.example.domain.model.WeatherPalettes
import com.example.domain.model.WeatherScenario
import com.example.domain.model.WeatherType
import com.example.ui.theme.InterFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private sealed interface ActiveStageEntry {
    data object Weather : ActiveStageEntry
    data class Sport(val scenario: SportScenario) : ActiveStageEntry
}

/**
 * Smoothly animated sky/night gradient backdrop synchronized with the active stage weather
 * and ambient brightness state (600ms crossfade).
 */
@Composable
fun WeatherAtmosphericBackdrop(
    settings: ClockSettings,
    weatherType: WeatherType,
    isAmbientMode: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = remember(weatherType, isAmbientMode) {
        WeatherPalettes.forType(weatherType, isAmbientMode)
    }
    val topColor by animateColorAsState(
        targetValue = palette.skyTop,
        animationSpec = tween(durationMillis = 600),
        label = "sky_top"
    )
    val bottomColor by animateColorAsState(
        targetValue = palette.skyBottom,
        animationSpec = tween(durationMillis = 600),
        label = "sky_bottom"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (settings.backgroundStyle == BackgroundStyle.OLED_BLACK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(topColor, bottomColor)
                        )
                    )
            )
        } else {
            ClockBackgroundLayer(settings = settings)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                topColor.copy(alpha = 0.22f),
                                bottomColor.copy(alpha = 0.42f)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Decoupled immersive charging clock layout:
 * - Minimized battery readout (`84% ⚡`) tucked tightly at top edge
 * - `ClockThemeRenderer` (4 tappable themes, 600ms crossfade, strictly centered, optical colon)
 * - `ClockBottomMicroAnim` strictly below clock digits with clear breathing gap above stage
 * - Full-bleed edge-to-edge feathered `WeatherStageCanvas` (~34% height) flush at bottom & sides
 * - Zero date/weekday/status clutter and zero bottom swipe drawer
 */
@Composable
fun ChargingClockLayout(
    settings: ClockSettings,
    battery: BatteryState,
    weatherType: WeatherType,
    shiftOffset: PixelShiftOffset,
    isAmbientMode: Boolean,
    isLowPower: Boolean,
    stageRotationSeed: Int,
    microAnimSeed: Int,
    onCycleClockTheme: () -> Unit,
    onScenarioChanged: ((WeatherScenario) -> Unit)? = null,
    onStageLabelChanged: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayMs = 1000L - (nowMillis % 1000L)
            delay(delayMs.coerceIn(250L, 1000L))
        }
    }

    // Unified stage rotation pool: 20 weather micro-landscape scripts + 8 curve-first sports scripts.
    // Start with a random sports scenario so the newly added athletic library showcases immediately,
    // then rotate every 18-24s with balanced probability across sports and weather.
    var activeStage by remember {
        mutableStateOf<ActiveStageEntry>(
            ActiveStageEntry.Sport(SportScenario.entries.random())
        )
    }
    var weatherSeed by remember { mutableIntStateOf(stageRotationSeed) }

    LaunchedEffect(activeStage) {
        when (val entry = activeStage) {
            is ActiveStageEntry.Sport ->
                onStageLabelChanged?.invoke("${entry.scenario.sportType.label} · ${entry.scenario.title}")
            ActiveStageEntry.Weather -> Unit
        }
    }

    fun advanceStage() {
        val currentSport = (activeStage as? ActiveStageEntry.Sport)?.scenario
        val showSport = Random.nextBoolean()
        if (showSport) {
            val candidates = SportScenario.entries.filter { it != currentSport }
            activeStage = ActiveStageEntry.Sport(candidates.random())
        } else {
            weatherSeed++
            activeStage = ActiveStageEntry.Weather
        }
    }

    LaunchedEffect(stageRotationSeed) {
        if (stageRotationSeed > 0) {
            advanceStage()
        }
    }

    LaunchedEffect(settings.weatherStageEnabled, activeStage, stageRotationSeed) {
        if (!settings.weatherStageEnabled) return@LaunchedEffect
        val dwellMs = Random.nextLong(18_000L, 24_001L)
        delay(dwellMs)
        advanceStage()
    }

    val dateObj = remember(nowMillis) { Date(nowMillis) }
    val hourPattern = if (settings.use24Hour) "HH" else "hh"
    val hourText = remember(dateObj, hourPattern) {
        SimpleDateFormat(hourPattern, Locale.getDefault()).format(dateObj)
    }
    val minuteText = remember(dateObj) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateObj)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "charging_clock_pulse")
    val colonAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (settings.breathingColon) 0.28f else 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colon_alpha"
    )
    val driftAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (settings.luminanceDriftEnabled) 0.88f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_alpha"
    )

    val palette = remember(weatherType, isAmbientMode) {
        WeatherPalettes.forType(weatherType, isAmbientMode)
    }
    val clockColor = if (isAmbientMode) {
        settings.clockTint.color.copy(alpha = 0.72f)
    } else {
        settings.clockTint.color
    }
    val minimalBatteryColor = if (isAmbientMode) {
        Color(0xFF707580).copy(alpha = 0.30f)
    } else {
        clockColor.copy(alpha = 0.40f)
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isLandscape = maxWidth > maxHeight
        val stageHeight = if (settings.weatherStageEnabled) maxHeight * 0.34f else 0.dp
        val clockDownShift = maxHeight * 0.10f

        // Full-bleed edge-to-edge stage flush directly against bottom & side screen edges
        if (settings.weatherStageEnabled) {
            Crossfade(
                targetState = activeStage,
                animationSpec = tween(durationMillis = 600),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(stageHeight),
                label = "unified_stage_crossfade"
            ) { entry ->
                when (entry) {
                    ActiveStageEntry.Weather -> {
                        WeatherStageCanvas(
                            weatherType = weatherType,
                            isLowPower = isLowPower,
                            isAmbientMode = isAmbientMode,
                            randomizeAllScenarios = true,
                            rotationSeed = weatherSeed,
                            onScenarioChanged = { scenario ->
                                onScenarioChanged?.invoke(scenario)
                                onStageLabelChanged?.invoke(scenario.title)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    is ActiveStageEntry.Sport -> {
                        // Strictly decoupled: only sportType, variant, reducedMotion, and night ambient flag
                        SportStageCanvas(
                            sportType = entry.scenario.sportType,
                            variant = entry.scenario.variant,
                            reducedMotion = isLowPower,
                            isAmbientMode = isAmbientMode,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Upper zone: minimized top battery + clock shifted down 10% + ClockBottomMicroAnim strictly below
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = stageHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (settings.showBattery) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${battery.percent}%",
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp,
                            letterSpacing = 0.4.sp,
                            color = minimalBatteryColor,
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1
                    )
                    if (battery.isCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.status_charging),
                            tint = minimalBatteryColor,
                            modifier = Modifier.size(10.5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(clockDownShift))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ClockThemeRenderer(
                    clockTheme = settings.displayStyle,
                    clockFont = settings.clockFont,
                    hourText = hourText,
                    minuteText = minuteText,
                    nowMillis = nowMillis,
                    primaryColor = clockColor,
                    accentColor = palette.accent,
                    secondaryAccentColor = palette.silhouetteSoft,
                    colonAlpha = colonAlpha,
                    driftAlpha = driftAlpha,
                    pixelShiftEnabled = settings.pixelShiftEnabled,
                    shiftOffset = shiftOffset,
                    isAmbientMode = isAmbientMode,
                    onCycleTheme = onCycleClockTheme,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                // Independent micro-animation strictly positioned below the main clock digits
                Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 8.dp))
                ClockBottomMicroAnim(
                    weatherType = weatherType,
                    clockTheme = settings.displayStyle,
                    isCharging = battery.isCharging,
                    tintColor = palette.accent,
                    seed = microAnimSeed,
                    isAmbientMode = isAmbientMode,
                    isLowPower = isLowPower
                )
                Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
            }
        }
    }
}
