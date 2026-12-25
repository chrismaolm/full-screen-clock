package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.BatteryState
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.ClockSettings
import com.example.domain.model.ShiftMode
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.OledPureBlack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

data class PixelShiftOffset(
    val xDp: Float = 0f,
    val yDp: Float = 0f
)

private val GridPoints = listOf(
    0f to 0f,
    0.7f to -0.55f,
    -0.8f to 0.45f,
    0.45f to 0.85f,
    -0.65f to -0.7f,
    0.95f to 0.15f,
    -0.35f to 0.9f,
    0.2f to -0.95f,
    -0.95f to -0.15f
)

/**
 * Pure GPU-accelerated background layer for both Home preview and Full-Screen Night Clock.
 */
@Composable
fun ClockBackgroundLayer(
    settings: ClockSettings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OledPureBlack)
    ) {
        when (settings.backgroundStyle) {
            BackgroundStyle.OLED_BLACK, BackgroundStyle.OBSIDIAN_CARBON -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(settings.backgroundStyle.solidColor ?: OledPureBlack)
                )
            }
            BackgroundStyle.AMBER_DUSK,
            BackgroundStyle.MIDNIGHT_HORIZON,
            BackgroundStyle.OBSIDIAN_SILK -> {
                settings.backgroundStyle.drawableRes?.let { resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (settings.backgroundDimOverlay > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = settings.backgroundDimOverlay))
                    )
                }
            }
            BackgroundStyle.CUSTOM_PHOTO -> {
                val path = settings.customBackgroundPath
                val file = remember(path, settings.customBackgroundVersion) {
                    path?.let { File(it) }?.takeIf { it.exists() }
                }
                if (file != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(file)
                            .setParameter("version", settings.customBackgroundVersion, memoryCacheKey = null)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (settings.backgroundDimOverlay > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = settings.backgroundDimOverlay))
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OledPureBlack)
                    )
                }
            }
        }
    }
}

/**
 * Smooth OLED Pixel-Shift engine running on RenderNode graphicsLayer (zero relayout).
 */
@Composable
fun rememberPixelShiftOffset(
    enabled: Boolean,
    mode: ShiftMode,
    maxXdp: Float,
    maxYdp: Float,
    speedMultiplier: Float = 1f
): State<PixelShiftOffset> {
    val state = remember { mutableStateOf(PixelShiftOffset()) }
    val animX = remember { Animatable(0f) }
    val animY = remember { Animatable(0f) }

    LaunchedEffect(enabled, mode, maxXdp, maxYdp, speedMultiplier) {
        if (!enabled) {
            launch { animX.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
            launch { animY.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
            while (true) {
                state.value = PixelShiftOffset(animX.value, animY.value)
                delay(160)
                if (animX.value == 0f && animY.value == 0f) break
            }
            return@LaunchedEffect
        }

        if (mode == ShiftMode.CONTINUOUS) {
            val startMs = withInfiniteAnimationFrameMillis { it }
            val periodXMs = 48_000f / speedMultiplier.coerceAtLeast(0.5f)
            val periodYMs = 73_000f / speedMultiplier.coerceAtLeast(0.5f)
            while (true) {
                withInfiniteAnimationFrameMillis { frameMs ->
                    val elapsed = (frameMs - startMs).toFloat()
                    val x = sin((elapsed / periodXMs) * 2f * PI.toFloat()) * maxXdp
                    val y = sin((elapsed / periodYMs) * 2f * PI.toFloat()) * maxYdp
                    state.value = PixelShiftOffset(x, y)
                }
            }
        } else {
            var index = 0
            while (true) {
                val (nx, ny) = GridPoints[index % GridPoints.size]
                val targetX = nx * maxXdp
                val targetY = ny * maxYdp
                val jobX = launch {
                    animX.animateTo(targetX, tween(2800, easing = FastOutSlowInEasing))
                }
                val jobY = launch {
                    animY.animateTo(targetY, tween(2800, easing = FastOutSlowInEasing))
                }
                while (jobX.isActive || jobY.isActive) {
                    state.value = PixelShiftOffset(animX.value, animY.value)
                    delay(50)
                }
                state.value = PixelShiftOffset(targetX, targetY)
                val waitMs = (mode.intervalMs / speedMultiplier.coerceAtLeast(1f)).toLong().coerceAtLeast(2500L)
                delay(waitMs)
                index++
            }
        }
    }

    return state
}

/**
 * Reusable ultra-minimalist digital clock readout.
 * Shows strictly HH : MM (centered geometric colon) and battery % with smooth OLED pixel-shift.
 */
@Composable
fun MinimalDigitalClockContent(
    settings: ClockSettings,
    battery: BatteryState,
    modifier: Modifier = Modifier,
    isMiniPreview: Boolean = false,
    shiftOffsetOverride: PixelShiftOffset? = null
) {
    val shiftScale = if (isMiniPreview) 0.36f else 1f
    val computedShift = if (shiftOffsetOverride == null) {
        rememberPixelShiftOffset(
            enabled = settings.pixelShiftEnabled,
            mode = settings.shiftMode,
            maxXdp = settings.shiftRange.maxXdp * shiftScale,
            maxYdp = settings.shiftRange.maxYdp * shiftScale,
            speedMultiplier = if (isMiniPreview) 6f else 1f
        )
    } else {
        remember(shiftOffsetOverride) { mutableStateOf(shiftOffsetOverride) }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayMs = 1000L - (nowMillis % 1000L)
            delay(delayMs.coerceIn(250L, 1000L))
        }
    }

    val date = remember(nowMillis) { Date(nowMillis) }
    val hourPattern = if (settings.use24Hour) "HH" else "hh"
    val hourText = remember(date, hourPattern) {
        SimpleDateFormat(hourPattern, Locale.getDefault()).format(date)
    }
    val minuteText = remember(date) {
        SimpleDateFormat("mm", Locale.getDefault()).format(date)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "clock_subtle")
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
        targetValue = if (settings.luminanceDriftEnabled && !isMiniPreview) 0.88f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "luminance_drift"
    )

    val density = LocalDensity.current
    val clockColor = settings.clockTint.color
    val fontFamily = settings.clockFont.fontFamily()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val fontScale = density.fontScale.coerceAtLeast(0.85f)
        val activeMaxShiftX = if (settings.pixelShiftEnabled) settings.shiftRange.maxXdp * shiftScale else 0f
        val activeMaxShiftY = if (settings.pixelShiftEnabled) settings.shiftRange.maxYdp * shiftScale else 0f

        val padX = if (isMiniPreview) 10f else 24f
        val padY = if (isMiniPreview) 8f else 20f

        // Exact safe inner box after reserving both padding and full OLED pixel-shift travel range
        val safeW = (maxWidth.value - 2f * (padX + activeMaxShiftX)).coerceAtLeast(96f)
        val safeH = (maxHeight.value - 2f * (padY + activeMaxShiftY)).coerceAtLeast(64f)

        // Reserve balanced vertical breathing room when battery indicator is visible
        val batteryFactor = if (settings.showBattery) 0.78f else 0.92f
        val usableClockH = safeH * batteryFactor

        // Elastic font-size divisor per typeface width (accounts for JetBrains Mono wider advance)
        val charWidthFactor = when (settings.clockFont) {
            com.example.domain.model.ClockFont.MONO -> 3.35f
            com.example.domain.model.ClockFont.INTER -> 2.85f
            com.example.domain.model.ClockFont.OUTFIT -> 2.80f
        }

        // Visual size in dp (divided by fontScale when converted to .sp so accessibility scaling never clips)
        val minimalVisualSizeDp = minOf(
            safeW / charWidthFactor,
            usableClockH * 0.92f
        ).coerceIn(if (isMiniPreview) 24f else 40f, 340f)
        val minimalTimeSp = minimalVisualSizeDp / fontScale

        val batteryVisualDp = (minOf(safeW * 0.042f, safeH * 0.085f))
            .coerceIn(if (isMiniPreview) 10f else 13f, 28f)
        val batterySp = batteryVisualDp / fontScale
        val batteryIconDp = (batteryVisualDp * 1.18f).dp
        val batteryGap: Dp = (safeH * 0.048f).coerceIn(6f, 26f).dp

        Column(
            modifier = Modifier
                .graphicsLayer {
                    val shift = computedShift.value
                    translationX = with(density) { shift.xDp.dp.toPx() }
                    translationY = with(density) { shift.yDp.dp.toPx() }
                    alpha = driftAlpha
                }
                .padding(horizontal = padX.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (settings.displayStyle) {
                ClockDisplayStyle.BAUHAUS -> {
                    val timeStyle = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraLight,
                        fontSize = minimalTimeSp.sp,
                        lineHeight = minimalTimeSp.sp,
                        letterSpacing = (-minimalTimeSp * 0.032f).sp,
                        color = clockColor,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val dotSize = (minimalVisualSizeDp * 0.088f).dp
                    val dotGap = (minimalVisualSizeDp * 0.21f).dp
                    val colonPadding = (minimalVisualSizeDp * 0.082f).dp

                    OpticallyCenteredTimeRow(
                        hourText = hourText,
                        minuteText = minuteText,
                        timeStyle = timeStyle,
                        colonColor = clockColor.copy(alpha = colonAlpha),
                        dotSize = dotSize,
                        dotGap = dotGap,
                        colonHorizontalPadding = colonPadding,
                        capHeightRatio = when (settings.clockFont) {
                            com.example.domain.model.ClockFont.OUTFIT -> 0.70f
                            com.example.domain.model.ClockFont.INTER -> 0.727f
                            com.example.domain.model.ClockFont.MONO -> 0.73f
                        }
                    )
                }

                ClockDisplayStyle.SEGMENT -> {
                    val segHeight = minOf(safeW / 3.05f, usableClockH * 0.88f)
                        .coerceIn(if (isMiniPreview) 36f else 52f, 340f)
                    RetroSegmentClockRow(
                        hourText = hourText,
                        minuteText = minuteText,
                        digitColor = clockColor,
                        digitHeight = segHeight.dp,
                        colonAlpha = colonAlpha,
                        isMiniPreview = isMiniPreview
                    )
                }

                ClockDisplayStyle.FLIP -> {
                    val flipCardH = minOf(
                        safeW / 2.42f,
                        usableClockH * 0.96f
                    ).coerceIn(if (isMiniPreview) 44f else 64f, 400f)
                    val flipCardW = flipCardH * 1.06f
                    val flipSp = (flipCardH * 0.59f) / fontScale
                    RetroFlipClockRow(
                        hourText = hourText,
                        minuteText = minuteText,
                        digitColor = clockColor,
                        fontFamily = fontFamily,
                        cardWidth = flipCardW.dp,
                        cardHeight = flipCardH.dp,
                        fontSizeSp = flipSp,
                        colonAlpha = colonAlpha,
                        isMiniPreview = isMiniPreview
                    )
                }

                ClockDisplayStyle.ANALOG -> {
                    val dialDp = minOf(safeW * 0.72f, usableClockH * 0.92f)
                        .coerceIn(if (isMiniPreview) 60f else 120f, 340f).dp
                    MinimalAnalogClockFace(
                        nowMillis = nowMillis,
                        handColor = clockColor,
                        accentColor = clockColor.copy(alpha = 0.85f),
                        dialSize = dialDp,
                        isAmbientMode = false
                    )
                }
            }

            if (settings.showBattery) {
                Spacer(modifier = Modifier.height(batteryGap))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((batteryVisualDp * 0.3f).dp)
                ) {
                    Icon(
                        imageVector = if (battery.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryStd
                        },
                        contentDescription = null,
                        tint = clockColor.copy(alpha = if (battery.isCharging) 0.72f else 0.48f),
                        modifier = Modifier.size(batteryIconDp)
                    )
                    Text(
                        text = "${battery.percent}%",
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = batterySp.sp,
                            letterSpacing = 0.8.sp,
                            color = clockColor.copy(alpha = 0.58f),
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
