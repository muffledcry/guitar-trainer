package com.muffledcry.guitartrainer.domain

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Pure Kotlin model for optional, local-only practice reminders.
 * Disabled by default. No cloud, no streaks, no punitive copy, no exact-alarm requirement.
 */
data class PracticeReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 19,
    val minute: Int = 0,
    /** ISO day-of-week values (1 = Monday .. 7 = Sunday). */
    val daysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5),
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 8,
    val permissionGranted: Boolean = true,
    val appNotificationsEnabled: Boolean = true,
    val channelEnabled: Boolean = true,
) {
    val canDeliverNotifications: Boolean
        get() = permissionGranted && appNotificationsEnabled && channelEnabled

    fun normalized(): PracticeReminderSettings = copy(
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        daysOfWeek = daysOfWeek.filter { it in 1..7 }.toSet(),
        quietStartHour = quietStartHour.coerceIn(0, 23),
        quietEndHour = quietEndHour.coerceIn(0, 23),
    )
}

object PracticeReminderScheduler {
    fun isInQuietHours(hour: Int, quietStartHour: Int, quietEndHour: Int): Boolean {
        val h = hour.coerceIn(0, 23)
        val start = quietStartHour.coerceIn(0, 23)
        val end = quietEndHour.coerceIn(0, 23)
        if (start == end) return false
        return if (start < end) {
            h in start until end
        } else {
            // Wraps past midnight (e.g. 22:00 -> 08:00).
            h >= start || h < end
        }
    }

    /**
     * Computes the next eligible local reminder instant strictly after [now],
     * or null if reminders are disabled, permission is denied, no days are selected,
     * or the chosen hour falls inside quiet hours.
     */
    fun nextTriggerEpochMillis(
        rawSettings: PracticeReminderSettings,
        now: ZonedDateTime = ZonedDateTime.now(),
    ): Long? {
        val s = rawSettings.normalized()
        if (!s.enabled || !s.canDeliverNotifications || s.daysOfWeek.isEmpty()) return null
        if (isInQuietHours(s.hour, s.quietStartHour, s.quietEndHour)) return null

        val targetTime = LocalTime.of(s.hour, s.minute)
        for (offsetDays in 0L..7L) {
            val candidateDate = now.toLocalDate().plusDays(offsetDays)
            val isoDay = candidateDate.dayOfWeek.value
            if (isoDay !in s.daysOfWeek) continue
            val candidate = ZonedDateTime.of(candidateDate, targetTime, now.zone)
            if (candidate.isAfter(now)) {
                return candidate.toInstant().toEpochMilli()
            }
        }
        return null
    }

    fun dayLabel(isoDay: Int): String = when (DayOfWeek.of(isoDay.coerceIn(1, 7))) {
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
    }

    fun statusSummary(rawSettings: PracticeReminderSettings, schedulingAvailable: Boolean = true): String {
        val s = rawSettings.normalized()
        return when {
            !s.enabled -> "Off (optional — opt in anytime)."
            !s.permissionGranted -> "Notification permission denied. Enable notifications in system settings to receive reminders."
            !s.appNotificationsEnabled -> "App notifications are blocked in system settings."
            !s.channelEnabled -> "Reminder notification channel is muted in system settings."
            !schedulingAvailable -> "Reminder scheduling is unavailable on this device right now."
            s.daysOfWeek.isEmpty() -> "Choose at least one day to enable reminders."
            isInQuietHours(s.hour, s.quietStartHour, s.quietEndHour) ->
                "Chosen time (%02d:%02d) is inside quiet hours (%02d:00–%02d:00). Adjust time or quiet hours."
                    .format(s.hour, s.minute, s.quietStartHour, s.quietEndHour)
            else -> {
                val days = s.daysOfWeek.sorted().joinToString(", ") { dayLabel(it) }
                "Scheduled for %02d:%02d on %s (quiet %02d:00–%02d:00). Skip anytime — no streaks."
                    .format(s.hour, s.minute, days, s.quietStartHour, s.quietEndHour)
            }
        }
    }
}
