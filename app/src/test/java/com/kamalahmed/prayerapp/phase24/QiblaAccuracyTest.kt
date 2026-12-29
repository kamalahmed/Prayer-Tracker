package com.kamalahmed.prayerapp.phase24

import android.hardware.Sensor
import com.kamalahmed.prayerapp.core.prayer.*
import com.kamalahmed.prayerapp.core.prayer.CompassHeading.Quality
import com.kamalahmed.prayerapp.ui.qibla.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class QiblaAccuracyTest {
    private fun matrix(facing: Double, rotation: Int, tilt: Double, roll: Double = 0.0): FloatArray {
        val f = Math.toRadians(facing); val t = Math.toRadians(tilt); val ro = Math.toRadians(roll)
        val fwd = doubleArrayOf(sin(f), cos(f), 0.0)
        val rgt = doubleArrayOf(cos(f), -sin(f), 0.0)
        val z = doubleArrayOf(0.0, 0.0, 1.0)
        fun mix(a: DoubleArray, ka: Double, b: DoubleArray, kb: Double) = DoubleArray(3) { a[it] * ka + b[it] * kb }
        val up0 = mix(fwd, cos(t), z, sin(t))
        val normal0 = mix(z, cos(t), fwd, -sin(t))
        val sRight = mix(rgt, cos(ro), normal0, sin(ro))
        val normal = mix(normal0, cos(ro), rgt, -sin(ro))
        val up = CompassHeading.screenUp(rotation); val right = CompassHeading.screenRight(rotation)
        val cols = Array(3) { j -> DoubleArray(3) { i -> sRight[i] * right[j] + up0[i] * up[j] + normal[i] * (if (j == 2) 1.0 else 0.0) } }
        return FloatArray(9) { k -> cols[k % 3][k / 3].toFloat() }
    }

    @Test fun sidewaysRollAtReadingAnglesDoesNotShiftHeading() {
        for (rot in 0..3) for (tilt in listOf(0.0, 10.0, 20.0, 25.0, 30.0)) for (roll in listOf(-25.0, -10.0, 10.0, 25.0)) {
            val h = CompassHeading.heading(matrix(120.0, rot, tilt, roll), rot)!!
            assertEquals("rot=$rot tilt=$tilt roll=$roll", 0f, CompassHeading.diff(h, 120f), 0.5f)
        }
        assertEquals(0f, CompassHeading.diff(CompassHeading.heading(matrix(120.0, 0, 35.0, 20.0), 0)!!, 120f), 3f)
    }

    @Test fun pitchAndRollAreReported() {
        for (rot in 0..3) {
            val r = matrix(40.0, rot, 30.0)
            assertEquals(30f, CompassHeading.pitch(r, rot), 0.5f)
            assertEquals(0f, CompassHeading.roll(r, rot), 0.5f)
            assertEquals(15f, CompassHeading.roll(matrix(40.0, rot, 0.0, 15.0), rot), 0.5f)
        }
    }

    @Test fun fieldOutside25To65IsInterference() {
        assertEquals(Quality.INTERFERENCE, CompassHeading.quality(3, 5f, 24f))
        assertEquals(Quality.INTERFERENCE, CompassHeading.quality(3, 5f, 66f))
        assertEquals(Quality.GOOD, CompassHeading.quality(3, 5f, 25f))
        assertEquals(Quality.GOOD, CompassHeading.quality(3, 5f, 65f))
        assertEquals(Quality.CALIBRATE, CompassHeading.quality(0, 5f, 45f))
        assertEquals(Quality.CALIBRATE, CompassHeading.quality(1, 5f, 45f))
        assertEquals(Quality.FAIR, CompassHeading.quality(3, 5f, null))
        assertEquals(Quality.CALIBRATE, CompassHeading.quality(3, 5f, 45f, drift = true))
    }

    @Test fun accuracyPercentIsNeverHighWithWarnings() {
        assertTrue(CompassHeading.accuracyPercent(Quality.INTERFERENCE, 1f, 90f) <= 20)
        assertTrue(CompassHeading.accuracyPercent(Quality.CALIBRATE, 1f, 45f) <= 30)
        assertTrue(CompassHeading.accuracyPercent(Quality.GOOD, 1f, null) <= 60)
        assertTrue(CompassHeading.accuracyPercent(Quality.GOOD, 1f, 63f) <= 60)
        assertTrue(CompassHeading.accuracyPercent(Quality.GOOD, 1f, 45f, driftDeg = 18f) <= 64)
        assertEquals(80, CompassHeading.accuracyPercent(Quality.GOOD, null, 45f))
        assertTrue(CompassHeading.accuracyPercent(Quality.GOOD, 0.5f, 45f) <= 95)
    }

    @Test fun unreliableReadingsCannotAlign() {
        assertFalse(CompassHeading.canAlign(Quality.INTERFERENCE))
        assertFalse(CompassHeading.canAlign(Quality.CALIBRATE))
        val h = CompassHaptics()
        assertEquals(CompassHaptics.Cue.ALIGNED, h.update(258f, 258f, 0))
        assertNotEquals(CompassHaptics.Cue.ALIGNED, h.update(258f, 258f, 100, trusted = false))
        assertFalse(h.aligned)
        h.update(258f, 258f, 200, trusted = false)
        assertFalse(h.aligned)
        assertEquals(CompassHaptics.Cue.ALIGNED, h.update(258f, 258f, 300, trusted = true))
    }

    @Test fun accuracyTrackerHonoursUnreliableAfterRealLevels() {
        val m = Sensor.TYPE_MAGNETIC_FIELD; val rv = Sensor.TYPE_ROTATION_VECTOR
        val t = AccuracyTracker()
        t.onSample(m, 0)
        assertNull(t.value(m))
        t.onSample(rv, 2)
        assertEquals(2, t.value(m))
        t.onSample(m, 3)
        assertEquals(3, t.value(m))
        t.onSample(m, 0)
        assertEquals(0, t.value(m))
        t.onChanged(m, 1)
        assertEquals(1, t.value(m))
        t.onChanged(m, -1)
        assertEquals(1, t.value(m))
    }

    @Test fun sustainedDriftIsDetectedAndClears() {
        val d = DriftMonitor()
        repeat(20) { d.update(100f, 70f, 0.1f) }
        assertFalse(d.drifting)
        repeat(20) { d.update(100f, 70f, 0.1f) }
        assertTrue(d.drifting)
        assertEquals(30f, d.offset!!, 0.5f)
        repeat(60) { d.update(100f, 98f, 0.1f) }
        assertFalse(d.drifting)
        assertEquals(CompassStatus.CALIBRATE, CompassMath.status(CompassSource.ROTATION_VECTOR, true, 3, 0, null, 45f, drift = true))
    }

    @Test fun turningDoesNotCountAsDrift() {
        val d = DriftMonitor()
        d.update(0f, 0f, 0.1f)
        for (i in 1..60) d.update(i * 10f, i * 10f - 40f, 0.1f)
        assertFalse(d.drifting)
    }

    @Test fun driftAcrossNorthIsSmall() {
        val d = DriftMonitor()
        repeat(50) { d.update(2f, 358f, 0.1f) }
        assertEquals(4f, d.offset!!, 0.1f)
        assertFalse(d.drifting)
    }

    @Test fun gameRotationVectorIsNeverUsed() {
        assertNull(CompassSelector.choose(setOf(Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_GYROSCOPE)))
        assertEquals(CompassSource.ROTATION_VECTOR, CompassSelector.choose(setOf(Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR)))
    }

    @Test fun foldPostureFromHingeAngle() {
        assertEquals(FoldPosture.CLOSED, foldPosture(0f))
        assertEquals(FoldPosture.HALF, foldPosture(90f))
        assertEquals(FoldPosture.OPEN, foldPosture(180f))
        assertEquals(FoldPosture.UNKNOWN, foldPosture(null))
    }
}
