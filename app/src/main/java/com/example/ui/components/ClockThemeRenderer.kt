package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.ClockFont
import java.util.Calendar

/**
 * Decoupled renderer for all 4 minimalist clock themes (`bauhaus | stacked | flip | analog`).
 *
 * - Cross-fades smoothly (600ms) when switching [clockTheme].
 * - Adapts contrast automatically between day and [isAmbientMode] night states.
 * - Keeps digital themes strictly pinned horizontally (`translationX = 0f`) while applying
 *   a gentle 1-3dp per-minute burn-in micro-shift in `analog` ambient mode.
 * - Aligns the colon optically to the numeral cap-height ink center across all fonts.
 */
@Composable
fun ClockThemeRenderer(
    clockTheme: ClockDisplayStyle,
    clockFont: ClockFont,
    hourText: String,
    minuteText: String,
    nowMillis: Long,
    primaryColor: Color,
    accentColor: Color,
    secondaryAccentColor: Color,
    colonAlpha: Float,
    driftAlpha: Float,
    pixelShiftEnabled: Boolean,
    shiftOffset: PixelShiftOffset,
    isAmbientMode: Boolean,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontFamily = clockFont.fontFamily()
    val capHeightRatio = when (clockFont) {
        ClockFont.OUTFIT -> 0.70f
        ClockFont.INTER -> 0.727f
        ClockFont.MONO -> 0.73f
    }

    val minuteBucket = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.MINUTE)
    }
    val analogMinuteShift = remember(minuteBucket, isAmbientMode, pixelShiftEnabled) {
        if (!pixelShiftEnabled || !isAmbientMode) {
            0f to 0f
        } else {
            val steps = listOf(-2f to -1f, 0f to 2f, 2f to -1f, -1f to 2f, 1.5f to 1.5f)
            steps[minuteBucket % steps.size]
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = if (clockTheme == ClockDisplayStyle.ANALOG) {
                    with(density) { analogMinuteShift.first.dp.toPx() }
                } else {
                    0f
                }
                translationY = if (clockTheme == ClockDisplayStyle.ANALOG) {
                    with(density) { analogMinuteShift.second.dp.toPx() }
                } else if (pixelShiftEnabled) {
                    with(density) { (shiftOffset.yDp * 0.42f).dp.toPx() }
                } else {
                    0f
                }
                alpha = driftAlpha
            },
        contentAlignment = Alignment.Center
    ) {
        val fontScale = density.fontScale.coerceAtLeast(0.85f)
        val safeW = (maxWidth.value - 24f).coerceAtLeast(100f)
        val safeH = (maxHeight.value - 4f).coerceAtLeast(56f)

        Box(
            modifier = Modifier
                .testTag("clock_theme_tap_area")
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onCycleTheme
                ),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = clockTheme,
                animationSpec = tween(durationMillis = 600),
                label = "clock_theme_crossfade"
            ) { theme ->
                when (theme) {
                    ClockDisplayStyle.BAUHAUS -> {
                        val charWidthFactor = when (clockFont) {
                            ClockFont.MONO -> 3.00f
                            ClockFont.INTER -> 2.48f
                            ClockFont.OUTFIT -> 2.44f
                        }
                        val minimalVisualDp = minOf(safeW / charWidthFactor, safeH * 0.96f)
                            .coerceIn(52f, 360f)
                        val minimalTimeSp = minimalVisualDp / fontScale
                        val timeStyle = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraLight,
                            fontSize = minimalTimeSp.sp,
                            lineHeight = minimalTimeSp.sp,
                            letterSpacing = (-minimalTimeSp * 0.036f).sp,
                            color = primaryColor,
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                        val dotSize = (minimalVisualDp * 0.084f).dp
                        val dotGap = (minimalVisualDp * 0.21f).dp
                        val colonPadding = (minimalVisualDp * 0.082f).dp

                        OpticallyCenteredTimeRow(
                            hourText = hourText,
                            minuteText = minuteText,
                            timeStyle = timeStyle,
                            colonColor = primaryColor.copy(alpha = colonAlpha),
                            dotSize = dotSize,
                            dotGap = dotGap,
                            colonHorizontalPadding = colonPadding,
                            capHeightRatio = capHeightRatio
                        )
                    }

                    ClockDisplayStyle.SEGMENT -> {
                        val segHeight = minOf(safeW / 2.95f, safeH * 0.94f)
                            .coerceIn(50f, 340f)
                        RetroSegmentClockRow(
                            hourText = hourText,
                            minuteText = minuteText,
                            digitColor = primaryColor,
                            digitHeight = segHeight.dp,
                            colonAlpha = colonAlpha,
                            isMiniPreview = false
                        )
                    }

                    ClockDisplayStyle.FLIP -> {
                        val flipCardH = minOf(safeW / 2.24f, safeH * 0.96f)
                            .coerceIn(60f, 360f)
                        val flipCardW = flipCardH * 1.06f
                        val flipSp = (flipCardH * 0.60f) / fontScale
                        RetroFlipClockRow(
                            hourText = hourText,
                            minuteText = minuteText,
                            digitColor = primaryColor,
                            fontFamily = fontFamily,
                            cardWidth = flipCardW.dp,
                            cardHeight = flipCardH.dp,
                            fontSizeSp = flipSp,
                            colonAlpha = colonAlpha,
                            isMiniPreview = false,
                            isAmbientMode = isAmbientMode,
                            capHeightRatio = capHeightRatio
                        )
                    }

                    ClockDisplayStyle.ANALOG -> {
                        val dialDp = minOf(safeW * 0.78f, safeH * 0.96f)
                            .coerceIn(116f, 320f).dp
                        MinimalAnalogClockFace(
                            nowMillis = nowMillis,
                            handColor = primaryColor,
                            accentColor = accentColor,
                            dialSize = dialDp,
                            isAmbientMode = isAmbientMode
                        )
                    }
                }
            }
        }
    }
}
