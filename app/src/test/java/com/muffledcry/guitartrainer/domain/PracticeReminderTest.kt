package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class PracticeReminderTest {
    private val utc: ZoneId = ZoneId.of("UTC")

    @Test
    fun defaultsAreDisabledAndSupportive() {
        val defaults = PracticeReminderSettings()
        assertFalse(defaults.enabled)
        assertNull(PracticeReminderScheduler.nextTriggerEpochMillis(defaults, ZonedDateTime.of(2026, 12, 31, 10, 0, 0, 0, utc)))
        assertTrue(PracticeReminderScheduler.statusSummary(defaults).contains("Off"))
    }

    @Test
    fun quietHoursWrapAcrossMidnight() {
        assertTrue(PracticeReminderScheduler.isInQuietHours(22, 22, 8))
        assertTrue(PracticeReminderScheduler.isInQuietHours(23, 22, 8))
        assertTrue(PracticeReminderScheduler.isInQuietHours(0, 22, 8))
        assertTrue(PracticeReminderScheduler.isInQuietHours(7, 22, 8))
        assertFalse(PracticeReminderScheduler.isInQuietHours(8, 22, 8))
        assertFalse(PracticeReminderScheduler.isInQuietHours(19, 22, 8))
        assertFalse(PracticeReminderScheduler.isInQuietHours(21, 22, 8))
    }

    @Test
    fun quietHoursAndDeniedPermissionPreventSchedulingWithTruthfulCopy() {
        val now = ZonedDateTime.of(2026, 12, 31, 10, 0, 0, 0, utc)
        val inQuiet = PracticeReminderSettings(enabled = true, hour = 23, minute = 0, quietStartHour = 22, quietEndHour = 8)
        assertNull(PracticeReminderScheduler.nextTriggerEpochMillis(inQuiet, now))
        assertTrue(PracticeReminderScheduler.statusSummary(inQuiet).contains("quiet hours"))

        val denied = PracticeReminderSettings(enabled = true, hour = 19, permissionGranted = false)
        assertNull(PracticeReminderScheduler.nextTriggerEpochMillis(denied, now))
        assertTrue(PracticeReminderScheduler.statusSummary(denied).contains("permission denied"))

        val noDays = PracticeReminderSettings(enabled = true, hour = 19, daysOfWeek = emptySet())
        assertNull(PracticeReminderScheduler.nextTriggerEpochMillis(noDays, now))
    }

    @Test
    fun schedulesNextEligibleDayAndRollsForwardAfterTargetTime() {
        // Thursday 2026-12-31 19:30 UTC (ISO day 4)
        val now = ZonedDateTime.of(2026, 12, 31, 19, 30, 0, 0, utc)
        val settings = PracticeReminderSettings(
            enabled = true,
            hour = 19,
            minute = 0,
            daysOfWeek = setOf(4, 6), // Thursday & Saturday
        )
        val triggerMs = PracticeReminderScheduler.nextTriggerEpochMillis(settings, now)
        assertNotNull(triggerMs)
        val expectedSaturday = ZonedDateTime.of(2027, 1, 2, 19, 0, 0, 0, utc).toInstant().toEpochMilli()
        assertEquals(expectedSaturday, triggerMs)
        assertTrue(PracticeReminderScheduler.statusSummary(settings).contains("no streaks"))
    }
}
