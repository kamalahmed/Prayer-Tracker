package com.kamalahmed.prayerapp.ui.qibla

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.hardware.Sensor
import android.hardware.SensorManager
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import kotlin.math.sqrt

/**
 * How the heading is obtained. Beta.5 only used [ROTATION_VECTOR], which is a gyroscope fusion sensor that many
 * budget phones (e.g. Galaxy A15, no gyroscope) do not expose, so the Qibla tab claimed "no compass" on phones
 * that do have a magnetometer.
 */
enum class CompassSource(private val labelRes: Int) {
    ROTATION_VECTOR(R.string.qibla_sensor_rotation_vector_gyro_magnetometer),
    GEOMAGNETIC_ROTATION_VECTOR(R.string.qibla_sensor_geomag),
    ACCEL_MAGNETOMETER(R.string.qibla_sensor_accel),;
    val label: String get() = L.s(labelRes)
}

/** Picks the best available source from the sensor types the device reports. Null = no magnetometer at all. */
object CompassSelector {
    fun choose(available: Set<Int>): CompassSource? = when {
        Sensor.TYPE_ROTATION_VECTOR in available -> CompassSource.ROTATION_VECTOR
        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR in available -> CompassSource.GEOMAGNETIC_ROTATION_VECTOR
        Sensor.TYPE_MAGNETIC_FIELD in available && Sensor.TYPE_ACCELEROMETER in available -> CompassSource.ACCEL_MAGNETOMETER
        else -> null
    }

    /** Ordered fallbacks after [first] (used when registering a listener fails or delivers nothing). */
    fun chain(available: Set<Int>): List<CompassSource> = CompassSource.entries.filter { src ->
        when (src) {
            CompassSource.ROTATION_VECTOR -> Sensor.TYPE_ROTATION_VECTOR in available
            CompassSource.GEOMAGNETIC_ROTATION_VECTOR -> Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR in available
            CompassSource.ACCEL_MAGNETOMETER -> Sensor.TYPE_MAGNETIC_FIELD in available && Sensor.TYPE_ACCELEROMETER in available
        }
    }
}

/** What the Qibla screen should tell the user. */
enum class CompassStatus { WAITING, OK, CALIBRATE, INTERFERENCE, NO_DATA, NO_MAGNETOMETER }

object CompassMath {
    /** Screen "up" direction in device coordinates for a display rotation. */
    fun screenUp(rotation: Int): FloatArray = CompassHeading.screenUp(rotation)

    /** Magnetic azimuth (0..360, clockwise from magnetic north) for any pose and display rotation. */
    fun azimuthFromMatrix(r: FloatArray, rotation: Int): Float? = CompassHeading.heading(r, rotation)

    /** Same as SensorManager.getRotationMatrix (rows E, N, Up), but pure Kotlin so it is unit-testable. Null when degenerate. */
    fun rotationMatrix(gravity: FloatArray, geomagnetic: FloatArray): FloatArray? {
        val (ax, ay, az) = gravity
        val (ex, ey, ez) = geomagnetic
        var hx = ey * az - ez * ay; var hy = ez * ax - ex * az; var hz = ex * ay - ey * ax
        val normH = sqrt(hx * hx + hy * hy + hz * hz)
        val normA = sqrt(ax * ax + ay * ay + az * az)
        if (normH < 0.1f || normA < 0.1f) return null // free fall or in a strong field / near magnetic pole
        hx /= normH; hy /= normH; hz /= normH
        val gx = ax / normA; val gy = ay / normA; val gz = az / normA
        val mx = gy * hz - gz * hy; val my = gz * hx - gx * hz; val mz = gx * hy - gy * hx
        return floatArrayOf(hx, hy, hz, mx, my, mz, gx, gy, gz)
    }

    /** Low-pass filter for vectors (alpha = weight of the new sample). */
    fun lowPass(input: FloatArray, prev: FloatArray?, alpha: Float = 0.15f): FloatArray =
        if (prev == null) input.copyOf() else FloatArray(input.size) { prev[it] + alpha * (input[it] - prev[it]) }

    /** Low-pass on the circle, so 359° -> 1° does not swing through 180°. */
    fun smoothHeading(prev: Float?, next: Float, alpha: Float = 0.15f): Float =
        if (prev == null) norm(next) else norm(prev + angleDiff(next, prev) * alpha)

    fun trueHeading(magnetic: Float, declination: Float) = norm(magnetic + declination)

    fun status(source: CompassSource?, gotData: Boolean, accuracy: Int, waitedMs: Long, headingErrorDeg: Float? = null, field: Float? = null, drift: Boolean = false): CompassStatus = when {
        source == null -> CompassStatus.NO_MAGNETOMETER
        !gotData -> if (waitedMs > 3_000) CompassStatus.NO_DATA else CompassStatus.WAITING
        CompassHeading.quality(accuracy, headingErrorDeg, field) == CompassHeading.Quality.INTERFERENCE -> CompassStatus.INTERFERENCE
        CompassHeading.quality(accuracy, headingErrorDeg, field, drift) == CompassHeading.Quality.CALIBRATE -> CompassStatus.CALIBRATE
        accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW -> CompassStatus.CALIBRATE
        else -> CompassStatus.OK
    }

    fun norm(d: Float): Float { val x = d % 360f; return if (x < 0) x + 360f else x }
}
