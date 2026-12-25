package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 3D world-space point (x = left/right, y = vertical height above ground, z = depth toward viewer).
 */
internal data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 0f)
    }
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )
}

/**
 * True 60° elevated aerial/bird's-eye oblique perspective camera.
 * - cos(60°) = 0.50 compresses ground depth Z into screen Y.
 * - sin(60°) = 0.866 projects vertical height Y upward onto screen Y.
 * - Gentle diorama perspective shrinks farther depths (-z) so courts, turf stripes,
 *   boxing rings, and racing circuits convey clear aerial spatial depth.
 */
internal class AerialCamera60(
    private val originX: Float,
    private val originY: Float,
    private val unitScale: Float,
    private val perspectiveStrength: Float = 0.0020f
) {
    companion object {
        const val COS_60 = 0.5f
        const val SIN_60 = 0.8660254f
    }

    fun scaleAt(worldZ: Float): Float {
        // Negative Z is farther away from camera; positive Z is closer.
        val denom = (1f - worldZ * perspectiveStrength).coerceIn(0.68f, 1.38f)
        return (1f / denom).coerceIn(0.72f, 1.32f)
    }

    fun project(worldX: Float, worldY: Float, worldZ: Float): Offset {
        val s = scaleAt(worldZ) * unitScale
        val sx = originX + worldX * s
        val sy = originY + worldZ * COS_60 * s - worldY * SIN_60 * s
        return Offset(sx, sy)
    }

    fun project(p: Vec3): Offset = project(p.x, p.y, p.z)

    fun ground(worldX: Float, worldZ: Float): Offset = project(worldX, 0f, worldZ)

    fun pxScale(worldZ: Float): Float = scaleAt(worldZ) * unitScale

    fun quadPath(p0: Offset, p1: Offset, p2: Offset, p3: Offset): Path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }

    fun drawGroundQuad(
        scope: DrawScope,
        x0: Float, z0: Float,
        x1: Float, z1: Float,
        x2: Float, z2: Float,
        x3: Float, z3: Float,
        color: Color
    ) {
        scope.drawPath(
            quadPath(ground(x0, z0), ground(x1, z1), ground(x2, z2), ground(x3, z3)),
            color = color
        )
    }

    fun drawGroundLine(
        scope: DrawScope,
        x0: Float, z0: Float,
        x1: Float, z1: Float,
        color: Color,
        strokeWidth: Float = 1.6f
    ) {
        scope.drawLine(
            color = color,
            start = ground(x0, z0),
            end = ground(x1, z1),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }

    fun drawGroundEllipse(
        scope: DrawScope,
        cx: Float,
        cz: Float,
        rxWorld: Float,
        rzWorld: Float,
        color: Color,
        strokeWidth: Float? = null,
        segments: Int = 28
    ) {
        val path = Path()
        for (i in 0..segments) {
            val a = (i.toFloat() / segments) * 2f * PI.toFloat()
            val p = ground(cx + cos(a) * rxWorld, cz + sin(a) * rzWorld)
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        path.close()
        if (strokeWidth == null) {
            scope.drawPath(path, color = color)
        } else {
            scope.drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
    }

    fun drawGroundArc(
        scope: DrawScope,
        cx: Float,
        cz: Float,
        rxWorld: Float,
        rzWorld: Float,
        startRad: Float,
        endRad: Float,
        color: Color,
        strokeWidth: Float = 1.6f,
        segments: Int = 24
    ) {
        val path = Path()
        for (i in 0..segments) {
            val a = startRad + (endRad - startRad) * (i.toFloat() / segments)
            val p = ground(cx + cos(a) * rxWorld, cz + sin(a) * rzWorld)
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        scope.drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}

/**
 * Smooth biological easing curves to eliminate robotic linear motion.
 */
internal fun smoothStep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

internal fun easeOutCubic(t: Float): Float {
    val x = 1f - t.coerceIn(0f, 1f)
    return 1f - x * x * x
}

internal fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
}

internal fun dampedOscillation(elapsed: Float, freqHz: Float, decay: Float): Float {
    if (elapsed <= 0f) return 0f
    return sin(elapsed * freqHz * 2f * PI.toFloat()) * exp(-decay * elapsed)
}

/**
 * Analytical 2-bone inverse kinematics in 2D screen space for natural bent knees/elbows.
 * [bendSide] chooses +1 or -1 perpendicular hinge direction.
 */
internal fun solve2BoneIK(
    root: Offset,
    target: Offset,
    len1: Float,
    len2: Float,
    bendSide: Float
): Offset {
    val dx = target.x - root.x
    val dy = target.y - root.y
    val distRaw = sqrt(dx * dx + dy * dy)
    val maxReach = (len1 + len2) * 0.992f
    val minReach = abs(len1 - len2) + 0.001f
    val dist = distRaw.coerceIn(minReach, maxReach)

    val baseAngle = atan2(dy, dx)
    val cosAngle = ((len1 * len1 + dist * dist - len2 * len2) / (2f * len1 * dist)).coerceIn(-1f, 1f)
    val bendAngle = kotlin.math.acos(cosAngle)
    val angle = baseAngle + bendSide * bendAngle
    return Offset(root.x + cos(angle) * len1, root.y + sin(angle) * len1)
}

/**
 * Deterministic 3D basketball ballistic trajectory solver with exact hand-to-hoop launch velocity
 * and post-swish bounce using real coefficient of restitution (COR = 0.72).
 */
internal data class BallPhysicsState(
    val pos: Vec3,
    val spinRad: Float,
    val bounced: Boolean
)

internal object BasketballPhysics {
    const val GRAVITY = 280f // world units/s² scaled for aerial court feel
    const val COR = 0.72f

    fun solveJumpShot(
        elapsed: Float,
        flightDuration: Float,
        start: Vec3,
        hoop: Vec3,
        ballRadius: Float
    ): BallPhysicsState {
        val g = GRAVITY
        val vx = (hoop.x - start.x) / flightDuration
        val vz = (hoop.z - start.z) / flightDuration
        val vy0 = (hoop.y - start.y + 0.5f * g * flightDuration * flightDuration) / flightDuration

        return if (elapsed <= flightDuration) {
            val t = elapsed.coerceAtLeast(0f)
            val pos = Vec3(
                start.x + vx * t,
                start.y + vy0 * t - 0.5f * g * t * t,
                start.z + vz * t
            )
            // Backspin ~ 3.2 rev/s
            BallPhysicsState(pos, spinRad = -t * 14f, bounced = false)
        } else {
            val bt = elapsed - flightDuration
            val vDrop0 = -(vy0 - g * flightDuration) * 0.28f // nylon net absorbs energy
            val yFree = hoop.y + vDrop0 * bt - 0.5f * g * bt * bt
            val tFloor = (vDrop0 + sqrt(maxOf(0f, vDrop0 * vDrop0 + 2f * g * (hoop.y - ballRadius)))) / g
            val pos = if (bt <= tFloor) {
                Vec3(
                    hoop.x + vx * 0.08f * bt,
                    maxOf(ballRadius, yFree),
                    hoop.z + vz * 0.08f * bt
                )
            } else {
                // First & second damped elastic bounces on hardwood
                var rem = bt - tFloor
                var impactVy = sqrt(maxOf(1f, vDrop0 * vDrop0 + 2f * g * (hoop.y - ballRadius))) * COR
                var yBounce = ballRadius
                var bounced = true
                repeat(3) {
                    val bounceDur = 2f * impactVy / g
                    if (rem <= bounceDur) {
                        yBounce = ballRadius + impactVy * rem - 0.5f * g * rem * rem
                        return@repeat
                    }
                    rem -= bounceDur
                    impactVy *= COR
                    bounced = true
                }
                Vec3(
                    hoop.x + vx * 0.08f * bt,
                    maxOf(ballRadius, yBounce),
                    hoop.z + vz * 0.08f * bt
                )
            }
            BallPhysicsState(pos, spinRad = -flightDuration * 14f - bt * 5f, bounced = bt > tFloor)
        }
    }

    /**
     * Dribble height shaped by real gravity parabola between sharp floor impacts.
     */
    fun dribbleHeight(phase01: Float, maxH: Float): Float {
        val u = (phase01 % 1f + 1f) % 1f
        // Symmetrical ballistic bounce y = 4 * h * u * (1 - u), flattened near hand catch
        return (4f * maxH * u * (1f - u)).coerceAtLeast(0f)
    }
}

/**
 * Deterministic 3D soccer trajectory with real Magnus force (a_magnus = k * (ω × v)),
 * air drag, and gravity integrated with a fixed micro-timestep.
 */
internal object SoccerPhysics {
    private const val GRAVITY = 210f
    private const val AIR_DRAG = 0.14f
    private const val MAGNUS_COEFF = 0.048f

    fun simulateMagnusCurve(
        start: Vec3,
        initialVelocity: Vec3,
        spinVec: Vec3,
        totalDuration: Float,
        steps: Int = 90
    ): List<Vec3> {
        val dt = totalDuration / steps
        val points = ArrayList<Vec3>(steps + 1)
        var pos = start
        var vel = initialVelocity
        points.add(pos)
        for (i in 0 until steps) {
            val speed = vel.length()
            val aDrag = vel * (-AIR_DRAG * speed * 0.008f)
            val aMagnus = spinVec.cross(vel) * MAGNUS_COEFF
            val aTotal = Vec3(aDrag.x + aMagnus.x, aDrag.y + aMagnus.y - GRAVITY, aDrag.z + aMagnus.z)
            vel += aTotal * dt
            pos += vel * dt
            if (pos.y < 6f) {
                pos = Vec3(pos.x, 6f, pos.z)
                vel = Vec3(vel.x * 0.88f, abs(vel.y) * 0.56f, vel.z * 0.88f)
            }
            points.add(pos)
        }
        return points
    }

    fun samplePath(points: List<Vec3>, u01: Float): Vec3 {
        if (points.isEmpty()) return Vec3(0f, 0f, 0f)
        val u = u01.coerceIn(0f, 1f) * (points.size - 1)
        val i0 = u.toInt().coerceIn(0, points.size - 1)
        val i1 = (i0 + 1).coerceIn(0, points.size - 1)
        val f = u - i0
        return points[i0] + (points[i1] - points[i0]) * f
    }

    /**
     * Exponential rolling friction model: v(t) = v0 * exp(-mu * t), distance = s(t), spin = s / r.
     */
    fun rollingDisplacement(t: Float, v0: Float, mu: Float): Float {
        if (t <= 0f) return 0f
        return (v0 / mu) * (1f - exp(-mu * t))
    }
}

/**
 * Curvature-aware bicycle racing model along a smooth 3D aerial cubic Bézier racing line.
 * Computes exact tangent heading, path curvature κ, lateral acceleration v²κ, and slip drift angle.
 */
internal data class RaceCarKinematics(
    val pos: Vec3,
    val headingRad: Float,      // direction car nose points (includes slip angle)
    val velocityDirRad: Float,  // direction center of mass travels
    val slipAngleRad: Float,    // rear oversteer slip angle
    val steerAngleRad: Float,   // front wheel steering lock
    val curvature: Float,
    val bodyRollDeg: Float
)

internal object RacingPhysics {
    fun evalCubic(p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3, u: Float): Vec3 {
        val m = 1f - u
        return p0 * (m * m * m) + p1 * (3f * m * m * u) + p2 * (3f * m * u * u) + p3 * (u * u * u)
    }

    fun evalDerivative(p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3, u: Float): Vec3 {
        val m = 1f - u
        return (p1 - p0) * (3f * m * m) + (p2 - p1) * (6f * m * u) + (p3 - p2) * (3f * u * u)
    }

    fun evalSecondDerivative(p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3, u: Float): Vec3 {
        val m = 1f - u
        return (p2 - p1 * 2f + p0) * (6f * m) + (p3 - p2 * 2f + p1) * (6f * u)
    }

    fun solveAlongCurve(
        p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3,
        u: Float,
        driftGain: Float = 1.0f
    ): RaceCarKinematics {
        val clampedU = u.coerceIn(0f, 1f)
        val pos = evalCubic(p0, p1, p2, p3, clampedU)
        val d1 = evalDerivative(p0, p1, p2, p3, clampedU)
        val d2 = evalSecondDerivative(p0, p1, p2, p3, clampedU)

        val velDir = atan2(d1.z, d1.x)
        val speedSq = maxOf(1f, d1.x * d1.x + d1.z * d1.z)
        val cross2D = d1.x * d2.z - d1.z * d2.x
        val curvature = cross2D / (speedSq.pow(1.5f))

        // Oversteer slip angle proportional to lateral acceleration (signed by turn direction)
        val rawSlip = (curvature * 48f * driftGain).coerceIn(-0.24f, 0.24f)
        val steer = (curvature * 42f).coerceIn(-0.36f, 0.36f)
        val rollDeg = (curvature * 220f).coerceIn(-8f, 8f)

        return RaceCarKinematics(
            pos = pos,
            headingRad = velDir + rawSlip,
            velocityDirRad = velDir,
            slipAngleRad = rawSlip,
            steerAngleRad = steer,
            curvature = curvature,
            bodyRollDeg = rollDeg
        )
    }
}
