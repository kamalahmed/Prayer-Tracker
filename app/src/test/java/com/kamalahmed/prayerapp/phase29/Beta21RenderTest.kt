package com.kamalahmed.prayerapp.phase29

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.MainActivity
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import com.kamalahmed.prayerapp.ui.OnboardedRule
import com.kamalahmed.prayerapp.ui.SeedTrackerRule
import com.kamalahmed.prayerapp.ui.history.nameRes
import com.kamalahmed.prayerapp.history.HistoryRange
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class Beta21Render(private val prefix: String, private val lang: AppLanguage = AppLanguage.ENGLISH) {
    val compose = createAndroidComposeRule<MainActivity>()
    private val setup = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val ctx = ApplicationProvider.getApplicationContext<Context>()
                val repo = SettingsRepository(ctx)
                val db = Room.databaseBuilder(ctx, TrackerDatabase::class.java, "tracker.db")
                    .addMigrations(*TrackerDatabase.MIGRATIONS).allowMainThreadQueries().build()
                val sql = db.openHelper.writableDatabase
                try {
                    sql.beginTransaction()
                    try {
                        for (i in 0..60) {
                            val day = LocalDate.now().minusDays(i.toLong()).toString()
                            sql.execSQL("INSERT OR REPLACE INTO nafl_log(date,itemId,count,pages,minutes) VALUES(?,?,?,?,?)",
                                arrayOf<Any>(day, "quran", 1, 2 + i % 5, 30 + (i % 4) * 25))
                            if (i % 3 != 0) {
                                sql.execSQL("INSERT OR REPLACE INTO nafl_log(date,itemId,count,pages,minutes) VALUES(?,?,?,?,?)",
                                    arrayOf<Any>(day, "fajr_before", 1, 0, 0))
                                sql.execSQL("INSERT OR REPLACE INTO nafl_log(date,itemId,count,pages,minutes) VALUES(?,?,?,?,?)",
                                    arrayOf<Any>(day, "dhikr", 100, 0, 0))
                            }
                            if (i % 2 == 0) sql.execSQL("INSERT INTO qada_entry(prayer,count,date,at) VALUES(?,?,?,?)",
                                arrayOf<Any>("FAJR", 1, day, System.currentTimeMillis()))
                        }
                        sql.execSQL("INSERT OR REPLACE INTO qada_debt(prayer,owed) VALUES('FAJR',80)")
                        sql.setTransactionSuccessful()
                    } finally { sql.endTransaction() }
                    runBlocking { repo.update { it.copy(language = lang.key) } }
                    LanguageManager.set(ctx, lang)
                    base.evaluate()
                } finally {
                    sql.execSQL("DELETE FROM qada_entry")
                    sql.execSQL("DELETE FROM qada_debt")
                    sql.execSQL("DELETE FROM nafl_log")
                    db.close()
                    runBlocking { repo.update { it.copy(language = "en") } }
                    LanguageManager.set(ctx, AppLanguage.ENGLISH)
                    L.reset()
                }
            }
        }
    }
    @get:Rule val chain: RuleChain = RuleChain.outerRule(OnboardedRule()).around(SeedTrackerRule()).around(setup).around(compose)

    private fun t(id: Int) = L.s(id)
    private fun settle() {
        compose.waitForIdle()
        Thread.sleep(150)
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }
    private fun click(id: Int) {
        val text = t(id)
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val nodes = compose.onAllNodes(hasText(text) and hasClickAction())
        nodes.onLast().performClick()
        settle()
    }
    private fun scroller(): SemanticsNodeInteraction {
        val all = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        val nodes = all.fetchSemanticsNodes()
        val index = nodes.indices.maxByOrNull { nodes[it].size.width * nodes[it].size.height } ?: error("No vertical scroller")
        return all[index]
    }
    private fun scrollBy(dy: Float) {
        scroller().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dy) }
        settle()
    }
    private fun top() {
        val s = scroller()
        val value = s.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
        scrollBy(-value)
    }
    private fun section(id: Int) {
        val m = hasText(t(id)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        val node = compose.onAllNodes(m, useUnmergedTree = true).onFirst()
        val y = node.fetchSemanticsNode().positionInRoot.y
        val start = scroller().fetchSemanticsNode().positionInRoot.y
        scrollBy(y - start - 48f)
    }
    private fun period(range: HistoryRange) {
        top()
        click(range.nameRes())
        compose.waitUntil(20_000) {
            compose.onAllNodes(hasText(t(range.nameRes())) and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        settle()
        compose.waitForIdle()
        if (range == HistoryRange.ALL) {
            compose.onAllNodes(hasContentDescription(t(R.string.history_prev))).assertCountEquals(0)
            compose.onAllNodes(hasContentDescription(t(R.string.history_next))).assertCountEquals(0)
        }
    }
    private fun shot(name: String) {
        settle()
        settle()
        val v = compose.activity.window.decorView
        val b = Bitmap.createBitmap(v.width.coerceAtLeast(1), v.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        val dir = File("build/beta21-renders").apply { mkdirs() }
        File(dir, "${prefix}_$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertNull("error on $prefix $name: ${AppErrors.latest.value}", AppErrors.latest.value)
    }

    @Test fun historyScreens() {
        AppErrors.latest.value = null
        settle()
        click(R.string.nav_prayers)
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(t(R.string.prayers_log_qada))).fetchSemanticsNodes().isNotEmpty() }
        shot("prayers")

        click(R.string.prayers_log_qada)
        compose.onAllNodes(hasText(t(R.string.nav_prayers)) and hasClickAction()).assertCountEquals(0)
        shot("log_qada")
        click(R.string.prayers_log_qada)
        click(R.string.prayers_log_nafl)
        shot("log_nafl")
        click(R.string.prayers_log_nafl)

        click(R.string.streaks_title)
        compose.waitUntil(20_000) {
            compose.onAllNodes(hasText(t(R.string.history_subtitle))).fetchSemanticsNodes().isNotEmpty()
        }
        period(HistoryRange.DAY); shot("history_day")
        period(HistoryRange.WEEK); shot("history_week")
        section(R.string.sec_fard); shot("history_week_fard")
        if (prefix != "fold") { section(R.string.sec_quran); shot("history_week_quran") }

        period(HistoryRange.ALL); shot("history_all")
        section(R.string.sec_fard); shot("history_all_scrolled")
        section(R.string.sec_quran); shot("history_all_quran")

        val detail = compose.onAllNodes(hasText(t(R.string.quran_detail)) and hasClickAction()).onFirst()
        detail.performScrollTo().performClick()
        settle()
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasContentDescription(t(R.string.back))).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodes(hasText(t(R.string.nav_prayers)) and hasClickAction()).assertCountEquals(0)
        shot("detail_quran_all")
        compose.onAllNodes(hasContentDescription(t(R.string.back)), useUnmergedTree = true).onFirst().performClick()
        settle()
        compose.onAllNodes(hasText(t(R.string.nav_prayers)) and hasClickAction()).assertCountEquals(1)
    }
}

@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta21PhoneRender : Beta21Render("phone")

@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta21FoldRender : Beta21Render("fold")

@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta21BanglaRender : Beta21Render("bn", AppLanguage.BANGLA)

@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta21BanglaFoldRender : Beta21Render("bn_fold", AppLanguage.BANGLA)
