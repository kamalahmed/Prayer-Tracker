package com.kamalahmed.prayerapp.phase26

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.alarm.Channels
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.nafl.QuranReminders
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BanglaAlarmTest {
    private val ctx = ApplicationProvider.getApplicationContext<Context>()
    @After fun reset() = L.reset()

    @Test fun banglaUsesTheNewAlarmWord() {
        val old = "অ্যালার্ম"
        val bn = File("src/main/res/values-bn/strings.xml").readText()
        assertFalse(bn.contains(old))
        assertEquals(49, Regex("এলার্ম").findAll(bn).count())
        val elsewhere = File("src/main").walkTopDown().filter { it.isFile && it.extension in setOf("xml", "kt") }
            .filter { it.readText().contains(old) }.map { it.path }.toList()
        assertTrue(elsewhere.toString(), elsewhere.isEmpty())
    }

    @Test fun existingChannelsPickUpTheNewName() {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val db = Room.inMemoryDatabaseBuilder(ctx, TrackerDatabase::class.java).allowMainThreadQueries().build()
        try {
            val quran = QuranReminders(ctx, db.nafl())
            L.apply(ctx, AppLanguage.BANGLA)
            quran.refreshChannels()
            assertNull("no new channels for people who never used them", nm.getNotificationChannel(QuranReminders.SOUND))

            nm.createNotificationChannel(NotificationChannel(Channels.IQAMAH_ALARM, "ইকামতের আগের অ্যালার্ম", NotificationManager.IMPORTANCE_HIGH))
            nm.createNotificationChannel(NotificationChannel(QuranReminders.SOUND, "কুরআন রিমাইন্ডার (অ্যালার্মের শব্দ)", NotificationManager.IMPORTANCE_HIGH))
            Channels.create(ctx)
            quran.refreshChannels()
            assertEquals("ইকামতের আগের এলার্ম", nm.getNotificationChannel(Channels.IQAMAH_ALARM).name.toString())
            assertTrue(nm.getNotificationChannel(Channels.IQAMAH_ALARM).description.contains("এলার্ম"))
            assertEquals("কুরআন রিমাইন্ডার (এলার্মের শব্দ)", nm.getNotificationChannel(QuranReminders.SOUND).name.toString())
        } finally { db.close() }
    }
}
