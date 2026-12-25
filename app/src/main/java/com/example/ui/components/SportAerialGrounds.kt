package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.model.SportPalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 60° aerial textured hardwood basketball court with plank grain, painted key & 3-point arc.
 */
internal fun DrawScope.drawBasketballCourtAerial(
    cam: AerialCamera60,
    isAmbient: Boolean,
    showHoopSide: Boolean
) {
    val woodBase = SportPalette.adapt(SportPalette.WoodBase, isAmbient, if (isAmbient) 0.34f else 0.52f)
    val woodGrain = SportPalette.adapt(SportPalette.WoodGrain, isAmbient, if (isAmbient) 0.38f else 0.58f)
    val paintC = SportPalette.adapt(SportPalette.CourtPaint, isAmbient, if (isAmbient) 0.22f else 0.38f)
    val lineC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, if (isAmbient) 0.20f else 0.36f)

    // Softly feathered full-width hardwood floor slab
    cam.drawGroundQuad(this, -260f, -95f, 260f, -95f, 260f, 115f, -260f, 115f, woodBase)

    // Perspective hardwood plank strips running horizontally along court X
    var pz = -85f
    while (pz <= 105f) {
        cam.drawGroundLine(this, -255f, pz, 255f, pz, woodGrain.copy(alpha = woodGrain.alpha * 0.65f), 0.9f)
        // Staggered plank butt seams
        val stagger = ((pz * 1.7f).toInt() % 3) * 28f
        var px = -210f + stagger
        while (px < 220f) {
            cam.drawGroundLine(this, px, pz, px, pz + 16f, woodGrain.copy(alpha = woodGrain.alpha * 0.40f), 0.7f)
            px += 86f
        }
        pz += 16f
    }

    if (showHoopSide) {
        // Painted key lane & free throw circle on right side
        cam.drawGroundQuad(this, 62f, -34f, 165f, -34f, 165f, 34f, 62f, 34f, paintC.copy(alpha = paintC.alpha * 0.7f))
        cam.drawGroundLine(this, 62f, -34f, 165f, -34f, lineC, 1.5f)
        cam.drawGroundLine(this, 62f, 34f, 165f, 34f, lineC, 1.5f)
        cam.drawGroundLine(this, 62f, -34f, 62f, 34f, lineC, 1.5f)
        cam.drawGroundLine(this, 165f, -88f, 165f, 88f, lineC, 1.6f)
        cam.drawGroundEllipse(this, 62f, 0f, 28f, 28f, lineC, strokeWidth = 1.4f)
        // 3-point arc sweeping around right basket
        cam.drawGroundArc(this, 146f, 0f, 118f, 92f, (PI * 0.56f).toFloat(), (PI * 1.44f).toFloat(), lineC, 1.6f)
    } else {
        // Half-court center circle & crossing line for crossover scene
        cam.drawGroundLine(this, 0f, -95f, 0f, 115f, lineC, 1.5f)
        cam.drawGroundEllipse(this, 0f, 0f, 44f, 44f, paintC.copy(alpha = paintC.alpha * 0.45f))
        cam.drawGroundEllipse(this, 0f, 0f, 44f, 44f, lineC, strokeWidth = 1.6f)
        cam.drawGroundEllipse(this, 0f, 0f, 15f, 15f, lineC, strokeWidth = 1.2f)
    }

    // Soft top fade so the court melts organically into the clock backdrop
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A121C).copy(alpha = if (isAmbient) 0.55f else 0.36f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.34f
        ),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height * 0.34f)
    )
}

/**
 * 60° aerial mowed soccer pitch with alternating grass bands, chalk lines, turf blade texture,
 * and optional far goal frame with elastic 3D mesh net.
 */
internal fun DrawScope.drawSoccerPitchAerial(
    cam: AerialCamera60,
    isAmbient: Boolean,
    showGoal: Boolean,
    netWave: Float = 0f
) {
    val darkTurf = SportPalette.adapt(SportPalette.TurfDark, isAmbient, if (isAmbient) 0.42f else 0.64f)
    val lightTurf = SportPalette.adapt(SportPalette.TurfLight, isAmbient, if (isAmbient) 0.42f else 0.64f)
    val chalk = SportPalette.adapt(SportPalette.OatWhite, isAmbient, if (isAmbient) 0.22f else 0.40f)
    val bladeC = SportPalette.adapt(SportPalette.TurfGreen, isAmbient, if (isAmbient) 0.14f else 0.24f)

    // Alternating mowed vertical grass bands
    val stripeW = 46f
    for (i in -6..5) {
        val x0 = i * stripeW
        val x1 = x0 + stripeW
        cam.drawGroundQuad(this, x0, -100f, x1, -100f, x1, 118f, x0, 118f, if (i % 2 == 0) darkTurf else lightTurf)
    }

    // Subtle procedural grass blade flecks
    for (i in 0..38) {
        val gx = ((i * 73 % 440) - 220).toFloat()
        val gz = ((i * 41 % 165) - 70).toFloat()
        val p = cam.ground(gx, gz)
        drawLine(bladeC, p, Offset(p.x + 2.5f, p.y - 2.2f), 1.0f, StrokeCap.Round)
    }

    if (showGoal) {
        // Penalty box + arc on right side
        cam.drawGroundLine(this, 165f, -95f, 165f, 112f, chalk, 1.7f)
        cam.drawGroundLine(this, 78f, -68f, 165f, -68f, chalk, 1.5f)
        cam.drawGroundLine(this, 78f, 68f, 165f, 68f, chalk, 1.5f)
        cam.drawGroundLine(this, 78f, -68f, 78f, 68f, chalk, 1.5f)
        cam.drawGroundArc(this, 78f, 0f, 34f, 34f, (PI * 0.56f).toFloat(), (PI * 1.44f).toFloat(), chalk, 1.4f)
        // Small free-kick chalk spray arc
        cam.drawGroundEllipse(this, -108f, 22f, 8f, 8f, chalk.copy(alpha = chalk.alpha * 0.65f), strokeWidth = 1.3f)
        // Elevated 3D goal frame & rippling mesh net
        val goalZ0 = -44f
        val goalZ1 = 44f
        val goalH = 44f
        val goalX = 165f
        val backX = 188f
        val netC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.34f)
        val postC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.80f)

        // Back net verticals
        for (i in 0..6) {
            val f = i / 6f
            val gz = goalZ0 + (goalZ1 - goalZ0) * f
            val billow = sin(f * PI.toFloat()) * netWave * 9f
            val top = cam.project(backX + billow, goalH * 0.92f, gz)
            val bot = cam.ground(backX + billow * 0.5f, gz)
            val frontTop = cam.project(goalX, goalH, gz)
            drawLine(netC, frontTop, top, 0.9f)
            drawLine(netC, top, bot, 0.9f)
        }
        // Horizontal net cords
        for (h in 1..3) {
            val gy = goalH * (h / 4f)
            val p0 = cam.project(backX + netWave * 5f, gy, goalZ0)
            val p1 = cam.project(backX + netWave * 7f, gy, 0f)
            val p2 = cam.project(backX + netWave * 5f, gy, goalZ1)
            val path = Path().apply {
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(path, netC, style = Stroke(0.85f))
        }
        // Goal posts & crossbar
        val postNearBot = cam.ground(goalX, goalZ1)
        val postNearTop = cam.project(goalX, goalH, goalZ1)
        val postFarBot = cam.ground(goalX, goalZ0)
        val postFarTop = cam.project(goalX, goalH, goalZ0)
        drawLine(postC, postFarBot, postFarTop, 3.0f, StrokeCap.Round)
        drawLine(postC, postNearBot, postNearTop, 3.4f, StrokeCap.Round)
        drawLine(postC, postFarTop, postNearTop, 3.0f, StrokeCap.Round)
    } else {
        // Center circle & midfield chalk stripe
        cam.drawGroundLine(this, 0f, -100f, 0f, 118f, chalk, 1.6f)
        cam.drawGroundEllipse(this, 0f, 0f, 48f, 48f, chalk, strokeWidth = 1.6f)
        cam.drawGroundEllipse(this, 0f, 0f, 3.5f, 3.5f, chalk)
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A121C).copy(alpha = if (isAmbient) 0.52f else 0.32f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.32f
        ),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height * 0.32f)
    )
}

/**
 * 60° aerial woven-canvas boxing ring split into base/far-ropes and foreground near-ropes
 * so boxers visibly stand inside the 3D ring!
 */
internal fun DrawScope.drawBoxingRingAerialBase(
    cam: AerialCamera60,
    isAmbient: Boolean,
    showLadder: Boolean = false
) {
    val matC = SportPalette.adapt(SportPalette.CanvasMat, isAmbient, if (isAmbient) 0.45f else 0.70f)
    val weaveC = SportPalette.adapt(SportPalette.CanvasWeave, isAmbient, 0.36f)
    val lineC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.22f)
    val ropeC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.36f)
    val coralPad = SportPalette.adapt(SportPalette.CoralPink, isAmbient, 0.85f)
    val bluePad = SportPalette.adapt(SportPalette.HazeBlue, isAmbient, 0.85f)

    // Apron skirt
    cam.drawGroundQuad(this, -145f, -72f, 145f, -72f, 145f, 78f, -145f, 78f, matC)
    // Woven canvas cross-hatch texture
    var wz = -64f
    while (wz <= 70f) {
        cam.drawGroundLine(this, -142f, wz, 142f, wz, weaveC, 0.8f)
        wz += 11f
    }
    var wx = -132f
    while (wx <= 132f) {
        cam.drawGroundLine(this, wx, -70f, wx, 76f, weaveC.copy(alpha = weaveC.alpha * 0.7f), 0.7f)
        wx += 16f
    }
    // Center ring circle & inner chalk border
    cam.drawGroundEllipse(this, 0f, 3f, 38f, 38f, lineC, strokeWidth = 1.4f)
    cam.drawGroundLine(this, -125f, -58f, 125f, -58f, lineC, 1.2f)
    cam.drawGroundLine(this, -125f, 64f, 125f, 64f, lineC, 1.2f)

    if (showLadder) {
        val barC = SportPalette.adapt(SportPalette.WarmApricot, isAmbient, 0.56f)
        cam.drawGroundLine(this, -108f, -12f, 108f, -12f, barC, 1.5f)
        cam.drawGroundLine(this, -108f, 20f, 108f, 20f, barC, 1.5f)
        for (i in -4..4) {
            val rx = i * 24f
            cam.drawGroundLine(this, rx, -12f, rx, 20f, barC, 2.0f)
        }
    }

    // Far corner posts + far ropes (behind boxers)
    val postH = 38f
    val fl = cam.ground(-138f, -66f)
    val flT = cam.project(-138f, postH, -66f)
    val fr = cam.ground(138f, -66f)
    val frT = cam.project(138f, postH, -66f)
    drawLine(coralPad, fl, flT, 5.5f, StrokeCap.Round)
    drawLine(bluePad, fr, frT, 5.5f, StrokeCap.Round)
    for (r in 1..3) {
        val ry = postH * (0.28f + r * 0.22f)
        drawLine(
            color = if (r == 2) coralPad.copy(alpha = 0.55f) else ropeC,
            start = cam.project(-138f, ry, -66f),
            end = cam.project(138f, ry, -66f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawBoxingRingAerialNearRopes(
    cam: AerialCamera60,
    isAmbient: Boolean
) {
    val postH = 38f
    val ropeC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.26f)
    val coralPad = SportPalette.adapt(SportPalette.CoralPink, isAmbient, 0.72f)
    val bluePad = SportPalette.adapt(SportPalette.HazeBlue, isAmbient, 0.72f)
    val nl = cam.ground(-138f, 70f)
    val nlT = cam.project(-138f, postH, 70f)
    val nr = cam.ground(138f, 70f)
    val nrT = cam.project(138f, postH, 70f)

    // Side ropes converging toward near posts
    for (r in 1..3) {
        val ry = postH * (0.28f + r * 0.22f)
        drawLine(ropeC, cam.project(-138f, ry, -66f), cam.project(-138f, ry, 70f), 1.4f, StrokeCap.Round)
        drawLine(ropeC, cam.project(138f, ry, -66f), cam.project(138f, ry, 70f), 1.4f, StrokeCap.Round)
        // Front lowest-opacity rope framing near edge
        drawLine(ropeC.copy(alpha = ropeC.alpha * 0.72f), cam.project(-138f, ry, 70f), cam.project(138f, ry, 70f), 1.3f, StrokeCap.Round)
    }
    drawLine(bluePad, nl, nlT, 5.2f, StrokeCap.Round)
    drawLine(coralPad, nr, nrT, 5.2f, StrokeCap.Round)
}

/**
 * 60° aerial sweeping curved racing circuit with textured asphalt grain, dark rubber racing groove,
 * perspective checkered apex kerbs, and optional checkered finish line.
 */
internal fun DrawScope.drawRacingCircuitAerial(
    cam: AerialCamera60,
    p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3,
    halfTrackWidth: Float,
    isAmbient: Boolean,
    showFinishLine: Boolean,
    grainScroll: Float
) {
    val asphalt = SportPalette.adapt(SportPalette.AsphaltDark, isAmbient, if (isAmbient) 0.56f else 0.80f)
    val grainC = SportPalette.adapt(SportPalette.AsphaltGrain, isAmbient, 0.45f)
    val grooveC = SportPalette.adapt(SportPalette.RacingGroove, isAmbient, 0.55f)
    val whiteKerb = SportPalette.adapt(SportPalette.CheckerWhite, isAmbient, 0.72f)
    val blackKerb = SportPalette.adapt(SportPalette.CheckerBlack, isAmbient, 0.78f)
    val kerbAccent = SportPalette.adapt(SportPalette.CoralPink, isAmbient, 0.65f)

    val segments = 34
    val centers = Array(segments + 1) { i -> RacingPhysics.evalCubic(p0, p1, p2, p3, i.toFloat() / segments) }
    val normals = Array(segments + 1) { i ->
        val d = RacingPhysics.evalDerivative(p0, p1, p2, p3, i.toFloat() / segments)
        val len = maxOf(1f, sqrt(d.x * d.x + d.z * d.z))
        Vec3(-d.z / len, 0f, d.x / len)
    }

    // Main asphalt deck + side checkered kerbs
    for (i in 0 until segments) {
        val c0 = centers[i]
        val c1 = centers[i + 1]
        val n0 = normals[i]
        val n1 = normals[i + 1]

        // Asphalt surface strip
        cam.drawGroundQuad(
            this,
            c0.x - n0.x * halfTrackWidth, c0.z - n0.z * halfTrackWidth,
            c1.x - n1.x * halfTrackWidth, c1.z - n1.z * halfTrackWidth,
            c1.x + n1.x * halfTrackWidth, c1.z + n1.z * halfTrackWidth,
            c0.x + n0.x * halfTrackWidth, c0.z + n0.z * halfTrackWidth,
            asphalt
        )

        // Checkered apex kerb stones along both borders
        val kw = 9.5f
        val isWhite = i % 2 == 0
        val kCol = if (isWhite) whiteKerb else if (showFinishLine) blackKerb else kerbAccent
        // Outer kerb
        cam.drawGroundQuad(
            this,
            c0.x + n0.x * halfTrackWidth, c0.z + n0.z * halfTrackWidth,
            c1.x + n1.x * halfTrackWidth, c1.z + n1.z * halfTrackWidth,
            c1.x + n1.x * (halfTrackWidth + kw), c1.z + n1.z * (halfTrackWidth + kw),
            c0.x + n0.x * (halfTrackWidth + kw), c0.z + n0.z * (halfTrackWidth + kw),
            kCol
        )
        // Inner kerb
        cam.drawGroundQuad(
            this,
            c0.x - n0.x * (halfTrackWidth + kw), c0.z - n0.z * (halfTrackWidth + kw),
            c1.x - n1.x * (halfTrackWidth + kw), c1.z - n1.z * (halfTrackWidth + kw),
            c1.x - n1.x * halfTrackWidth, c1.z - n1.z * halfTrackWidth,
            c0.x - n0.x * halfTrackWidth, c0.z - n0.z * halfTrackWidth,
            if (isWhite) whiteKerb else blackKerb
        )

        // Dark rubberized racing groove along ideal center line
        cam.drawGroundLine(
            this,
            c0.x, c0.z,
            c1.x, c1.z,
            grooveC,
            strokeWidth = halfTrackWidth * 0.48f * cam.pxScale((c0.z + c1.z) * 0.5f)
        )
    }

    // Subtle procedural asphalt grain flecks
    for (g in 0..32) {
        val u = ((g * 0.031f + grainScroll * 0.01f) % 1f + 1f) % 1f
        val pt = RacingPhysics.evalCubic(p0, p1, p2, p3, u)
        val n = normals[(u * segments).toInt().coerceIn(0, segments)]
        val lat = (((g * 37) % 100) / 50f - 1f) * (halfTrackWidth * 0.85f)
        val sp = cam.ground(pt.x + n.x * lat, pt.z + n.z * lat)
        drawCircle(grainC, 1.0f, sp)
    }

    // Subtle dashed center guideline
    val dashC = SportPalette.adapt(SportPalette.OatWhite, isAmbient, 0.22f)
    for (i in 0 until segments step 2) {
        cam.drawGroundLine(this, centers[i].x, centers[i].z, centers[i + 1].x, centers[i + 1].z, dashC, 1.3f)
    }

    // Checkered finish line across the track for Racing B
    if (showFinishLine) {
        val fu = 0.68f
        val fc = RacingPhysics.evalCubic(p0, p1, p2, p3, fu)
        val fd = RacingPhysics.evalDerivative(p0, p1, p2, p3, fu)
        val flen = maxOf(1f, sqrt(fd.x * fd.x + fd.z * fd.z))
        val tx = fd.x / flen
        val tz = fd.z / flen
        val nx = -tz
        val nz = tx
        val rows = 2
        val cols = 10
        val cellW = (halfTrackWidth * 2f) / cols
        val cellL = 7f
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val lat0 = -halfTrackWidth + c * cellW
                val lat1 = lat0 + cellW
                val lon0 = (r - 1) * cellL
                val lon1 = r * cellL
                cam.drawGroundQuad(
                    this,
                    fc.x + nx * lat0 + tx * lon0, fc.z + nz * lat0 + tz * lon0,
                    fc.x + nx * lat1 + tx * lon0, fc.z + nz * lat1 + tz * lon0,
                    fc.x + nx * lat1 + tx * lon1, fc.z + nz * lat1 + tz * lon1,
                    fc.x + nx * lat0 + tx * lon1, fc.z + nz * lat0 + tz * lon1,
                    if ((r + c) % 2 == 0) whiteKerb else blackKerb
                )
            }
        }
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A121C).copy(alpha = if (isAmbient) 0.50f else 0.30f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.28f
        ),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height * 0.28f)
    )
}

/**
 * 60° aerial top-down-oblique streamlined race car with:
 * - True slip-angle heading rotation vs velocity vector
 * - Steerable front wheels turning into corner curvature
 * - Glossy sculpted fuselage with air intake, sidepods, rear wing, & helmeted driver
 * - Soft contact shadow + chassis body roll highlight
 */
internal fun DrawScope.drawAerialRaceCar60(
    cam: AerialCamera60,
    kin: RaceCarKinematics,
    bodyColor: Color,
    accentColor: Color,
    helmetColor: Color,
    isAmbient: Boolean
) {
    val s = cam.pxScale(kin.pos.z)
    val cosH = cos(kin.headingRad)
    val sinH = sin(kin.headingRad)
    val nx = -sinH
    val nz = cosH
    val carL = 56f
    val carW = 24f

    fun carPt(lon: Float, lat: Float, h: Float = 0f): Offset =
        cam.project(kin.pos.x + cosH * lon + nx * lat, h, kin.pos.z + sinH * lon + nz * lat)

    // Soft grounded shadow directly under chassis
    val shadowCenter = cam.ground(kin.pos.x + 2f, kin.pos.z + 3f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = if (isAmbient) 0.24f else 0.36f), Color.Transparent),
            center = shadowCenter,
            radius = carL * 0.68f * s
        ),
        topLeft = Offset(shadowCenter.x - carL * 0.62f * s, shadowCenter.y - carW * 0.52f * s),
        size = Size(carL * 1.24f * s, carW * 1.04f * s)
    )

    val bC = SportPalette.adapt(bodyColor, isAmbient)
    val aC = SportPalette.adapt(accentColor, isAmbient)
    val tyreC = SportPalette.adapt(SportPalette.CheckerBlack, isAmbient)
    val shadeC = SportPalette.adapt(SportPalette.FabricShade, isAmbient, 0.35f)

    // Draw 4 wheels (front pair steers by kin.steerAngleRad!)
    fun drawAerialWheel(lon: Float, lat: Float, steer: Float) {
        val wh = kin.headingRad + steer
        val wc = cos(wh)
        val ws = sin(wh)
        val wnX = -ws
        val wnZ = wc
        val wx = kin.pos.x + cosH * lon + nx * lat
        val wz = kin.pos.z + sinH * lon + nz * lat
        val wl = 8.2f
        val ww = 4.2f
        val p0 = cam.project(wx - wc * wl - wnX * ww, 3f, wz - ws * wl - wnZ * ww)
        val p1 = cam.project(wx + wc * wl - wnX * ww, 3f, wz + ws * wl - wnZ * ww)
        val p2 = cam.project(wx + wc * wl + wnX * ww, 3f, wz + ws * wl + wnZ * ww)
        val p3 = cam.project(wx - wc * wl + wnX * ww, 3f, wz - ws * wl + wnZ * ww)
        drawPath(cam.quadPath(p0, p1, p2, p3), tyreC)
        drawLine(aC.copy(alpha = 0.35f), Offset((p0.x + p3.x) * 0.5f, (p0.y + p3.y) * 0.5f), Offset((p1.x + p2.x) * 0.5f, (p1.y + p2.y) * 0.5f), 1.0f)
    }

    drawAerialWheel(-16f, -carW * 0.62f, 0f)
    drawAerialWheel(-16f, carW * 0.62f, 0f)
    drawAerialWheel(17f, -carW * 0.58f, kin.steerAngleRad)
    drawAerialWheel(17f, carW * 0.58f, kin.steerAngleRad)

    // Rear aerodynamic wing
    val wingPath = cam.quadPath(
        carPt(-carL * 0.52f, -carW * 0.66f, 11f),
        carPt(-carL * 0.38f, -carW * 0.66f, 11f),
        carPt(-carL * 0.38f, carW * 0.66f, 11f),
        carPt(-carL * 0.52f, carW * 0.66f, 11f)
    )
    drawPath(wingPath, shadeC.copy(alpha = 0.92f))
    drawPath(wingPath, aC.copy(alpha = 0.55f), style = Stroke(1.1f))

    // Sculpted sidepod hull + rounded nose cone
    val hullPath = Path().apply {
        val rearL = carPt(-carL * 0.42f, -carW * 0.42f, 6.5f)
        val sideL = carPt(2f, -carW * 0.56f, 6.5f)
        val noseTip = carPt(carL * 0.56f, 0f, 5.5f)
        val sideR = carPt(2f, carW * 0.56f, 6.5f)
        val rearR = carPt(-carL * 0.42f, carW * 0.42f, 6.5f)
        moveTo(rearL.x, rearL.y)
        quadraticTo(sideL.x, sideL.y, noseTip.x, noseTip.y)
        quadraticTo(sideR.x, sideR.y, rearR.x, rearR.y)
        close()
    }
    drawPath(hullPath, bC)
    // Glossy bodywork highlight shifting with body roll
    drawLine(
        color = Color.White.copy(alpha = if (isAmbient) 0.14f else 0.34f),
        start = carPt(-16f, -carW * 0.16f + kin.bodyRollDeg * 0.35f, 8f),
        end = carPt(24f, -carW * 0.08f + kin.bodyRollDeg * 0.25f, 7f),
        strokeWidth = 2.6f * s,
        cap = StrokeCap.Round
    )
    // Center racing stripe
    drawLine(
        aC.copy(alpha = 0.85f),
        carPt(-24f, 0f, 8.2f),
        carPt(carL * 0.50f, 0f, 6.2f),
        strokeWidth = 3.0f * s,
        cap = StrokeCap.Round
    )

    // Front wing spoiler
    val fwPath = cam.quadPath(
        carPt(carL * 0.42f, -carW * 0.60f, 3.5f),
        carPt(carL * 0.54f, -carW * 0.56f, 3.5f),
        carPt(carL * 0.54f, carW * 0.56f, 3.5f),
        carPt(carL * 0.42f, carW * 0.60f, 3.5f)
    )
    drawPath(fwPath, aC.copy(alpha = 0.82f))

    // Cockpit recess & driver helmet
    val cockpit = carPt(-3f, 0f, 9f)
    drawCircle(shadeC.copy(alpha = 0.9f), 6.2f * s, cockpit)
    drawStreamlinedHelmet(
        headCenter = carPt(-2f, 0f, 12.2f),
        headR = 4.9f * s,
        shellColor = helmetColor,
        facing = if (cosH >= 0f) 1f else -1f,
        isAmbient = isAmbient
    )
}
