package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pixel-perfect geometrically centered colon dots.
 */
@Composable
fun CenteredColonDots(
    color: Color,
    dotSize: Dp,
    dotGap: Dp,
    modifier: Modifier = Modifier,
    squareBevel: Boolean = false
) {
    val dotShape = if (squareBevel) RoundedCornerShape(dotSize * 0.22f) else CircleShape
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dotGap, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(dotShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(dotShape)
                .background(color)
        )
    }
}

/**
 * Renders `HH : MM` with exact optical vertical alignment between the colon dots
 * and the numeral cap-height center (measured from `firstBaseline` on the active font).
 */
@Composable
fun OpticallyCenteredTimeRow(
    hourText: String,
    minuteText: String,
    timeStyle: TextStyle,
    colonColor: Color,
    dotSize: Dp,
    dotGap: Dp,
    colonHorizontalPadding: Dp,
    capHeightRatio: Float = 0.72f,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { timeStyle.fontSize.toPx() }
    var colonOffsetYPx by remember(fontSizePx, capHeightRatio) { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = hourText,
            style = timeStyle,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { layout ->
                val textHeight = layout.size.height.toFloat()
                if (textHeight > 0f) {
                    val capCenterY = layout.firstBaseline - (capHeightRatio * fontSizePx * 0.5f)
                    val boxCenterY = textHeight * 0.5f
                    colonOffsetYPx = capCenterY - boxCenterY
                }
            }
        )
        CenteredColonDots(
            color = colonColor,
            dotSize = dotSize,
            dotGap = dotGap,
            modifier = Modifier
                .padding(horizontal = colonHorizontalPadding)
                .graphicsLayer { translationY = colonOffsetYPx }
        )
        Text(
            text = minuteText,
            style = timeStyle,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Minimal frosted-glass flip clock row (`flip`):
 * Tabular numerals inside ultra-light frosted rounded cards with a crisp `1px` center crease
 * and lightweight `250ms` flip-fold transition on minute change.
 */
@Composable
fun RetroFlipClockRow(
    hourText: String,
    minuteText: String,
    digitColor: Color,
    fontFamily: FontFamily,
    cardWidth: Dp,
    cardHeight: Dp,
    fontSizeSp: Float,
    colonAlpha: Float,
    isMiniPreview: Boolean,
    isAmbientMode: Boolean = false,
    capHeightRatio: Float = 0.72f,
    modifier: Modifier = Modifier
) {
    val cornerRadius = (cardHeight * 0.16f).coerceIn(8.dp, 36.dp)
    val gapWidth = (cardHeight * 0.085f).coerceIn(5.dp, 28.dp)
    val dotSize = (cardHeight * 0.064f).coerceIn(3.dp, 18.dp)
    val dotGap = (cardHeight * 0.19f).coerceIn(8.dp, 54.dp)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        FlipCard(
            value = hourText,
            digitColor = digitColor,
            fontFamily = fontFamily,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            cornerRadius = cornerRadius,
            fontSizeSp = fontSizeSp,
            isMiniPreview = isMiniPreview,
            isAmbientMode = isAmbientMode,
            capHeightRatio = capHeightRatio
        )
        Spacer(modifier = Modifier.width(gapWidth))
        CenteredColonDots(
            color = digitColor.copy(alpha = colonAlpha),
            dotSize = dotSize,
            dotGap = dotGap
        )
        Spacer(modifier = Modifier.width(gapWidth))
        FlipCard(
            value = minuteText,
            digitColor = digitColor,
            fontFamily = fontFamily,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            cornerRadius = cornerRadius,
            fontSizeSp = fontSizeSp,
            isMiniPreview = isMiniPreview,
            isAmbientMode = isAmbientMode,
            capHeightRatio = capHeightRatio
        )
    }
}

@Composable
private fun FlipCard(
    value: String,
    digitColor: Color,
    fontFamily: FontFamily,
    cardWidth: Dp,
    cardHeight: Dp,
    cornerRadius: Dp,
    fontSizeSp: Float,
    isMiniPreview: Boolean,
    isAmbientMode: Boolean,
    capHeightRatio: Float
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSizeSp.sp.toPx() }
    var digitOffsetYPx by remember(fontSizePx, capHeightRatio) { mutableFloatStateOf(0f) }

    val shape = RoundedCornerShape(cornerRadius)
    val glassBase = if (isAmbientMode) {
        Color.White.copy(alpha = 0.045f)
    } else {
        Color.White.copy(alpha = 0.085f)
    }
    val borderColor = if (isAmbientMode) {
        Color.White.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.14f)
    }

    Surface(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight),
        shape = shape,
        color = glassBase,
        border = BorderStroke(
            width = if (isMiniPreview) 0.5.dp else 0.75.dp,
            color = borderColor
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isAmbientMode) 0.03f else 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (isAmbientMode) 0.14f else 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (fadeIn(tween(250, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(250, easing = FastOutSlowInEasing)) { -it / 6 }) togetherWith
                        (fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                            slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it / 6 })
                },
                label = "flip_digit"
            ) { target ->
                Text(
                    text = target,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = fontSizeSp.sp,
                        lineHeight = fontSizeSp.sp,
                        letterSpacing = (-fontSizeSp * 0.025f).sp,
                        color = digitColor,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    softWrap = false,
                    onTextLayout = { layout ->
                        val textHeight = layout.size.height.toFloat()
                        if (textHeight > 0f) {
                            val capCenterY = layout.firstBaseline - (capHeightRatio * fontSizePx * 0.5f)
                            digitOffsetYPx = (textHeight * 0.5f) - capCenterY
                        }
                    },
                    modifier = Modifier.graphicsLayer {
                        cameraDistance = 12f * this.density
                        translationY = digitOffsetYPx
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.Black.copy(alpha = if (isAmbientMode) 0.48f else 0.36f))
            )
        }
    }
}

/**
 * Retro 7-Segment LED/VFD digital clock row (`segment`).
 */
@Composable
fun RetroSegmentClockRow(
    hourText: String,
    minuteText: String,
    digitColor: Color,
    digitHeight: Dp,
    colonAlpha: Float,
    isMiniPreview: Boolean,
    modifier: Modifier = Modifier
) {
    val digitWidth = digitHeight * 0.56f
    val digitGap = digitHeight * 0.14f
    val colonSpace = digitHeight * 0.16f
    val dotSize = (digitHeight * 0.088f).coerceIn(3.5.dp, 26.dp)
    val dotGap = (digitHeight * 0.24f).coerceIn(8.dp, 72.dp)

    val h0 = hourText.getOrNull(0)?.digitToIntOrNull() ?: 0
    val h1 = hourText.getOrNull(1)?.digitToIntOrNull() ?: 0
    val m0 = minuteText.getOrNull(0)?.digitToIntOrNull() ?: 0
    val m1 = minuteText.getOrNull(1)?.digitToIntOrNull() ?: 0

    val ghostAlpha = if (isMiniPreview) 0.06f else 0.045f

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        SevenSegmentDigit(
            digit = h0,
            activeColor = digitColor,
            ghostColor = digitColor.copy(alpha = ghostAlpha),
            modifier = Modifier.size(width = digitWidth, height = digitHeight)
        )
        Spacer(modifier = Modifier.width(digitGap))
        SevenSegmentDigit(
            digit = h1,
            activeColor = digitColor,
            ghostColor = digitColor.copy(alpha = ghostAlpha),
            modifier = Modifier.size(width = digitWidth, height = digitHeight)
        )
        Spacer(modifier = Modifier.width(colonSpace))
        CenteredColonDots(
            color = digitColor.copy(alpha = colonAlpha),
            dotSize = dotSize,
            dotGap = dotGap,
            squareBevel = true
        )
        Spacer(modifier = Modifier.width(colonSpace))
        SevenSegmentDigit(
            digit = m0,
            activeColor = digitColor,
            ghostColor = digitColor.copy(alpha = ghostAlpha),
            modifier = Modifier.size(width = digitWidth, height = digitHeight)
        )
        Spacer(modifier = Modifier.width(digitGap))
        SevenSegmentDigit(
            digit = m1,
            activeColor = digitColor,
            ghostColor = digitColor.copy(alpha = ghostAlpha),
            modifier = Modifier.size(width = digitWidth, height = digitHeight)
        )
    }
}

private val SegmentMasks = intArrayOf(
    0b0111111, // 0
    0b0000110, // 1
    0b1011011, // 2
    0b1001111, // 3
    0b1100110, // 4
    0b1101101, // 5
    0b1111101, // 6
    0b0000111, // 7
    0b1111111, // 8
    0b1101111  // 9
)

@Composable
private fun SevenSegmentDigit(
    digit: Int,
    activeColor: Color,
    ghostColor: Color,
    modifier: Modifier = Modifier
) {
    val mask = SegmentMasks[digit.coerceIn(0, 9)]
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = w * 0.16f
        val halfT = t * 0.5f
        val gap = t * 0.24f
        val midY = h * 0.5f

        fun drawHorizontalSeg(cy: Float, active: Boolean) {
            val left = halfT + gap
            val right = w - halfT - gap
            val path = Path().apply {
                moveTo(left, cy)
                lineTo(left + halfT, cy - halfT)
                lineTo(right - halfT, cy - halfT)
                lineTo(right, cy)
                lineTo(right - halfT, cy + halfT)
                lineTo(left + halfT, cy + halfT)
                close()
            }
            drawPath(path, color = if (active) activeColor else ghostColor)
        }

        fun drawVerticalSeg(cx: Float, topY: Float, botY: Float, active: Boolean) {
            val tY = topY + gap
            val bY = botY - gap
            val path = Path().apply {
                moveTo(cx, tY)
                lineTo(cx + halfT, tY + halfT)
                lineTo(cx + halfT, bY - halfT)
                lineTo(cx, bY)
                lineTo(cx - halfT, bY - halfT)
                lineTo(cx - halfT, tY + halfT)
                close()
            }
            drawPath(path, color = if (active) activeColor else ghostColor)
        }

        drawHorizontalSeg(halfT, (mask and (1 shl 0)) != 0)
        drawVerticalSeg(w - halfT, halfT, midY, (mask and (1 shl 1)) != 0)
        drawVerticalSeg(w - halfT, midY, h - halfT, (mask and (1 shl 2)) != 0)
        drawHorizontalSeg(h - halfT, (mask and (1 shl 3)) != 0)
        drawVerticalSeg(halfT, midY, h - halfT, (mask and (1 shl 4)) != 0)
        drawVerticalSeg(halfT, halfT, midY, (mask and (1 shl 5)) != 0)
        drawHorizontalSeg(midY, (mask and (1 shl 6)) != 0)
    }
}

/**
 * Frameless minimalist analog dial (`analog`):
 * Pure Canvas dial with 12 ultra-fine dot ticks, slender hour & minute hands,
 * and a softly glowing wandering second-hand dot gliding around the perimeter.
 */
@Composable
fun MinimalAnalogClockFace(
    nowMillis: Long,
    handColor: Color,
    accentColor: Color,
    dialSize: Dp,
    isAmbientMode: Boolean,
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val seconds = calendar.get(Calendar.SECOND)
    val minutes = calendar.get(Calendar.MINUTE) + seconds / 60f
    val hours = (calendar.get(Calendar.HOUR) % 12) + minutes / 60f

    val tickBaseAlpha = if (isAmbientMode) 0.24f else 0.40f
    val tickQuarterAlpha = if (isAmbientMode) 0.46f else 0.72f
    val hourAngleRad = ((hours / 12f) * 2f * PI - PI / 2f).toFloat()
    val minAngleRad = ((minutes / 60f) * 2f * PI - PI / 2f).toFloat()
    val secAngleRad = ((seconds / 60f) * 2f * PI - PI / 2f).toFloat()

    Canvas(modifier = modifier.size(dialSize)) {
        val radius = size.minDimension * 0.48f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)

        for (i in 0 until 12) {
            val angle = (i * (PI / 6.0) - PI / 2.0).toFloat()
            val isQuarter = i % 3 == 0
            val dotPos = Offset(
                center.x + cos(angle) * radius,
                center.y + sin(angle) * radius
            )
            drawCircle(
                color = handColor.copy(alpha = if (isQuarter) tickQuarterAlpha else tickBaseAlpha),
                radius = if (isQuarter) (radius * 0.026f).coerceAtLeast(2.2f) else (radius * 0.015f).coerceAtLeast(1.3f),
                center = dotPos
            )
        }

        val hourLen = radius * 0.52f
        val hourEnd = Offset(center.x + cos(hourAngleRad) * hourLen, center.y + sin(hourAngleRad) * hourLen)
        drawLine(
            color = handColor.copy(alpha = if (isAmbientMode) 0.78f else 0.96f),
            start = center,
            end = hourEnd,
            strokeWidth = (radius * 0.044f).coerceIn(2.6f, 6.5f),
            cap = StrokeCap.Round
        )

        val minLen = radius * 0.78f
        val minEnd = Offset(center.x + cos(minAngleRad) * minLen, center.y + sin(minAngleRad) * minLen)
        drawLine(
            color = handColor.copy(alpha = if (isAmbientMode) 0.62f else 0.84f),
            start = center,
            end = minEnd,
            strokeWidth = (radius * 0.026f).coerceIn(1.8f, 4.2f),
            cap = StrokeCap.Round
        )

        val secDot = Offset(center.x + cos(secAngleRad) * radius, center.y + sin(secAngleRad) * radius)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (isAmbientMode) 0.34f else 0.52f),
                    Color.Transparent
                ),
                center = secDot,
                radius = (radius * 0.14f).coerceAtLeast(8f)
            ),
            radius = (radius * 0.14f).coerceAtLeast(8f),
            center = secDot
        )
        drawCircle(
            color = accentColor.copy(alpha = if (isAmbientMode) 0.72f else 0.95f),
            radius = (radius * 0.036f).coerceIn(2.8f, 5.5f),
            center = secDot
        )

        drawCircle(
            color = accentColor.copy(alpha = if (isAmbientMode) 0.58f else 0.85f),
            radius = (radius * 0.036f).coerceIn(2.8f, 5.5f),
            center = center
        )
    }
}
