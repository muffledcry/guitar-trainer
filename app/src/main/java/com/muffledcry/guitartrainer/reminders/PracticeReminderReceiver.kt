package com.muffledcry.guitartrainer.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.muffledcry.guitartrainer.MainActivity
import com.muffledcry.guitartrainer.domain.PracticeReminderScheduler
import com.muffledcry.guitartrainer.domain.PracticeReminderSettings
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.abs

/**
 * Local-only, non-exact practice reminder receiver and scheduler.
 * Revalidates opt-in, selected weekday, quiet hours, drift window, runtime permission,
 * app-level notifications, and channel importance on every delivery.
 */
class PracticeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val settings = PracticeReminderPlatform.load(context)
        if (action == Intent.ACTION_TIME_CHANGED || action == Intent.ACTION_TIMEZONE_CHANGED) {
            PracticeReminderPlatform.syncSchedule(context, settings)
            return
        }
        val now = ZonedDateTime.now()
        if (!shouldDeliverNow(settings, now)) {
            PracticeReminderPlatform.syncSchedule(context, settings)
            return
        }
        PracticeReminderPlatform.ensureChannel(context)
        if (!PracticeReminderPlatform.isChannelEnabled(context)) {
            PracticeReminderPlatform.syncSchedule(context, settings)
            return
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Guitar Trainer — ready when you are")
            .setContentText("A relaxed 3-minute session is waiting whenever you have time.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(NOTIFICATION_ID, notification)
        // Re-arm the next inexact reminder for the following eligible day.
        PracticeReminderPlatform.syncSchedule(context, settings)
    }

    companion object {
        const val CHANNEL_ID = "practice_reminders_local"
        private const val NOTIFICATION_ID = 1401
        private const val REQUEST_CODE_OPEN = 1402
        private const val MAX_DELAY_DRIFT_MINUTES = 60

        /**
         * Pure revalidation helper used on delayed delivery so obsolete alarms never fire.
         */
        fun shouldDeliverNow(settings: PracticeReminderSettings, now: ZonedDateTime): Boolean {
            val s = settings.normalized()
            if (!s.enabled || !s.canDeliverNotifications || s.daysOfWeek.isEmpty()) return false
            if (now.dayOfWeek.value !in s.daysOfWeek) return false
            if (PracticeReminderScheduler.isInQuietHours(now.hour, s.quietStartHour, s.quietEndHour)) return false
            val targetMinutes = s.hour * 60 + s.minute
            val nowMinutes = now.toLocalTime().let(LocalTime::toSecondOfDay) / 60
            return abs(nowMinutes - targetMinutes) <= MAX_DELAY_DRIFT_MINUTES
        }
    }
}

object PracticeReminderPlatform {
    private const val PREFS_NAME = "guitar_trainer_reminders"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_DAYS = "days_csv"
    private const val KEY_QUIET_START = "quiet_start"
    private const val KEY_QUIET_END = "quiet_end"
    private const val REQUEST_CODE_ALARM = 1403

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun areAppNotificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun isChannelEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return true
        val channel = manager.getNotificationChannel(PracticeReminderReceiver.CHANNEL_ID) ?: return true
        return channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun load(context: Context): PracticeReminderSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Distinguish absent preference (default Mon–Fri) from an explicitly saved empty selection ("").
        val days = if (prefs.contains(KEY_DAYS)) {
            val raw = prefs.getString(KEY_DAYS, "").orEmpty()
            if (raw.isBlank()) {
                emptySet()
            } else {
                raw.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()
            }
        } else {
            setOf(1, 2, 3, 4, 5)
        }
        return PracticeReminderSettings(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            hour = prefs.getInt(KEY_HOUR, 19),
            minute = prefs.getInt(KEY_MINUTE, 0),
            daysOfWeek = days,
            quietStartHour = prefs.getInt(KEY_QUIET_START, 22),
            quietEndHour = prefs.getInt(KEY_QUIET_END, 8),
            permissionGranted = hasNotificationPermission(context),
            appNotificationsEnabled = areAppNotificationsEnabled(context),
            channelEnabled = isChannelEnabled(context),
        ).normalized()
    }

    fun save(context: Context, settings: PracticeReminderSettings) {
        val s = settings.normalized()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, s.enabled)
            .putInt(KEY_HOUR, s.hour)
            .putInt(KEY_MINUTE, s.minute)
            .putString(KEY_DAYS, s.daysOfWeek.sorted().joinToString(","))
            .putInt(KEY_QUIET_START, s.quietStartHour)
            .putInt(KEY_QUIET_END, s.quietEndHour)
            .apply()
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            PracticeReminderReceiver.CHANNEL_ID,
            "Optional Practice Reminders",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Gentle, local-only practice reminders you opt into."
        }
        manager.createNotificationChannel(channel)
    }

    /**
     * Schedules or cancels the local inexact reminder alarm. Returns true if scheduling succeeded
     * or cancellation completed cleanly; false if AlarmManager was unavailable.
     */
    fun syncSchedule(context: Context, rawSettings: PracticeReminderSettings): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        val pendingIntent = alarmPendingIntent(context)
        val settings = rawSettings.normalized().copy(
            permissionGranted = hasNotificationPermission(context),
            appNotificationsEnabled = areAppNotificationsEnabled(context),
            channelEnabled = isChannelEnabled(context),
        )
        val nextMs = PracticeReminderScheduler.nextTriggerEpochMillis(settings)
        if (nextMs == null) {
            alarmManager.cancel(pendingIntent)
            return true
        }
        return try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMs, pendingIntent)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(alarmPendingIntent(context))
    }

    private fun alarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PracticeReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
