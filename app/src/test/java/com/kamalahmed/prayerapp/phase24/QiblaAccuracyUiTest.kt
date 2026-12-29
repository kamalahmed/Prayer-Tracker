package com.kamalahmed.prayerapp.phase24

import android.app.Application
import android.content.Context
import android.hardware.GeomagneticField
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.ui.qibla.*
import com.kamalahmed.prayerapp.ui.theme.PrayerTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE) @RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h891dp")
class QiblaAccuracyUiTest {
    @get:Rule val rule = createComposeRule()
    private val ctx = ApplicationProvider.getApplicationContext<Context>()
    @After fun reset() = L.reset()

    @Test fun interferenceBlocksAlignmentAndOffersFix() {
        L.apply(ctx, AppLanguage.ENGLISH)
        var fixed = 0
        var ui by mutableStateOf(QiblaUi(258f, 1648, "Sharjah", 258f, 258f, CompassStatus.INTERFERENCE, CompassHeading.Quality.INTERFERENCE, 20, aligned = true, field = 90f))
        rule.setContent { PrayerTheme { Surface { QiblaContent(ui, onCalibrate = { fixed++ }) } } }
        rule.onAllNodesWithText("You're facing the Qibla").assertCountEquals(0)
        rule.onNodeWithText("Compass not reliable").assertExists()
        rule.onAllNodesWithText("Accuracy", substring = true).assertCountEquals(0)
        rule.onNodeWithText("Fix compass").performScrollTo().performClick()
        assertEquals(1, fixed)
        ui = ui.copy(status = CompassStatus.CALIBRATE, quality = CompassHeading.Quality.CALIBRATE)
        rule.waitForIdle()
        rule.onAllNodesWithText("You're facing the Qibla").assertCountEquals(0)
        ui = ui.copy(status = CompassStatus.OK, quality = CompassHeading.Quality.GOOD)
        rule.waitForIdle()
        rule.onAllNodesWithText("You're facing the Qibla").onFirst().assertExists()
    }

    @Test fun longPressHelpOpensDiagnostics() {
        L.apply(ctx, AppLanguage.ENGLISH)
        var help = 0; var diag = 0
        rule.setContent { PrayerTheme { Surface { QiblaContent(QiblaUi(258f, 1648, "Sharjah", 100f, 100f, CompassStatus.OK), onHelp = { help++ }, onDiagnostics = { diag++ }) } } }
        rule.onNodeWithContentDescription("How to find the Qibla").performTouchInput { longClick() }
        rule.waitForIdle()
        assertEquals(1, diag); assertEquals(0, help)
        rule.onNodeWithContentDescription("How to find the Qibla").performClick()
        assertEquals(1, help)
    }

    private val sample = CompassDiagnostics("Rotation Vector (Samsung)", 11, 110f, 140f, 142f, 2f, 30f, 48.5f, 3, 3, null, 12f, -3f, 1, 0, 700, 800, 180f, true)

    @Test fun diagnosticsPanelShowsRawValues() {
        L.apply(ctx, AppLanguage.ENGLISH)
        rule.setContent { PrayerTheme { Surface { QiblaDiagnosticsSheet(sample, QiblaUi(258f, 1648, "Sharjah", 142f, 142f, CompassStatus.CALIBRATE, CompassHeading.Quality.CALIBRATE)) {} } } }
        rule.onNodeWithText("Compass diagnostics").assertExists()
        rule.onNodeWithText("110.0°").assertExists()
        rule.onNodeWithText("140.0°").assertExists()
        rule.onNodeWithText("48.5 µT").assertExists()
        rule.onNodeWithText("Unfolded (180.0°)").assertExists()
        rule.onNodeWithText("90°").assertExists()
    }

    @Test fun diagnosticsRowsAreTranslated() {
        L.apply(ctx, AppLanguage.BANGLA)
        val rows = diagnosticRows(sample, QiblaUi(258f, 1648, "Sharjah", 142f, 142f, CompassStatus.OK))
        assertTrue(rows.any { it.second == "১১০.০°" })
        assertTrue(rows.all { (k, _) -> k.any { it in '\u0980'..'\u09FF' } })
    }

    @Test fun readingTrustFollowsQuality() {
        val r = CompassReading()
        r.source = CompassSource.ROTATION_VECTOR; r.gotData = true; r.accuracy = 3; r.field = 45f
        r.lastSampleAt = r.now
        assertTrue(r.trusted)
        r.field = 80f
        assertFalse(r.trusted); assertEquals(20, r.accuracyPct)
        r.field = 45f; r.accuracy = 1
        assertFalse(r.trusted)
        r.accuracy = 3; r.drifting = true
        assertFalse(r.trusted)
        r.drifting = false; r.now = r.lastSampleAt + CompassReading.STALE_MS + 1
        assertFalse(r.trusted)
    }

    @Test fun sharjahDeclinationIsSmallAndEast() {
        val d = GeomagneticField(25.35f, 55.4f, 0f, 1_798_000_000_000L).declination
        assertTrue("declination $d", d in 0.5f..4f)
        assertEquals(102f, CompassMath.trueHeading(100f, 2f), 0.01f)
    }
}
