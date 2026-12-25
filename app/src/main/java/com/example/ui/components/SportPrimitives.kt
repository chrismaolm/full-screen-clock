package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.domain.model.SportPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal data class AthleteOutfit(
    val jerseyColor: Color,
    val accentColor: Color,
    val shortsColor: Color,
    val shoeColor: Color,
    val headbandColor: Color? = null,
    val sleeveColor: Color? = null,
    val sockColor: Color? = null,
    val hasShinGuard: Boolean = false,
    val jerseyNumber: String? = null
)

/**
 * Full 3D pose passed to [drawAerialAthlete60] so every joint evolves continuously from
 * biological kinematics (counter-rotation, grounded planted feet, 2-bone IK limbs).
 */
internal data class AerialAthletePose(
    val pos: Vec3,                 // Ground projection center (x, y = jump height above ground, z)
    val facingX: Float = 1f,       // +1 facing right, -1 facing left
    val yawRad: Float = 0f,        // Hip rotation around vertical axis
    val torsoTwistRad: Float = 0f, // Shoulder counter-twist relative to hips
    val leanForward: Float = 0f,   // Pitch forward/back (+ forward lean)
    val crouch: Float = 0f,        // 0 = upright, 1 = deep athletic crouch
    val leftFoot: Vec3,            // Exact world-space foot position
    val rightFoot: Vec3,
    val leftHand: Vec3,            // Exact world-space hand position
    val rightHand: Vec3,
    val headLag: Vec3 = Vec3(0f, 0f, 0f),
    val velocityHint: Offset = Offset.Zero, // Drives cloth/headband tail lag
    val shoeSquash: Float = 1f,
    val waveTime: Float = 0f
)

/**
 * Renders a fluid, non-robotic athlete from a true 60° elevated aerial perspective with:
 * - Soft contact shadow anchored to ground plane `(x, 0, z)` scaling with altitude
 * - Hip-to-shoulder counter-rotation and foreshortened aerial proportions
 * - Analytical 2-bone IK legs and arms (natural bent knees & elbows)
 * - Rich procedural fabric textures (knit mesh cross-weave, drape folds, seams, ribbing)
 */
internal fun DrawScope.drawAerialAthlete60(
    cam: AerialCamera60,
    pose: AerialAthletePose,
    bodyHeightWorld: Float,
    outfit: AthleteOutfit,
    isAmbient: Boolean,
    drawLeftHandGear: (DrawScope.(handPos: Offset, scalePx: Float) -> Unit)? = null,
    drawRightHandGear: (DrawScope.(handPos: Offset, scalePx: Float) -> Unit)? = null
) {
    fun c(col: Color, a: Float = 1f) = SportPalette.adapt(col, isAmbient, a)

    val jerseyC = c(outfit.jerseyColor)
    val accentC = c(outfit.accentColor)
    val shortsC = c(outfit.shortsColor)
    val shoeC = c(outfit.shoeColor)
    val skinC = c(SportPalette.SoftSkin)
    val hairC = c(SportPalette.WarmHair)
    val shadeC = c(SportPalette.FabricShade, if (isAmbient) 0.28f else 0.22f)
    val sheenC = c(SportPalette.FabricSheen, if (isAmbient) 0.14f else 0.26f)

    val s = cam.pxScale(pose.pos.z)
    val hWorld = bodyHeightWorld
    val facing = if (pose.facingX >= 0f) 1f else -1f

    // 1. Multi-layer soft contact shadow anchored strictly on ground (y = 0)
    val altNorm = (pose.pos.y / (hWorld * 1.1f)).coerceIn(0f, 1.2f)
    val shadowScale = (1f - altNorm * 0.42f).coerceIn(0.38f, 1.05f)
    val shadowSpread = 1f + altNorm * 0.35f
    val shadowRx = hWorld * 0.28f * shadowSpread
    val shadowRz = hWorld * 0.19f * shadowSpread
    val shadowCenter = cam.ground(pose.pos.x + altNorm * 3f, pose.pos.z + altNorm * 1.5f)
    val shadowA = (if (isAmbient) 0.16f else 0.28f) * shadowScale
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = shadowA), Color.Black.copy(alpha = shadowA * 0.4f), Color.Transparent),
            center = shadowCenter,
            radius = maxOf(6f, shadowRx * s)
        ),
        topLeft = Offset(shadowCenter.x - shadowRx * s, shadowCenter.y - shadowRz * s * AerialCamera60.COS_60 * 1.25f),
        size = Size(shadowRx * 2f * s, shadowRz * 2f * s * AerialCamera60.COS_60 * 1.25f)
    )

    // 2. Build 3D anatomical anchors with hip-shoulder counter-rotation
    val hipHeight = hWorld * (0.44f - pose.crouch * 0.13f)
    val hipWorld = Vec3(pose.pos.x, pose.pos.y + hipHeight, pose.pos.z)
    val torsoLen = hWorld * 0.34f
    val pitchShiftX = facing * sin(pose.leanForward) * torsoLen * 0.85f
    val pitchShiftZ = sin(pose.leanForward * 0.3f) * torsoLen * 0.2f
    val shoulderWorld = Vec3(
        hipWorld.x + pitchShiftX,
        hipWorld.y + cos(pose.leanForward) * torsoLen,
        hipWorld.z + pitchShiftZ
    )

    val hipHalfW = hWorld * 0.125f
    val hipAngle = pose.yawRad
    val hipRightOffset = Vec3(sin(hipAngle) * hipHalfW, 0f, cos(hipAngle) * hipHalfW)
    val leftHipW = hipWorld - hipRightOffset
    val rightHipW = hipWorld + hipRightOffset

    val shoulderHalfW = hWorld * 0.185f
    val shAngle = pose.yawRad + pose.torsoTwistRad
    val shRightOffset = Vec3(sin(shAngle) * shoulderHalfW, 0f, cos(shAngle) * shoulderHalfW)
    val leftShW = shoulderWorld - shRightOffset
    val rightShW = shoulderWorld + shRightOffset

    val headRWorld = hWorld * 0.138f
    val headWorld = Vec3(
        shoulderWorld.x + facing * sin(pose.leanForward) * headRWorld * 0.9f + pose.headLag.x,
        shoulderWorld.y + headRWorld * 1.15f + pose.headLag.y,
        shoulderWorld.z + pose.headLag.z
    )

    // Project key joints to 60° aerial screen space
    val hipP = cam.project(hipWorld)
    val shP = cam.project(shoulderWorld)
    val lHipP = cam.project(leftHipW)
    val rHipP = cam.project(rightHipW)
    val lShP = cam.project(leftShW)
    val rShP = cam.project(rightShW)
    val lFootP = cam.project(pose.leftFoot)
    val rFootP = cam.project(pose.rightFoot)
    val lHandP = cam.project(pose.leftHand)
    val rHandP = cam.project(pose.rightHand)
    val headP = cam.project(headWorld)
    val headRPx = (headRWorld * s).coerceIn(4.5f, 18f)
    val limbW = (hWorld * 0.088f * s).coerceIn(2.8f, 7.6f)
    val upperLegLen = hWorld * 0.25f * s
    val lowerLegLen = hWorld * 0.24f * s
    val upperArmLen = hWorld * 0.19f * s
    val lowerArmLen = hWorld * 0.19f * s

    // Helper: draw IK leg with textured sock, shin guard, and stitched sneaker
    fun drawIKLeg(hipPx: Offset, footPx: Offset, bendSide: Float, isNear: Boolean) {
        val kneePx = solve2BoneIK(hipPx, footPx, upperLegLen, lowerLegLen, bendSide)
        val legShade = if (isNear) skinC else skinC.copy(alpha = skinC.alpha * 0.86f)

        val thighPath = Path().apply { moveTo(hipPx.x, hipPx.y); lineTo(kneePx.x, kneePx.y) }
        val calfPath = Path().apply { moveTo(kneePx.x, kneePx.y); lineTo(footPx.x, footPx.y) }
        drawPath(thighPath, legShade, style = Stroke(limbW * 1.04f, cap = StrokeCap.Round))
        drawPath(calfPath, legShade, style = Stroke(limbW * 0.90f, cap = StrokeCap.Round))
        // Subtle calf highlight from upper-left sky light
        drawLine(sheenC.copy(alpha = sheenC.alpha * 0.45f), kneePx, Offset((kneePx.x + footPx.x) * 0.5f, (kneePx.y + footPx.y) * 0.5f), limbW * 0.22f, StrokeCap.Round)

        // Knit sock with ribbed top cuff & optional curved shin guard
        outfit.sockColor?.let { sc ->
            val sockCol = c(sc, if (isNear) 1f else 0.88f)
            val sockStart = Offset(kneePx.x + (footPx.x - kneePx.x) * 0.22f, kneePx.y + (footPx.y - kneePx.y) * 0.22f)
            drawLine(sockCol, sockStart, footPx, limbW * 0.98f, StrokeCap.Round)
            // Ribbed cuff rings
            for (r in 0..1) {
                val u = 0.22f + r * 0.08f
                val rp = Offset(kneePx.x + (footPx.x - kneePx.x) * u, kneePx.y + (footPx.y - kneePx.y) * u)
                drawCircle(accentC.copy(alpha = 0.55f), limbW * 0.48f, rp, style = Stroke(1.0f))
            }
            if (outfit.hasShinGuard) {
                drawLine(
                    accentC.copy(alpha = 0.68f),
                    Offset(sockStart.x + facing * 1.6f, sockStart.y + 1.5f),
                    Offset(footPx.x + facing * 1.4f, footPx.y - 2.2f),
                    limbW * 0.42f,
                    StrokeCap.Round
                )
            }
        }

        drawTexturedSneaker(
            ankle = footPx,
            scalePx = hWorld * s,
            facing = facing,
            upperColor = if (isNear) shoeC else shoeC.copy(alpha = shoeC.alpha * 0.9f),
            accentColor = accentC,
            isAmbient = isAmbient,
            squash = pose.shoeSquash
        )
    }

    // Helper: draw IK arm with elastic ribbed sleeve & cuff stitch
    fun drawIKArm(shPx: Offset, handPx: Offset, bendSide: Float, isNear: Boolean, handGear: (DrawScope.(Offset, Float) -> Unit)?) {
        val elbowPx = solve2BoneIK(shPx, handPx, upperArmLen, lowerArmLen, bendSide)
        val armCol = if (isNear) skinC else skinC.copy(alpha = skinC.alpha * 0.85f)
        val armPath = Path().apply {
            moveTo(shPx.x, shPx.y)
            quadraticTo(elbowPx.x, elbowPx.y, handPx.x, handPx.y)
        }
        drawPath(armPath, armCol, style = Stroke(limbW * 0.84f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        outfit.sleeveColor?.let { sc ->
            val sleeveC = c(sc, if (isNear) 0.98f else 0.84f)
            val sleeveEnd = Offset(elbowPx.x + (handPx.x - elbowPx.x) * 0.62f, elbowPx.y + (handPx.y - elbowPx.y) * 0.62f)
            val sleevePath = Path().apply {
                moveTo(shPx.x, shPx.y)
                quadraticTo(elbowPx.x, elbowPx.y, sleeveEnd.x, sleeveEnd.y)
            }
            drawPath(sleevePath, sleeveC, style = Stroke(limbW * 0.96f, cap = StrokeCap.Round))
            // Ribbed compression weave rings along sleeve
            val segs = 4
            for (k in 1..segs) {
                val u = k.toFloat() / (segs + 1)
                val rx = shPx.x + (sleeveEnd.x - shPx.x) * u
                val ry = shPx.y + (sleeveEnd.y - shPx.y) * u
                drawCircle(sheenC.copy(alpha = 0.24f), limbW * 0.44f, Offset(rx, ry), style = Stroke(0.75f))
            }
            drawCircle(accentC.copy(alpha = 0.60f), limbW * 0.48f, sleeveEnd, style = Stroke(1.05f))
        }

        drawCircle(armCol, limbW * 0.40f, handPx)
        handGear?.invoke(this, handPx, hWorld * s)
    }

    // 3. Painter's order: draw far side limbs first based on world Z depth
    val leftLegNear = pose.leftFoot.z >= pose.rightFoot.z
    val leftArmNear = pose.leftHand.z >= pose.rightHand.z
    val kneeBend = -facing // bends knees forward in screen space
    val elbowBend = facing

    if (leftLegNear) {
        drawIKLeg(rHipP, rFootP, kneeBend, isNear = false)
        drawIKLeg(lHipP, lFootP, kneeBend, isNear = true)
    } else {
        drawIKLeg(lHipP, lFootP, kneeBend, isNear = false)
        drawIKLeg(rHipP, rFootP, kneeBend, isNear = true)
    }

    // 4. Textured athletic shorts with pleats, seam trim & shadow gradient
    val shortsPath = Path().apply {
        val sw = hWorld * 0.16f * s
        val sh = hWorld * 0.135f * s
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                left = hipP.x - sw,
                top = hipP.y - sh * 0.35f,
                right = hipP.x + sw,
                bottom = hipP.y + sh * 0.85f,
                cornerRadius = CornerRadius(sh * 0.42f, sh * 0.42f)
            )
        )
    }
    drawTexturedShorts(shortsPath, hipP, hWorld * 0.32f * s, hWorld * 0.135f * s, shortsC, accentC, shadeC, sheenC)

    // 5. Far arm behind torso
    if (leftArmNear) {
        drawIKArm(rShP, rHandP, elbowBend, isNear = false, drawRightHandGear)
    } else {
        drawIKArm(lShP, lHandP, elbowBend, isNear = false, drawLeftHandGear)
    }

    // 6. Sculpted aerial torso with billowing hem + rich procedural mesh knit texture & cloth folds
    val hemLag = (-pose.velocityHint.x * 0.045f + sin(pose.waveTime * 5.6f) * 1.8f).coerceIn(-6f, 6f)
    val shoulderSpan = maxOf(hWorld * 0.16f * s, abs(rShP.x - lShP.x) * 0.56f)
    val hipSpan = maxOf(hWorld * 0.12f * s, abs(rHipP.x - lHipP.x) * 0.54f)

    val torsoPath = Path().apply {
        moveTo(shP.x - shoulderSpan, shP.y - hWorld * 0.02f * s)
        quadraticTo(shP.x, shP.y - hWorld * 0.075f * s, shP.x + shoulderSpan, shP.y - hWorld * 0.02f * s)
        quadraticTo(
            (shP.x + hipP.x) * 0.5f + shoulderSpan * 0.95f + hemLag * 0.5f,
            (shP.y + hipP.y) * 0.5f,
            hipP.x + hipSpan + hemLag,
            hipP.y + hWorld * 0.03f * s
        )
        quadraticTo(hipP.x + hemLag * 0.6f, hipP.y + hWorld * 0.085f * s, hipP.x - hipSpan + hemLag * 0.7f, hipP.y + hWorld * 0.03f * s)
        quadraticTo(
            (shP.x + hipP.x) * 0.5f - shoulderSpan * 0.95f + hemLag * 0.3f,
            (shP.y + hipP.y) * 0.5f,
            shP.x - shoulderSpan,
            shP.y - hWorld * 0.02f * s
        )
        close()
    }
    drawTexturedJersey(
        torsoPath = torsoPath,
        shCenter = shP,
        hipCenter = hipP,
        shoulderSpan = shoulderSpan,
        baseColor = jerseyC,
        accentColor = accentC,
        shadeColor = shadeC,
        sheenColor = sheenC,
        twistRad = pose.torsoTwistRad,
        waveTime = pose.waveTime
    )

    // 7. Near arm in front of torso
    if (leftArmNear) {
        drawIKArm(lShP, lHandP, elbowBend, isNear = true, drawLeftHandGear)
    } else {
        drawIKArm(rShP, rHandP, elbowBend, isNear = true, drawRightHandGear)
    }

    // 8. Aerial 60° head crown with soft shading, layered hair arcs, and velocity-lagged headband tails
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(sheenC.copy(alpha = 0.25f), skinC, skinC.copy(alpha = skinC.alpha * 0.92f)),
            center = Offset(headP.x - headRPx * 0.28f, headP.y - headRPx * 0.30f),
            radius = headRPx * 1.4f
        ),
        radius = headRPx,
        center = headP
    )
    // Top-view layered hair crown (visible prominently from 60° aerial angle)
    drawOval(
        color = hairC,
        topLeft = Offset(headP.x - headRPx * 0.96f, headP.y - headRPx * 1.02f),
        size = Size(headRPx * 1.92f, headRPx * 1.38f)
    )
    // Subtle curved hair sheen highlights
    drawArc(
        color = sheenC.copy(alpha = 0.24f),
        startAngle = 205f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(headP.x - headRPx * 0.68f, headP.y - headRPx * 0.78f),
        size = Size(headRPx * 1.36f, headRPx * 0.95f),
        style = Stroke(width = 1.2f, cap = StrokeCap.Round)
    )

    // Hugging ribbed terry-cloth headband with velocity-lagged double tails
    outfit.headbandColor?.let { hbc ->
        drawTexturedHeadband(headP, headRPx, c(hbc), sheenC, facing, pose.velocityHint, pose.waveTime)
    }
}

/**
 * Procedural jersey knit mesh weave, draped diagonal fold curves, stitched seams,
 * ribbed curved collar, and soft upper-left aerial sheen.
 */
private fun DrawScope.drawTexturedJersey(
    torsoPath: Path,
    shCenter: Offset,
    hipCenter: Offset,
    shoulderSpan: Float,
    baseColor: Color,
    accentColor: Color,
    shadeColor: Color,
    sheenColor: Color,
    twistRad: Float,
    waveTime: Float
) {
    // Base directional shading across cylindrical torso
    drawPath(
        path = torsoPath,
        brush = Brush.linearGradient(
            colors = listOf(baseColor, baseColor.copy(alpha = baseColor.alpha * 0.96f), shadeColor.copy(alpha = shadeColor.alpha + 0.35f)),
            start = Offset(shCenter.x - shoulderSpan, shCenter.y),
            end = Offset(shCenter.x + shoulderSpan, hipCenter.y)
        )
    )

    // Clipped procedural fabric textures
    clipPath(torsoPath) {
        val topY = minOf(shCenter.y, hipCenter.y) - 10f
        val botY = maxOf(shCenter.y, hipCenter.y) + 12f
        val leftX = shCenter.x - shoulderSpan - 8f
        val rightX = shCenter.x + shoulderSpan + 8f
        val step = (shoulderSpan * 0.28f).coerceIn(3.2f, 5.6f)

        // Subtle diagonal knit cross-weave (athletic breathable mesh texture)
        var x = leftX - (botY - topY)
        while (x < rightX + (botY - topY)) {
            drawLine(
                color = sheenColor.copy(alpha = sheenColor.alpha * 0.42f),
                start = Offset(x, topY),
                end = Offset(x + (botY - topY) * 0.65f, botY),
                strokeWidth = 0.7f
            )
            drawLine(
                color = shadeColor.copy(alpha = shadeColor.alpha * 0.55f),
                start = Offset(x + (botY - topY) * 0.65f, topY),
                end = Offset(x, botY),
                strokeWidth = 0.7f
            )
            x += step
        }

        // Dynamic cloth drape fold curves responding to torso counter-twist
        val foldShift = sin(twistRad) * shoulderSpan * 0.5f + sin(waveTime * 4.5f) * 1.4f
        for (i in 0..1) {
            val fy = topY + (botY - topY) * (0.38f + i * 0.26f)
            val fold = Path().apply {
                moveTo(leftX + 4f, fy)
                quadraticTo(shCenter.x + foldShift, fy + 4.5f, rightX - 4f, fy - 2f)
            }
            drawPath(fold, shadeColor.copy(alpha = shadeColor.alpha * 0.85f), style = Stroke(1.3f, cap = StrokeCap.Round))
            drawPath(fold, sheenColor.copy(alpha = sheenColor.alpha * 0.45f), style = Stroke(0.6f, cap = StrokeCap.Round))
        }

        // Curved accent chest stripe
        val stripeY = shCenter.y + (hipCenter.y - shCenter.y) * 0.42f
        val stripePath = Path().apply {
            moveTo(leftX, stripeY + 1f)
            quadraticTo(shCenter.x, stripeY - 3f, rightX, stripeY + 2f)
        }
        drawPath(stripePath, accentColor.copy(alpha = 0.62f), style = Stroke((shoulderSpan * 0.26f).coerceIn(2f, 4.5f)))

        // Soft upper-left highlight rim
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(sheenColor.copy(alpha = sheenColor.alpha * 0.65f), Color.Transparent),
                center = Offset(shCenter.x - shoulderSpan * 0.38f, shCenter.y + 3f),
                radius = shoulderSpan * 0.9f
            ),
            topLeft = Offset(shCenter.x - shoulderSpan * 1.2f, shCenter.y - shoulderSpan * 0.6f),
            size = Size(shoulderSpan * 1.7f, shoulderSpan * 1.3f)
        )
    }

    // Ribbed curved collar trim + stitched side seam contour
    drawArc(
        color = accentColor.copy(alpha = 0.82f),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(shCenter.x - shoulderSpan * 0.44f, shCenter.y - shoulderSpan * 0.32f),
        size = Size(shoulderSpan * 0.88f, shoulderSpan * 0.48f),
        style = Stroke(width = (shoulderSpan * 0.14f).coerceIn(1.3f, 2.5f), cap = StrokeCap.Round)
    )
    drawPath(torsoPath, shadeColor.copy(alpha = 0.30f), style = Stroke(0.9f, join = StrokeJoin.Round))
}

private fun DrawScope.drawTexturedShorts(
    shortsPath: Path,
    hipCenter: Offset,
    widthPx: Float,
    heightPx: Float,
    shortsColor: Color,
    accentColor: Color,
    shadeColor: Color,
    sheenColor: Color
) {
    drawPath(shortsPath, shortsColor)
    clipPath(shortsPath) {
        // Subtle vertical woven fabric pleat shadows
        for (i in -1..1) {
            val fx = hipCenter.x + i * widthPx * 0.22f
            drawLine(
                color = if (i == 0) shadeColor.copy(alpha = 0.50f) else sheenColor.copy(alpha = 0.18f),
                start = Offset(fx, hipCenter.y - heightPx * 0.4f),
                end = Offset(fx + i * 1.2f, hipCenter.y + heightPx * 0.9f),
                strokeWidth = 1.2f,
                cap = StrokeCap.Round
            )
        }
        // Bottom woven trim band
        drawLine(
            color = accentColor.copy(alpha = 0.48f),
            start = Offset(hipCenter.x - widthPx * 0.55f, hipCenter.y + heightPx * 0.66f),
            end = Offset(hipCenter.x + widthPx * 0.55f, hipCenter.y + heightPx * 0.66f),
            strokeWidth = 1.5f
        )
    }
    drawPath(shortsPath, shadeColor.copy(alpha = 0.28f), style = Stroke(0.8f))
}

private fun DrawScope.drawTexturedHeadband(
    headCenter: Offset,
    headR: Float,
    color: Color,
    sheenColor: Color,
    facing: Float,
    velocityHint: Offset,
    t: Float
) {
    val bandW = (headR * 0.34f).coerceIn(2.0f, 4.6f)
    val bandPath = Path().apply {
        moveTo(headCenter.x - headR * 1.02f, headCenter.y - headR * 0.24f)
        quadraticTo(headCenter.x, headCenter.y - headR * 0.54f, headCenter.x + headR * 1.02f, headCenter.y - headR * 0.24f)
    }
    drawPath(bandPath, color, style = Stroke(width = bandW, cap = StrokeCap.Round))
    // Terry-cloth ribbed knit ticks along band
    for (i in -2..2) {
        val u = i / 5f
        val rx = headCenter.x + u * headR * 1.6f
        val ry = headCenter.y - headR * 0.40f + abs(u) * headR * 0.2f
        drawLine(sheenColor.copy(alpha = 0.32f), Offset(rx, ry - bandW * 0.35f), Offset(rx, ry + bandW * 0.35f), 0.7f, StrokeCap.Round)
    }

    // Double-layer velocity-lagged wavy fabric tails
    val knotX = headCenter.x - facing * headR * 0.94f
    val knotY = headCenter.y - headR * 0.28f
    val dragX = (-velocityHint.x * 0.08f).coerceIn(-headR * 0.8f, headR * 0.8f)
    for (layer in 0..1) {
        val phase = t * (6.4f + layer * 0.85f) - layer * 0.65f
        val tailLen = headR * (1.75f + layer * 0.45f)
        val tail = Path().apply {
            moveTo(knotX, knotY)
            cubicTo(
                knotX - facing * tailLen * 0.35f + dragX * 0.4f, knotY + sin(phase) * headR * 0.36f,
                knotX - facing * tailLen * 0.72f + dragX * 0.8f, knotY - cos(phase) * headR * 0.40f + layer * 2.5f,
                knotX - facing * tailLen + dragX, knotY + sin(phase * 1.25f) * headR * 0.30f + layer * 3.5f
            )
        }
        drawPath(
            tail,
            color.copy(alpha = if (layer == 0) 0.92f else 0.65f),
            style = Stroke(width = (headR * (if (layer == 0) 0.22f else 0.15f)).coerceIn(1.3f, 3.1f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Textured rounded athletic sneaker: grooved cushioned midsole, stitched laces, and flowing arc mark.
 */
internal fun DrawScope.drawTexturedSneaker(
    ankle: Offset,
    scalePx: Float,
    facing: Float,
    upperColor: Color,
    accentColor: Color,
    isAmbient: Boolean,
    squash: Float = 1f
) {
    val len = scalePx * 0.175f * (2f - squash).coerceIn(0.86f, 1.22f)
    val h = scalePx * 0.085f * squash.coerceIn(0.76f, 1.12f)
    val soleC = SportPalette.adapt(SportPalette.OatWhite, isAmbient)
    val grooveC = SportPalette.adapt(SportPalette.FabricShade, isAmbient, 0.28f)
    val left = if (facing > 0f) ankle.x - len * 0.32f else ankle.x - len * 0.68f
    val top = ankle.y - h * 0.78f

    // Cushioned midsole + texture ribs
    drawRoundRect(soleC, Offset(left, top + h * 0.45f), Size(len, h * 0.55f), CornerRadius(h * 0.4f, h * 0.4f))
    for (g in 1..3) {
        val gx = left + len * (0.20f * g)
        drawLine(grooveC, Offset(gx, top + h * 0.62f), Offset(gx, top + h * 0.95f), 0.7f)
    }
    // Knit upper
    drawRoundRect(upperColor, Offset(left + len * 0.04f, top), Size(len * 0.92f, h * 0.68f), CornerRadius(h * 0.46f, h * 0.46f))
    // Soft lace cross-bars
    val laceStart = if (facing > 0f) left + len * 0.42f else left + len * 0.30f
    for (l in 0..1) {
        val lx = laceStart + facing * l * len * 0.12f
        drawLine(soleC.copy(alpha = 0.72f), Offset(lx, top + h * 0.12f), Offset(lx + facing * len * 0.07f, top + h * 0.28f), 0.85f, StrokeCap.Round)
    }
    // Brand arc
    val swoosh = Path().apply {
        moveTo(left + len * 0.26f, top + h * 0.38f)
        quadraticTo(left + len * 0.52f, top + h * 0.58f, left + len * 0.78f, top + h * 0.28f)
    }
    drawPath(swoosh, accentColor, style = Stroke(width = 1.15f, cap = StrokeCap.Round))
}

/**
 * Streamlined racing helmet with glossy seam stripe, curved visor specular arc, and vent dots.
 */
internal fun DrawScope.drawStreamlinedHelmet(
    headCenter: Offset,
    headR: Float,
    shellColor: Color,
    facing: Float,
    isAmbient: Boolean
) {
    val shellC = SportPalette.adapt(shellColor, isAmbient)
    val visorC = SportPalette.adapt(SportPalette.DeepIndigo, isAmbient)
    val stripeC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.72f)

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(stripeC.copy(alpha = 0.42f), shellC, shellC.copy(alpha = shellC.alpha * 0.92f)),
            center = Offset(headCenter.x - headR * 0.35f, headCenter.y - headR * 0.4f),
            radius = headR * 1.45f
        ),
        topLeft = Offset(headCenter.x - headR * 1.18f, headCenter.y - headR * 1.04f),
        size = Size(headR * 2.36f, headR * 2.08f)
    )
    // Center aerodynamic stripe
    drawLine(
        stripeC.copy(alpha = 0.52f),
        Offset(headCenter.x - facing * headR * 0.95f, headCenter.y),
        Offset(headCenter.x + facing * headR * 0.3f, headCenter.y),
        headR * 0.26f,
        StrokeCap.Round
    )
    // Glossy visor band + specular curve
    drawOval(
        color = visorC,
        topLeft = Offset(
            headCenter.x + (if (facing > 0f) -headR * 0.02f else -headR * 1.08f),
            headCenter.y - headR * 0.48f
        ),
        size = Size(headR * 1.08f, headR * 0.96f)
    )
    drawArc(
        color = Color.White.copy(alpha = if (isAmbient) 0.28f else 0.68f),
        startAngle = 215f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(headCenter.x - headR * 0.05f, headCenter.y - headR * 0.42f),
        size = Size(headR * 0.92f, headR * 0.80f),
        style = Stroke(width = 1.4f, cap = StrokeCap.Round)
    )
}

/**
 * Plump textured leather boxing glove with stitched seam curve, thumb cushion, and spiral wrist wrap.
 */
internal fun DrawScope.drawBoxingGlove(
    handPos: Offset,
    radius: Float,
    color: Color,
    isAmbient: Boolean
) {
    val gC = SportPalette.adapt(color, isAmbient)
    val shadeC = SportPalette.adapt(SportPalette.FabricShade, isAmbient, 0.35f)
    val wrapC = SportPalette.adapt(SportPalette.OatWhite, isAmbient)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = if (isAmbient) 0.16f else 0.30f), gC, shadeC),
            center = Offset(handPos.x - radius * 0.3f, handPos.y - radius * 0.32f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = handPos
    )
    // Leather panel stitching arc
    drawArc(shadeC.copy(alpha = 0.42f), 25f, 120f, false, Offset(handPos.x - radius * 0.82f, handPos.y - radius * 0.72f), Size(radius * 1.64f, radius * 1.44f), style = Stroke(0.95f, cap = StrokeCap.Round))
    drawArc(
        color = Color.White.copy(alpha = if (isAmbient) 0.22f else 0.48f),
        startAngle = 210f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(handPos.x - radius * 0.70f, handPos.y - radius * 0.70f),
        size = Size(radius * 1.40f, radius * 1.40f),
        style = Stroke(width = 1.3f, cap = StrokeCap.Round)
    )
    // Spiral wrapped wrist tape
    val wy = handPos.y + radius * 0.68f
    drawLine(wrapC, Offset(handPos.x - radius * 0.62f, wy), Offset(handPos.x + radius * 0.62f, wy), radius * 0.42f, StrokeCap.Round)
    drawLine(shadeC.copy(alpha = 0.38f), Offset(handPos.x - radius * 0.3f, wy - radius * 0.15f), Offset(handPos.x + radius * 0.2f, wy + radius * 0.15f), 0.85f)
}

/**
 * Pseudo-3D basketball with spherical lighting and curved rotating leather seams.
 */
internal fun DrawScope.drawTexturedBasketball3D(
    center: Offset,
    radius: Float,
    spinRad: Float,
    isAmbient: Boolean
) {
    val ballC = SportPalette.adapt(SportPalette.BasketballLeather, isAmbient)
    val darkC = SportPalette.adapt(SportPalette.CheckerBlack, isAmbient, 0.56f)
    val highlightC = SportPalette.adapt(SportPalette.WarmApricot, isAmbient, 0.62f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlightC, ballC, darkC.copy(alpha = 0.9f)),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    val ballClip = Path().apply { addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius)) }
    clipPath(ballClip) {
        // Rotating spherical meridian ribs
        val phase = spinRad % PI.toFloat()
        for (i in 0..1) {
            val a = phase + i * (PI.toFloat() / 2f)
            val rx = abs(cos(a)) * radius
            drawOval(
                color = darkC.copy(alpha = 0.62f),
                topLeft = Offset(center.x - rx, center.y - radius),
                size = Size(maxOf(1f, rx * 2f), radius * 2f),
                style = Stroke(1.05f)
            )
        }
        drawLine(darkC.copy(alpha = 0.58f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.0f)
    }
    drawCircle(Color.White.copy(alpha = if (isAmbient) 0.16f else 0.38f), radius * 0.22f, Offset(center.x - radius * 0.30f, center.y - radius * 0.32f))
}

/**
 * Pseudo-3D soccer ball rotating patch coordinates cleanly across a shaded sphere.
 */
internal fun DrawScope.drawSoccerBall3D(
    center: Offset,
    radius: Float,
    spinX: Float,
    spinY: Float,
    isAmbient: Boolean
) {
    val baseC = SportPalette.adapt(SportPalette.OatWhite, isAmbient)
    val patchC = SportPalette.adapt(SportPalette.CheckerBlack, isAmbient, 0.80f)
    val shadeC = SportPalette.adapt(SportPalette.FabricShade, isAmbient, 0.48f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = if (isAmbient) 0.58f else 0.92f), baseC, shadeC),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f),
            radius = radius * 1.48f
        ),
        radius = radius,
        center = center
    )

    val ballClip = Path().apply { addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius)) }
    val patchDirs = listOf(
        Vec3(0f, 0f, 1f),
        Vec3(0.89f, 0f, 0.45f),
        Vec3(-0.89f, 0f, 0.45f),
        Vec3(0.28f, 0.85f, 0.45f),
        Vec3(-0.28f, -0.85f, 0.45f),
        Vec3(0.28f, -0.85f, 0.45f),
        Vec3(-0.28f, 0.85f, 0.45f)
    )
    val cx = cos(spinX)
    val sx = sin(spinX)
    val cy = cos(spinY)
    val sy = sin(spinY)

    clipPath(ballClip) {
        for (p in patchDirs) {
            // Rotate around Y then X
            val rx1 = p.x * cy + p.z * sy
            val rz1 = -p.x * sy + p.z * cy
            val ry2 = p.y * cx - rz1 * sx
            val rz2 = p.y * sx + rz1 * cx
            if (rz2 > -0.18f) {
                val projR = (radius * 0.34f * (0.55f + 0.45f * rz2.coerceAtLeast(0f))).coerceAtLeast(1f)
                val px = center.x + rx1 * radius * 0.88f
                val py = center.y + ry2 * radius * 0.88f
                drawCircle(patchC.copy(alpha = patchC.alpha * (0.4f + 0.6f * rz2.coerceIn(0f, 1f))), projR, Offset(px, py))
            }
        }
    }
    drawCircle(Color.White.copy(alpha = 0.22f), radius, center, style = Stroke(0.9f))
}

internal fun DrawScope.drawFeatheredDustCloud(
    origin: Offset,
    progress: Float,
    color: Color,
    baseRadius: Float,
    driftX: Float = -24f,
    driftY: Float = -12f,
    isAmbient: Boolean = false
) {
    val p = progress.coerceIn(0f, 1f)
    val a = (1f - p) * (if (isAmbient) 0.18f else 0.40f)
    val c = SportPalette.adapt(color, isAmbient, a)
    for (i in 0..2) {
        val cx = origin.x + driftX * p + (i - 1) * baseRadius * (0.65f + p * 0.45f)
        val cy = origin.y + driftY * p - baseRadius * (0.28f + p * 0.45f)
        val r = baseRadius * (0.62f + p * (0.85f + i * 0.20f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c, c.copy(alpha = a * 0.32f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.45f
            ),
            radius = r * 1.45f,
            center = Offset(cx, cy)
        )
    }
}

internal fun DrawScope.drawShockRingAerial(
    cam: AerialCamera60,
    worldPos: Vec3,
    progress: Float,
    maxRadiusWorld: Float,
    color: Color
) {
    val p = progress.coerceIn(0f, 1f)
    val r = maxOf(2f, maxRadiusWorld * p)
    cam.drawGroundEllipse(
        scope = this,
        cx = worldPos.x,
        cz = worldPos.z,
        rxWorld = r,
        rzWorld = r,
        color = color.copy(alpha = (1f - p) * 0.38f),
        strokeWidth = 1.45f
    )
}
