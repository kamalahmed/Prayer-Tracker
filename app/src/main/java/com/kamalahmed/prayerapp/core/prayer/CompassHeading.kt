package com.kamalahmed.prayerapp.core.prayer

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * Orientation-independent compass heading (pure Kotlin, no Android types).
 *
 * Rotation matrices use the SensorManager layout: rows are East, North, Up and columns are the device X, Y, Z axes.
 * Display rotation uses the Surface.ROTATION_* values (0..3).
 */
object CompassHeading {
    /** Device axis that points to the top of the screen as it is drawn. */
    fun screenUp(rotation: Int): FloatArray = when (rotation) {
        1 -> floatArrayOf(1f, 0f, 0f)   // ROTATION_90: device turned counter-clockwise, its right edge is on top
        2 -> floatArrayOf(0f, -1f, 0f)
        3 -> floatArrayOf(-1f, 0f, 0f)
        else -> floatArrayOf(0f, 1f, 0f)
    }

    /** Device axis that points to the right of the screen as it is drawn. */
    fun screenRight(rotation: Int): FloatArray = when (rotation) {
        1 -> floatArrayOf(0f, -1f, 0f)
        2 -> floatArrayOf(-1f, 0f, 0f)
        3 -> floatArrayOf(0f, 1f, 0f)
        else -> floatArrayOf(1f, 0f, 0f)
    }

    /** A device-space axis expressed in world (East, North, Up). */
    fun toWorld(r: FloatArray, v: FloatArray): FloatArray = FloatArray(3) { i ->
        r[i * 3] * v[0] + r[i * 3 + 1] * v[1] + r[i * 3 + 2] * v[2]
    }

    enum class Pose { FLAT, UPRIGHT }

    /** Pose with hysteresis (enter upright above 60° tilt, leave below 45°), for labels only. */
    fun pose(r: FloatArray, previous: Pose = Pose.FLAT): Pose {
        val tilt = Math.toDegrees(kotlin.math.acos(r[8].coerceIn(-1f, 1f).toDouble()))
        return when (previous) {
            Pose.FLAT -> if (tilt > 60) Pose.UPRIGHT else Pose.FLAT
            Pose.UPRIGHT -> if (tilt < 45) Pose.FLAT else Pose.UPRIGHT
        }
    }

    /**
     * Direction the user is facing, degrees clockwise from magnetic north.
     *
     * Flat: the top of the screen points forward. Upright: the back of the phone (−Z, the rear camera) points forward.
     * The two are blended continuously as the phone is tilted up, so there is no mode switch and no jump near vertical.
     */
    fun heading(r: FloatArray, rotation: Int): Float? {
        val up = toWorld(r, screenUp(rotation))
        val back = floatArrayOf(-r[2], -r[5], -r[8])
        val upLevel = hypot(up[0], up[1])
        val backLevel = hypot(back[0], back[1])
        // Only hand over to the back axis while the top of the screen is raised (the normal way a phone is held).
        val wBack = if (up[2] > 0f) smoothstep(0.25f, 0.75f, up[2]) else 0f
        val wUp = 1f - wBack
        var e = 0f; var n = 0f
        if (upLevel > 1e-4f) { e += wUp * up[0] / upLevel; n += wUp * up[1] / upLevel }
        if (backLevel > 1e-4f) { e += wBack * back[0] / backLevel; n += wBack * back[1] / backLevel }
        if (e * e + n * n < 1e-4f) return null
        return norm(Math.toDegrees(atan2(e.toDouble(), n.toDouble())).toFloat())
    }

    private fun smoothstep(a: Float, b: Float, x: Float): Float {
        val t = ((x - a) / (b - a)).coerceIn(0f, 1f); return t * t * (3 - 2 * t)
    }

    /** Approximate accuracy percentage shown under the dial. */
    fun accuracyPercent(q: Quality, headingErrorDeg: Float?): Int = when (q) {
        Quality.INTERFERENCE -> 20
        Quality.CALIBRATE -> 30
        Quality.FAIR -> 60
        Quality.GOOD -> headingErrorDeg?.let { (100 - it * 2).toInt().coerceIn(70, 99) } ?: 90
    }

    fun norm(d: Float): Float { val x = d % 360f; val y = if (x < 0) x + 360f else x; return if (y >= 360f) 0f else y }

    /** Shortest signed difference a − b in (−180, 180]. */
    fun diff(a: Float, b: Float): Float { var d = (a - b) % 360f; if (d > 180f) d -= 360f; if (d <= -180f) d += 360f; return d }

    /** Magnetic field strength in µT. */
    fun fieldStrength(m: FloatArray): Float = sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2])

    enum class Quality { GOOD, FAIR, CALIBRATE, INTERFERENCE }

    /**
     * [magAccuracy] is SensorManager's 0..3 for the magnetometer (null if unknown).
     * [headingErrorDeg] is rotation-vector values[4] in degrees (null if unavailable).
     */
    fun quality(magAccuracy: Int?, headingErrorDeg: Float?, fieldMicroTesla: Float?): Quality = when {
        fieldMicroTesla != null && (fieldMicroTesla < 20f || fieldMicroTesla > 70f) -> Quality.INTERFERENCE
        magAccuracy != null && magAccuracy <= 1 -> Quality.CALIBRATE
        headingErrorDeg != null && headingErrorDeg > 30f -> Quality.CALIBRATE
        magAccuracy == 2 || (headingErrorDeg != null && headingErrorDeg > 15f) -> Quality.FAIR
        else -> Quality.GOOD
    }
}

/**
 * Circular low-pass filter whose response depends on elapsed time and on how far the new reading is:
 * small jitter is damped strongly, a real turn is followed quickly.
 */
class HeadingFilter(private val stillTau: Float = 0.45f, private val turnTau: Float = 0.08f) {
    var value: Float? = null; private set
    /** Unwrapped angle for animations, so crossing north never spins the dial a full turn. */
    var unwrapped: Float = 0f; private set

    fun reset() { value = null; unwrapped = 0f }

    fun update(next: Float, dtSeconds: Float): Float {
        val prev = value
        if (prev == null) { value = CompassHeading.norm(next); unwrapped = value!!; return value!! }
        val d = CompassHeading.diff(next, prev)
        val t = ((abs(d) - 2f) / 18f).coerceIn(0f, 1f)
        val tau = stillTau + (turnTau - stillTau) * t
        val alpha = 1f - exp(-dtSeconds.coerceIn(0f, 0.5f) / tau)
        val step = d * alpha
        unwrapped += step
        value = CompassHeading.norm(prev + step)
        return value!!
    }
}

/** Aligned with hysteresis so the state (and its haptic) does not flicker at the threshold. */
class AlignmentGate(private val enter: Float = 3f, private val exit: Float = 6f) {
    var aligned = false; private set
    /** Returns true only on the transition into alignment. */
    fun update(offBy: Float): Boolean {
        val was = aligned
        aligned = if (was) abs(offBy) <= exit else abs(offBy) <= enter
        return aligned && !was
    }
}

/**
 * Haptic decisions while turning: a light tick every [step] degrees of movement, and one distinct pulse on entering
 * alignment. Ticks are rate-limited so a fast spin does not buzz continuously.
 */
class CompassHaptics(private val step: Float = 10f, private val minGapMs: Long = 80) {
    enum class Cue { NONE, TICK, ALIGNED }
    private val gate = AlignmentGate()
    private var lastTick: Float? = null
    private var lastTickAt = Long.MIN_VALUE / 2
    val aligned get() = gate.aligned

    fun update(heading: Float, qibla: Float, nowMs: Long): Cue {
        val entered = gate.update(CompassHeading.diff(qibla, heading))
        if (entered) { lastTick = heading; lastTickAt = nowMs; return Cue.ALIGNED }
        val prev = lastTick
        if (prev == null) { lastTick = heading; return Cue.NONE }
        if (abs(CompassHeading.diff(heading, prev)) >= step && nowMs - lastTickAt >= minGapMs) {
            lastTick = heading; lastTickAt = nowMs
            return if (gate.aligned) Cue.NONE else Cue.TICK
        }
        return Cue.NONE
    }
}
