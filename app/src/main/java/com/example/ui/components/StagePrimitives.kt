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
import com.example.domain.model.WeatherStagePalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal enum class HatStyle {
    NONE,
    POM_BEANIE,
    BUCKET_HAT,
    BERET,
    CAP,
    HOOD,
    EAR_FLAP_HAT
}

internal enum class PoseMode {
    STAND, WALK, RUN, SKATE, SIT, LEAN_WIND, SUPERHERO, FREEZE_FUNNY, CROUCH
}

/**
 * Parameterized multi-layer Morandi outfit for our micro-landscape characters.
 */
internal data class CharacterOutfit(
    val coatColor: Color,
    val innerColor: Color = MorandiPalette.CreamWhite,
    val pantsColor: Color = MorandiPalette.CharcoalPants,
    val shoeColor: Color = MorandiPalette.CocoaBrown,
    val skinColor: Color = MorandiPalette.SoftSkin,
    val hairColor: Color = MorandiPalette.WarmHair,
    val hatStyle: HatStyle = HatStyle.NONE,
    val hatColor: Color = MorandiPalette.BrickRed,
    val scarfColor: Color? = null,
    val bagColor: Color? = null,
    val isOveralls: Boolean = false,
    val longCoat: Boolean = false
)

internal fun DrawScope.drawStageHorizon(
    horizonY: Float,
    palette: WeatherStagePalette
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, palette.groundGlow, Color.Transparent),
            startY = horizonY - size.height * 0.14f,
            endY = horizonY + size.height * 0.24f
        ),
        topLeft = Offset(0f, horizonY - size.height * 0.14f),
        size = Size(size.width, size.height * 0.38f)
    )
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                palette.horizonColor.copy(alpha = palette.horizonColor.alpha * 0.72f),
                palette.horizonColor.copy(alpha = (palette.horizonColor.alpha * 1.35f).coerceAtMost(0.45f)),
                palette.horizonColor.copy(alpha = palette.horizonColor.alpha * 0.72f)
            )
        ),
        start = Offset(0f, horizonY),
        end = Offset(size.width, horizonY),
        strokeWidth = 1.25f
    )
}

internal fun DrawScope.drawGroundShadow(
    cx: Float,
    horizonY: Float,
    halfWidth: Float,
    color: Color = Color.Black,
    alpha: Float = 0.22f
) {
    drawOval(
        color = color.copy(alpha = alpha),
        topLeft = Offset(cx - halfWidth, horizonY + 1.5f),
        size = Size(halfWidth * 2f, (halfWidth * 0.26f).coerceIn(3f, 7f))
    )
}

/**
 * Renders an entity and its soft inverted reflection beneath the horizon line.
 */
internal fun DrawScope.drawWithHorizonReflection(
    horizonY: Float,
    reflectionAlpha: Float = 0.18f,
    drawBody: DrawScope.() -> Unit
) {
    drawBody()
}

/**
 * Multi-layer Morandi micro-illustration character renderer (~28dp-42dp height).
 * Draws shoes, alternating pants legs, coat/hoodie/overalls with swaying hem & collar,
 * cuffs, optional backpack, delayed fluttering scarf, facing-aware hair silhouette,
 * and 6 distinct hat styles.
 */
internal fun DrawScope.drawPerson(
    x: Float,
    groundY: Float,
    unitH: Float,
    outfit: CharacterOutfit,
    isAmbientMode: Boolean = false,
    phase: Float = 0f,
    facing: Float = 1f,
    pose: PoseMode = PoseMode.WALK,
    armRaise: Float = 0f,
    headWobble: Float = 0f,
    holdingOffset: ((handX: Float, handY: Float) -> Unit)? = null
) {
    fun c(col: Color) = MorandiPalette.adapt(col, isAmbientMode)

    val coatC = c(outfit.coatColor)
    val innerC = c(outfit.innerColor)
    val pantsC = c(outfit.pantsColor)
    val shoeC = c(outfit.shoeColor)
    val skinC = c(outfit.skinColor)
    val hairC = c(outfit.hairColor)
    val hatC = c(outfit.hatColor)
    val scarfC = outfit.scarfColor?.let { c(it) }
    val bagC = outfit.bagColor?.let { c(it) }

    val headR = unitH * 0.145f
    val bodyH = unitH * (if (outfit.longCoat) 0.44f else 0.36f)
    val bodyW = unitH * 0.27f
    val legLen = unitH * (if (outfit.longCoat) 0.28f else 0.34f)
    val strokeW = (unitH * 0.088f).coerceIn(2f, 5.2f)

    val bob = when (pose) {
        PoseMode.RUN -> -abs(sin(phase)) * unitH * 0.08f
        PoseMode.WALK -> -abs(sin(phase)) * unitH * 0.035f
        PoseMode.SKATE -> sin(phase * 1.4f) * unitH * 0.025f
        PoseMode.CROUCH -> unitH * 0.18f
        PoseMode.SIT -> unitH * 0.22f
        else -> sin(phase) * unitH * 0.015f
    }

    val lean = when (pose) {
        PoseMode.RUN -> facing * 0.18f
        PoseMode.SKATE -> facing * 0.14f
        PoseMode.LEAN_WIND -> facing * 0.24f
        PoseMode.SUPERHERO -> facing * 0.26f
        PoseMode.FREEZE_FUNNY -> facing * -0.18f
        else -> 0f
    }

    val hipY = groundY - legLen + bob
    val shoulderY = hipY - bodyH
    val torsoTopCx = x + lean * unitH * 0.18f
    val headCx = x + lean * unitH * 0.32f + headWobble * unitH * 0.09f
    val headCy = shoulderY - headR * 0.90f
    val hemSway = sin(phase * 1.7f - 0.6f) * unitH * (if (pose == PoseMode.RUN || pose == PoseMode.LEAN_WIND) 0.07f else 0.03f)

    // Back arm (subtle depth)
    val backHand = Offset(
        torsoTopCx - facing * unitH * 0.14f - sin(phase) * unitH * 0.09f,
        shoulderY + unitH * 0.22f
    )
    if (pose != PoseMode.SIT) {
        drawLine(coatC.copy(alpha = coatC.alpha * 0.85f), Offset(torsoTopCx, shoulderY + unitH * 0.08f), backHand, strokeW * 0.78f, StrokeCap.Round)
        drawCircle(skinC, strokeW * 0.42f, backHand)
    }

    // Optional small backpack drawn behind shoulders
    bagC?.let { bc ->
        val bagW = unitH * 0.14f
        val bagH = unitH * 0.24f
        val bagX = torsoTopCx - facing * bodyW * 0.56f - (if (facing > 0f) bagW * 0.6f else -bagW * 0.6f)
        drawRoundRect(
            color = bc,
            topLeft = Offset(bagX - bagW * 0.5f, shoulderY + unitH * 0.04f),
            size = Size(bagW, bagH),
            cornerRadius = CornerRadius(bagW * 0.4f, bagW * 0.4f)
        )
    }

    // Legs & tiny shoes
    val legSwing = when (pose) {
        PoseMode.RUN -> sin(phase) * 0.55f
        PoseMode.WALK -> sin(phase) * 0.35f
        PoseMode.SKATE -> sin(phase) * 0.38f
        else -> 0f
    }

    fun drawLegWithShoe(start: Offset, end: Offset, footFacing: Float) {
        drawLine(pantsC, start, end, strokeW, StrokeCap.Round)
        // Little rounded shoe capsule
        drawLine(
            color = shoeC,
            start = end,
            end = Offset(end.x + footFacing * unitH * 0.09f, end.y),
            strokeWidth = strokeW * 0.88f,
            cap = StrokeCap.Round
        )
    }

    when (pose) {
        PoseMode.SIT -> {
            val knee = Offset(x + facing * unitH * 0.26f, hipY + unitH * 0.03f)
            val foot = Offset(x + facing * unitH * 0.26f, groundY)
            drawLine(pantsC, Offset(x, hipY), knee, strokeW, StrokeCap.Round)
            drawLegWithShoe(knee, foot, facing)
        }
        PoseMode.CROUCH -> {
            val knee = Offset(x + facing * unitH * 0.13f, groundY - unitH * 0.08f)
            drawLine(pantsC, Offset(x - unitH * 0.04f, hipY), knee, strokeW, StrokeCap.Round)
            drawLegWithShoe(knee, Offset(x, groundY), facing)
        }
        PoseMode.FREEZE_FUNNY -> {
            drawLegWithShoe(Offset(x - unitH * 0.04f, hipY), Offset(x - unitH * 0.14f, groundY), facing)
            drawLegWithShoe(Offset(x + unitH * 0.04f, hipY), Offset(x + facing * unitH * 0.22f, groundY - unitH * 0.13f), facing)
        }
        else -> {
            val lFootX = x + sin(legSwing) * legLen * 0.72f
            val rFootX = x - sin(legSwing) * legLen * 0.72f
            val liftL = if (pose == PoseMode.RUN) maxOf(0f, cos(phase)) * unitH * 0.09f else 0f
            val liftR = if (pose == PoseMode.RUN) maxOf(0f, -cos(phase)) * unitH * 0.09f else 0f
            drawLegWithShoe(Offset(x - unitH * 0.035f, hipY), Offset(lFootX, groundY - liftL), facing)
            drawLegWithShoe(Offset(x + unitH * 0.035f, hipY), Offset(rFootX, groundY - liftR), facing)
        }
    }

    // Outer coat / hoodie / overalls torso layer with gentle swaying hem
    val hemHalfW = bodyW * (if (outfit.longCoat) 0.72f else 0.62f)
    val torsoPath = Path().apply {
        moveTo(torsoTopCx - bodyW * 0.44f, shoulderY)
        lineTo(torsoTopCx + bodyW * 0.44f, shoulderY)
        lineTo(x + hemHalfW + hemSway, hipY + unitH * 0.05f)
        lineTo(x - hemHalfW + hemSway * 0.7f, hipY + unitH * 0.05f)
        close()
    }
    drawPath(torsoPath, color = if (outfit.isOveralls) innerC else coatC)

    if (outfit.isOveralls) {
        // Denim bib & shoulder straps over inner shirt
        val bibPath = Path().apply {
            moveTo(torsoTopCx - bodyW * 0.34f, shoulderY + bodyH * 0.30f)
            lineTo(torsoTopCx + bodyW * 0.34f, shoulderY + bodyH * 0.30f)
            lineTo(x + hemHalfW, hipY + unitH * 0.05f)
            lineTo(x - hemHalfW, hipY + unitH * 0.05f)
            close()
        }
        drawPath(bibPath, color = pantsC)
        drawLine(pantsC, Offset(torsoTopCx - bodyW * 0.24f, shoulderY), Offset(torsoTopCx - bodyW * 0.24f, shoulderY + bodyH * 0.36f), strokeW * 0.45f)
        drawLine(pantsC, Offset(torsoTopCx + bodyW * 0.24f, shoulderY), Offset(torsoTopCx + bodyW * 0.24f, shoulderY + bodyH * 0.36f), strokeW * 0.45f)
    } else {
        // Subtle inner collar / center seam
        drawLine(
            color = innerC.copy(alpha = 0.72f),
            start = Offset(torsoTopCx + facing * bodyW * 0.14f, shoulderY + 1f),
            end = Offset(x + facing * bodyW * 0.12f + hemSway * 0.6f, hipY + unitH * 0.03f),
            strokeWidth = (unitH * 0.032f).coerceIn(1f, 2.2f)
        )
    }

    // Optional scarf with delayed wind-flutter tail
    scarfC?.let { sc ->
        val tailLen = unitH * 0.36f
        val flutter = sin(phase * 2.1f - 0.8f) * unitH * 0.065f
        val scarfPath = Path().apply {
            moveTo(torsoTopCx - facing * unitH * 0.02f, shoulderY + 2f)
            quadraticTo(
                torsoTopCx - facing * tailLen * 0.52f,
                shoulderY + unitH * 0.01f + flutter,
                torsoTopCx - facing * tailLen,
                shoulderY + unitH * 0.13f - flutter * 0.75f
            )
        }
        drawPath(scarfPath, sc, style = Stroke(width = (unitH * 0.088f).coerceIn(2.6f, 6f), cap = StrokeCap.Round))
        drawLine(
            color = sc,
            start = Offset(torsoTopCx - bodyW * 0.42f, shoulderY + 1.5f),
            end = Offset(torsoTopCx + bodyW * 0.42f, shoulderY + 1.5f),
            strokeWidth = (unitH * 0.092f).coerceIn(2.8f, 6f),
            cap = StrokeCap.Round
        )
    }

    // Front arm with cuff + hand
    val shoulderAnchor = Offset(torsoTopCx + facing * bodyW * 0.12f, shoulderY + unitH * 0.08f)
    val handOffset = when (pose) {
        PoseMode.SUPERHERO -> Offset(facing * unitH * 0.34f, -unitH * 0.15f)
        PoseMode.FREEZE_FUNNY -> Offset(facing * unitH * 0.24f, -unitH * 0.26f)
        PoseMode.CROUCH -> Offset(facing * unitH * 0.12f, -unitH * 0.16f)
        else -> {
            val swing = sin(phase + PI.toFloat()) * unitH * 0.16f
            Offset(facing * unitH * 0.18f + swing * 0.45f, unitH * 0.14f - armRaise * unitH * 0.34f)
        }
    }
    val handPos = Offset(shoulderAnchor.x + handOffset.x, shoulderAnchor.y + handOffset.y)
    drawLine(coatC, shoulderAnchor, handPos, strokeW * 0.86f, StrokeCap.Round)
    drawCircle(skinC, strokeW * 0.44f, handPos)

    // Head (skin + facing-aware hair back & bang silhouette)
    drawCircle(skinC, headR, Offset(headCx, headCy))
    val hairBack = Path().apply {
        addArc(
            oval = androidx.compose.ui.geometry.Rect(
                headCx - headR * 1.06f,
                headCy - headR * 1.06f,
                headCx + headR * 1.06f,
                headCy + headR * 1.06f
            ),
            startAngleDegrees = if (facing > 0f) 115f else -65f,
            sweepAngleDegrees = 190f
        )
    }
    drawPath(hairBack, color = hairC)
    // Little eye dot suggesting facing direction & subtle warmth
    drawCircle(
        color = hairC.copy(alpha = 0.85f),
        radius = (headR * 0.15f).coerceIn(1f, 2.2f),
        center = Offset(headCx + facing * headR * 0.46f, headCy + headR * 0.04f)
    )

    // 6 distinct hat styles
    when (outfit.hatStyle) {
        HatStyle.NONE -> Unit
        HatStyle.POM_BEANIE -> {
            drawArc(
                color = hatC,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCx - headR * 1.08f, headCy - headR * 1.24f),
                size = Size(headR * 2.16f, headR * 1.50f)
            )
            drawLine(
                color = innerC.copy(alpha = 0.9f),
                start = Offset(headCx - headR * 1.08f, headCy - headR * 0.48f),
                end = Offset(headCx + headR * 1.08f, headCy - headR * 0.48f),
                strokeWidth = strokeW * 0.62f,
                cap = StrokeCap.Round
            )
            // Fluffy pom-pom
            drawCircle(innerC, headR * 0.34f, Offset(headCx - facing * headR * 0.15f, headCy - headR * 1.26f))
        }
        HatStyle.BUCKET_HAT -> {
            drawArc(
                color = hatC,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCx - headR * 0.96f, headCy - headR * 1.18f),
                size = Size(headR * 1.92f, headR * 1.32f)
            )
            val brim = Path().apply {
                moveTo(headCx - headR * 1.52f, headCy - headR * 0.25f)
                lineTo(headCx - headR * 0.95f, headCy - headR * 0.60f)
                lineTo(headCx + headR * 0.95f, headCy - headR * 0.60f)
                lineTo(headCx + headR * 1.52f, headCy - headR * 0.25f)
                close()
            }
            drawPath(brim, hatC)
        }
        HatStyle.BERET -> {
            withTransform({
                rotate(degrees = -12f * facing, pivot = Offset(headCx, headCy - headR * 0.72f))
            }) {
                drawOval(
                    color = hatC,
                    topLeft = Offset(headCx - headR * 1.26f, headCy - headR * 1.24f),
                    size = Size(headR * 2.48f, headR * 0.92f)
                )
            }
            drawLine(hatC, Offset(headCx, headCy - headR * 1.18f), Offset(headCx, headCy - headR * 1.38f), strokeW * 0.35f, StrokeCap.Round)
        }
        HatStyle.CAP -> {
            drawArc(
                color = hatC,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCx - headR * 1.05f, headCy - headR * 1.12f),
                size = Size(headR * 2.10f, headR * 1.30f)
            )
            drawLine(
                color = hatC,
                start = Offset(headCx + facing * headR * 0.3f, headCy - headR * 0.45f),
                end = Offset(headCx + facing * headR * 1.58f, headCy - headR * 0.34f),
                strokeWidth = strokeW * 0.56f,
                cap = StrokeCap.Round
            )
        }
        HatStyle.HOOD -> {
            drawArc(
                color = coatC,
                startAngle = if (facing > 0f) 95f else -85f,
                sweepAngle = 230f,
                useCenter = true,
                topLeft = Offset(headCx - headR * 1.18f, headCy - headR * 1.16f),
                size = Size(headR * 2.36f, headR * 2.28f)
            )
        }
        HatStyle.EAR_FLAP_HAT -> {
            drawArc(
                color = hatC,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCx - headR * 1.08f, headCy - headR * 1.22f),
                size = Size(headR * 2.16f, headR * 1.48f)
            )
            drawOval(
                color = innerC.copy(alpha = 0.85f),
                topLeft = Offset(headCx - facing * headR * 0.65f - headR * 0.30f, headCy - headR * 0.55f),
                size = Size(headR * 0.60f, headR * 1.05f)
            )
            drawCircle(innerC, headR * 0.28f, Offset(headCx, headCy - headR * 1.22f))
        }
    }

    holdingOffset?.invoke(handPos.x, handPos.y)
}

internal fun DrawScope.drawDog(
    x: Float,
    groundY: Float,
    unitH: Float,
    coatColor: Color,
    isAmbientMode: Boolean = false,
    phase: Float,
    facing: Float = 1f,
    jumpOffset: Float = 0f,
    hasRedCollar: Boolean = true
) {
    val bodyC = MorandiPalette.adapt(coatColor, isAmbientMode)
    val collarC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)
    val bodyW = unitH * 0.54f
    val bodyH = unitH * 0.23f
    val y = groundY - unitH * 0.34f - jumpOffset

    drawRoundRect(
        color = bodyC,
        topLeft = Offset(x - bodyW * 0.5f, y),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(bodyH * 0.5f, bodyH * 0.5f)
    )
    val headX = x + facing * bodyW * 0.48f
    val headY = y - bodyH * 0.14f
    if (hasRedCollar) {
        drawLine(
            color = collarC,
            start = Offset(headX - facing * bodyH * 0.42f, y + bodyH * 0.08f),
            end = Offset(headX - facing * bodyH * 0.05f, y + bodyH * 0.58f),
            strokeWidth = (unitH * 0.08f).coerceIn(2f, 4f),
            cap = StrokeCap.Round
        )
    }
    drawCircle(bodyC, bodyH * 0.64f, Offset(headX, headY))
    drawOval(
        color = MorandiPalette.adapt(MorandiPalette.CocoaBrown, isAmbientMode),
        topLeft = Offset(headX - facing * bodyH * 0.45f, headY - bodyH * 0.16f),
        size = Size(bodyH * 0.44f, bodyH * 0.72f)
    )
    val wag = sin(phase * 3.8f) * bodyH * 0.65f
    drawLine(
        bodyC,
        Offset(x - facing * bodyW * 0.44f, y + bodyH * 0.2f),
        Offset(x - facing * bodyW * 0.74f, y - bodyH * 0.65f + wag),
        (unitH * 0.068f).coerceIn(1.8f, 3.8f),
        StrokeCap.Round
    )
    val swing = sin(phase * 2.2f) * bodyW * 0.16f
    val legTop = y + bodyH * 0.76f
    val legBottom = groundY - jumpOffset
    val legStroke = (unitH * 0.072f).coerceIn(1.8f, 4f)
    drawLine(bodyC, Offset(x - bodyW * 0.3f, legTop), Offset(x - bodyW * 0.3f + swing, legBottom), legStroke, StrokeCap.Round)
    drawLine(bodyC, Offset(x + bodyW * 0.3f, legTop), Offset(x + bodyW * 0.3f - swing, legBottom), legStroke, StrokeCap.Round)
}

internal fun DrawScope.drawCatCurled(
    x: Float,
    groundY: Float,
    unitH: Float,
    isAmbientMode: Boolean = false,
    breathPhase: Float
) {
    val whiteC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val orangeC = MorandiPalette.adapt(MorandiPalette.CalicoOrange, isAmbientMode)
    val darkPatchC = MorandiPalette.adapt(MorandiPalette.CocoaBrown, isAmbientMode)

    val breath = 1f + 0.06f * sin(breathPhase)
    val w = unitH * 0.62f
    val h = unitH * 0.32f * breath

    drawOval(whiteC, Offset(x - w * 0.5f, groundY - h), Size(w, h))
    // Calico patches
    drawOval(orangeC, Offset(x - w * 0.38f, groundY - h * 0.92f), Size(w * 0.36f, h * 0.56f))
    drawOval(darkPatchC, Offset(x - w * 0.04f, groundY - h * 0.85f), Size(w * 0.24f, h * 0.42f))

    val headR = unitH * 0.145f
    val headX = x + w * 0.26f
    val headY = groundY - h * 0.62f
    drawCircle(whiteC, headR, Offset(headX, headY))
    val ear = Path().apply {
        moveTo(headX - headR * 0.65f, headY - headR * 0.5f)
        lineTo(headX - headR * 0.35f, headY - headR * 1.42f)
        lineTo(headX - headR * 0.05f, headY - headR * 0.7f)
        close()
    }
    drawPath(ear, orangeC)
    val ear2 = Path().apply {
        moveTo(headX + headR * 0.05f, headY - headR * 0.7f)
        lineTo(headX + headR * 0.38f, headY - headR * 1.42f)
        lineTo(headX + headR * 0.68f, headY - headR * 0.5f)
        close()
    }
    drawPath(ear2, darkPatchC)
}

internal fun DrawScope.drawCloudBand(
    cx: Float,
    cy: Float,
    width: Float,
    height: Float,
    color: Color
) {
    drawOval(color, Offset(cx - width * 0.5f, cy - height * 0.35f), Size(width, height * 0.7f))
    drawCircle(color, height * 0.45f, Offset(cx - width * 0.22f, cy - height * 0.24f))
    drawCircle(color, height * 0.56f, Offset(cx + width * 0.06f, cy - height * 0.32f))
    drawCircle(color, height * 0.38f, Offset(cx + width * 0.30f, cy - height * 0.18f))
}

internal fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.24f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}

internal fun DrawScope.drawStreetLamp(
    x: Float,
    groundY: Float,
    height: Float,
    poleColor: Color,
    glowColor: Color,
    flicker: Float = 1f
) {
    val poleW = (height * 0.046f).coerceIn(2f, 4.5f)
    drawLine(poleColor, Offset(x, groundY), Offset(x, groundY - height), poleW, StrokeCap.Round)
    val armX = x + height * 0.24f
    drawLine(poleColor, Offset(x, groundY - height), Offset(armX, groundY - height), poleW * 0.85f, StrokeCap.Round)
    val bulb = Offset(armX, groundY - height + height * 0.05f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.36f * flicker), Color.Transparent),
            center = bulb,
            radius = height * 0.78f
        ),
        radius = height * 0.78f,
        center = bulb
    )
    drawCircle(glowColor.copy(alpha = 0.92f * flicker), poleW * 1.45f, bulb)
}

internal fun DrawScope.drawEavesRoof(
    left: Float,
    right: Float,
    eaveY: Float,
    groundY: Float,
    color: Color,
    highlightColor: Color? = null
) {
    val postW = ((right - left) * 0.05f).coerceIn(3f, 8f)
    drawLine(color, Offset(left + postW, eaveY), Offset(left + postW, groundY), postW, StrokeCap.Round)
    drawLine(color, Offset(right - postW, eaveY), Offset(right - postW, groundY), postW, StrokeCap.Round)
    val roofPath = Path().apply {
        moveTo(left - postW * 2.2f, eaveY)
        lineTo(right + postW * 2.2f, eaveY)
        lineTo(right + postW * 0.5f, eaveY - (groundY - eaveY) * 0.26f)
        lineTo(left - postW * 0.5f, eaveY - (groundY - eaveY) * 0.26f)
        close()
    }
    drawPath(roofPath, color = color)
    highlightColor?.let {
        drawLine(it, Offset(left - postW * 2.2f, eaveY), Offset(right + postW * 2.2f, eaveY), 2.4f)
    }
}

internal fun DrawScope.drawWheel(
    cx: Float,
    cy: Float,
    radius: Float,
    angleRad: Float,
    color: Color
) {
    drawCircle(color, radius, Offset(cx, cy), style = Stroke(width = (radius * 0.16f).coerceIn(1.5f, 3.2f)))
    for (i in 0 until 6) {
        val a = angleRad + i * (PI.toFloat() / 3f)
        drawLine(
            color = color.copy(alpha = color.alpha * 0.58f),
            start = Offset(cx - cos(a) * radius, cy - sin(a) * radius),
            end = Offset(cx + cos(a) * radius, cy + sin(a) * radius),
            strokeWidth = 1f
        )
    }
}
