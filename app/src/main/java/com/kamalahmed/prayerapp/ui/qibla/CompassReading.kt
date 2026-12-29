package com.kamalahmed.prayerapp.ui.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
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
import com.kamalahmed.prayerapp.core.prayer.AccuracyTracker
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.core.prayer.DriftMonitor
import com.kamalahmed.prayerapp.core.prayer.HeadingFilter
import com.kamalahmed.prayerapp.core.safety.CrashLog
import com.kamalahmed.prayerapp.core.safety.guard
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Raw values for the hidden diagnostics panel. Azimuths are magnetic unless named true. */
data class CompassDiagnostics(
    val sensorName: String = "",
    val sensorType: Int? = null,
    val magneticAzimuth: Float? = null,
    val rotationVectorAzimuth: Float? = null,
    val trueHeading: Float? = null,
    val declination: Float = 0f,
    val drift: Float? = null,
    val field: Float? = null,
    val magAccuracy: Int? = null,
    val fusedAccuracy: Int? = null,
    val headingError: Float? = null,
    val pitch: Float? = null,
    val roll: Float? = null,
    val displayRotation: Int = 0,
    val displayId: Int? = null,
    val screenWidthDp: Int = 0,
    val screenHeightDp: Int = 0,
    val hingeAngle: Float? = null,
    val hasHinge: Boolean = false,
)

@Stable
class CompassReading {
    /** True heading 0..360. */
    var heading by mutableFloatStateOf(0f)
    /** Same heading without wrapping, so the dial never spins the long way across north. */
    var unwrapped by mutableFloatStateOf(0f)
    var accuracy by mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)
    var headingError by mutableStateOf<Float?>(null)
    var field by mutableStateOf<Float?>(null)
    var drift by mutableStateOf<Float?>(null)
    var drifting by mutableStateOf(false)
    var source by mutableStateOf<CompassSource?>(null)
    var gotData by mutableStateOf(false)
    var startedAt by mutableLongStateOf(SystemClock.elapsedRealtime())
    var now by mutableLongStateOf(SystemClock.elapsedRealtime())
    var lastSampleAt by mutableLongStateOf(0L)
    /** True when the platform refused every sensor (e.g. SecurityException on some OEM builds). */
    var unavailable by mutableStateOf(false)
    var diagnosticsOn by mutableStateOf(false)
    var diagnostics by mutableStateOf(CompassDiagnostics())
    val quality get() = CompassHeading.quality(accuracy, headingError, field, drifting)
    val status get() = if (unavailable) CompassStatus.NO_MAGNETOMETER else CompassMath.status(source, gotData, accuracy, now - startedAt, headingError, field, drifting)
    /** A reading that stopped updating must not keep claiming alignment. */
    val stale get() = gotData && lastSampleAt > 0 && now - lastSampleAt > STALE_MS
    val trusted get() = status == CompassStatus.OK && CompassHeading.canAlign(quality) && !stale
    val accuracyPct get() = CompassHeading.accuracyPercent(quality, headingError, field, drift)

    companion object { const val STALE_MS = 3_000L }
}

/** Display rotation of the screen this view is on (cover or inner screen of a foldable). */
private fun rotationOf(view: View): Int = runCatching {
    view.display?.rotation ?: if (Build.VERSION.SDK_INT >= 30) view.context.display.rotation else 0
}.getOrNull() ?: 0

/**
 * Live true-north heading. Tries each sensor source in turn; if one stays silent for 3 s, falls back to the next.
 * Every source is anchored to the magnetometer; the gyro-only game rotation vector is never used.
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
        reading.drift = null
        reading.drifting = false
        reading.startedAt = SystemClock.elapsedRealtime(); reading.now = reading.startedAt
        if (sm == null || src == null) return@DisposableEffect onDispose { }

        val filter = HeadingFilter()
        val drift = DriftMonitor()
        val levels = AccuracyTracker()
        val matrix = FloatArray(9)
        var gravity: FloatArray? = null
        var geomag: FloatArray? = null
        var lastNs = 0L
        var shownNs = 0L
        var driftNs = 0L
        var diagNs = 0L
        var loggedError = false
        var rawMagnetic: Float? = null
        var fusedMagnetic: Float? = null
        var hinge: Float? = null
        val primaryType = when (src) {
            CompassSource.ROTATION_VECTOR -> Sensor.TYPE_ROTATION_VECTOR
            CompassSource.GEOMAGNETIC_ROTATION_VECTOR -> Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR
            CompassSource.ACCEL_MAGNETOMETER -> Sensor.TYPE_MAGNETIC_FIELD
        }
        val primary = guard("Compass", "primary sensor") { sm.getDefaultSensor(primaryType) }
        val sensorName = primary?.let { "${it.name} (${it.vendor})" }.orEmpty()
        val hingeSensor = if (Build.VERSION.SDK_INT >= 30) guard("Compass", "hinge sensor") { sm.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE) } else null

        fun syncAccuracy() {
            val a = levels.value(Sensor.TYPE_MAGNETIC_FIELD) ?: return
            if (reading.accuracy != a) reading.accuracy = a
        }

        fun publishDiagnostics(rotation: Int) {
            val conf = view.resources.configuration
            reading.diagnostics = CompassDiagnostics(
                sensorName = sensorName, sensorType = primaryType,
                magneticAzimuth = rawMagnetic, rotationVectorAzimuth = fusedMagnetic,
                trueHeading = reading.heading, declination = decl, drift = drift.offset,
                field = reading.field, magAccuracy = levels.of(Sensor.TYPE_MAGNETIC_FIELD),
                fusedAccuracy = if (src == CompassSource.ACCEL_MAGNETOMETER) null else levels.of(primaryType),
                headingError = reading.headingError,
                pitch = CompassHeading.pitch(matrix, rotation), roll = CompassHeading.roll(matrix, rotation),
                displayRotation = rotation, displayId = view.display?.displayId,
                screenWidthDp = conf.screenWidthDp, screenHeightDp = conf.screenHeightDp,
                hingeAngle = hinge, hasHinge = hingeSensor != null,
            )
        }

        fun publish(e: SensorEvent) {
            val rotation = rotationOf(view)
            val magnetic = CompassHeading.heading(matrix, rotation) ?: return
            if (src == CompassSource.ACCEL_MAGNETOMETER) rawMagnetic = magnetic else fusedMagnetic = magnetic
            val dt = if (lastNs == 0L) 0.05f else (e.timestamp - lastNs) / 1e9f
            lastNs = e.timestamp
            val h = filter.update(CompassMath.trueHeading(magnetic, decl), dt)
            // Redraw at most ~30 times a second.
            if (reading.gotData && e.timestamp - shownNs < 33_000_000L) return
            shownNs = e.timestamp
            reading.heading = h
            reading.unwrapped = filter.unwrapped
            val t = SystemClock.elapsedRealtime()
            if (t - reading.lastSampleAt > 500) reading.lastSampleAt = t
            if (!reading.gotData) reading.gotData = true
            if (reading.diagnosticsOn && e.timestamp - diagNs > 200_000_000L) { diagNs = e.timestamp; publishDiagnostics(rotation) }
        }

        fun checkDrift(e: SensorEvent) {
            val g = gravity ?: return
            val m = geomag ?: return
            val fused = fusedMagnetic ?: return
            val raw = CompassMath.rotationMatrix(g, m)?.let { CompassHeading.heading(it, rotationOf(view)) } ?: return
            rawMagnetic = raw
            val dt = if (driftNs == 0L) 0.05f else (e.timestamp - driftNs) / 1e9f
            driftNs = e.timestamp
            drift.update(fused, raw, dt)
            val o = drift.offset
            if (o != null && (reading.drift == null || abs(o - reading.drift!!) > 2f)) reading.drift = o
            if (reading.drifting != drift.drifting) reading.drifting = drift.drifting
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                try {
                    when (e.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(matrix, e.values)
                            // values[4] is the estimated heading error in radians; -1 when unknown.
                            val err = e.values.getOrNull(4)?.takeIf { it.isFinite() && it > 0f }?.let { Math.toDegrees(it.toDouble()).toFloat() }
                            if (err != null && (reading.headingError == null || abs(err - reading.headingError!!) > 1f)) reading.headingError = err
                            levels.onSample(e.sensor.type, e.accuracy); syncAccuracy()
                            publish(e)
                        }
                        Sensor.TYPE_ACCELEROMETER -> gravity = CompassMath.lowPass(e.values, gravity)
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            geomag = CompassMath.lowPass(e.values, geomag)
                            val f = CompassHeading.fieldStrength(geomag!!)
                            val shown = reading.field
                            if (shown == null || abs(f - shown) > 1f || CompassHeading.fieldDisturbed(f) != CompassHeading.fieldDisturbed(shown)) reading.field = f
                            levels.onSample(Sensor.TYPE_MAGNETIC_FIELD, e.accuracy); syncAccuracy()
                            if (src != CompassSource.ACCEL_MAGNETOMETER) checkDrift(e)
                        }
                        else -> if (hingeSensor != null && e.sensor.type == hingeSensor.type) hinge = e.values.firstOrNull()
                    }
                    if (src == CompassSource.ACCEL_MAGNETOMETER && (e.sensor.type == Sensor.TYPE_ACCELEROMETER || e.sensor.type == Sensor.TYPE_MAGNETIC_FIELD)) {
                        val g = gravity; val m = geomag
                        if (g != null && m != null) CompassMath.rotationMatrix(g, m)?.let { it.copyInto(matrix); publish(e) }
                    }
                } catch (ex: RuntimeException) {
                    // A malformed sample must not crash the screen; log once per session.
                    if (!loggedError) { loggedError = true; CrashLog.nonFatal("Compass", "sensor sample", ex) }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                guard("Compass", "accuracy") {
                    if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == primaryType) {
                        levels.onChanged(sensor.type, accuracy); syncAccuracy()
                    }
                }
            }
        }
        val types = when (src) {
            CompassSource.ROTATION_VECTOR -> listOf(Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_ACCELEROMETER)
            CompassSource.GEOMAGNETIC_ROTATION_VECTOR -> listOf(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR, Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_ACCELEROMETER)
            CompassSource.ACCEL_MAGNETOMETER -> listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_MAGNETIC_FIELD)
        }
        val ok = guard("Compass", "register sensors") {
            val first = sm.getDefaultSensor(types[0])?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) } == true
            if (first) {
                types.drop(1).forEach { t ->
                    sm.getDefaultSensor(t)?.let { sensor ->
                        // With a fused source the raw sensors only cross-check it and report accuracy and field strength.
                        val rate = if (src != CompassSource.ACCEL_MAGNETOMETER) SensorManager.SENSOR_DELAY_UI else SensorManager.SENSOR_DELAY_GAME
                        guard("Compass", "register sensor $t") { sm.registerListener(listener, sensor, rate) }
                    }
                }
                hingeSensor?.let { guard("Compass", "register hinge") { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) } }
            }
            first
        }
        reading.unavailable = ok != true
        onDispose { guard("Compass", "unregister sensors") { sm.unregisterListener(listener) } }
    }
    return reading
}
