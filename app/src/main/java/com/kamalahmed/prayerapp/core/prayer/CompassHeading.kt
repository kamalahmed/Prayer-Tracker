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
        // Only hand over to the back axis while the top of the screen is raised (the normal way a phone is held).
        // The top edge is used alone up to 30° of tilt and the back axis alone from about 72°.
        val wBack = if (up[2] > 0f) smoothstep(0.5f, 0.95f, up[2]) else 0f
        val wUp = 1f - wBack
        // Raw horizontal projections: a short projection is unreliable, so it must not be stretched to full length.
        val e = wUp * up[0] + wBack * back[0]
        val n = wUp * up[1] + wBack * back[1]
        if (e * e + n * n < 1e-4f) return null
        return norm(Math.toDegrees(atan2(e.toDouble(), n.toDouble())).toFloat())
    }

    /** Tilt of the top of the screen above the horizon, in degrees (0 flat, 90 upright). */
    fun pitch(r: FloatArray, rotation: Int): Float =
        Math.toDegrees(kotlin.math.asin(toWorld(r, screenUp(rotation))[2].coerceIn(-1f, 1f).toDouble())).toFloat()

    /** Tilt of the right edge of the screen above the horizon, in degrees. */
    fun roll(r: FloatArray, rotation: Int): Float =
        Math.toDegrees(kotlin.math.asin(toWorld(r, screenRight(rotation))[2].coerceIn(-1f, 1f).toDouble())).toFloat()

    private fun smoothstep(a: Float, b: Float, x: Float): Float {
        val t = ((x - a) / (b - a)).coerceIn(0f, 1f); return t * t * (3 - 2 * t)
    }

    /** Approximate accuracy percentage shown under the dial. Never high while any warning is active. */
    fun accuracyPercent(q: Quality, headingErrorDeg: Float?, fieldMicroTesla: Float? = 45f, driftDeg: Float? = null): Int {
        val base = when (q) {
            Quality.INTERFERENCE -> 20
            Quality.CALIBRATE -> 30
            Quality.FAIR -> 60
            Quality.GOOD -> headingErrorDeg?.let { (100 - it * 2).toInt().coerceIn(70, 95) } ?: 80
        }
        var pct = base
        if (fieldMicroTesla == null) pct = minOf(pct, 60)
        else {
            val margin = minOf(fieldMicroTesla - FIELD_MIN, FIELD_MAX - fieldMicroTesla)
            if (margin < 5f) pct = minOf(pct, 60)
        }
        if (driftDeg != null && abs(driftDeg) > 10f) pct = minOf(pct, (100 - abs(driftDeg) * 2).toInt().coerceIn(20, 80))
        return pct
    }

    const val FIELD_MIN = 25f
    const val FIELD_MAX = 65f

    fun fieldDisturbed(fieldMicroTesla: Float?): Boolean =
        fieldMicroTesla != null && (fieldMicroTesla < FIELD_MIN || fieldMicroTesla > FIELD_MAX)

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
    fun quality(magAccuracy: Int?, headingErrorDeg: Float?, fieldMicroTesla: Float?, drift: Boolean = false): Quality = when {
        fieldDisturbed(fieldMicroTesla) -> Quality.INTERFERENCE
        magAccuracy != null && magAccuracy <= 1 -> Quality.CALIBRATE
        headingErrorDeg != null && headingErrorDeg > 30f -> Quality.CALIBRATE
        drift -> Quality.CALIBRATE
        magAccuracy == 2 || magAccuracy == null || fieldMicroTesla == null || (headingErrorDeg != null && headingErrorDeg > 15f) -> Quality.FAIR
        else -> Quality.GOOD
    }

    /** Only a trustworthy reading may claim that the user faces the Qibla. */
    fun canAlign(q: Quality): Boolean = q == Quality.GOOD || q == Quality.FAIR
}

/**
 * Watches whether the fused rotation vector has drifted away from the direct accelerometer + magnetometer heading.
 * A disagreement must persist while the phone is held fairly still before it counts.
 */
class DriftMonitor(private val limitDeg: Float = 20f, private val holdSeconds: Float = 3f) {
    var offset: Float? = null; private set
    var drifting = false; private set
    private var badFor = 0f
    private var goodFor = 0f
    private var lastFused: Float? = null

    fun reset() { offset = null; drifting = false; badFor = 0f; goodFor = 0f; lastFused = null }

    fun update(fused: Float, magnetic: Float, dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0f, 0.5f)
        val d = CompassHeading.diff(fused, magnetic)
        val prevFused = lastFused
        lastFused = fused
        val rate = if (prevFused == null || dt <= 0f) 0f else abs(CompassHeading.diff(fused, prevFused)) / dt
        // While turning, the slower raw magnetometer lags behind; that lag is not drift.
        if (rate > 30f) return
        val o = offset?.let { it + CompassHeading.diff(d, it) * (1f - exp(-dt / 1f)) } ?: d
        offset = o
        if (abs(o) > limitDeg) { badFor += dt; goodFor = 0f; if (badFor >= holdSeconds) drifting = true }
        else if (abs(o) < limitDeg * 0.6f) { goodFor += dt; badFor = 0f; if (goodFor >= 1f) drifting = false }
    }
}

/**
 * Tracks the accuracy levels reported by the magnetometer and the fused sensor.
 * Some drivers put 0 on every sample, so a 0 sample only counts once that sensor has reported a real level.
 */
class AccuracyTracker {
    private val levels = HashMap<Int, Int>()
    private val seenReal = HashSet<Int>()

    /** The magnetometer's level when it reports one, otherwise the fused sensor's. */
    fun value(magnetometer: Int): Int? = levels[magnetometer] ?: levels.values.minOrNull()
    fun of(type: Int): Int? = levels[type]

    fun onChanged(type: Int, accuracy: Int) {
        if (accuracy !in 0..3) return
        if (accuracy > 0) seenReal += type
        levels[type] = accuracy
    }

    fun onSample(type: Int, accuracy: Int) {
        if (accuracy !in 0..3) return
        if (accuracy > 0) { seenReal += type; levels[type] = accuracy }
        else if (type in seenReal) levels[type] = 0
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
    fun update(offBy: Float, trusted: Boolean = true): Boolean {
        val was = aligned
        aligned = trusted && if (was) abs(offBy) <= exit else abs(offBy) <= enter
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

    fun update(heading: Float, qibla: Float, nowMs: Long, trusted: Boolean = true): Cue {
        val entered = gate.update(CompassHeading.diff(qibla, heading), trusted)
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
