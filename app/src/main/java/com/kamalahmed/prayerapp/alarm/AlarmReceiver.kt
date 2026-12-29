package com.kamalahmed.prayerapp.alarm

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.kamalahmed.prayerapp.core.model.NotifyMode
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import com.kamalahmed.prayerapp.core.safety.CrashLog
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.core.safety.launchAsync
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/** Receives exact alarms for prayers, reminders, iqama and snooze. */
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var settings: SettingsRepository
    @Inject lateinit var scheduler: AlarmScheduler
    @Inject lateinit var hooks: AlarmHooks

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action?.removePrefix(AlarmScheduler.ACTION_PREFIX) ?: return
        val type = AlarmType.entries.firstOrNull { it.name == action } ?: return
        val prayer = Prayer.entries.firstOrNull { it.name == intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER) } ?: return
        val prayerTime = intent.getLongExtra(AlarmScheduler.EXTRA_PRAYER_TIME, System.currentTimeMillis())
        val at = intent.getLongExtra(AlarmScheduler.EXTRA_AT, System.currentTimeMillis())
        launchAsync("AlarmReceiver") {
            try {
                val s = settings.current()
                Channels.create(context)
                // Ignore alarms delivered very late (device was off / time jumped): don't blast the adhan at a wrong time.
                val lateMs = System.currentTimeMillis() - at
                val stale = lateMs > STALE_MS
                val zone = runCatching { ZoneId.of(s.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
                val timeText = TimeFormat.time(Instant.ofEpochMilli(prayerTime).atZone(zone), s.use24h)
                if (!stale) when (type) {
                    AlarmType.PRAYER, AlarmType.SNOOZE -> onPrayer(context, s.mode(prayer), prayer, prayerTime, timeText, s.iqamaEnabled, Iqamah.time(s,prayer,Instant.ofEpochMilli(prayerTime).atZone(zone))?.toInstant()?.toEpochMilli(), type == AlarmType.SNOOZE)
                    AlarmType.REMINDER -> context.notifySafely(
                        NotificationIds.reminder(prayer.ordinal),
                        baseNotification(context, Channels.REMINDER, L.s(R.string.alarm_receiver_in_min, L.arg(prayer.displayName), L.arg(s.preReminderMinutes)), L.s(R.string.alarm_receiver_at, L.arg(prayer.displayName), L.arg(timeText)))
                            .setCategory(NotificationCompat.CATEGORY_REMINDER)
                            .setTimeoutAfter(s.preReminderMinutes * 60_000L),
                    )
                    AlarmType.IQAMA -> Unit // legacy boundary refresh; audible notices are separately opt-in
                    AlarmType.IQAMA_NOTICE -> {
                        val adhan = Instant.ofEpochMilli(prayerTime).atZone(zone)
                        val iq = Iqamah.time(s,prayer,adhan)
                        if (iq != null && Iqamah.enabled(s,prayer,adhan)) onIqamah(context, s, prayer, adhan, iq)
                    }
                }
            } finally {
                // Always re-arm the next alarms, even if showing this one failed; otherwise one bad alarm
                // (e.g. a foreground-service start refused by the OS) would silence every later prayer.
                if (type != AlarmType.SNOOZE) guard("AlarmReceiver", "rescheduleAll") { scheduler.rescheduleAll() }
                guard("AlarmReceiver", "hooks.onAlarm") { hooks.onAlarm(type, prayer) }
            }
        }
    }

    /** Before-iqamah alert: full alarm via the shared sound service, or the user's chosen quiet notification. */
    private fun onIqamah(ctx: Context, s: com.kamalahmed.prayerapp.data.settings.AppSettings, prayer: Prayer, adhan: java.time.ZonedDateTime, iq: java.time.ZonedDateTime) {
        val name = Iqamah.label(s,prayer,adhan)
        val lead = Iqamah.lead(s,prayer,adhan)
        val title = iqamahTitle(name, lead)
        val text = L.s(R.string.alarm_receiver_iqamah_at, L.arg(TimeFormat.time(iq, s.use24h)))
        val iqMillis = iq.toInstant().toEpochMilli()
        if (Iqamah.alarm(s,prayer,adhan)) {
            try {
                ContextCompat.startForegroundService(ctx, AdhanService.iqamahIntent(ctx, prayer, adhan.toInstant().toEpochMilli(), iqMillis))
                return
            } catch (e: Exception) {
                CrashLog.nonFatal("AlarmReceiver", "Iqamah alarm service refused, using alarm-channel notification", e)
            }
        }
        val channel = if (Iqamah.alarm(s,prayer,adhan)) Channels.IQAMAH_ALARM else Channels.BEEP
        ctx.notifySafely(NotificationIds.iqamahNotice(prayer.ordinal),
            baseNotification(ctx, channel, title, text).setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_HIGH).setTimeoutAfter(maxOf(lead, 10) * 60_000L))
    }

    private fun onPrayer(
        ctx: Context, mode: NotifyMode, prayer: Prayer, prayerTime: Long, timeText: String,
        iqamaOn: Boolean, iqamaEnd: Long?, snoozed: Boolean,
    ) {
        val id = NotificationIds.prayer(prayer.ordinal)
        when (if (snoozed) NotifyMode.ADHAN else mode) {
            NotifyMode.OFF -> return
            NotifyMode.SILENT -> ctx.notifySafely(id, prayerNotification(ctx, Channels.SILENT, prayer, prayerTime, timeText))
            NotifyMode.BEEP -> ctx.notifySafely(id, prayerNotification(ctx, Channels.BEEP, prayer, prayerTime, timeText))
            NotifyMode.ADHAN -> try {
                ContextCompat.startForegroundService(ctx, AdhanService.playIntent(ctx, prayer, prayerTime))
            } catch (e: Exception) {
                // Android 12+ can refuse a foreground-service start (ForegroundServiceStartNotAllowedException);
                // still alert the user with a sounding notification instead of failing silently.
                CrashLog.nonFatal("AlarmReceiver", "Adhan service start refused, falling back to notification", e)
                ctx.notifySafely(id, prayerNotification(ctx, Channels.BEEP, prayer, prayerTime, timeText))
            }
        }
        if (iqamaOn && prayer.isPrayer && iqamaEnd != null && iqamaEnd > System.currentTimeMillis() && !snoozed) {
            val end = iqamaEnd
            val iqamaMin = ((end - prayerTime) / 60_000L).coerceAtLeast(0)
            ctx.notifySafely(
                NotificationIds.iqama(prayer.ordinal),
                baseNotification(ctx, Channels.IQAMA, L.s(R.string.alarm_receiver_iqama_countdown, L.arg(prayer.displayName)), L.s(R.string.alarm_receiver_iqama_in_min, L.arg(iqamaMin)))
                    .setWhen(end).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
                    .setOngoing(false).setTimeoutAfter((end - System.currentTimeMillis()).coerceAtLeast(1000)),
            )
        }
    }

    private fun prayerNotification(ctx: Context, channel: String, prayer: Prayer, prayerTime: Long, timeText: String) =
        baseNotification(ctx, channel, L.s(R.string.alarm_receiver_it_s_time_for, L.arg(prayer.displayName)), timeText)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setWhen(prayerTime).setShowWhen(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .apply {
                if (prayer.isPrayer) addAction(0, L.s(R.string.alarm_receiver_prayed),
                    com.kamalahmed.prayerapp.tracker.MarkPrayedReceiver.pendingIntent(ctx, prayer, prayerTime, NotificationIds.prayer(prayer.ordinal)))
            }

    companion object {
        const val STALE_MS = 30 * 60_000L
        fun iqamahTitle(name: String, lead: Int) = if (lead == 0) L.s(R.string.alarm_receiver_iqamah_now, name.toString()) else L.s(R.string.alarm_receiver_iqamah_in_min, name.toString(), L.arg(lead))
    }
}

/** Extension point for other features (tracker, widgets) to react to alarms. */
interface AlarmHooks {
    suspend fun onAlarm(type: AlarmType, prayer: Prayer)
    suspend fun onSystemChange()
}
