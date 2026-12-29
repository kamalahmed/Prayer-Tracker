package com.kamalahmed.prayerapp.phase22

import android.app.Application
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.history.*
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.insights.InsightsEngine
import com.kamalahmed.prayerapp.insights.InsightsInput
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.ui.history.*
import com.kamalahmed.prayerapp.ui.qibla.*
import com.kamalahmed.prayerapp.ui.theme.PrayerTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@GraphicsMode(GraphicsMode.Mode.NATIVE) @RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h891dp")
class Phase22UiTest {
    @get:Rule val rule = createComposeRule()
    private val today = LocalDate.of(2026, 11, 11)
    private val tracker = (1L..40L).associate { i ->
        today.minusDays(i) to Prayer.obligatory.associateWith { if (it == Prayer.FAJR && i % 2 == 0L) PrayerStatus.LATE else PrayerStatus.ON_TIME }
    }
    private val logs = (0L..40L).flatMap { i ->
        val d = today.minusDays(i).toString()
        listOf(NaflLog(d, "fajr_before", 1), NaflLog(d, "istighfar", 50), NaflLog(d, "quran", 1, 3, 8))
    }
    private val qada = (0L..40L).associate { today.minusDays(it) to mapOf(QadaPrayer.FAJR to 1) }
    private fun report(range: HistoryRange) = HistoryBuilder.build(
        HistoryInput(tracker, NaflDefaults.items, logs, qada, today, Prayer.obligatory, today.minusDays(40)), range, today)

    @Test fun everyRangeRendersAndPrayerDrillDownLinksToAlarm() {
        var range by mutableStateOf(HistoryRange.DAY)
        var action: CoachAction? = null
        var cycled: Prayer? = null
        rule.setContent {
            PrayerTheme { Surface {
                HistoryContent(HistoryUi(report(range), AppSettings()), null, HistoryActions(range = { range = it }, cycle = { _, p -> cycled = p }, coach = { action = it }))
            } }
        }
        rule.onNodeWithContentDescription("Fajr: Not marked").performScrollTo().performClick()
        assertEquals(Prayer.FAJR, cycled)
        for (r in listOf("Month", "Year", "Week")) {
            rule.onNodeWithText(r).performScrollTo().performClick(); rule.waitForIdle()
            rule.onNodeWithText("BY PRAYER").assertExists()
        }
        rule.onAllNodes(hasText("Fajr") and hasClickAction()).onFirst().performScrollTo().performClick()
        rule.onNodeWithText("ON TIME BY WEEKDAY (%)").assertExists()
        rule.onNodeWithText("Set Fajr alarm").performScrollTo().performClick()
        assertEquals(CoachAction.IQAMAH_ALARM, action)
    }

    @Test fun coachTipsUseResources() {
        val insights = InsightsEngine.build(InsightsInput(tracker, NaflDefaults.items, logs, emptyList(), today, Prayer.obligatory, qadaRemaining = 20))
        var hidden = false
        rule.setContent { PrayerTheme { Surface { CoachCard(CoachUi(insights, false), {}, {}, { hidden = it }) } } }
        rule.onNodeWithText("More tips").performClick()
        rule.onNodeWithText("Made on your phone from your own logs").assertExists()
        rule.onNodeWithText("Hide coach").performClick()
        assertTrue(hidden)
    }

    @Test fun qiblaShowsTurnThenAlignment() {
        var ui by mutableStateOf(QiblaUi(258f, 1648, "Sharjah", 157f, 157f, CompassStatus.OK))
        rule.setContent { PrayerTheme { Surface { QiblaContent(ui) } } }
        rule.onNodeWithText("Qibla is 258° from North").assertExists()
        rule.onNodeWithText("Turn right 101°").assertExists()
        rule.onNodeWithText("Qibla 258° · 1,648 km to Makkah").assertExists()
        ui = ui.copy(heading = 258f, unwrapped = 258f, aligned = true)
        rule.waitForIdle()
        rule.onAllNodesWithText("You're facing the Qibla").onFirst().assertExists()
        ui = ui.copy(status = CompassStatus.NO_MAGNETOMETER, aligned = false)
        rule.waitForIdle()
        rule.onNode(hasText("no magnetic sensor", substring = true)).assertExists()
    }

    @Test fun qiblaSheetsRender() {
        rule.setContent { PrayerTheme { Surface {
            QiblaCalibrateSheet(QiblaUi(258f, 1648, "Sharjah", 0f, 0f, CompassStatus.CALIBRATE, CompassHeading.Quality.CALIBRATE, field = 45f)) {}
        } } }
        rule.onNodeWithText("Calibrate the compass").assertExists()
        rule.onNodeWithText("Low").assertExists()
    }

    @Test fun qiblaHelpSheetRenders() {
        var on: Boolean? = null
        rule.setContent { PrayerTheme { Surface { QiblaHelpSheet(true, { on = it }) {} } } }
        rule.onNodeWithText("Either hand").assertExists()
        rule.onNodeWithContentDescription("Haptics (shared with Tasbih and Qada)").performScrollTo().performClick()
        assertEquals(false, on)
    }
}
