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
import com.example.domain.model.WeatherScenario
import com.example.domain.model.WeatherStagePalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawSunnyCloudyScenario(
    scenario: WeatherScenario,
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    when (scenario) {
        WeatherScenario.SUNNY_PICNIC -> drawSunnyPicnic(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.SUNNY_KITE -> drawSunnyKite(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.SUNNY_BIKE -> drawSunnyBike(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.SUNNY_BUBBLES -> drawSunnyBubbles(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.CLOUDY_BENCH -> drawCloudyBench(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.CLOUDY_BALLOON -> drawCloudyBalloon(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.CLOUDY_CAT -> drawCloudyCat(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.CLOUDY_FREEZE -> drawCloudyFreeze(t, horizonY, unitH, palette, isAmbientMode)
        else -> Unit
    }
}

private fun DrawScope.drawSunnyPicnic(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cx = w * 0.50f
    // Warm sunlight halo + floating dust motes
    val sunCenter = Offset(w * 0.80f, size.height * 0.16f)
    val glowAlpha = if (isAmbientMode) 0.10f else 0.22f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MorandiPalette.adapt(MorandiPalette.CreamYellow, isAmbientMode).copy(alpha = glowAlpha), Color.Transparent),
            center = sunCenter,
            radius = size.height * 0.78f
        ),
        radius = size.height * 0.78f,
        center = sunCenter
    )
    for (i in 0 until 16) {
        val x = ((i * 73.1f + t * (9f + (i % 4) * 2.6f)) % (w + 40f)) - 20f
        val y = horizonY - ((i * 41.7f + sin(t * 0.8f + i) * 18f) % (size.height * 0.68f)).coerceAtLeast(10f)
        val a = (0.14f + 0.16f * sin(t * 1.4f + i * 1.7f)) * (if (isAmbientMode) 0.55f else 1f)
        drawCircle(palette.particle.copy(alpha = a), (1.3f + (i % 3) * 0.9f), Offset(x, y))
    }

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.18f) {
        drawPicnicMat(cx = cx, horizonY = horizonY, width = unitH * 2.6f, isAmbientMode = isAmbientMode)
        drawGroundShadow(cx, horizonY, unitH * 1.25f, alpha = 0.20f)

        // Reclining picnicker in oat-beige shirt + sage bucket hat
        val skinC = MorandiPalette.adapt(MorandiPalette.SoftSkin, isAmbientMode)
        val shirtC = MorandiPalette.adapt(MorandiPalette.OatBeige, isAmbientMode)
        val pantsC = MorandiPalette.adapt(MorandiPalette.SageGreen, isAmbientMode)
        val hatC = MorandiPalette.adapt(MorandiPalette.SageGreen, isAmbientMode)
        val hairC = MorandiPalette.adapt(MorandiPalette.WarmHair, isAmbientMode)

        withTransform({
            rotate(degrees = -16f, pivot = Offset(cx - unitH * 0.15f, horizonY - unitH * 0.10f))
        }) {
            // Legs
            drawLine(
                color = pantsC,
                start = Offset(cx - unitH * 0.08f, horizonY - unitH * 0.14f),
                end = Offset(cx + unitH * 0.54f, horizonY - unitH * 0.18f),
                strokeWidth = (unitH * 0.10f).coerceIn(3f, 6f),
                cap = StrokeCap.Round
            )
            // Torso
            drawLine(
                color = shirtC,
                start = Offset(cx - unitH * 0.54f, horizonY - unitH * 0.16f),
                end = Offset(cx - unitH * 0.06f, horizonY - unitH * 0.14f),
                strokeWidth = (unitH * 0.15f).coerceIn(4f, 9f),
                cap = StrokeCap.Round
            )
            // Bent arm behind head
            drawLine(
                color = shirtC,
                start = Offset(cx - unitH * 0.44f, horizonY - unitH * 0.18f),
                end = Offset(cx - unitH * 0.62f, horizonY - unitH * 0.30f),
                strokeWidth = (unitH * 0.075f).coerceIn(2f, 4.5f),
                cap = StrokeCap.Round
            )
            // Head + hair + tilted bucket hat resting over eyes
            val headCenter = Offset(cx - unitH * 0.68f, horizonY - unitH * 0.25f)
            drawCircle(skinC, unitH * 0.135f, headCenter)
            drawArc(hairC, 120f, 180f, true, Offset(headCenter.x - unitH * 0.14f, headCenter.y - unitH * 0.14f), Size(unitH * 0.28f, unitH * 0.28f))
            drawArc(hatC, 190f, 180f, true, Offset(headCenter.x - unitH * 0.15f, headCenter.y - unitH * 0.19f), Size(unitH * 0.30f, unitH * 0.22f))
            drawLine(hatC, Offset(headCenter.x - unitH * 0.23f, headCenter.y - unitH * 0.07f), Offset(headCenter.x + unitH * 0.21f, headCenter.y - unitH * 0.10f), 3f, StrokeCap.Round)
        }

        // Tiny resting companion cup & daisies
        drawCoffeeMug(Offset(cx - unitH * 0.96f, horizonY - unitH * 0.08f), t, isAmbientMode)
        val flowerC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
        val centerC = MorandiPalette.adapt(MorandiPalette.MustardYellow, isAmbientMode)
        for (i in 0 until 3) {
            val fx = cx + unitH * (1.15f + i * 0.42f)
            drawCircle(flowerC, 2.5f, Offset(fx, horizonY - 4f))
            drawCircle(centerC, 1.2f, Offset(fx, horizonY - 4f))
        }
    }
}

private fun DrawScope.drawSunnyKite(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val progress = ((t * 0.085f) % 1.32f) - 0.16f
    val runnerX = w * progress
    val phase = t * 9.0f

    val runnerOutfit = CharacterOutfit(
        coatColor = MorandiPalette.MustardYellow,
        innerColor = MorandiPalette.CreamWhite,
        pantsColor = MorandiPalette.NavyBlue,
        shoeColor = MorandiPalette.CreamWhite,
        hatStyle = HatStyle.CAP,
        hatColor = MorandiPalette.BrickRed,
        scarfColor = MorandiPalette.CreamWhite,
        bagColor = MorandiPalette.HazeBlue
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.17f) {
        drawGroundShadow(runnerX, horizonY, unitH * 0.30f)
        drawPerson(
            x = runnerX,
            groundY = horizonY,
            unitH = unitH,
            outfit = runnerOutfit,
            isAmbientMode = isAmbientMode,
            phase = phase,
            facing = 1f,
            pose = PoseMode.RUN,
            armRaise = 0.72f
        ) { handX, handY ->
            val kiteX = (handX - unitH * 1.48f) + sin(t * 2.1f) * unitH * 0.24f
            val kiteY = (horizonY - unitH * 1.88f) + cos(t * 2.6f) * unitH * 0.15f

            val stringPath = Path().apply {
                moveTo(handX, handY)
                quadraticTo(
                    (handX + kiteX) * 0.5f,
                    (handY + kiteY) * 0.5f + unitH * 0.22f,
                    kiteX,
                    kiteY
                )
            }
            drawPath(
                stringPath,
                MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode, alphaScale = 0.62f),
                style = Stroke(width = 1.2f)
            )
            drawDetailedKite(kiteX = kiteX, kiteY = kiteY, sizeUnit = unitH * 0.85f, t = t, isAmbientMode = isAmbientMode)
        }
    }

    // Two fluttering pastel butterflies near the meadow edge
    val butterflyColors = listOf(MorandiPalette.SkyCyan, MorandiPalette.CreamYellow)
    for (b in 0 until 2) {
        val bx = w * (0.30f + b * 0.42f) + sin(t * (1.7f + b * 0.4f) + b) * 30f
        val by = horizonY - unitH * (0.72f + b * 0.36f) + sin(t * 4.2f + b * 2f) * 12f
        val wing = abs(sin(t * 14f + b * 1.3f)) * 5.2f + 1.8f
        val bc = MorandiPalette.adapt(butterflyColors[b], isAmbientMode, alphaScale = 0.86f)
        drawOval(bc, Offset(bx - wing, by - 3.5f), Size(wing, 7f))
        drawOval(bc, Offset(bx, by - 3.5f), Size(wing, 7f))
    }

    // Gentle sunny dust specks
    for (i in 0 until 10) {
        val dx = (runnerX - i * 16f)
        val dy = horizonY - 2f - ((i * 7f + t * 14f) % 18f)
        drawCircle(palette.particle.copy(alpha = (1f - i / 10f) * (if (isAmbientMode) 0.14f else 0.28f)), 1.6f, Offset(dx, dy))
    }
}

private fun DrawScope.drawSunnyBike(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val progress = ((t * 0.088f) % 1.34f) - 0.17f
    val bikeX = w * progress
    val wheelR = unitH * 0.27f
    val wheelY = horizonY - wheelR
    val wheelAngle = t * 5.6f
    val frameC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)
    val rimC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
    val tireC = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode)

    val riderOutfit = CharacterOutfit(
        coatColor = MorandiPalette.NavyBlue,
        innerColor = MorandiPalette.OatBeige,
        pantsColor = MorandiPalette.OatBeige,
        shoeColor = MorandiPalette.CocoaBrown,
        hatStyle = HatStyle.BUCKET_HAT,
        hatColor = MorandiPalette.OatBeige,
        scarfColor = MorandiPalette.MustardYellow,
        bagColor = MorandiPalette.KhakiCoat
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.11f else 0.18f) {
        val rearHub = Offset(bikeX - wheelR * 1.38f, wheelY)
        val frontHub = Offset(bikeX + wheelR * 1.38f, wheelY)
        drawGroundShadow(bikeX, horizonY, wheelR * 2.1f)

        // 6-spoke wheels
        drawWheel(rearHub.x, rearHub.y, wheelR, wheelAngle, rimC)
        drawWheel(frontHub.x, frontHub.y, wheelR, wheelAngle, rimC)
        drawCircle(tireC, wheelR, rearHub, style = Stroke(2.2f))
        drawCircle(tireC, wheelR, frontHub, style = Stroke(2.2f))

        // Vintage diamond frame + handlebar + woven front basket
        val crank = Offset(bikeX - wheelR * 0.12f, wheelY + wheelR * 0.08f)
        val seat = Offset(bikeX - wheelR * 0.56f, wheelY - wheelR * 1.05f)
        val forkTop = Offset(bikeX + wheelR * 0.88f, wheelY - wheelR * 1.12f)
        drawLine(frameC, rearHub, crank, 2.5f, StrokeCap.Round)
        drawLine(frameC, rearHub, seat, 2.5f, StrokeCap.Round)
        drawLine(frameC, crank, seat, 2.5f, StrokeCap.Round)
        drawLine(frameC, crank, forkTop, 2.5f, StrokeCap.Round)
        drawLine(frameC, seat, forkTop, 2.5f, StrokeCap.Round)
        drawLine(frameC, forkTop, frontHub, 2.5f, StrokeCap.Round)
        // Curved handlebar
        drawLine(rimC, forkTop, Offset(forkTop.x - wheelR * 0.25f, forkTop.y - wheelR * 0.28f), 2.5f, StrokeCap.Round)
        // Seat saddle
        drawLine(MorandiPalette.adapt(MorandiPalette.CocoaBrown, isAmbientMode), Offset(seat.x - 6f, seat.y), Offset(seat.x + 6f, seat.y), 3.4f, StrokeCap.Round)

        // Cyclist seated above saddle
        drawPerson(
            x = seat.x,
            groundY = horizonY - wheelR * 0.62f,
            unitH = unitH * 0.86f,
            outfit = riderOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 4.2f,
            facing = 1f,
            pose = PoseMode.SIT,
            armRaise = 0.22f
        )

        // Golden-collar dog happily trotting behind
        drawDog(
            x = bikeX - wheelR * 3.15f,
            groundY = horizonY,
            unitH = unitH * 0.78f,
            coatColor = MorandiPalette.OatBeige,
            isAmbientMode = isAmbientMode,
            phase = t * 6.5f,
            facing = 1f,
            hasRedCollar = true
        )
    }

    // Trailing warm dust puffs beneath wheels
    for (i in 0 until 6) {
        val age = ((t * 1.8f + i * 0.17f) % 1f)
        val px = bikeX - wheelR * 1.6f - age * unitH * 0.9f
        val py = horizonY - 2f - age * 10f
        drawCircle(
            palette.particle.copy(alpha = (1f - age) * (if (isAmbientMode) 0.18f else 0.34f)),
            radius = 2f + age * 4f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawSunnyBubbles(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val kid1X = w * 0.38f + sin(t * 1.3f) * unitH * 0.68f
    val kid2X = w * 0.62f + cos(t * 1.1f) * unitH * 0.72f

    val kid1Outfit = CharacterOutfit(
        coatColor = MorandiPalette.DustyRose,
        innerColor = MorandiPalette.DustyRose,
        pantsColor = MorandiPalette.OverallsDenim,
        shoeColor = MorandiPalette.CreamWhite,
        hatStyle = HatStyle.CAP,
        hatColor = MorandiPalette.CreamYellow,
        isOveralls = true
    )
    val kid2Outfit = CharacterOutfit(
        coatColor = MorandiPalette.MintGreen,
        innerColor = MorandiPalette.MintGreen,
        pantsColor = MorandiPalette.OverallsDenim,
        shoeColor = MorandiPalette.CreamWhite,
        hatStyle = HatStyle.NONE,
        hairColor = MorandiPalette.CocoaBrown,
        isOveralls = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.17f) {
        drawGroundShadow(kid1X, horizonY, unitH * 0.25f)
        drawGroundShadow(kid2X, horizonY, unitH * 0.25f)
        drawPerson(
            x = kid1X,
            groundY = horizonY,
            unitH = unitH * 0.88f,
            outfit = kid1Outfit,
            isAmbientMode = isAmbientMode,
            phase = t * 5.4f,
            facing = if (cos(t * 1.3f) >= 0f) 1f else -1f,
            pose = PoseMode.RUN,
            armRaise = 0.82f
        )
        drawPerson(
            x = kid2X,
            groundY = horizonY,
            unitH = unitH * 0.84f,
            outfit = kid2Outfit,
            isAmbientMode = isAmbientMode,
            phase = t * 5.1f + 1.2f,
            facing = if (-sin(t * 1.1f) >= 0f) 1f else -1f,
            pose = PoseMode.RUN,
            armRaise = 0.65f
        )
    }

    // Floating iridescent soap bubbles popping into pastel sparkles
    for (i in 0 until 8) {
        val cycle = (t * (0.28f + (i % 3) * 0.06f) + i * 0.19f) % 1f
        val bx = w * (0.22f + i * 0.08f) + sin(t * 1.8f + i * 1.4f) * 16f
        val by = horizonY - unitH * 0.45f - cycle * (size.height * 0.56f)
        val r = (unitH * (0.14f + (i % 3) * 0.055f))
        if (cycle < 0.82f) {
            drawSoapBubble(center = Offset(bx, by), radius = r, isAmbientMode = isAmbientMode)
        } else {
            val burst = (cycle - 0.82f) / 0.18f
            val sparkC = MorandiPalette.adapt(
                if (i % 2 == 0) MorandiPalette.SakuraPink else MorandiPalette.SkyCyan,
                isAmbientMode,
                alphaScale = (1f - burst) * 0.8f
            )
            for (k in 0 until 5) {
                val ang = k * (2f * PI.toFloat() / 5f)
                drawCircle(sparkC, 1.8f, Offset(bx + cos(ang) * r * (1f + burst * 0.7f), by + sin(ang) * r * (1f + burst * 0.7f)))
            }
        }
    }
}

private fun DrawScope.drawCloudyBench(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cx = w * 0.50f
    // Slow-drifting grey-blue cloud bands
    val cloudColor = MorandiPalette.adapt(MorandiPalette.HazeBlue, isAmbientMode, alphaScale = 0.20f)
    drawCloudBand(((w * 0.22f + t * 8f) % (w + 180f)) - 90f, size.height * 0.22f, unitH * 3.1f, unitH * 0.85f, cloudColor)
    drawCloudBand(((w * 0.74f + t * 5.2f) % (w + 220f)) - 110f, size.height * 0.34f, unitH * 3.8f, unitH * 0.95f, cloudColor)

    val benchOutfit = CharacterOutfit(
        coatColor = MorandiPalette.KhakiCoat,
        innerColor = MorandiPalette.CreamWhite,
        pantsColor = MorandiPalette.CharcoalPants,
        shoeColor = MorandiPalette.CocoaBrown,
        hatStyle = HatStyle.BERET,
        hatColor = MorandiPalette.BrickRed,
        scarfColor = MorandiPalette.OatBeige,
        longCoat = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.09f else 0.14f) {
        val bw = unitH * 1.68f
        val seatY = horizonY - unitH * 0.34f
        val woodC = MorandiPalette.adapt(MorandiPalette.WoodHandle, isAmbientMode)
        val legC = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode)
        drawGroundShadow(cx, horizonY, bw * 0.55f)
        // Park bench slats + iron legs
        drawRoundRect(woodC, Offset(cx - bw * 0.5f, seatY), Size(bw, 5f), CornerRadius(2f, 2f))
        drawRoundRect(woodC, Offset(cx - bw * 0.5f, seatY - unitH * 0.38f), Size(bw, 5.5f), CornerRadius(2f, 2f))
        drawLine(legC, Offset(cx - bw * 0.38f, seatY - unitH * 0.42f), Offset(cx - bw * 0.38f, horizonY), 3f, StrokeCap.Round)
        drawLine(legC, Offset(cx + bw * 0.38f, seatY - unitH * 0.42f), Offset(cx + bw * 0.38f, horizonY), 3f, StrokeCap.Round)

        // Seated thinker holding hot steaming coffee mug
        drawPerson(
            x = cx - unitH * 0.12f,
            groundY = horizonY,
            unitH = unitH,
            outfit = benchOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 0.8f,
            facing = 1f,
            pose = PoseMode.SIT,
            armRaise = 0.28f
        ) { handX, handY ->
            drawCoffeeMug(Offset(handX + 3f, handY - 2f), t, isAmbientMode)
        }
    }
}

private fun DrawScope.drawCloudyBalloon(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val walkerX = w * (((t * 0.045f) % 1.24f) - 0.12f)
    val cloudColor = MorandiPalette.adapt(MorandiPalette.HazeBlue, isAmbientMode, alphaScale = 0.18f)
    drawCloudBand(((w * 0.30f + t * 6f) % (w + 180f)) - 90f, size.height * 0.20f, unitH * 3.0f, unitH * 0.82f, cloudColor)
    drawCloudBand(((w * 0.78f + t * 4.5f) % (w + 200f)) - 100f, size.height * 0.32f, unitH * 3.6f, unitH * 0.88f, cloudColor)

    val walkerOutfit = CharacterOutfit(
        coatColor = MorandiPalette.HazeBlue,
        innerColor = MorandiPalette.CreamWhite,
        pantsColor = MorandiPalette.CharcoalPants,
        shoeColor = MorandiPalette.CocoaBrown,
        hatStyle = HatStyle.POM_BEANIE,
        hatColor = MorandiPalette.CreamWhite,
        scarfColor = MorandiPalette.CoralOrange,
        bagColor = MorandiPalette.OatBeige,
        longCoat = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.16f) {
        drawGroundShadow(walkerX, horizonY, unitH * 0.26f)
        drawPerson(
            x = walkerX,
            groundY = horizonY,
            unitH = unitH,
            outfit = walkerOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 3.2f,
            facing = 1f,
            pose = PoseMode.WALK,
            armRaise = 0.65f
        ) { handX, handY ->
            val stringC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode)
            // Three glossy pastel Morandi balloons swaying with Bezier strings
            val specs = listOf(
                Triple(MorandiPalette.CoralOrange, -unitH * 0.36f, -unitH * 1.48f),
                Triple(MorandiPalette.CreamYellow, unitH * 0.16f, -unitH * 1.66f),
                Triple(MorandiPalette.MintGreen, unitH * 0.42f, -unitH * 1.32f)
            )
            specs.forEachIndexed { idx, (col, ox, oy) ->
                val swayX = sin(t * (1.7f + idx * 0.2f) + idx) * unitH * 0.12f
                val swayY = cos(t * 1.3f + idx * 1.4f) * unitH * 0.06f
                drawDetailedBalloon(
                    handX = handX,
                    handY = handY,
                    balloonX = handX + ox + swayX,
                    balloonY = handY + oy + swayY,
                    rx = unitH * 0.19f,
                    ry = unitH * 0.24f,
                    color = col,
                    stringColor = stringC,
                    isAmbientMode = isAmbientMode
                )
            }
        }
    }
}

private fun DrawScope.drawCloudyCat(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val lampX = w * 0.56f
    // Soft moving cloud shadow across stage
    val shadowX = ((t * 28f) % (w + 260f)) - 130f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.20f), Color.Transparent),
            startX = shadowX - 110f,
            endX = shadowX + 110f
        ),
        topLeft = Offset(0f, 0f),
        size = Size(w, horizonY)
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.11f else 0.17f) {
        drawStreetLamp(
            x = lampX,
            groundY = horizonY,
            height = unitH * 2.15f,
            poleColor = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode),
            glowColor = MorandiPalette.adapt(MorandiPalette.LanternGlow, isAmbientMode),
            flicker = 0.90f + 0.08f * sin(t * 2.2f)
        )
        drawGroundShadow(lampX - unitH * 0.26f, horizonY, unitH * 0.34f)
        // Curled calico cat peacefully breathing under the warm street lamp
        drawCatCurled(
            x = lampX - unitH * 0.26f,
            groundY = horizonY,
            unitH = unitH * 0.92f,
            isAmbientMode = isAmbientMode,
            breathPhase = t * 1.4f
        )
    }

    // Drifting soft feathers with pale central shafts
    val featherC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode, alphaScale = 0.65f)
    val shaftC = MorandiPalette.adapt(MorandiPalette.OatBeige, isAmbientMode, alphaScale = 0.85f)
    for (i in 0 until 5) {
        val cyc = (t * 0.13f + i * 0.21f) % 1f
        val fx = w * (0.20f + i * 0.15f) + sin(t * 1.5f + i * 2.2f) * 24f
        val fy = cyc * (horizonY - 8f)
        drawDetailedFeather(
            center = Offset(fx, fy),
            angleDeg = sin(t * 1.9f + i) * 32f,
            color = featherC,
            shaftColor = shaftC
        )
    }
}

private fun DrawScope.drawCloudyFreeze(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cycle = t % 6.0f
    val isFrozen = cycle in 2.6f..4.6f
    val seekerFacing = if (isFrozen) -1f else 1f
    val creep = if (isFrozen) 0f else sin(t * 2.8f) * unitH * 0.12f

    val seekerOutfit = CharacterOutfit(
        coatColor = MorandiPalette.BrickRed,
        pantsColor = MorandiPalette.NavyBlue,
        hatStyle = HatStyle.POM_BEANIE,
        hatColor = MorandiPalette.CreamWhite,
        scarfColor = MorandiPalette.OatBeige
    )
    val kidAOutfit = CharacterOutfit(
        coatColor = MorandiPalette.SageGreen,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.POM_BEANIE,
        hatColor = MorandiPalette.MustardYellow
    )
    val kidBOutfit = CharacterOutfit(
        coatColor = MorandiPalette.HazeBlue,
        pantsColor = MorandiPalette.OverallsDenim,
        hatStyle = HatStyle.CAP,
        hatColor = MorandiPalette.DustyRose,
        isOveralls = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.15f) {
        val seekerX = w * 0.68f
        val k1X = w * 0.44f + creep * 0.6f
        val k2X = w * 0.30f + creep * 0.9f
        drawGroundShadow(seekerX, horizonY, unitH * 0.24f)
        drawGroundShadow(k1X, horizonY, unitH * 0.24f)
        drawGroundShadow(k2X, horizonY, unitH * 0.24f)

        drawPerson(seekerX, horizonY, unitH * 0.92f, seekerOutfit, isAmbientMode, t * 1.1f, facing = seekerFacing, pose = PoseMode.STAND)
        drawPerson(k1X, horizonY, unitH * 0.88f, kidAOutfit, isAmbientMode, if (isFrozen) 0.4f else t * 4.5f, facing = 1f, pose = if (isFrozen) PoseMode.FREEZE_FUNNY else PoseMode.WALK, armRaise = if (isFrozen) 0.85f else 0.2f)
        drawPerson(k2X, horizonY, unitH * 0.84f, kidBOutfit, isAmbientMode, if (isFrozen) 1.2f else t * 5.0f, facing = 1f, pose = if (isFrozen) PoseMode.CROUCH else PoseMode.WALK, armRaise = if (isFrozen) 0.4f else 0.1f)
    }

    if (isFrozen) {
        drawSparkle(Offset(w * 0.68f - unitH * 0.24f, horizonY - unitH * 1.12f), 5f, MorandiPalette.adapt(MorandiPalette.MustardYellow, isAmbientMode))
    }
}
