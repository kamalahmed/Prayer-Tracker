package com.kamalahmed.prayerapp.ui.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.core.prayer.HeadingFilter
import com.kamalahmed.prayerapp.core.safety.CrashLog
import com.kamalahmed.prayerapp.core.safety.guard
import kotlinx.coroutines.delay

@Stable
class CompassReading {
    /** True heading 0..360. */
    var heading by mutableFloatStateOf(0f)
    /** Same heading without wrapping, so the dial never spins the long way across north. */
    var unwrapped by mutableFloatStateOf(0f)
    var accuracy by mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)
    var headingError by mutableStateOf<Float?>(null)
    var field by mutableStateOf<Float?>(null)
    var source by mutableStateOf<CompassSource?>(null)
    var gotData by mutableStateOf(false)
    var startedAt by mutableLongStateOf(SystemClock.elapsedRealtime())
    var now by mutableLongStateOf(SystemClock.elapsedRealtime())
    /** True when the platform refused every sensor (e.g. SecurityException on some OEM builds). */
    var unavailable by mutableStateOf(false)
    val quality get() = CompassHeading.quality(accuracy, headingError, field)
    val status get() = if (unavailable) CompassStatus.NO_MAGNETOMETER else CompassMath.status(source, gotData, accuracy, now - startedAt, headingError, field)
}

/** Display rotation of the screen this view is on (cover or inner screen of a foldable). */
private fun rotationOf(view: View): Int = runCatching { view.display?.rotation }.getOrNull() ?: 0

/**
 * Live true-north heading. Tries each sensor source in turn; if one stays silent for 3 s, falls back to the next.
 * Declination is read on every sample, so a location change applies immediately.
 */
@Composable
fun rememberCompassReading(ctx: Context, declination: Float): CompassReading {
    val reading = remember { CompassReading() }
    val view = LocalView.current
    val decl by rememberUpdatedState(declination)
    val sm = remember { guard("Compass", "sensor service") { ctx.getSystemService(SensorManager::class.java) } }
    val chain = remember {
        guard("Compass", "sensor list") {
            CompassSelector.chain(sm?.getSensorList(Sensor.TYPE_ALL)?.map { it.type }?.toSet() ?: emptySet())
        } ?: emptyList()
    }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        while (true) {
            delay(500)
            reading.now = SystemClock.elapsedRealtime()
            if (!reading.gotData && reading.now - reading.startedAt > 3_000 && attempt < chain.lastIndex) { attempt++; break }
        }
    }

    DisposableEffect(attempt, view) {
        val src = chain.getOrNull(attempt)
        reading.source = src
        reading.gotData = false
        reading.headingError = null
        reading.startedAt = SystemClock.elapsedRealtime(); reading.now = reading.startedAt
        if (sm == null || src == null) return@DisposableEffect onDispose { }

        val filter = HeadingFilter()
        val matrix = FloatArray(9)
        var gravity: FloatArray? = null
        var geomag: FloatArray? = null
        var lastNs = 0L
        var shownNs = 0L
        var loggedError = false
        fun publish(e: SensorEvent) {
            val magnetic = CompassHeading.heading(matrix, rotationOf(view)) ?: return
            val dt = if (lastNs == 0L) 0.05f else (e.timestamp - lastNs) / 1e9f
            lastNs = e.timestamp
            val h = filter.update(CompassMath.trueHeading(magnetic, decl), dt)
            // Redraw at most ~30 times a second.
            if (reading.gotData && e.timestamp - shownNs < 33_000_000L) return
            shownNs = e.timestamp
            reading.heading = h
            reading.unwrapped = filter.unwrapped
            if (!reading.gotData) reading.gotData = true
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                try {
                    when (e.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(matrix, e.values)
                            // values[4] is the estimated heading error in radians; -1 when unknown.
                            val err = e.values.getOrNull(4)?.takeIf { it.isFinite() && it > 0f }?.let { Math.toDegrees(it.toDouble()).toFloat() }
                            if (err != null && (reading.headingError == null || kotlin.math.abs(err - reading.headingError!!) > 1f)) reading.headingError = err
                            publish(e)
                        }
                        Sensor.TYPE_ACCELEROMETER -> gravity = CompassMath.lowPass(e.values, gravity)
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            geomag = CompassMath.lowPass(e.values, geomag)
                            val f = CompassHeading.fieldStrength(geomag!!)
                            if (reading.field == null || kotlin.math.abs(f - reading.field!!) > 2f) reading.field = f
                            // Some drivers report 0 on every sample; trust onAccuracyChanged for that case.
                            if (e.accuracy in 1..3) reading.accuracy = e.accuracy
                        }
                    }
                    if (src == CompassSource.ACCEL_MAGNETOMETER) {
                        val g = gravity; val m = geomag
                        if (g != null && m != null) CompassMath.rotationMatrix(g, m)?.let { it.copyInto(matrix); publish(e) }
                    }
                } catch (ex: RuntimeException) {
                    // A malformed sample must not crash the screen; log once per session.
                    if (!loggedError) { loggedError = true; CrashLog.nonFatal("Compass", "sensor sample", ex) }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD && accuracy in 0..3) reading.accuracy = accuracy
            }
        }
        val types = when (src) {
            CompassSource.ROTATION_VECTOR -> listOf(Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_MAGNETIC_FIELD)
            CompassSource.GEOMAGNETIC_ROTATION_VECTOR -> listOf(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR, Sensor.TYPE_MAGNETIC_FIELD)
            CompassSource.ACCEL_MAGNETOMETER -> listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_MAGNETIC_FIELD)
        }
        val ok = guard("Compass", "register sensors") {
            types.mapIndexedNotNull { i, t ->
                sm.getDefaultSensor(t)?.let { sensor ->
                    // With a fused source the magnetometer is only used for accuracy and field strength.
                    val rate = if (i > 0 && src != CompassSource.ACCEL_MAGNETOMETER) SensorManager.SENSOR_DELAY_UI else SensorManager.SENSOR_DELAY_GAME
                    sm.registerListener(listener, sensor, rate)
                }
            }.firstOrNull() == true
        }
        reading.unavailable = ok != true
        onDispose { guard("Compass", "unregister sensors") { sm.unregisterListener(listener) } }
    }
    return reading
}
