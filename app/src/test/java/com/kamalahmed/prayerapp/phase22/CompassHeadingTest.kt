package com.kamalahmed.prayerapp.phase22

import com.kamalahmed.prayerapp.core.prayer.AlignmentGate
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.core.prayer.CompassHeading.Pose
import com.kamalahmed.prayerapp.core.prayer.CompassHeading.Quality
import com.kamalahmed.prayerapp.core.prayer.HeadingFilter
import com.kamalahmed.prayerapp.core.prayer.CompassHaptics.Cue
import com.kamalahmed.prayerapp.core.prayer.Qibla
import com.kamalahmed.prayerapp.ui.qibla.CompassMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class CompassHeadingTest {
    /**
     * Rotation matrix for a user facing [facing], holding the phone with display [rotation], tilted up by [tilt]
     * degrees (0 flat, 90 upright). [lean] turns the phone in the plane of its screen; [roll] turns it about screen-up.
     */
    private fun matrix(facing: Double, rotation: Int, tilt: Double, roll: Double = 0.0, lean: Double = 0.0): FloatArray {
        val f = Math.toRadians(facing); val t = Math.toRadians(tilt); val ro = Math.toRadians(roll); val l = Math.toRadians(lean)
        val fwd = doubleArrayOf(sin(f), cos(f), 0.0)
        val rgt = doubleArrayOf(cos(f), -sin(f), 0.0)
        val z = doubleArrayOf(0.0, 0.0, 1.0)
        fun mix(a: DoubleArray, ka: Double, b: DoubleArray, kb: Double) = DoubleArray(3) { a[it] * ka + b[it] * kb }
        val up0 = mix(fwd, cos(t), z, sin(t))
        val normal0 = mix(z, cos(t), fwd, -sin(t))
        val right0 = mix(rgt, cos(ro), normal0, sin(ro))
        val normal = mix(normal0, cos(ro), rgt, -sin(ro))
        val sUp = mix(up0, cos(l), right0, sin(l))
        val sRight = mix(right0, cos(l), up0, -sin(l))
        val up = CompassHeading.screenUp(rotation); val right = CompassHeading.screenRight(rotation)
        val cols = Array(3) { j -> DoubleArray(3) { i -> sRight[i] * right[j] + sUp[i] * up[j] + normal[i] * (if (j == 2) 1.0 else 0.0) } }
        return FloatArray(9) { k -> cols[k % 3][k / 3].toFloat() }
    }

    /** The beta.13 heading: top edge only, and swapped 90°/270° mapping. */
    private fun legacy(r: FloatArray, rotation: Int): Float {
        val u = when (rotation) { 1 -> floatArrayOf(-1f, 0f, 0f); 2 -> floatArrayOf(0f, -1f, 0f); 3 -> floatArrayOf(1f, 0f, 0f); else -> floatArrayOf(0f, 1f, 0f) }
        val w = CompassHeading.toWorld(r, u)
        return CompassHeading.norm(Math.toDegrees(kotlin.math.atan2(w[0].toDouble(), w[1].toDouble())).toFloat())
    }

    @Test fun hapticsTickEveryTenDegreesAndPulseOnceOnAlignment() {
        val h = com.kamalahmed.prayerapp.core.prayer.CompassHaptics()
        assertEquals(Cue.NONE, h.update(100f, 150f, 0))
        assertEquals(Cue.NONE, h.update(105f, 150f, 100))
        assertEquals(Cue.TICK, h.update(110f, 150f, 200))
        assertEquals(Cue.NONE, h.update(121f, 150f, 220)) // rate limited
        assertEquals(Cue.TICK, h.update(122f, 150f, 400))
        assertEquals(Cue.ALIGNED, h.update(149f, 150f, 600))
        assertEquals(Cue.NONE, h.update(154f, 150f, 800))
        assertTrue(h.aligned)
        h.update(160f, 150f, 1000)
        assertFalse(h.aligned)
        assertEquals(Cue.ALIGNED, h.update(150f, 150f, 1200))
    }

    @Test fun ticksWrapAcrossNorth() {
        val h = com.kamalahmed.prayerapp.core.prayer.CompassHaptics()
        h.update(355f, 180f, 0)
        assertEquals(com.kamalahmed.prayerapp.core.prayer.CompassHaptics.Cue.NONE, h.update(2f, 180f, 200))
        assertEquals(com.kamalahmed.prayerapp.core.prayer.CompassHaptics.Cue.TICK, h.update(6f, 180f, 400))
    }

    @Test fun portraitUprightFacing157True() {
        val declination = 2f // about +2° in Sharjah
        for (tilt in listOf(75.0, 90.0, 100.0, 120.0)) {
            val r = matrix(157.0 - declination, 0, tilt)
            val trueHeading = CompassMath.trueHeading(CompassHeading.heading(r, 0)!!, declination)
            assertAngle(157.0, trueHeading, 0.5f, "tilt=$tilt")
            assertEquals(101f, CompassHeading.diff(258f, trueHeading), 0.5f)
        }
    }

    @Test fun reproducesScreenshotErrorWhenHeldUpright() {
        // Fold 8 cover screen in Sharjah, held upright: the reference app showed heading 157° and "turn right 101°".
        // beta.13 showed heading 19° in the same pose.
        val declination = 2f
        val r = matrix(157.0 - declination, 0, tilt = 93.0, lean = -2.7)
        val old = CompassMath.trueHeading(legacy(r, 0)!!, declination)
        assertAngle(19.0, old, 2f, "beta.13 heading")
        assertAngle(157.0, CompassMath.trueHeading(CompassHeading.heading(r, 0)!!, declination), 0.5f, "fixed heading")
    }

    @Test fun reproducesInvertedLandscapeMapping() {
        for (rot in listOf(1, 3)) {
            val r = matrix(146.0, rot, tilt = 0.0)
            assertAngle(326.0, legacy(r, rot), 0.5f, "beta.13 rot=$rot")
            assertAngle(146.0, CompassHeading.heading(r, rot), 0.5f, "fixed rot=$rot")
        }
        for (rot in listOf(0, 2)) assertAngle(146.0, legacy(matrix(146.0, rot, 0.0), rot), 0.5f)
    }

    private fun assertAngle(expected: Double, actual: Float?, tol: Float = 0.5f, msg: String = "") =
        assertEquals(msg, 0f, CompassHeading.diff(actual!!, expected.toFloat()), tol)

    @Test fun screenAxesMatchAndroidRemap() {
        // SensorManager docs: ROTATION_90 → remapCoordinateSystem(in, AXIS_Y, AXIS_MINUS_X): new Y = old +X, new X = old −Y.
        assertEquals(listOf(1f, 0f, 0f), CompassHeading.screenUp(1).toList())
        assertEquals(listOf(0f, -1f, 0f), CompassHeading.screenRight(1).toList())
        for (r in 0..3) {
            val x = CompassHeading.screenRight(r); val y = CompassHeading.screenUp(r)
            assertEquals("right-handed $r", 1f, x[0] * y[1] - x[1] * y[0], 0f)
        }
    }

    @Test fun headingIsStableForEveryRotationAndTilt() {
        for (facing in listOf(0.0, 37.0, 90.0, 180.0, 258.0, 359.0))
            for (rot in 0..3)
                for (tilt in listOf(0.0, 20.0, 45.0, 70.0, 85.0, 89.0, 90.0, 95.0, 110.0))
                    assertAngle(facing, CompassHeading.heading(matrix(facing, rot, tilt), rot), msg = "f=$facing r=$rot t=$tilt")
    }

    @Test fun leanWhileUprightAndRollWhileFlatDoNotSwing() {
        for (a in listOf(-20.0, -8.0, 8.0, 20.0)) for (rot in 0..3) {
            assertAngle(120.0, CompassHeading.heading(matrix(120.0, rot, 88.0, lean = a), rot), 1f, "lean=$a rot=$rot")
            assertAngle(120.0, CompassHeading.heading(matrix(120.0, rot, 5.0, roll = a), rot), 1f, "roll=$a rot=$rot")
        }
    }

    @Test fun tiltingUpIsContinuous() {
        var prev = CompassHeading.heading(matrix(200.0, 1, 0.0, lean = 6.0), 1)!!
        for (tilt in 1..100) {
            val h = CompassHeading.heading(matrix(200.0, 1, tilt.toDouble(), lean = 6.0), 1)!!
            assertTrue("jump at $tilt", abs(CompassHeading.diff(h, prev)) < 1f)
            prev = h
        }
    }

    @Test fun poseHasHysteresis() {
        assertEquals(Pose.FLAT, CompassHeading.pose(matrix(0.0, 0, 50.0)))
        assertEquals(Pose.UPRIGHT, CompassHeading.pose(matrix(0.0, 0, 70.0)))
        assertEquals(Pose.UPRIGHT, CompassHeading.pose(matrix(0.0, 0, 50.0), Pose.UPRIGHT))
        assertEquals(Pose.FLAT, CompassHeading.pose(matrix(0.0, 0, 30.0), Pose.UPRIGHT))
    }

    @Test fun filterCrossesNorthWithoutSpinning() {
        val f = HeadingFilter(); f.update(358f, 0.02f)
        repeat(100) { f.update(4f, 0.02f) }
        assertAngle(4.0, f.value, 0.5f)
        assertTrue(f.unwrapped > 360f && f.unwrapped < 365f)
    }

    @Test fun filterDampsJitterButFollowsTurns() {
        val jitter = HeadingFilter(); jitter.update(100f, 0.02f)
        repeat(5) { jitter.update(102f, 0.02f) }
        assertTrue(jitter.value!! - 100f < 0.6f)
        val turn = HeadingFilter(); turn.update(100f, 0.02f)
        repeat(15) { turn.update(190f, 0.02f) }
        assertTrue(abs(190f - turn.value!!) < 10f)
    }

    @Test fun alignmentHysteresis() {
        val g = AlignmentGate()
        assertFalse(g.update(10f)); assertTrue(g.update(2.5f)); assertFalse(g.update(5f)); assertTrue(g.aligned)
        assertFalse(g.update(7f)); assertFalse(g.aligned); assertFalse(g.update(4f)); assertFalse(g.aligned)
    }

    @Test fun qualityStates() {
        assertEquals(Quality.GOOD, CompassHeading.quality(3, 5f, 45f))
        assertEquals(Quality.FAIR, CompassHeading.quality(2, null, 45f))
        assertEquals(Quality.CALIBRATE, CompassHeading.quality(1, null, 45f))
        assertEquals(Quality.CALIBRATE, CompassHeading.quality(3, 40f, 45f))
        assertEquals(Quality.INTERFERENCE, CompassHeading.quality(3, 5f, 120f))
    }

    @Test fun sharjahBearingAndDistance() {
        assertEquals(258.0, Qibla.bearing(25.37, 55.40), 1.0)
        assertEquals(1640.0, Qibla.distanceKm(25.37, 55.40), 30.0)
    }
}
