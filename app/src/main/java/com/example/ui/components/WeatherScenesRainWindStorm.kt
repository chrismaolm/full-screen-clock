package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.model.MorandiPalette
import com.example.domain.model.WeatherScenario
import com.example.domain.model.WeatherStagePalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawRainWindStormScenario(
    scenario: WeatherScenario,
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    when (scenario) {
        WeatherScenario.RAIN_SNOW_SKATE -> drawIceSkating(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.RAIN_SNOW_UMBRELLA -> drawUmbrellaPuddles(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.RAIN_SNOW_SNOWMAN -> drawSnowmanSquad(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.RAIN_SNOW_SNOWBALL -> drawSnowballFight(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.WINDY_HAT -> drawWindyHatChaser(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.WINDY_LEAVES -> drawWindyLeaves(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.WINDY_WINDMILL -> drawWindyWindmill(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.WINDY_SUPERHERO -> drawWindySuperhero(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.STORM_EAVES -> drawStormEaves(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.STORM_SQUALL -> drawStormSquall(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.STORM_LANTERN -> drawStormLantern(t, horizonY, unitH, palette, isAmbientMode)
        WeatherScenario.STORM_COUNT -> drawStormCountingKids(t, horizonY, unitH, palette, isAmbientMode)
        else -> Unit
    }
}

/**
 * Classic AI Studio inspired ice skating micro-landscape upgraded with Morandi puffers,
 * pom-pom beanies, fluttering colored scarves, fading figure-8 blade arcs, and drifting snow.
 */
private fun DrawScope.drawIceSkating(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cx = w * 0.50f
    val rx = (w * 0.34f).coerceAtMost(unitH * 4.8f)

    // Delicate fading white figure-8 blade marks etched on ice
    val tracePath = Path()
    for (s in 0..42) {
        val sampleT = t - s * 0.04f
        val x = cx + sin(sampleT * 0.90f) * rx
        val y = horizonY + sin(sampleT * 1.80f) * 4.5f + 2f
        if (s == 0) tracePath.moveTo(x, y) else tracePath.lineTo(x, y)
    }
    drawPath(tracePath, Color.White.copy(alpha = if (isAmbientMode) 0.14f else 0.28f), style = Stroke(width = 1.35f, cap = StrokeCap.Round))

    val tracePath2 = Path()
    for (s in 0..32) {
        val sampleT = t - s * 0.045f + 2.1f
        val x = cx + sin(sampleT * 0.72f) * rx * 0.72f
        val y = horizonY + cos(sampleT * 1.44f) * 3.5f + 3f
        if (s == 0) tracePath2.moveTo(x, y) else tracePath2.lineTo(x, y)
    }
    drawPath(tracePath2, Color.White.copy(alpha = if (isAmbientMode) 0.10f else 0.20f), style = Stroke(width = 1.1f, cap = StrokeCap.Round))

    val skaters = listOf(
        Triple(0f, 0.90f, CharacterOutfit(
            coatColor = MorandiPalette.BrickRed,
            pantsColor = MorandiPalette.CharcoalPants,
            hatStyle = HatStyle.POM_BEANIE,
            hatColor = MorandiPalette.CreamWhite,
            scarfColor = MorandiPalette.CreamWhite
        )),
        Triple(2.1f, 0.72f, CharacterOutfit(
            coatColor = MorandiPalette.MustardYellow,
            pantsColor = MorandiPalette.NavyBlue,
            hatStyle = HatStyle.POM_BEANIE,
            hatColor = MorandiPalette.BrickRed,
            scarfColor = MorandiPalette.HazeBlue
        )),
        Triple(4.3f, 0.56f, CharacterOutfit(
            coatColor = MorandiPalette.HazeBlue,
            pantsColor = MorandiPalette.CharcoalPants,
            hatStyle = HatStyle.EAR_FLAP_HAT,
            hatColor = MorandiPalette.OatBeige,
            scarfColor = MorandiPalette.BrickRed
        ))
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.13f else 0.22f) {
        skaters.forEachIndexed { idx, (offsetPhase, speed, outfit) ->
            val arg = t * speed + offsetPhase
            val sx = cx + sin(arg) * rx * (if (idx == 0) 1f else 0.74f)
            val facing = if (cos(arg) >= 0f) 1f else -1f
            drawGroundShadow(sx, horizonY, unitH * 0.26f, alpha = 0.18f)
            drawPerson(
                x = sx,
                groundY = horizonY,
                unitH = unitH * (if (idx == 2) 0.88f else 0.98f),
                outfit = outfit,
                isAmbientMode = isAmbientMode,
                phase = t * 2.8f + offsetPhase,
                facing = facing,
                pose = PoseMode.SKATE,
                armRaise = if (idx == 1) 0.35f else 0.12f
            )
        }
    }

    // Soft layered snowfall
    for (i in 0 until 26) {
        val x = ((i * 53.7f + sin(t * 0.9f + i) * 18f) % w + w) % w
        val y = ((i * 29.3f + t * (20f + (i % 4) * 6f)) % horizonY)
        val r = 1.2f + (i % 3) * 0.8f
        drawCircle(palette.particle.copy(alpha = (if (isAmbientMode) 0.24f else 0.50f)), r, Offset(x, y))
    }
}

private fun DrawScope.drawUmbrellaPuddles(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val walkerX = w * (((t * 0.06f) % 1.26f) - 0.13f)

    // Slanted falling rain streaks
    val rainC = palette.particle.copy(alpha = if (isAmbientMode) 0.20f else 0.36f)
    for (i in 0 until 30) {
        val rx = ((i * 41.3f - t * 65f) % w + w) % w
        val ry = ((i * 33.7f + t * 240f) % horizonY)
        drawLine(rainC, Offset(rx, ry), Offset(rx - 3.5f, ry + 13f), 1.1f, StrokeCap.Round)
    }

    // Expanding concentric puddle ripples
    for (r in 0 until 5) {
        val age = (t * 0.85f + r * 0.21f) % 1f
        val px = w * (0.16f + r * 0.17f)
        val rad = 5f + age * 28f
        drawOval(
            color = Color.White.copy(alpha = (1f - age) * (if (isAmbientMode) 0.16f else 0.30f)),
            topLeft = Offset(px - rad, horizonY + 2f - rad * 0.12f),
            size = Size(rad * 2f, rad * 0.24f),
            style = Stroke(width = 1.1f)
        )
    }

    val umbrellaOutfit = CharacterOutfit(
        coatColor = MorandiPalette.RainCoatYellow,
        innerColor = MorandiPalette.CreamWhite,
        pantsColor = MorandiPalette.NavyBlue,
        shoeColor = MorandiPalette.BrickRed,
        hatStyle = HatStyle.HOOD,
        hatColor = MorandiPalette.RainCoatYellow,
        scarfColor = MorandiPalette.HazeBlue,
        longCoat = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.13f else 0.22f) {
        drawGroundShadow(walkerX, horizonY, unitH * 0.28f)
        drawPerson(
            x = walkerX,
            groundY = horizonY,
            unitH = unitH,
            outfit = umbrellaOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 3.8f,
            facing = 1f,
            pose = PoseMode.WALK,
            armRaise = 0.56f
        ) { handX, handY ->
            drawDetailedUmbrella(
                handX = handX,
                handY = handY,
                radius = unitH * 0.56f,
                canopyColor = MorandiPalette.CreamWhite,
                isTransparent = true,
                isAmbientMode = isAmbientMode,
                tiltDeg = 8f,
                splashPhase = t
            )
        }
    }
}

private fun DrawScope.drawSnowmanSquad(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cx = w * 0.50f
    val wave = sin(t * 2.6f) * 0.2f + 0.7f

    val p1Outfit = CharacterOutfit(
        coatColor = MorandiPalette.HazeBlue,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.POM_BEANIE,
        hatColor = MorandiPalette.BrickRed,
        scarfColor = MorandiPalette.OatBeige
    )
    val p2Outfit = CharacterOutfit(
        coatColor = MorandiPalette.DustyRose,
        pantsColor = MorandiPalette.NavyBlue,
        hatStyle = HatStyle.POM_BEANIE,
        hatColor = MorandiPalette.CreamWhite,
        scarfColor = MorandiPalette.MustardYellow
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.16f) {
        drawGroundShadow(cx, horizonY, unitH * 0.40f)
        drawDetailedSnowman(cx = cx, horizonY = horizonY, unitH = unitH * 1.15f, isAmbientMode = isAmbientMode)

        drawGroundShadow(cx - unitH * 0.92f, horizonY, unitH * 0.24f)
        drawPerson(cx - unitH * 0.92f, horizonY, unitH * 0.92f, p1Outfit, isAmbientMode, t * 2.1f, facing = 1f, pose = PoseMode.STAND, armRaise = 0.45f)

        drawGroundShadow(cx + unitH * 0.92f, horizonY, unitH * 0.24f)
        drawPerson(cx + unitH * 0.92f, horizonY, unitH * 0.90f, p2Outfit, isAmbientMode, t * 2.4f, facing = -1f, pose = PoseMode.STAND, armRaise = wave)
    }

    // Gentle snow + corner twinkling frost crystals
    for (i in 0 until 20) {
        val sx = ((i * 61.1f + sin(t + i) * 14f) % w + w) % w
        val sy = ((i * 33.9f + t * 18f) % horizonY)
        drawCircle(palette.particle.copy(alpha = if (isAmbientMode) 0.22f else 0.45f), 1.4f + (i % 2) * 0.8f, Offset(sx, sy))
    }
    val frostAlpha = (0.28f + 0.28f * sin(t * 2.2f)) * (if (isAmbientMode) 0.55f else 1f)
    drawSparkle(Offset(w * 0.14f, size.height * 0.22f), 7f, palette.particle.copy(alpha = frostAlpha))
    drawSparkle(Offset(w * 0.86f, size.height * 0.28f), 6f, palette.particle.copy(alpha = frostAlpha * 0.8f))
}

private fun DrawScope.drawSnowballFight(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val leftX = w * 0.28f
    val rightX = w * 0.72f
    val cycle = t % 2.8f
    val goingRight = (t / 2.8f).toInt() % 2 == 0
    val flight = (cycle / 1.8f).coerceIn(0f, 1f)
    val hitAge = ((cycle - 1.8f) / 1.0f).coerceIn(0f, 1f)

    val kLeftOutfit = CharacterOutfit(
        coatColor = MorandiPalette.SageGreen,
        pantsColor = MorandiPalette.NavyBlue,
        hatStyle = HatStyle.EAR_FLAP_HAT,
        hatColor = MorandiPalette.MustardYellow,
        scarfColor = MorandiPalette.BrickRed
    )
    val kRightOutfit = CharacterOutfit(
        coatColor = MorandiPalette.BrickRed,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.EAR_FLAP_HAT,
        hatColor = MorandiPalette.HazeBlue,
        scarfColor = MorandiPalette.CreamWhite
    )

    val snowBankC = MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode, alphaScale = 0.86f)
    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.15f) {
        drawPerson(
            x = leftX,
            groundY = horizonY,
            unitH = unitH * 0.88f,
            outfit = kLeftOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 3f,
            facing = 1f,
            pose = PoseMode.STAND,
            armRaise = if (goingRight && cycle < 0.6f) 0.85f else 0.2f,
            headWobble = if (!goingRight && hitAge in 0.01f..0.7f) sin(hitAge * 26f) * 1.1f else 0f
        )
        drawPerson(
            x = rightX,
            groundY = horizonY,
            unitH = unitH * 0.88f,
            outfit = kRightOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 3.1f + 0.5f,
            facing = -1f,
            pose = PoseMode.STAND,
            armRaise = if (!goingRight && cycle < 0.6f) 0.85f else 0.2f,
            headWobble = if (goingRight && hitAge in 0.01f..0.7f) sin(hitAge * 26f) * 1.1f else 0f
        )

        // Low snowbanks in front of each kid
        drawArc(snowBankC, 180f, 180f, true, Offset(leftX + unitH * 0.18f, horizonY - unitH * 0.34f), Size(unitH * 0.66f, unitH * 0.68f))
        drawArc(snowBankC, 180f, 180f, true, Offset(rightX - unitH * 0.84f, horizonY - unitH * 0.34f), Size(unitH * 0.66f, unitH * 0.68f))
    }

    // Parabolic snowball flight & fluffy puff splash on hit
    if (cycle < 1.8f) {
        val sx = if (goingRight) leftX + (rightX - leftX) * flight else rightX - (rightX - leftX) * flight
        val arcY = horizonY - unitH * 0.72f - sin(flight * PI.toFloat()) * unitH * 1.18f
        drawCircle(MorandiPalette.adapt(MorandiPalette.CreamWhite, isAmbientMode), 4.5f, Offset(sx, arcY))
    } else {
        val impactX = if (goingRight) rightX else leftX
        val impactY = horizonY - unitH * 0.78f
        for (p in 0 until 6) {
            val ang = p * (PI.toFloat() / 3f)
            drawCircle(
                Color.White.copy(alpha = (1f - hitAge) * 0.62f),
                radius = 2.6f + hitAge * 2.4f,
                center = Offset(impactX + cos(ang) * hitAge * 22f, impactY + sin(ang) * hitAge * 16f)
            )
        }
    }
}

private fun DrawScope.drawWindyHatChaser(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val runnerX = w * (((t * 0.095f) % 1.32f) - 0.16f)
    val scarfX = runnerX + unitH * (1.28f + sin(t * 3.5f) * 0.18f)
    val scarfY = horizonY - unitH * 0.88f + cos(t * 5.2f) * 9f

    val travelerOutfit = CharacterOutfit(
        coatColor = MorandiPalette.KhakiCoat,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.NONE,
        hairColor = MorandiPalette.CocoaBrown,
        bagColor = MorandiPalette.WoodHandle,
        longCoat = true
    )

    drawWindStreaks(t, horizonY, w, palette, isAmbientMode, count = 14)

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.16f) {
        drawGroundShadow(runnerX, horizonY, unitH * 0.30f)
        drawPerson(
            x = runnerX,
            groundY = horizonY,
            unitH = unitH,
            outfit = travelerOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 9.5f,
            facing = 1f,
            pose = PoseMode.LEAN_WIND,
            armRaise = 0.62f
        )
    }

    // Tumbling brick-red scarf + escaping tilted hat ahead
    val scarfC = MorandiPalette.adapt(MorandiPalette.BrickRed, isAmbientMode)
    val hatC = MorandiPalette.adapt(MorandiPalette.NavyBlue, isAmbientMode)
    val flyingScarf = Path().apply {
        moveTo(scarfX, scarfY)
        cubicTo(
            scarfX + 16f, scarfY - 12f + sin(t * 7f) * 6f,
            scarfX + 32f, scarfY + 12f - cos(t * 7f) * 6f,
            scarfX + 46f, scarfY - 4f
        )
    }
    drawPath(flyingScarf, scarfC, style = Stroke(4.5f, cap = StrokeCap.Round))
    drawOval(hatC, Offset(scarfX + 24f, scarfY - unitH * 0.36f + sin(t * 6f) * 8f), Size(unitH * 0.36f, unitH * 0.14f))
    drawArc(hatC, 180f, 180f, true, Offset(scarfX + 28f, scarfY - unitH * 0.48f + sin(t * 6f) * 8f), Size(unitH * 0.24f, unitH * 0.22f))
}

private fun DrawScope.drawWindyLeaves(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val walkerX = w * 0.46f + sin(t * 0.6f) * 26f
    drawWindStreaks(t, horizonY, w, palette, isAmbientMode, count = 12)

    val outfit = CharacterOutfit(
        coatColor = MorandiPalette.SageGreen,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.HOOD,
        hatColor = MorandiPalette.SageGreen,
        scarfColor = MorandiPalette.AmberLeaf,
        longCoat = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.15f) {
        drawGroundShadow(walkerX, horizonY, unitH * 0.28f)
        drawPerson(walkerX, horizonY, unitH, outfit, isAmbientMode, t * 4.5f, facing = 1f, pose = PoseMode.LEAN_WIND, armRaise = 0.25f)
    }

    // Spiraling autumn leaves in amber & rust tones
    val leafColors = listOf(MorandiPalette.AmberLeaf, MorandiPalette.RustRed, MorandiPalette.MustardYellow)
    for (i in 0 until 16) {
        val px = ((i * 59f + t * (95f + (i % 4) * 22f)) % (w + 60f)) - 30f
        val py = horizonY - unitH * (0.28f + (i % 5) * 0.28f) + sin(t * 4.4f + i * 1.6f) * 22f
        val col = MorandiPalette.adapt(leafColors[i % leafColors.size], isAmbientMode, alphaScale = 0.85f)
        drawOval(col, Offset(px - 5f, py - 2.6f), Size(10f, 5.2f))
    }
}

private fun DrawScope.drawWindyWindmill(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val gust = 1.0f + 0.85f * abs(sin(t * 0.9f))
    drawWindStreaks(t * gust, horizonY, w, palette, isAmbientMode, count = 10)

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.16f) {
        drawDetailedWindmill(
            x = w * 0.34f,
            horizonY = horizonY,
            unitH = unitH,
            spinRad = t * (2.6f + gust * 1.4f),
            isAmbientMode = isAmbientMode
        )

        // Swaying golden-sage reed stalks synced to wind gust
        val reedColors = listOf(MorandiPalette.OatBeige, MorandiPalette.SageGreen)
        for (i in 0 until 16) {
            val rx = w * (0.48f + i * 0.028f)
            val h = unitH * (0.58f + (i % 3) * 0.22f)
            val sway = sin(t * 3.8f + i * 0.3f) * 14f * gust + 10f * gust
            val path = Path().apply {
                moveTo(rx, horizonY)
                quadraticTo(rx + sway * 0.45f, horizonY - h * 0.55f, rx + sway, horizonY - h)
            }
            drawPath(
                path,
                MorandiPalette.adapt(reedColors[i % 2], isAmbientMode, alphaScale = 0.72f),
                style = Stroke(width = 1.8f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawWindySuperhero(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val kidX = w * 0.48f + sin(t * 1.1f) * 20f
    val capeC = MorandiPalette.adapt(MorandiPalette.SkyCyan, isAmbientMode, alphaScale = 0.85f)

    val kidOutfit = CharacterOutfit(
        coatColor = MorandiPalette.CoralOrange,
        pantsColor = MorandiPalette.NavyBlue,
        hatStyle = HatStyle.CAP,
        hatColor = MorandiPalette.MustardYellow
    )

    drawWindStreaks(t, horizonY, w, palette, isAmbientMode, count = 12)
    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.16f) {
        // Billowing bedsheet cape trailing back behind kid
        val cape = Path().apply {
            moveTo(kidX - 2f, horizonY - unitH * 0.68f)
            cubicTo(
                kidX - unitH * 0.65f, horizonY - unitH * 0.85f + sin(t * 9f) * 8f,
                kidX - unitH * 1.18f, horizonY - unitH * 0.48f - cos(t * 9f) * 8f,
                kidX - unitH * 1.54f, horizonY - unitH * 0.62f + sin(t * 11f) * 6f
            )
            lineTo(kidX - unitH * 1.38f, horizonY - unitH * 0.34f + sin(t * 10f) * 6f)
            lineTo(kidX - 4f, horizonY - unitH * 0.48f)
            close()
        }
        drawPath(cape, capeC)
        drawGroundShadow(kidX, horizonY, unitH * 0.28f)
        drawPerson(kidX, horizonY, unitH * 0.94f, kidOutfit, isAmbientMode, t * 5f, facing = 1f, pose = PoseMode.SUPERHERO)

        // Leaping loyal dog with red collar
        val jump = abs(sin(t * 3.8f)) * unitH * 0.46f
        drawGroundShadow(kidX + unitH * 0.92f, horizonY, unitH * 0.20f, alpha = 0.14f)
        drawDog(
            x = kidX + unitH * 0.92f,
            groundY = horizonY,
            unitH = unitH * 0.78f,
            coatColor = MorandiPalette.OatBeige,
            isAmbientMode = isAmbientMode,
            phase = t * 8f,
            facing = 1f,
            jumpOffset = jump,
            hasRedCollar = true
        )
    }
}

private fun DrawScope.drawStormEaves(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val phase = t % 5.6f
    val flash = when {
        phase in 0.1f..0.22f -> 0.85f
        phase in 0.28f..0.38f -> 0.45f
        else -> 0f
    }

    if (flash > 0f) {
        drawRect(Color.White.copy(alpha = flash * (if (isAmbientMode) 0.08f else 0.18f)), size = size)
        val bx = w * 0.74f
        val bolt = Path().apply {
            moveTo(bx, 0f)
            lineTo(bx - 16f, size.height * 0.24f)
            lineTo(bx + 6f, size.height * 0.26f)
            lineTo(bx - 18f, size.height * 0.56f)
        }
        drawPath(bolt, Color.White.copy(alpha = flash * (if (isAmbientMode) 0.45f else 0.85f)), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    }

    val rainC = palette.particle.copy(alpha = if (isAmbientMode) 0.22f else 0.42f)
    for (i in 0 until 26) {
        val rx = ((i * 45.7f - t * 90f) % w + w) % w
        val ry = ((i * 37.3f + t * 290f) % horizonY)
        drawLine(rainC, Offset(rx, ry), Offset(rx - 5f, ry + 15f), 1.15f)
    }

    val shelterOutfit = CharacterOutfit(
        coatColor = MorandiPalette.HazeBlue,
        pantsColor = MorandiPalette.CharcoalPants,
        hatStyle = HatStyle.HOOD,
        hatColor = MorandiPalette.HazeBlue,
        scarfColor = MorandiPalette.CoralOrange,
        longCoat = true
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.18f) {
        val eaveLeft = w * 0.24f
        val eaveRight = w * 0.48f
        drawEavesRoof(
            left = eaveLeft,
            right = eaveRight,
            eaveY = horizonY - unitH * 1.48f,
            groundY = horizonY,
            color = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode),
            highlightColor = if (flash > 0f) Color.White.copy(alpha = flash * 0.72f) else null
        )
        drawPerson(
            x = (eaveLeft + eaveRight) * 0.5f,
            groundY = horizonY,
            unitH = unitH * 0.94f,
            outfit = shelterOutfit,
            isAmbientMode = isAmbientMode && flash == 0f,
            phase = t * 1.2f,
            facing = 1f,
            pose = PoseMode.STAND,
            armRaise = 0.2f
        ) { handX, handY ->
            drawDetailedUmbrella(
                handX = handX + 2f,
                handY = handY,
                radius = unitH * 0.46f,
                canopyColor = MorandiPalette.BrickRed,
                isTransparent = false,
                isAmbientMode = isAmbientMode && flash == 0f,
                tiltDeg = 14f,
                splashPhase = t
            )
        }
    }
}

private fun DrawScope.drawStormSquall(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cloudC = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode, alphaScale = 0.48f)
    drawCloudBand(((w * 0.25f + t * 24f) % (w + 220f)) - 110f, size.height * 0.18f, unitH * 3.6f, unitH * 1.0f, cloudC)
    drawCloudBand(((w * 0.70f + t * 18f) % (w + 260f)) - 130f, size.height * 0.28f, unitH * 4.2f, unitH * 1.15f, cloudC)

    // Distant warm glowing street lamp through heavy squall
    drawStreetLamp(
        x = w * 0.76f,
        groundY = horizonY,
        height = unitH * 1.65f,
        poleColor = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode),
        glowColor = MorandiPalette.adapt(MorandiPalette.LanternGlow, isAmbientMode),
        flicker = 0.78f + 0.18f * sin(t * 7f)
    )

    val rainC = palette.particle.copy(alpha = if (isAmbientMode) 0.24f else 0.48f)
    for (i in 0 until 40) {
        val rx = ((i * 31.1f - t * 145f) % w + w) % w
        val ry = ((i * 27.3f + t * 340f) % horizonY)
        drawLine(rainC, Offset(rx, ry), Offset(rx - 9f, ry + 18f), 1.25f)
    }

    for (s in 0 until 8) {
        val age = (t * 2.2f + s * 0.14f) % 1f
        val sx = w * (0.10f + s * 0.11f)
        drawLine(Color.White.copy(alpha = (1f - age) * 0.36f), Offset(sx, horizonY), Offset(sx - 5f - age * 8f, horizonY - age * 9f), 1.2f)
    }
}

private fun DrawScope.drawStormLantern(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cx = w * 0.50f
    val sway = sin(t * 1.9f) * 6f
    val lanternTop = Offset(cx + unitH * 0.62f, horizonY - unitH * 1.56f)
    val lanternPos = Offset(lanternTop.x + sway, lanternTop.y + unitH * 0.30f)

    // Soft slanted rain outside the shelter
    val rainC = palette.particle.copy(alpha = if (isAmbientMode) 0.18f else 0.32f)
    for (i in 0 until 20) {
        val rx = ((i * 51.7f - t * 70f) % w + w) % w
        if (rx in (cx - unitH * 1.1f)..(cx + unitH * 1.1f)) continue
        val ry = ((i * 29.9f + t * 250f) % horizonY)
        drawLine(rainC, Offset(rx, ry), Offset(rx - 4f, ry + 14f), 1.05f)
    }

    val kidOutfit = CharacterOutfit(
        coatColor = MorandiPalette.MustardYellow,
        pantsColor = MorandiPalette.NavyBlue,
        hatStyle = HatStyle.HOOD,
        hatColor = MorandiPalette.MustardYellow
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.12f else 0.20f) {
        drawEavesRoof(
            left = cx - unitH * 1.10f,
            right = cx + unitH * 1.10f,
            eaveY = horizonY - unitH * 1.56f,
            groundY = horizonY,
            color = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode)
        )
        drawDetailedLantern(
            hookPos = lanternTop,
            lanternPos = lanternPos,
            sizeUnit = unitH * 0.90f,
            t = t,
            isAmbientMode = isAmbientMode
        )

        drawPerson(
            x = cx - unitH * 0.24f,
            groundY = horizonY,
            unitH = unitH * 0.90f,
            outfit = kidOutfit,
            isAmbientMode = isAmbientMode,
            phase = t * 1.0f,
            facing = 1f,
            pose = PoseMode.CROUCH
        )
        drawCatCurled(
            x = cx + unitH * 0.30f,
            groundY = horizonY,
            unitH = unitH * 0.86f,
            isAmbientMode = isAmbientMode,
            breathPhase = t * 1.5f
        )
    }
}

private fun DrawScope.drawStormCountingKids(
    t: Float,
    horizonY: Float,
    unitH: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean
) {
    val w = size.width
    val cycle = t % 5.0f
    val flash = if (cycle in 0.2f..0.4f) 1f else 0f
    val coverEars = cycle in 0.2f..2.3f

    if (flash > 0f) {
        drawRect(Color.White.copy(alpha = if (isAmbientMode) 0.08f else 0.16f), size = size)
    }

    val kidsOutfits = listOf(
        CharacterOutfit(coatColor = MorandiPalette.SakuraPink, pantsColor = MorandiPalette.CreamWhite, hatStyle = HatStyle.POM_BEANIE, hatColor = MorandiPalette.DustyRose),
        CharacterOutfit(coatColor = MorandiPalette.SkyCyan, pantsColor = MorandiPalette.NavyBlue, hatStyle = HatStyle.HOOD, hatColor = MorandiPalette.SkyCyan),
        CharacterOutfit(coatColor = MorandiPalette.MintGreen, pantsColor = MorandiPalette.CreamWhite, hatStyle = HatStyle.POM_BEANIE, hatColor = MorandiPalette.SageGreen)
    )

    drawWithHorizonReflection(horizonY, reflectionAlpha = if (isAmbientMode) 0.10f else 0.15f) {
        val baseX = w * 0.50f
        drawEavesRoof(
            left = baseX - unitH * 1.55f,
            right = baseX + unitH * 1.55f,
            eaveY = horizonY - unitH * 1.55f,
            groundY = horizonY,
            color = MorandiPalette.adapt(MorandiPalette.CharcoalPants, isAmbientMode),
            highlightColor = if (flash > 0f) Color.White.copy(alpha = 0.65f) else null
        )
        kidsOutfits.forEachIndexed { idx, outfit ->
            val ox = baseX + (idx - 1) * unitH * 0.80f
            drawPerson(
                x = ox,
                groundY = horizonY,
                unitH = unitH * (0.82f + (idx % 2) * 0.08f),
                outfit = outfit,
                isAmbientMode = isAmbientMode && flash == 0f,
                phase = t * 2.2f + idx,
                facing = if (idx == 2) -1f else 1f,
                pose = if (coverEars) PoseMode.CROUCH else PoseMode.STAND,
                armRaise = if (coverEars) 0.8f else 0.25f
            )
        }
    }

    val rainC = palette.particle.copy(alpha = if (isAmbientMode) 0.18f else 0.34f)
    for (i in 0 until 22) {
        val rx = ((i * 53.7f - t * 80f) % w + w) % w
        val ry = ((i * 31.3f + t * 260f) % horizonY)
        drawLine(rainC, Offset(rx, ry), Offset(rx - 4f, ry + 13f), 1.0f)
    }
}

private fun DrawScope.drawWindStreaks(
    t: Float,
    horizonY: Float,
    w: Float,
    palette: WeatherStagePalette,
    isAmbientMode: Boolean,
    count: Int
) {
    val a = if (isAmbientMode) 0.12f else 0.26f
    for (i in 0 until count) {
        val y = horizonY - (size.height * (0.12f + (i % 6) * 0.11f))
        val len = 30f + (i % 4) * 20f
        val x = ((i * 89f + t * (190f + (i % 3) * 65f)) % (w + len * 2f)) - len
        drawLine(
            color = palette.particle.copy(alpha = a),
            start = Offset(x, y),
            end = Offset(x + len, y + sin(t * 2.2f + i) * 3f),
            strokeWidth = 1.25f,
            cap = StrokeCap.Round
        )
    }
}
