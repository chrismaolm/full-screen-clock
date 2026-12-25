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
import com.example.domain.model.SportPalette
import com.example.domain.model.SportType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

internal fun DrawScope.drawSportScenario(
    sportType: SportType,
    variant: Int,
    t: Float,
    horizonY: Float,
    unitH: Float,
    isAmbient: Boolean
) {
    // Anchor the 60° elevated aerial camera cleanly inside the bottom 34% stage without top clipping
    val unitScale = (minOf(size.width / 460f, size.height / 180f)).coerceIn(0.58f, 1.45f)
    val cam = AerialCamera60(
        originX = size.width * 0.50f,
        originY = horizonY - size.height * 0.26f,
        unitScale = unitScale,
        perspectiveStrength = 0.0020f
    )
    val bodyH = (unitH / unitScale).coerceIn(38f, 60f) * 1.12f

    when (sportType) {
        SportType.BASKETBALL -> if (variant % 2 == 0) drawBasketballJumpShotAerial(cam, t, bodyH, isAmbient) else drawBasketballCrossoverAerial(cam, t, bodyH, isAmbient)
        SportType.SOCCER -> if (variant % 2 == 0) drawSoccerFreeKickAerial(cam, t, bodyH, isAmbient) else drawSoccerHeelTouchAerial(cam, t, bodyH, isAmbient)
        SportType.BOXING -> if (variant % 2 == 0) drawBoxingComboAerial(cam, t, bodyH, isAmbient) else drawBoxingSlipAerial(cam, t, bodyH, isAmbient)
        SportType.RACING -> if (variant % 2 == 0) drawRacingApexAerial(cam, t, isAmbient) else drawRacingFinishAerial(cam, t, isAmbient)
    }
}

/** Basketball A — 60° aerial jump shot with exact parabolic arc, backspin, swish net wave & COR bounce */
private fun DrawScope.drawBasketballJumpShotAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    val cycle = t % 3.4f
    val flightDur = 0.96f
    val releaseT = 0.72f

    // Smooth anticipation crouch → takeoff → airborne hang → damped landing recovery
    val crouch = when {
        cycle < 0.42f -> smoothStep(cycle / 0.42f) * 0.72f
        cycle < 0.62f -> (1f - easeOutCubic((cycle - 0.42f) / 0.20f)) * 0.72f
        cycle in 1.48f..1.85f -> sin(((cycle - 1.48f) / 0.37f) * PI.toFloat()) * 0.45f
        else -> 0f
    }
    val jumpY = if (cycle in 0.45f..1.52f) {
        val u = (cycle - 0.45f) / 1.07f
        4f * u * (1f - u) * 26f
    } else 0f

    val shooterPos = Vec3(-92f, jumpY, 18f)
    val hoopPos = Vec3(132f, 76f, -4f)
    val releasePos = Vec3(shooterPos.x + 14f, 64f, shooterPos.z - 2f)
    val ballRWorld = 7.5f

    val elapsedFlight = (cycle - releaseT).coerceAtLeast(0f)
    val swishWave = if (cycle > releaseT + flightDur) {
        dampedOscillation(cycle - (releaseT + flightDur), freqHz = 3.8f, decay = 2.6f)
    } else 0f

    // 1. Textured hardwood court
    drawBasketballCourtAerial(cam, isAmbient, showHoopSide = true)

    // 2. Elevated hoop stanchion & backboard (drawn behind rim)
    val poleC = SportPalette.adapt(SportPalette.CharcoalSoft, isAmbient)
    val boardC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.80f)
    val rimC = SportPalette.adapt(SportPalette.RimMetal, isAmbient)
    val netC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.68f)

    drawLine(poleC, cam.ground(162f, hoopPos.z), cam.project(162f, 96f, hoopPos.z), 5.5f, StrokeCap.Round)
    drawLine(poleC, cam.project(162f, 90f, hoopPos.z), cam.project(146f, 82f, hoopPos.z), 4.0f, StrokeCap.Round)
    // Perspective rounded backboard
    val bbPath = cam.quadPath(
        cam.project(146f, 64f, hoopPos.z - 22f),
        cam.project(146f, 102f, hoopPos.z - 22f),
        cam.project(146f, 102f, hoopPos.z + 22f),
        cam.project(146f, 64f, hoopPos.z + 22f)
    )
    drawPath(bbPath, boardC)
    drawPath(bbPath, rimC.copy(alpha = 0.6f), style = Stroke(1.4f))

    // Back side of hoop net
    val rimCenterPx = cam.project(hoopPos)
    val rimRx = 11.5f * cam.pxScale(hoopPos.z)
    val rimRy = rimRx * AerialCamera60.COS_60 * 1.1f
    for (i in 0..5) {
        val a = (i / 5f) * PI.toFloat() * 2f
        val xTop = rimCenterPx.x + cos(a) * rimRx
        val yTop = rimCenterPx.y + sin(a) * rimRy
        val netPath = Path().apply {
            moveTo(xTop, yTop)
            quadraticTo(
                rimCenterPx.x + cos(a) * rimRx * 0.62f + swishWave * 7f,
                rimCenterPx.y + 12f * cam.pxScale(hoopPos.z),
                rimCenterPx.x + cos(a) * rimRx * 0.45f - swishWave * 9f,
                rimCenterPx.y + 22f * cam.pxScale(hoopPos.z)
            )
        }
        drawPath(netPath, netC, style = Stroke(1.1f, cap = StrokeCap.Round))
    }
    drawOval(rimC, Offset(rimCenterPx.x - rimRx, rimCenterPx.y - rimRy), Size(rimRx * 2f, rimRy * 2f), style = Stroke(2.8f))

    // 3. Takeoff shock ring on hardwood
    if (cycle in 0.40f..0.95f) {
        drawShockRingAerial(cam, Vec3(shooterPos.x, 0f, shooterPos.z), (cycle - 0.40f) / 0.55f, 34f, SportPalette.OatWhite)
    }

    // 4. Fluid shooter with IK jump-shot follow-through & hip-shoulder counter-twist
    val followThrough = easeOutCubic(((cycle - 0.55f) / 0.35f).coerceIn(0f, 1f)) * (1f - smoothStep(((cycle - 1.55f) / 0.45f).coerceIn(0f, 1f)))
    val leftFootW = Vec3(shooterPos.x - 7f, maxOf(0f, jumpY - 2f), shooterPos.z - 8f)
    val rightFootW = Vec3(shooterPos.x + 8f, maxOf(0f, jumpY + (if (jumpY > 2f) 3f else 0f)), shooterPos.z + 9f)
    val shootHandW = Vec3(
        shooterPos.x + 12f + followThrough * 8f,
        shooterPos.y + bodyH * (0.62f + followThrough * 0.34f) - crouch * 10f,
        shooterPos.z + 6f
    )
    val guideHandW = Vec3(
        shooterPos.x + 9f + followThrough * 4f,
        shooterPos.y + bodyH * (0.58f + followThrough * 0.24f) - crouch * 10f,
        shooterPos.z - 8f
    )

    val outfit = AthleteOutfit(
        jerseyColor = SportPalette.HazeBlue,
        accentColor = SportPalette.WarmApricot,
        shortsColor = SportPalette.DeepIndigo,
        shoeColor = SportPalette.OatWhite,
        headbandColor = SportPalette.CoralPink,
        sleeveColor = SportPalette.DeepIndigo
    )
    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = shooterPos,
            facingX = 1f,
            yawRad = 0.22f,
            torsoTwistRad = -0.18f + followThrough * 0.28f,
            leanForward = 0.14f - followThrough * 0.18f,
            crouch = crouch,
            leftFoot = leftFootW,
            rightFoot = rightFootW,
            leftHand = guideHandW,
            rightHand = shootHandW,
            velocityHint = Offset(if (jumpY > 0f) 18f else 0f, -jumpY),
            shoeSquash = if (crouch > 0.2f) 0.80f else 1f,
            waveTime = t
        ),
        bodyHeightWorld = bodyH,
        outfit = outfit,
        isAmbient = isAmbient
    )

    // 5. Real ballistic basketball with backspin & COR floor bounce + shadow
    val ballState = if (cycle < releaseT) {
        BallPhysicsState(shootHandW + Vec3(3f, 5f, -2f), spinRad = 0f, bounced = false)
    } else {
        BasketballPhysics.solveJumpShot(elapsedFlight, flightDur, releasePos, hoopPos, ballRWorld)
    }
    // Contact shadow on hardwood beneath airborne basketball
    val bShadow = cam.ground(ballState.pos.x, ballState.pos.z)
    val bScale = (1f - (ballState.pos.y / 190f)).coerceIn(0.32f, 1f)
    val brPx = (ballRWorld * cam.pxScale(ballState.pos.z)).coerceAtLeast(3.5f)
    drawOval(
        color = Color.Black.copy(alpha = (if (isAmbient) 0.14f else 0.28f) * bScale),
        topLeft = Offset(bShadow.x - brPx * bScale, bShadow.y - brPx * 0.5f * bScale),
        size = Size(brPx * 2f * bScale, brPx * bScale)
    )
    // Subtle dotted ballistic arc preview fading behind flying ball
    if (cycle >= releaseT && elapsedFlight < flightDur) {
        val trailC = SportPalette.adapt(SportPalette.WarmApricot, isAmbient, 0.28f)
        for (k in 1..6) {
            val prev = BasketballPhysics.solveJumpShot((elapsedFlight - k * 0.055f).coerceAtLeast(0f), flightDur, releasePos, hoopPos, ballRWorld)
            drawCircle(trailC.copy(alpha = trailC.alpha * (1f - k / 7f)), (brPx * (0.45f - k * 0.04f)).coerceAtLeast(1.2f), cam.project(prev.pos))
        }
    }
    drawTexturedBasketball3D(cam.project(ballState.pos), brPx, ballState.spinRad, isAmbient)
}

/** Basketball B — 60° aerial crossover drive along figure-8 path with gravity dribble & wood skid marks */
private fun DrawScope.drawBasketballCrossoverAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    drawBasketballCourtAerial(cam, isAmbient, showHoopSide = false)

    // Smooth lateral figure-8 deceleration/acceleration crossover path
    val wSpeed = 1.65f
    val px = sin(t * wSpeed) * 96f
    val pz = sin(t * wSpeed * 2f) * 28f
    val vx = cos(t * wSpeed) * 96f * wSpeed
    val vz = cos(t * wSpeed * 2f) * 56f * wSpeed
    val facing = if (vx >= 0f) 1f else -1f

    // Subtle fading court skid ribbons behind plant cuts
    val skidC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.14f)
    for (i in 1..10) {
        val pt = t - i * 0.045f
        val sp0 = cam.ground(sin(pt * wSpeed) * 96f, sin(pt * wSpeed * 2f) * 28f + 5f)
        val pt2 = pt - 0.04f
        val sp1 = cam.ground(sin(pt2 * wSpeed) * 96f, sin(pt2 * wSpeed * 2f) * 28f + 5f)
        drawLine(skidC.copy(alpha = skidC.alpha * (1f - i / 11f)), sp0, sp1, 1.8f, StrokeCap.Round)
    }

    // Dribble bounces synchronized with hand push & gravity parabola
    val dribbleRate = 2.6f
    val dPhase = (t * dribbleRate) % 1f
    val ballH = BasketballPhysics.dribbleHeight(dPhase, 34f)
    val ballR = 7.4f
    val ballW = Vec3(px + facing * 24f, ballR + ballH, pz + 12f)
    val cutAge = (t * 1.4f) % 1f
    drawFeatheredDustCloud(cam.ground(px - facing * 18f, pz + 4f), cutAge, SportPalette.DustWarm, 9f, -facing * 26f, -6f, isAmbient)

    val stride = sin(t * 7.5f) * 18f
    val lLift = maxOf(0f, cos(t * 7.5f)) * 9f
    val rLift = maxOf(0f, -cos(t * 7.5f)) * 9f

    val outfit = AthleteOutfit(
        jerseyColor = SportPalette.SageGreen,
        accentColor = SportPalette.OatWhite,
        shortsColor = SportPalette.CharcoalSoft,
        shoeColor = SportPalette.WarmApricot,
        headbandColor = SportPalette.OatWhite,
        sleeveColor = SportPalette.CharcoalSoft
    )
    val pushHand = Vec3(px + facing * 22f, 22f + ballH * 0.48f, pz + 10f)
    val offHand = Vec3(px - facing * 14f, 34f + sin(t * 7.5f) * 5f, pz - 10f)
    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = Vec3(px, abs(sin(t * 7.5f)) * 4f, pz),
            facingX = facing,
            yawRad = -facing * 0.25f,
            torsoTwistRad = sin(t * 7.5f) * 0.26f,
            leanForward = 0.26f,
            crouch = 0.52f,
            leftFoot = Vec3(px - stride, lLift, pz - 8f),
            rightFoot = Vec3(px + stride, rLift, pz + 10f),
            leftHand = if (facing > 0f) offHand else pushHand,
            rightHand = if (facing > 0f) pushHand else offHand,
            velocityHint = Offset(vx * 0.25f, vz * 0.15f),
            shoeSquash = 0.86f,
            waveTime = t * 1.3f
        ),
        bodyHeightWorld = bodyH,
        outfit = outfit,
        isAmbient = isAmbient
    )

    // Ball shadow + subtle afterimages + 3D spinning basketball
    val bs = cam.ground(ballW.x, ballW.z)
    val bScale = (1f - ballH / 70f).coerceIn(0.45f, 1f)
    val brPx = ballR * cam.pxScale(ballW.z)
    drawOval(Color.Black.copy(alpha = (if (isAmbient) 0.16f else 0.30f) * bScale), Offset(bs.x - brPx * bScale, bs.y - brPx * 0.45f * bScale), Size(brPx * 2f * bScale, brPx * 0.9f * bScale))
    for (g in 1..2) {
        val gH = BasketballPhysics.dribbleHeight((t - g * 0.04f) * dribbleRate, 34f)
        val gP = cam.project(ballW.x - facing * g * 5f, ballR + gH, ballW.z)
        drawCircle(SportPalette.adapt(SportPalette.BasketballLeather, isAmbient, 0.18f / g), brPx * 0.88f, gP)
    }
    drawTexturedBasketball3D(cam.project(ballW), brPx, t * 11f * facing, isAmbient)
}

/** Soccer A — 60° aerial Magnus-effect curved free kick bending around a 3-player wall into the net */
private fun DrawScope.drawSoccerFreeKickAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    val cycle = t % 3.6f
    val kickT = 0.65f
    val flightDur = 1.48f
    val flightU = ((cycle - kickT) / flightDur).coerceIn(0f, 1f)

    // Calibrated Magnus curve: launches outside the 3-player wall, whips inward under the crossbar
    val startBall = Vec3(-108f, 6.5f, 22f)
    val magnusPts = SoccerPhysics.simulateMagnusCurve(
        start = startBall,
        initialVelocity = Vec3(212f, 162f, 58f),
        spinVec = Vec3(0f, 12.0f, 0f),
        totalDuration = flightDur,
        steps = 80
    )

    val netWave = if (cycle > kickT + flightDur * 0.88f) {
        dampedOscillation(cycle - (kickT + flightDur * 0.88f), freqHz = 4.2f, decay = 2.8f)
    } else 0f

    // 1. Mowed striped soccer pitch + 3D goal net
    drawSoccerPitchAerial(cam, isAmbient, showGoal = true, netWave = netWave)

    // 2. Curved dashed Magnus ground-shadow trajectory preview
    val traceC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.22f)
    if (cycle >= kickT) {
        val maxIdx = (flightU * (magnusPts.size - 1)).toInt().coerceIn(1, magnusPts.size - 1)
        val path = Path()
        for (i in 0..maxIdx) {
            val pt = cam.project(magnusPts[i])
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path, traceC, style = Stroke(2.0f, cap = StrokeCap.Round))
    }

    // 3. 3-player defensive wall sorted far-to-near in world Z
    val wallOutfit = AthleteOutfit(SportPalette.DeepIndigo, SportPalette.OatWhite, SportPalette.CharcoalSoft, SportPalette.OatWhite, sockColor = SportPalette.OatWhite)
    for (wIdx in 0..2) {
        val wz = -4f + wIdx * 17f
        val wx = 12f + wIdx * 4f
        val wJump = if (cycle in 1.05f..1.65f) {
            val ju = (cycle - 1.05f) / 0.60f
            4f * ju * (1f - ju) * 18f
        } else 0f
        drawAerialAthlete60(
            cam = cam,
            pose = AerialAthletePose(
                pos = Vec3(wx, wJump, wz),
                facingX = -1f,
                yawRad = -0.15f,
                crouch = if (cycle in 0.92f..1.05f) 0.45f else 0f,
                leftFoot = Vec3(wx - 4f, wJump, wz - 6f),
                rightFoot = Vec3(wx + 4f, wJump, wz + 6f),
                leftHand = Vec3(wx - 8f, wJump + 18f, wz - 7f),
                rightHand = Vec3(wx - 8f, wJump + 18f, wz + 7f),
                waveTime = t + wIdx * 0.4f
            ),
            bodyHeightWorld = bodyH * 0.92f,
            outfit = wallOutfit,
            isAmbient = isAmbient
        )
    }

    // 4. Kicker smooth run-up → whip strike → follow-through balance
    val runU = (cycle / kickT).coerceIn(0f, 1f)
    val kx = -148f + easeInOutCubic(runU) * 32f
    val kz = 28f - easeInOutCubic(runU) * 4f
    val kickSwing = when {
        cycle < kickT - 0.14f -> -sin(runU * PI.toFloat()) * 14f
        cycle < kickT + 0.25f -> easeOutCubic((cycle - (kickT - 0.14f)) / 0.39f) * 28f
        else -> 28f * (1f - smoothStep((cycle - kickT - 0.25f) / 0.55f))
    }
    val kickerOutfit = AthleteOutfit(
        jerseyColor = SportPalette.CoralPink,
        accentColor = SportPalette.OatWhite,
        shortsColor = SportPalette.DeepIndigo,
        shoeColor = SportPalette.OatWhite,
        headbandColor = SportPalette.WarmApricot,
        sockColor = SportPalette.OatWhite,
        hasShinGuard = true
    )
    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = Vec3(kx, 0f, kz),
            facingX = 1f,
            yawRad = 0.2f + kickSwing * 0.015f,
            torsoTwistRad = -kickSwing * 0.02f,
            leanForward = if (cycle in kickT - 0.1f..kickT + 0.3f) -0.14f else 0.18f,
            crouch = 0.16f,
            leftFoot = Vec3(kx + 2f, 0f, kz - 9f), // grounded plant foot!
            rightFoot = Vec3(kx + kickSwing - 6f, maxOf(0f, kickSwing * 0.35f), kz + 8f),
            leftHand = Vec3(kx + 18f, 34f, kz - 16f),
            rightHand = Vec3(kx - 14f, 26f, kz + 14f),
            velocityHint = Offset(if (cycle < kickT) 24f else 8f, 0f),
            waveTime = t
        ),
        bodyHeightWorld = bodyH,
        outfit = kickerOutfit,
        isAmbient = isAmbient
    )

    // Turf divot flecks on strike impact
    if (cycle in kickT..kickT + 0.55f) {
        val dp = (cycle - kickT) / 0.55f
        val turfC = SportPalette.adapt(SportPalette.TurfGreen, isAmbient, 0.78f * (1f - dp))
        for (i in 0..4) {
            val fPos = cam.project(startBall.x + (i - 1.5f) * 18f * dp, sin(dp * PI.toFloat()) * 16f, startBall.z + (i % 2 * 10f - 5f) * dp)
            drawOval(turfC, fPos, Size(4.5f, 2.2f))
        }
        drawShockRingAerial(cam, Vec3(startBall.x, 0f, startBall.z), dp, 24f, SportPalette.OatWhite)
    }

    // 5. Magnus-curved 3D soccer ball + ground shadow
    val ballW = if (cycle < kickT) startBall else SoccerPhysics.samplePath(magnusPts, flightU)
    val bSh = cam.ground(ballW.x, ballW.z)
    val bScale = (1f - ballW.y / 140f).coerceIn(0.32f, 1f)
    val brPx = (6.8f * cam.pxScale(ballW.z)).coerceAtLeast(3.2f)
    drawOval(Color.Black.copy(alpha = (if (isAmbient) 0.14f else 0.28f) * bScale), Offset(bSh.x - brPx * bScale, bSh.y - brPx * 0.45f * bScale), Size(brPx * 2f * bScale, brPx * 0.9f * bScale))
    drawSoccerBall3D(cam.project(ballW), brPx, t * 14f, t * 8f, isAmbient)
}

/** Soccer B — 60° aerial heel-touch / rolling friction pass with kicked turf flecks */
private fun DrawScope.drawSoccerHeelTouchAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    drawSoccerPitchAerial(cam, isAmbient, showGoal = false)

    val cycle = t % 2.4f
    val px = -24f + sin(t * 1.45f) * 52f
    val pz = cos(t * 2.1f) * 16f
    val facing = if (cos(t * 1.45f) >= 0f) 1f else -1f

    // Conservation-of-momentum backheel pop + exponential rolling friction
    val kickMoment = 0.45f
    val ballW = if (cycle < kickMoment) {
        Vec3(px + facing * 14f, 6.5f, pz + 6f)
    } else {
        val dt = cycle - kickMoment
        val rollDist = SoccerPhysics.rollingDisplacement(dt, v0 = 115f, mu = 1.4f)
        val hopY = if (dt < 0.48f) sin((dt / 0.48f) * PI.toFloat()) * 14f else 0f
        Vec3(px + facing * (14f - rollDist * 0.55f), 6.5f + hopY, pz + 6f + dt * 10f)
    }

    val outfit = AthleteOutfit(
        jerseyColor = SportPalette.WarmApricot,
        accentColor = SportPalette.DeepIndigo,
        shortsColor = SportPalette.CharcoalSoft,
        shoeColor = SportPalette.OatWhite,
        sockColor = SportPalette.SageGreen,
        hasShinGuard = true
    )
    val heelFlick = if (cycle in kickMoment - 0.12f..kickMoment + 0.25f) sin(((cycle - (kickMoment - 0.12f)) / 0.37f) * PI.toFloat()) * 16f else 0f
    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = Vec3(px, 0f, pz),
            facingX = facing,
            yawRad = facing * 0.18f,
            torsoTwistRad = sin(t * 4.2f) * 0.24f,
            leanForward = 0.18f,
            crouch = 0.22f,
            leftFoot = Vec3(px + facing * 6f, 0f, pz - 8f),
            rightFoot = Vec3(px - facing * heelFlick, heelFlick * 0.42f, pz + 8f),
            leftHand = Vec3(px - facing * 14f, 34f, pz - 14f),
            rightHand = Vec3(px + facing * 14f, 32f, pz + 14f),
            velocityHint = Offset(facing * 18f, 0f),
            waveTime = t
        ),
        bodyHeightWorld = bodyH,
        outfit = outfit,
        isAmbient = isAmbient
    )

    // Turf flecks & feathered dust along rolling friction path
    val turfC = SportPalette.adapt(SportPalette.TurfGreen, isAmbient, 0.72f)
    for (i in 0..3) {
        val p = ((t * 2.1f + i * 0.25f) % 1f)
        val fp = cam.project(ballW.x + (i - 1.5f) * 14f * p, sin(p * PI.toFloat()) * 14f, ballW.z)
        drawOval(turfC.copy(alpha = (1f - p) * 0.65f), fp, Size(4.2f, 2.0f))
    }
    drawFeatheredDustCloud(cam.ground(ballW.x, ballW.z), (t * 1.6f) % 1f, SportPalette.DustGrey, 7.5f, -facing * 16f, -4f, isAmbient)

    val brPx = (6.8f * cam.pxScale(ballW.z)).coerceAtLeast(3.2f)
    val rollSpin = (ballW.x - px) / 6.8f
    drawSoccerBall3D(cam.project(ballW), brPx, rollSpin * 2.2f, t * 5f, isAmbient)
}

/** Boxing A — 60° aerial ring with kinetic-chain jab/cross torque & shockwaves */
private fun DrawScope.drawBoxingComboAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    drawBoxingRingAerialBase(cam, isAmbient, showLadder = false)

    val beat = t * 6.8f
    val jabRaw = maxOf(0f, sin(beat))
    val crossRaw = maxOf(0f, sin(beat + PI.toFloat()))
    // Explosive snap punch curve
    val jabSnap = jabRaw * jabRaw * (3f - 2f * jabRaw)
    val crossSnap = crossRaw * crossRaw * (3f - 2f * crossRaw)
    val cx = sin(t * 2.0f) * 18f
    val cz = cos(t * 1.6f) * 10f

    // Mat impact shockwave ripples
    drawShockRingAerial(cam, Vec3(cx, 0f, cz), (t * 1.7f) % 1f, 34f, SportPalette.OatWhite)

    val outfit = AthleteOutfit(
        jerseyColor = SportPalette.DeepIndigo,
        accentColor = SportPalette.CoralPink,
        shortsColor = SportPalette.CoralPink,
        shoeColor = SportPalette.OatWhite,
        headbandColor = SportPalette.OatWhite,
        sleeveColor = SportPalette.DeepIndigo
    )
    val gloveRWorld = 7.4f
    val leftHandW = Vec3(cx + 16f + jabSnap * 30f, 34f + jabSnap * 4f, cz - 14f + jabSnap * 6f)
    val rightHandW = Vec3(cx + 14f + crossSnap * 34f, 35f + crossSnap * 3f, cz + 14f - crossSnap * 6f)

    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = Vec3(cx, abs(sin(beat * 0.5f)) * 2.8f, cz),
            facingX = 1f,
            yawRad = (jabSnap - crossSnap) * 0.25f,
            torsoTwistRad = (jabSnap - crossSnap) * 0.42f, // true hip-shoulder kinetic chain snap!
            leanForward = 0.20f + (jabSnap + crossSnap) * 0.08f,
            crouch = 0.28f,
            leftFoot = Vec3(cx + 10f, 0f, cz - 12f),
            rightFoot = Vec3(cx - 12f, 0f, cz + 12f),
            leftHand = leftHandW,
            rightHand = rightHandW,
            waveTime = t
        ),
        bodyHeightWorld = bodyH,
        outfit = outfit,
        isAmbient = isAmbient,
        drawLeftHandGear = { pos, sPx ->
            if (jabSnap > 0.35f) {
                drawArc(SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.34f * jabSnap), -45f, 90f, false, Offset(pos.x - 16f, pos.y - 12f), Size(28f, 24f), style = Stroke(2.2f, cap = StrokeCap.Round))
            }
            drawBoxingGlove(pos, gloveRWorld * (sPx / bodyH), SportPalette.CoralPink, isAmbient)
        },
        drawRightHandGear = { pos, sPx ->
            if (crossSnap > 0.35f) {
                drawArc(SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.36f * crossSnap), -40f, 80f, false, Offset(pos.x - 16f, pos.y - 14f), Size(32f, 26f), style = Stroke(2.4f, cap = StrokeCap.Round))
            }
            drawBoxingGlove(pos, gloveRWorld * (sPx / bodyH), SportPalette.CoralPink, isAmbient)
        }
    )

    drawBoxingRingAerialNearRopes(cam, isAmbient)
}

/** Boxing B — 60° aerial ring agility ladder footwork, elliptical head slip & breath mist */
private fun DrawScope.drawBoxingSlipAerial(
    cam: AerialCamera60,
    t: Float,
    bodyH: Float,
    isAmbient: Boolean
) {
    drawBoxingRingAerialBase(cam, isAmbient, showLadder = true)

    val cx = sin(t * 2.1f) * 58f
    val cz = 4f + sin(t * 4.2f) * 8f
    val slipPhase = t * 4.6f
    val stepPhase = t * 9.2f

    val outfit = AthleteOutfit(
        jerseyColor = SportPalette.OatWhite,
        accentColor = SportPalette.HazeBlue,
        shortsColor = SportPalette.HazeBlue,
        shoeColor = SportPalette.DeepIndigo,
        headbandColor = SportPalette.CoralPink
    )
    drawAerialAthlete60(
        cam = cam,
        pose = AerialAthletePose(
            pos = Vec3(cx, abs(sin(stepPhase)) * 3.5f, cz),
            facingX = if (cos(t * 2.1f) >= 0f) 1f else -1f,
            yawRad = 0.25f,
            torsoTwistRad = sin(slipPhase) * 0.28f,
            leanForward = 0.24f,
            crouch = 0.42f + abs(sin(slipPhase)) * 0.14f,
            leftFoot = Vec3(cx + sin(stepPhase) * 14f, maxOf(0f, cos(stepPhase)) * 9f, cz - 10f),
            rightFoot = Vec3(cx - sin(stepPhase) * 14f, maxOf(0f, -cos(stepPhase)) * 9f, cz + 10f),
            leftHand = Vec3(cx + 12f, 32f, cz - 12f),
            rightHand = Vec3(cx + 12f, 32f, cz + 12f),
            headLag = Vec3(cos(slipPhase) * 6f, -abs(sin(slipPhase)) * 5f, sin(slipPhase) * 5f),
            waveTime = t
        ),
        bodyHeightWorld = bodyH,
        outfit = outfit,
        isAmbient = isAmbient,
        drawLeftHandGear = { pos, sPx -> drawBoxingGlove(pos, 6.8f * (sPx / bodyH), SportPalette.HazeBlue, isAmbient) },
        drawRightHandGear = { pos, sPx -> drawBoxingGlove(pos, 6.8f * (sPx / bodyH), SportPalette.HazeBlue, isAmbient) }
    )

    // Exhaled breath mist drifting with subtle upward buoyancy
    val mistAge = (t * 0.9f) % 1f
    drawFeatheredDustCloud(cam.project(cx + 12f, 44f, cz), mistAge, SportPalette.OatWhite, 5.5f, 18f, -12f, isAmbient)
    drawBoxingRingAerialNearRopes(cam, isAmbient)
}

/** Racing A — 60° aerial sweeping apex curve with slip-angle drift, rubber skid marks & dust */
private fun DrawScope.drawRacingApexAerial(
    cam: AerialCamera60,
    t: Float,
    isAmbient: Boolean
) {
    val p0 = Vec3(-255f, 0f, 72f)
    val p1 = Vec3(-70f, 0f, -72f)
    val p2 = Vec3(95f, 0f, -76f)
    val p3 = Vec3(260f, 0f, 68f)

    drawRacingCircuitAerial(cam, p0, p1, p2, p3, halfTrackWidth = 34f, isAmbient = isAmbient, showFinishLine = false, grainScroll = t * 6f)

    val u = (t * 0.24f) % 1f
    val kin = RacingPhysics.solveAlongCurve(p0, p1, p2, p3, u, driftGain = 1.15f)

    // Tire skid ribbons along rear tyre contact trail
    val skidC = SportPalette.adapt(SportPalette.CheckerBlack, isAmbient, 0.34f)
    for (i in 1..14) {
        val u0 = (u - i * 0.012f).coerceAtLeast(0f)
        val u1 = (u - (i + 1) * 0.012f).coerceAtLeast(0f)
        val k0 = RacingPhysics.solveAlongCurve(p0, p1, p2, p3, u0, driftGain = 1.15f)
        val k1 = RacingPhysics.solveAlongCurve(p0, p1, p2, p3, u1, driftGain = 1.15f)
        val a = 1f - i / 15f
        for (side in listOf(-12f, 12f)) {
            val n0x = -sin(k0.headingRad); val n0z = cos(k0.headingRad)
            val n1x = -sin(k1.headingRad); val n1z = cos(k1.headingRad)
            val s0 = cam.ground(k0.pos.x - cos(k0.headingRad) * 16f + n0x * side, k0.pos.z - sin(k0.headingRad) * 16f + n0z * side)
            val s1 = cam.ground(k1.pos.x - cos(k1.headingRad) * 16f + n1x * side, k1.pos.z - sin(k1.headingRad) * 16f + n1z * side)
            drawLine(skidC.copy(alpha = skidC.alpha * a), s0, s1, 2.2f, StrokeCap.Round)
        }
    }

    // Centrifugal warm sand dust flung tangentially outward from rear tyres
    val rearPos = cam.ground(kin.pos.x - cos(kin.headingRad) * 22f, kin.pos.z - sin(kin.headingRad) * 22f)
    for (d in 0..2) {
        val age = (t * 2.0f + d * 0.33f) % 1f
        drawFeatheredDustCloud(
            origin = rearPos,
            progress = age,
            color = SportPalette.DustSand,
            baseRadius = 9.5f,
            driftX = -cos(kin.velocityDirRad) * 42f,
            driftY = -sin(kin.velocityDirRad) * 18f,
            isAmbient = isAmbient
        )
    }

    drawAerialRaceCar60(cam, kin, SportPalette.CoralPink, SportPalette.OatWhite, SportPalette.WarmApricot, isAmbient)
}

/** Racing B — 60° aerial straight finish sprint with drag-limited acceleration & vortex wake */
private fun DrawScope.drawRacingFinishAerial(
    cam: AerialCamera60,
    t: Float,
    isAmbient: Boolean
) {
    val p0 = Vec3(-260f, 0f, 22f)
    val p1 = Vec3(-80f, 0f, -10f)
    val p2 = Vec3(85f, 0f, -6f)
    val p3 = Vec3(265f, 0f, 18f)

    drawRacingCircuitAerial(cam, p0, p1, p2, p3, halfTrackWidth = 34f, isAmbient = isAmbient, showFinishLine = true, grainScroll = t * 14f)

    // Drag-limited acceleration curve across checkered finish line
    val rawU = (t * 0.36f) % 1f
    val accelU = 0.25f * rawU + 0.75f * (1f - exp(-3.1f * rawU)) / (1f - exp(-3.1f))
    val kin = RacingPhysics.solveAlongCurve(p0, p1, p2, p3, accelU, driftGain = 0.35f)

    // Twin aerodynamic slipstream vortex ribbons curling behind rear wing
    val wakeC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.26f)
    for (side in listOf(-1f, 1f)) {
        val path = Path()
        for (i in 0..12) {
            val f = i / 12f
            val back = 28f + f * 78f
            val curl = sin(f * 10f - t * 16f + side) * (2.5f + f * 4.5f)
            val pt = cam.project(
                kin.pos.x - cos(kin.headingRad) * back - sin(kin.headingRad) * (side * 15f + curl),
                7f,
                kin.pos.z - sin(kin.headingRad) * back + cos(kin.headingRad) * (side * 15f + curl)
            )
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path, wakeC, style = Stroke(1.8f, cap = StrokeCap.Round))
    }

    val rearPos = cam.ground(kin.pos.x - cos(kin.headingRad) * 26f, kin.pos.z - sin(kin.headingRad) * 26f)
    for (d in 0..3) {
        val age = (t * 2.5f + d * 0.25f) % 1f
        drawFeatheredDustCloud(
            origin = rearPos,
            progress = age,
            color = SportPalette.DustWarm,
            baseRadius = 11f,
            driftX = -cos(kin.velocityDirRad) * 58f,
            driftY = -sin(kin.velocityDirRad) * 14f,
            isAmbient = isAmbient
        )
    }

    drawAerialRaceCar60(cam, kin, SportPalette.HazeBlue, SportPalette.OatWhite, SportPalette.OatWhite, isAmbient)
}
