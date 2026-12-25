package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.BatteryState
import com.example.domain.model.ClockSettings
import com.example.domain.model.DefaultCityWeatherPresets
import com.example.domain.model.HomeSheet
import com.example.domain.model.ShiftMode
import com.example.domain.model.ShiftRange
import com.example.domain.model.WeatherPalettes
import com.example.domain.model.WeatherScenario
import com.example.ui.components.BackgroundPickerSheet
import com.example.ui.components.BrightnessControlSheet
import com.example.ui.components.BurnInProtectionSheet
import com.example.ui.components.ChargingClockLayout
import com.example.ui.components.FeedbackIconButton
import com.example.ui.components.WeatherAtmosphericBackdrop
import com.example.ui.components.rememberPixelShiftOffset
import com.example.ui.theme.AppShapes
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun ClockScreen(
    settings: ClockSettings,
    battery: BatteryState,
    onExitClock: () -> Unit,
    onCycleDisplayStyle: () -> Unit,
    onToggleForceLandscape: (Boolean) -> Unit,
    onUseSystemBrightnessChange: (Boolean) -> Unit,
    onScreenBrightnessChange: (Float) -> Unit,
    onSoftwareDimmerChange: (Float) -> Unit,
    onSelectBackground: (BackgroundStyle) -> Unit,
    onBgDimOverlayChange: (Float) -> Unit,
    onImportCustomPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onPixelShiftChange: (Boolean) -> Unit,
    onLuminanceDriftChange: (Boolean) -> Unit,
    onShiftRangeChange: (ShiftRange) -> Unit,
    onShiftModeChange: (ShiftMode) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = remember(context) { context.findActivity() }

    var controlsVisible by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var activeSheet by remember { mutableStateOf<HomeSheet>(HomeSheet.None) }
    var dragBrightnessIndicatorVisible by remember { mutableStateOf(false) }
    var dragBrightnessValue by remember { mutableFloatStateOf(settings.screenBrightness) }

    val city = remember(settings.selectedCityId) {
        DefaultCityWeatherPresets.firstOrNull { it.id == settings.selectedCityId }
            ?: DefaultCityWeatherPresets.first()
    }
    val forecast = remember(city, settings.showTomorrowWeather) {
        if (settings.showTomorrowWeather) city.tomorrow else city.today
    }
    val activeWeatherType = settings.overrideWeatherType ?: forecast.weatherType

    var stageRotationSeed by remember { mutableIntStateOf(0) }
    var microAnimSeed by remember { mutableIntStateOf(0) }
    var activeScenario by remember {
        mutableStateOf(WeatherScenario.entries.random())
    }
    var activeStageLabel by remember { mutableStateOf(activeScenario.title) }

    LaunchedEffect(battery.isCharging) {
        if (battery.isCharging) {
            microAnimSeed++
        }
    }

    val isAmbientMode = !settings.useSystemBrightness &&
        (settings.screenBrightness <= 0.14f || settings.softwareDimmer >= 0.42f)
    val isLowPower = isAmbientMode || (!battery.isCharging && battery.percent <= 20)
    val syncedWeatherType = if (settings.weatherStageEnabled) activeScenario.weatherType else activeWeatherType
    val palette = remember(syncedWeatherType, isAmbientMode) {
        WeatherPalettes.forType(syncedWeatherType, isAmbientMode)
    }

    LaunchedEffect(settings.screenBrightness) {
        if (!dragBrightnessIndicatorVisible) {
            dragBrightnessValue = settings.screenBrightness
        }
    }

    BackHandler {
        if (activeSheet != HomeSheet.None) {
            activeSheet = HomeSheet.None
        } else {
            onExitClock()
        }
    }

    // True immersive fullscreen (hide status & nav bars) + restore on exit
    DisposableEffect(activity, view) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (controller != null) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val previousBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            if (window != null) {
                val lp = window.attributes
                lp.screenBrightness = previousBrightness
                window.attributes = lp
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            activity?.requestedOrientation = previousOrientation
        }
    }

    LaunchedEffect(activity, settings.forceLandscapeInClock) {
        activity?.requestedOrientation = if (settings.forceLandscapeInClock) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(activity, settings.keepScreenOn) {
        val window = activity?.window ?: return@LaunchedEffect
        if (settings.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(activity, settings.useSystemBrightness, settings.screenBrightness, dragBrightnessValue, dragBrightnessIndicatorVisible) {
        val window = activity?.window ?: return@LaunchedEffect
        val lp = window.attributes
        lp.screenBrightness = when {
            dragBrightnessIndicatorVisible -> dragBrightnessValue.coerceIn(0.01f, 1.0f)
            settings.useSystemBrightness -> WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            else -> settings.screenBrightness.coerceIn(0.01f, 1.0f)
        }
        window.attributes = lp
    }

    LaunchedEffect(controlsVisible, interactionTick, activeSheet) {
        if (controlsVisible && activeSheet == HomeSheet.None) {
            delay(4_000L)
            controlsVisible = false
        }
    }

    val shiftOffset by rememberPixelShiftOffset(
        enabled = settings.pixelShiftEnabled,
        mode = settings.shiftMode,
        maxXdp = settings.shiftRange.maxXdp,
        maxYdp = settings.shiftRange.maxYdp,
        speedMultiplier = 1f
    )

    val bgBlurRadius by animateDpAsState(
        targetValue = if (activeSheet != HomeSheet.None && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 18.dp else 0.dp,
        animationSpec = tween(220),
        label = "clock_bg_blur"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (bgBlurRadius > 0.dp) Modifier.blur(bgBlurRadius) else Modifier)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (activeSheet != HomeSheet.None) {
                                activeSheet = HomeSheet.None
                            } else {
                                controlsVisible = !controlsVisible
                                interactionTick++
                            }
                        }
                    )
                }
                .pointerInput(settings.screenBrightness) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            dragBrightnessIndicatorVisible = true
                            dragBrightnessValue = settings.screenBrightness
                        },
                        onDragEnd = {
                            dragBrightnessIndicatorVisible = false
                            onScreenBrightnessChange(dragBrightnessValue)
                        },
                        onDragCancel = {
                            dragBrightnessIndicatorVisible = false
                        },
                        onVerticalDrag = { _, dragAmount ->
                            val delta = -dragAmount / (size.height.coerceAtLeast(300).toFloat() * 0.85f)
                            dragBrightnessValue = (dragBrightnessValue + delta).coerceIn(0.01f, 1.0f)
                        }
                    )
                }
        ) {
            WeatherAtmosphericBackdrop(
                settings = settings,
                weatherType = syncedWeatherType,
                isAmbientMode = isAmbientMode
            )

            ChargingClockLayout(
                settings = settings,
                battery = battery,
                weatherType = syncedWeatherType,
                shiftOffset = shiftOffset,
                isAmbientMode = isAmbientMode,
                isLowPower = isLowPower,
                stageRotationSeed = stageRotationSeed,
                microAnimSeed = microAnimSeed,
                onCycleClockTheme = {
                    onCycleDisplayStyle()
                    microAnimSeed++
                },
                onScenarioChanged = { activeScenario = it },
                onStageLabelChanged = { activeStageLabel = it }
            )

            if (settings.softwareDimmer > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = settings.softwareDimmer))
                )
            }
        }

        // Minimal vertical-drag brightness indicator pill
        AnimatedVisibility(
            visible = dragBrightnessIndicatorVisible,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(250)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 28.dp)
        ) {
            Surface(
                shape = AppShapes.Pill,
                color = Color(0xFF16191F).copy(alpha = 0.78f),
                contentColor = Color(0xFFEDEBE6),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brightness6,
                        contentDescription = null,
                        tint = settings.clockTint.color,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${(dragBrightnessValue * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Floating ultra-minimal frosted HUD controls (tap anywhere to toggle, auto-hides in 4s)
        AnimatedVisibility(
            visible = controlsVisible && activeSheet == HomeSheet.None,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(260)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                FeedbackIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_exit_clock),
                    onClick = onExitClock,
                    containerColor = Color(0xFF16191F).copy(alpha = 0.72f),
                    contentColor = Color(0xFFEDEBE6),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .testTag("btn_exit_clock")
                )

                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    shape = AppShapes.Pill,
                    color = Color(0xFF16191F).copy(alpha = 0.68f),
                    contentColor = Color(0xFFEDEBE6).copy(alpha = 0.80f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (settings.pixelShiftEnabled) settings.clockTint.color else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(14.dp)
                        )
                        val offsetLabel = if (settings.pixelShiftEnabled) {
                            String.format(Locale.US, "%+.1f,%+.1f", shiftOffset.xDp, shiftOffset.yDp)
                        } else {
                            "偏移关闭"
                        }
                        Text(
                            text = "${settings.displayStyle.label} · ${if (settings.weatherStageEnabled) activeStageLabel else offsetLabel}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    shape = AppShapes.Pill,
                    color = Color(0xFF16191F).copy(alpha = 0.74f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FeedbackIconButton(
                            icon = Icons.Rounded.Style,
                            contentDescription = stringResource(R.string.cd_display_style_toggle),
                            onClick = {
                                interactionTick++
                                onCycleDisplayStyle()
                            },
                            contentColor = settings.clockTint.color,
                            modifier = Modifier.testTag("hud_btn_display_style")
                        )
                        if (settings.weatherStageEnabled) {
                            FeedbackIconButton(
                                icon = Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.cd_shuffle_scenario),
                                onClick = {
                                    interactionTick++
                                    stageRotationSeed++
                                },
                                contentColor = palette.accent,
                                modifier = Modifier.testTag("hud_btn_shuffle_scenario")
                            )
                        }
                        FeedbackIconButton(
                            icon = Icons.Rounded.Brightness6,
                            contentDescription = stringResource(R.string.cd_brightness_control),
                            onClick = {
                                interactionTick++
                                activeSheet = HomeSheet.Brightness
                            },
                            contentColor = Color(0xFFEDEBE6),
                            modifier = Modifier.testTag("hud_btn_brightness")
                        )
                        FeedbackIconButton(
                            icon = Icons.Rounded.Wallpaper,
                            contentDescription = stringResource(R.string.cd_background_picker),
                            onClick = {
                                interactionTick++
                                activeSheet = HomeSheet.Background
                            },
                            contentColor = Color(0xFFEDEBE6),
                            modifier = Modifier.testTag("hud_btn_background")
                        )
                        FeedbackIconButton(
                            icon = Icons.Rounded.Shield,
                            contentDescription = stringResource(R.string.cd_burn_in_shield),
                            onClick = {
                                interactionTick++
                                activeSheet = HomeSheet.BurnIn
                            },
                            contentColor = if (settings.pixelShiftEnabled) settings.clockTint.color else Color(0xFFEDEBE6),
                            modifier = Modifier.testTag("hud_btn_burn_in")
                        )
                        FeedbackIconButton(
                            icon = if (settings.forceLandscapeInClock) {
                                Icons.Rounded.ScreenLockLandscape
                            } else {
                                Icons.Rounded.ScreenRotation
                            },
                            contentDescription = stringResource(R.string.cd_orientation_toggle),
                            onClick = {
                                interactionTick++
                                onToggleForceLandscape(!settings.forceLandscapeInClock)
                            },
                            contentColor = Color(0xFFEDEBE6),
                            modifier = Modifier.testTag("hud_btn_orientation")
                        )
                    }
                }
            }
        }

        BrightnessControlSheet(
            visible = activeSheet == HomeSheet.Brightness,
            settings = settings,
            darkGlass = true,
            onDismiss = {
                activeSheet = HomeSheet.None
                interactionTick++
            },
            onUseSystemBrightnessChange = onUseSystemBrightnessChange,
            onScreenBrightnessChange = onScreenBrightnessChange,
            onSoftwareDimmerChange = onSoftwareDimmerChange
        )

        BackgroundPickerSheet(
            visible = activeSheet == HomeSheet.Background,
            settings = settings,
            darkGlass = true,
            onDismiss = {
                activeSheet = HomeSheet.None
                interactionTick++
            },
            onSelectBackground = onSelectBackground,
            onDimOverlayChange = onBgDimOverlayChange,
            onImportCustomPhoto = onImportCustomPhoto,
            onClearCustomPhoto = onClearCustomPhoto
        )

        BurnInProtectionSheet(
            visible = activeSheet == HomeSheet.BurnIn,
            settings = settings,
            darkGlass = true,
            onDismiss = {
                activeSheet = HomeSheet.None
                interactionTick++
            },
            onPixelShiftChange = onPixelShiftChange,
            onLuminanceDriftChange = onLuminanceDriftChange,
            onShiftRangeChange = onShiftRangeChange,
            onShiftModeChange = onShiftModeChange
        )
    }
}
