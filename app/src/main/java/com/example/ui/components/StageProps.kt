package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.domain.model.MorandiPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Detailed umbrella with curved rib lines, shaft, ferrule tip, J-hook handle,
 * optional translucent frosted glass sheen or Morandi colorblock canopy,
 * and bouncing raindrop sparks on impact.
 */
internal fun DrawScope.drawDetailedUmbrella(
    handX: Float,
    handY: Float,
    radius: Float,
    canopyColor: Color,
    isTransparent: Boolean = true,
    isAmbientMode: Boolean = false,
    tiltDeg: Float = 0f,
    splashPhase: Float = 0f
) {
    val shaftColor = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode)
    val rimColor = MorandiPalette.adapt(if (isTransparent) MorandiPalette.CreamWhite else canopyColor, isAmbientMode)
    val handleColor = MorandiPalette.adapt(MorandiPalette.WoodHandle, isAmbientMode)

    withTransform({
        rotate(degrees = tiltDeg, pivot = Offset(handX, handY))
    }) {
        val shaftTop = handY - radius * 1.48f
        val canopyBaseY = handY - radius * 1.48f + radius * 0.65f
        val topLeft = Offset(handX - radius, shaftTop - radius * 0.68f)
        val arcSize = Size(radius * 2f, radius * 1.38f)

        // J-hook wooden handle
        drawLine(shaftColor, Offset(handX, handY + radius * 0.08f), Offset(handX, shaftTop - radius * 0.14f), 2.1f, StrokeCap.Round)
        drawArc(
            color = handleColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(handX - radius * 0.16f, handY + radius * 0.02f),
            size = Size(radius * 0.16f, radius * 0.22f),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )

        // Canopy fill
        drawArc(
            color = if (isTransparent) {
                rimColor.copy(alpha = if (isAmbientMode) 0.22f else 0.36f)
            } else {
                rimColor.copy(alpha = if (isAmbientMode) 0.56f else 0.88f)
            },
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize
        )

        // Diagonal frosted specular highlight on transparent umbrella
        if (isTransparent) {
            drawArc(
                color = Color.White.copy(alpha = if (isAmbientMode) 0.25f else 0.55f),
                startAngle = 205f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(topLeft.x + radius * 0.14f, topLeft.y + radius * 0.10f),
                size = Size(arcSize.width * 0.72f, arcSize.height * 0.72f),
                style = Stroke(width = 2.2f, cap = StrokeCap.Round)
            )
        }

        // Crisp curved rib lines fanning from ferrule tip down to scalloped edge
        val ferruleTip = Offset(handX, shaftTop - radius * 0.68f)
        for (i in 0..4) {
            val f = (i / 4f) * 2f - 1f
            val endX = handX + f * radius * 0.96f
            val ctrlX = handX + f * radius * 0.52f
            val ctrlY = shaftTop - radius * 0.48f
            val rib = Path().apply {
                moveTo(ferruleTip.x, ferruleTip.y + 1f)
                quadraticTo(ctrlX, ctrlY, endX, canopyBaseY - radius * 0.62f)
            }
            drawPath(rib, rimColor.copy(alpha = 0.78f), style = Stroke(width = 1.15f))
        }

        // Rim outline + top ferrule spike
        drawArc(
            color = rimColor.copy(alpha = 0.92f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = 1.7f)
        )
        drawLine(shaftColor, ferruleTip, Offset(ferruleTip.x, ferruleTip.y - radius * 0.18f), 2f, StrokeCap.Round)

        // Tiny bouncing raindrop sparks off the canopy
        val sparkA = (splashPhase * 2.2f) % 1f
        val sx = handX + sin(splashPhase * 3f) * radius * 0.55f
        val sy = shaftTop - radius * 0.55f - sin(sparkA * PI.toFloat()) * 6f
        drawCircle(
            Color.White.copy(alpha = (1f - sparkA) * 0.55f),
            radius = 1.6f,
            center = Offset(sx, sy)
        )
    }
}

/**
 * Draws a translucent pastel Morandi balloon with oval specular highlight, rim stroke,
 * tiny tied knot triangle, and swaying Bezier string back to [handX],[handY].
 */
internal fun DrawScope.drawDetailedBalloon(
    handX: Float,
    handY: Float,
    balloonX: Float,
    balloonY: Float,
    rx: Float,
    ry: Float,
    color: Color,
    stringColor: Color,
    isAmbientMode: Boolean = false
) {
    val c = MorandiPalette.adapt(color, isAmbientMode)
    val knotY = balloonY + ry

    // Bezier swaying string
    val string = Path().apply {
        moveTo(handX, handY)
        cubicTo(
            handX + (balloonX - handX) * 0.25f - 5f,
            handY - (handY - knotY) * 0.35f,
            balloonX + 5f,
            knotY + (handY - knotY) * 0.32f,
            balloonX,
            knotY + 2f
        )
    }
    drawPath(string, stringColor.copy(alpha = 0.58f), style = Stroke(width = 1.1f))

    // Soft glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(c.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(balloonX, balloonY),
            radius = ry * 2.4f
        ),
        radius = ry * 2.4f,
        center = Offset(balloonX, balloonY)
    )

    // Translucent balloon body + crisp rim
    drawOval(c.copy(alpha = if (isAmbientMode) 0.55f else 0.86f), Offset(balloonX - rx, balloonY - ry), Size(rx * 2f, ry * 2f))
    drawOval(Color.White.copy(alpha = if (isAmbientMode) 0.14f else 0.28f), Offset(balloonX - rx, balloonY - ry), Size(rx * 2f, ry * 2f), style = Stroke(1f))

    // Soft oval specular highlight
    drawOval(
        color = Color.White.copy(alpha = if (isAmbientMode) 0.26f else 0.58f),
        topLeft = Offset(balloonX - rx * 0.52f, balloonY - ry * 0.58f),
        size = Size(rx * 0.36f, ry * 0.44f)
    )

    // Tied knot triangle
    val knot = Path().apply {
        moveTo(balloonX - 2.6f, knotY + 3f)
        lineTo(balloonX + 2.6f, knotY + 3f)
        lineTo(balloonX, knotY - 1f)
        close()
    }
    drawPath(knot, c)
}

internal fun DrawScope.drawDetailedKite(
    kiteX: Float,
    kiteY: Float,
    sizeUnit: Float,
    t: Float,
    isAmbientMode: Boolean = false
) {
    val kw = sizeUnit * 0.36f
    val kh = sizeUnit * 0.46f
    val tilt = sin(t * 2.5f) * sizeUnit * 0.08f
    val bodyC = MorandiPalette.adapt(MorandiPalette.CoralOrange, isAmbientMode)
    val panelC = MorandiPalette.adapt(MorandiPalette.CreamYellow, isAmbientMode)
    val sparC = MorandiPalette.adapt(MorandiPalette.WoodHandle, isAmbientMode)

    val top = Offset(kiteX + tilt, kiteY - kh)
    val right = Offset(kiteX + kw, kiteY)
    val bottom = Offset(kiteX - tilt, kiteY + kh)
    val left = Offset(kiteX - kw, kiteY)

    // Two-tone diamond panels
    val leftHalf = Path().apply { moveTo(top.x, top.y); lineTo(kiteX, kiteY); lineTo(bottom.x, bottom.y); lineTo(left.x, left.y); close() }
    val rightHalf = Path().apply { moveTo(top.x, top.y); lineTo(right.x, right.y); lineTo(bottom.x, bottom.y); lineTo(kiteX, kiteY); close() }
    drawPath(leftHalf, bodyC)
    drawPath(rightHalf, panelC)

    // Internal cross-spar diamond frame
    drawLine(sparC, top, bottom, 1.3f)
    drawLine(sparC, left, right, 1.3f)
    drawPath(
        Path().apply { moveTo(top.x, top.y); lineTo(right.x, right.y); lineTo(bottom.x, bottom.y); lineTo(left.x, left.y); close() },
        sparC,
        style = Stroke(1.3f)
    )

    // Flowing tail with colorful bow ribbons
    val tail = Path().apply {
        moveTo(bottom.x, bottom.y)
        cubicTo(
            bottom.x - sizeUnit * 0.32f, bottom.y + sizeUnit * 0.25f + sin(t * 4f) * 6f,
            bottom.x - sizeUnit * 0.65f, bottom.y + sizeUnit * 0.08f - cos(t * 4f) * 6f,
            bottom.x - sizeUnit * 0.92f, bottom.y + sizeUnit * 0.36f
        )
    }
    drawPath(tail, MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode), style = Stroke(1.4f, cap = StrokeCap.Round))
    val bowColors = listOf(MorandiPalette.SkyCyan, MorandiPalette.SakuraPink, MorandiPalette.MintGreen)
    for (i in 1..3) {
        val f = i * 0.28f
        val bx = bottom.x - sizeUnit * (0.90f * f)
        val by = bottom.y + sizeUnit * (0.28f * f) + sin(t * 4f + i) * 4f
        drawOval(MorandiPalette.adapt(bowColors[i - 1], isAmbientMode), Offset(bx - 4f, by - 2.2f), Size(8f, 4.4f))
    }
}

internal fun DrawScope.drawCoffeeMug(
    pos: Offset,
    t: Float,
    isAmbientMode: Boolean = false
) {
    val mugC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val steamC = MorandiPalette.adapt(Color.White, isAmbientMode)
    drawArc(
        color = mugC,
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(pos.x + 2f, pos.y - 3f),
        size = Size(5f, 6f),
        style = Stroke(1.5f)
    )
    drawRoundRect(mugC, Offset(pos.x - 4f, pos.y - 5f), Size(8.5f, 9.5f), CornerRadius(2f, 2f))
    for (s in 0 until 2) {
        val age = ((t * 0.55f + s * 0.5f) % 1f)
        val sx = pos.x + sin(age * 6.5f + s * 2f) * 4.5f
        val sy = pos.y - 8f - age * 18f
        drawCircle(steamC.copy(alpha = (1f - age) * 0.36f), 2f + age * 3.5f, Offset(sx, sy))
    }
}

internal fun DrawScope.drawDetailedLantern(
    hookPos: Offset,
    lanternPos: Offset,
    sizeUnit: Float,
    t: Float,
    isAmbientMode: Boolean = false
) {
    val woodC = MorandiPalette.adapt(MorandiPalette.WoodHandle, isAmbientMode)
    val glowC = MorandiPalette.adapt(MorandiPalette.LanternGlow, isAmbientMode)
    val tasselC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)

    // Warm protective halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowC.copy(alpha = if (isAmbientMode) 0.22f else 0.42f), glowC.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(lanternPos.x, lanternPos.y + sizeUnit * 0.2f),
            radius = sizeUnit * 2.1f
        ),
        radius = sizeUnit * 2.1f,
        center = Offset(lanternPos.x, lanternPos.y + sizeUnit * 0.2f)
    )

    // Hanging cord + wooden handle cap
    drawLine(woodC, hookPos, lanternPos, 1.5f)
    val lw = sizeUnit * 0.30f
    val lh = sizeUnit * 0.38f
    drawRoundRect(woodC, Offset(lanternPos.x - lw * 0.44f, lanternPos.y - 2f), Size(lw * 0.88f, 3.5f), CornerRadius(1.5f, 1.5f))
    // Glowing globe with subtle ribs
    drawRoundRect(glowC, Offset(lanternPos.x - lw * 0.5f, lanternPos.y + 1.5f), Size(lw, lh), CornerRadius(lw * 0.38f, lw * 0.38f))
    drawLine(woodC.copy(alpha = 0.35f), Offset(lanternPos.x, lanternPos.y + 2f), Offset(lanternPos.x, lanternPos.y + lh + 1f), 1f)
    drawLine(woodC.copy(alpha = 0.35f), Offset(lanternPos.x - lw * 0.46f, lanternPos.y + lh * 0.52f), Offset(lanternPos.x + lw * 0.46f, lanternPos.y + lh * 0.52f), 1f)
    // Bottom wood ring & swaying red tassel
    drawRoundRect(woodC, Offset(lanternPos.x - lw * 0.42f, lanternPos.y + lh + 1f), Size(lw * 0.84f, 3f), CornerRadius(1f, 1f))
    val sway = sin(t * 2.8f) * 3.5f
    drawLine(tasselC, Offset(lanternPos.x, lanternPos.y + lh + 4f), Offset(lanternPos.x + sway, lanternPos.y + lh + 13f), 2.2f, StrokeCap.Round)
}

internal fun DrawScope.drawPicnicMat(
    cx: Float,
    horizonY: Float,
    width: Float,
    isAmbientMode: Boolean = false
) {
    val baseC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val checkC = MorandiPalette.adapt(MorandiPalette.DustyRose, isAmbientMode)
    drawRoundRect(baseC.copy(alpha = 0.72f), Offset(cx - width * 0.5f, horizonY - 5f), Size(width, 7f), CornerRadius(3f, 3f))
    val cols = 8
    val segW = width / cols
    for (i in 0 until cols step 2) {
        drawRect(checkC.copy(alpha = 0.58f), Offset(cx - width * 0.5f + i * segW, horizonY - 5f), Size(segW, 7f))
    }
    // Tiny woven basket
    val basketC = MorandiPalette.adapt(MorandiPalette.KhakiCoat, isAmbientMode)
    drawRoundRect(basketC, Offset(cx + width * 0.26f, horizonY - 14f), Size(16f, 11f), CornerRadius(2.5f, 2.5f))
    drawArc(basketC, 180f, 180f, false, Offset(cx + width * 0.28f, horizonY - 19f), Size(12f, 10f), style = Stroke(1.6f))
}

internal fun DrawScope.drawDetailedSnowman(
    cx: Float,
    horizonY: Float,
    unitH: Float,
    isAmbientMode: Boolean = false
) {
    val snowC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val scarfC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)
    val noseC = MorandiPalette.adapt(MorandiPalette.CarrotOrange, isAmbientMode)
    val btnC = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode)
    val hatC = MorandiPalette.adapt(MorandiPalette.HazeBlue, isAmbientMode)

    val baseR = unitH * 0.28f
    val midR = unitH * 0.20f
    val headR = unitH * 0.135f
    val midY = horizonY - baseR * 1.65f - midR * 0.45f
    val headY = midY - midR * 1.0f - headR * 0.65f

    // Stick arms
    drawLine(btnC, Offset(cx - midR * 0.8f, midY), Offset(cx - midR * 1.85f, midY - midR * 0.6f), 1.8f, StrokeCap.Round)
    drawLine(btnC, Offset(cx + midR * 0.8f, midY), Offset(cx + midR * 1.85f, midY - midR * 0.5f), 1.8f, StrokeCap.Round)

    drawCircle(snowC, baseR, Offset(cx, horizonY - baseR * 0.88f))
    drawCircle(snowC, midR, Offset(cx, midY))
    drawCircle(snowC, headR, Offset(cx, headY))

    // Coal buttons
    drawCircle(btnC, 2f, Offset(cx, midY - midR * 0.28f))
    drawCircle(btnC, 2f, Offset(cx, midY + midR * 0.28f))

    // Brick-red scarf
    drawLine(scarfC, Offset(cx - midR * 0.68f, headY + headR * 0.92f), Offset(cx + midR * 0.68f, headY + headR * 0.92f), 4f, StrokeCap.Round)
    drawLine(scarfC, Offset(cx + midR * 0.35f, headY + headR * 0.92f), Offset(cx + midR * 0.52f, headY + headR * 1.85f), 3.4f, StrokeCap.Round)

    // Carrot nose & eyes
    drawCircle(btnC, 1.5f, Offset(cx + headR * 0.28f, headY - headR * 0.18f))
    drawPath(
        Path().apply {
            moveTo(cx + headR * 0.55f, headY - 1.5f)
            lineTo(cx + headR * 1.55f, headY + 1f)
            lineTo(cx + headR * 0.55f, headY + 2.8f)
            close()
        },
        noseC
    )

    // Cozy hat
    drawArc(hatC, 180f, 180f, true, Offset(cx - headR * 1.05f, headY - headR * 1.35f), Size(headR * 2.1f, headR * 1.4f))
}

internal fun DrawScope.drawDetailedFeather(center: Offset, angleDeg: Float, color: Color, shaftColor: Color) {
    withTransform({ rotate(angleDeg, pivot = center) }) {
        drawOval(color, Offset(center.x - 6f, center.y - 2.3f), Size(12f, 4.6f))
        drawLine(shaftColor, Offset(center.x - 7.5f, center.y), Offset(center.x + 6.5f, center.y), 1f, StrokeCap.Round)
    }
}

internal fun DrawScope.drawSoapBubble(center: Offset, radius: Float, isAmbientMode: Boolean) {
    val rimA = if (isAmbientMode) 0.28f else 0.56f
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                MorandiPalette.SakuraPink.copy(alpha = rimA),
                MorandiPalette.SkyCyan.copy(alpha = rimA),
                MorandiPalette.CreamYellow.copy(alpha = rimA),
                MorandiPalette.SakuraPink.copy(alpha = rimA)
            ),
            center = center
        ),
        radius = radius,
        center = center,
        style = Stroke(width = 1.35f)
    )
    drawCircle(Color.White.copy(alpha = if (isAmbientMode) 0.05f else 0.10f), radius, center)
    drawCircle(Color.White.copy(alpha = if (isAmbientMode) 0.30f else 0.68f), radius * 0.22f, Offset(center.x - radius * 0.32f, center.y - radius * 0.32f))
}

internal fun DrawScope.drawDetailedWindmill(
    x: Float,
    horizonY: Float,
    unitH: Float,
    spinRad: Float,
    isAmbientMode: Boolean = false
) {
    val towerC = MorandiPalette.adapt(MorandiPalette.OatBeige, isAmbientMode)
    val redC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)
    val whiteC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val towerH = unitH * 2.05f
    val hub = Offset(x, horizonY - towerH)

    val tower = Path().apply {
        moveTo(x - unitH * 0.25f, horizonY)
        lineTo(x - unitH * 0.09f, hub.y)
        lineTo(x + unitH * 0.09f, hub.y)
        lineTo(x + unitH * 0.25f, horizonY)
        close()
    }
    drawPath(tower, towerC)

    val bladeLen = unitH * 0.94f
    for (b in 0 until 4) {
        val a = spinRad + b * (PI.toFloat() / 2f)
        val mid = Offset(hub.x + cos(a) * bladeLen * 0.52f, hub.y + sin(a) * bladeLen * 0.52f)
        val tip = Offset(hub.x + cos(a) * bladeLen, hub.y + sin(a) * bladeLen)
        drawLine(whiteC, hub, tip, 2.4f, StrokeCap.Round)
        drawLine(redC, mid, tip, 5.2f, StrokeCap.Round)
        drawLine(whiteC, Offset(hub.x + cos(a) * bladeLen * 0.30f, hub.y + sin(a) * bladeLen * 0.30f), mid, 4.6f, StrokeCap.Round)
    }
    drawCircle(redC, 4f, hub)
}
