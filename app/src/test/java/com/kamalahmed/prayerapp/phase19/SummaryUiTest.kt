package com.kamalahmed.prayerapp.phase19

import android.app.Application
import androidx.compose.material3.Surface
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.history.*
import com.kamalahmed.prayerapp.ui.history.*
import com.kamalahmed.prayerapp.tracker.*
import com.kamalahmed.prayerapp.ui.nafl.*
import com.kamalahmed.prayerapp.ui.theme.PrayerTheme
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import java.time.LocalDate

abstract class SummaryUiSmoke {
    @get:Rule val rule=createComposeRule()
    private val sunday=LocalDate.of(2026,11,8)
    private val monday=sunday.minusDays(6)
    private val tracker=(0L..6L).associate { monday.plusDays(it) to Prayer.obligatory.take(if(it==6L) 3 else 5).associateWith { PrayerStatus.ON_TIME } }
    private val logs=(0L..6L).flatMap { n -> listOf(NaflLog(monday.plusDays(n).toString(),"istighfar",100),NaflLog(monday.plusDays(n).toString(),"quran",1,5,15),NaflLog(monday.plusDays(n).toString(),"fajr_before",1)) }
    private fun scroll(text: String)=rule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(text,substring=true))
    @Test fun manyCustomCountersCannotPushTheTapRingOffScreen() {
        val items=NaflDefaults.items.filter { it.isCounter }+(1..50).map { NaflItem("extra_$it","My custom counter number $it",type="COUNTER") }
        val chosen=items.first { it.id=="istighfar" }
        rule.setContent { PrayerTheme { Surface { TasbihContent(TasbihUi(items,chosen,3,3,sunday),{},{},{},{},true,{},false,{},{}) } } }
        rule.onNode(hasContentDescription("Count Istighfar",substring=true)).assertIsDisplayed()
    }
    private fun ui(range: HistoryRange,anchor: LocalDate,today: LocalDate,items: List<NaflItem> = NaflDefaults.items): HistoryUi {
        val input=HistoryInput(tracker,items,logs,mapOf(sunday to mapOf(QadaPrayer.FAJR to 3)),today,emptyList(),monday)
        return HistoryUi(HistoryBuilder.build(input,range,anchor),AppSettings())
    }
    @Test fun dailyCardsKeepUnitsSeparateAndCounterDetailsAreProgressive() {
        rule.setContent { PrayerTheme { Surface { HistoryContent(ui(HistoryRange.DAY,sunday,sunday.plusDays(1)),null,HistoryActions()) } } }
        rule.onAllNodesWithText("Sun, 8 Nov").onFirst().assertExists()
        scroll("reading mark");rule.onNodeWithText("Reading time").assertExists()
        rule.onAllNodesWithText("15 min").onFirst().assertExists()
        scroll("Istighfar");rule.onNodeWithText("Istighfar").assertExists()
        scroll("Counted separately from fard prayers.")
        scroll("Daily summary");rule.onNodeWithContentDescription("Enable daily summary notification").assertIsOff()
        rule.onNode(hasText("9:30 PM",substring=true)).assertExists()
    }
    @Test fun weeklyCardsShowComparisonsBestDayAndClearlyScopedStreaks() {
        rule.setContent { PrayerTheme { Surface { HistoryContent(ui(HistoryRange.WEEK,monday,sunday.plusDays(1)),null,HistoryActions()) } } }
        rule.onNodeWithText("vs the week before").assertExists()
        scroll("Best day:");rule.onNodeWithText("Longest run with all 5: 6 days").assertExists()
        scroll("Weekly summary");rule.onNodeWithContentDescription("Enable weekly summary notification").assertIsOff()
    }
    @Test fun overviewGroupsManyItemsAndDrillsIntoOneWithoutDeletingLogging() {
        val items=NaflDefaults.items+(1..10).map { NaflItem("custom_$it","My counter $it",type="COUNTER") }
        rule.setContent { PrayerTheme { Surface { HistoryContent(ui(HistoryRange.WEEK,monday,sunday,items),null,HistoryActions()) } } }
        scroll("Show 9 more");rule.onNodeWithText("Show 9 more").performClick()
        rule.onNodeWithText("My counter 10").assertExists()
        rule.onNodeWithText("Istighfar").performScrollTo().performClick()
        rule.onNodeWithText("Show daily history").performScrollTo().performClick()
        rule.onNodeWithText("Hide daily history").assertExists()
    }
}
@GraphicsMode(GraphicsMode.Mode.NATIVE) @RunWith(RobolectricTestRunner::class) @Config(sdk=[34],application=Application::class,qualifiers="w411dp-h891dp")
class SummaryPhoneUiTest: SummaryUiSmoke()
@GraphicsMode(GraphicsMode.Mode.NATIVE) @RunWith(RobolectricTestRunner::class) @Config(sdk=[34],application=Application::class,qualifiers="w840dp-h700dp")
class SummaryFoldUiTest: SummaryUiSmoke()
