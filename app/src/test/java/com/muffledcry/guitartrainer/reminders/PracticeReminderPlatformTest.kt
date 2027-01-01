package com.muffledcry.guitartrainer.reminders

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.muffledcry.guitartrainer.domain.PracticeReminderScheduler
import com.muffledcry.guitartrainer.domain.PracticeReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class PracticeReminderPlatformTest {
    private val utc: ZoneId = ZoneId.of("UTC")

    @Test
    fun loadDistinguishesAbsentDaysFromExplicitEmptySelection() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        context.getSharedPreferences("guitar_trainer_reminders", Context.MODE_PRIVATE).edit().clear().commit()

        // Absent preference defaults to Mon–Fri (1..5).
        val initial = PracticeReminderPlatform.load(context)
        assertEquals(setOf(1, 2, 3, 4, 5), initial.daysOfWeek)

        // Explicitly saved empty selection must STAY empty after reload!
        PracticeReminderPlatform.save(context, initial.copy(enabled = true, daysOfWeek = emptySet()))
        val reloaded = PracticeReminderPlatform.load(context)
        assertTrue(reloaded.daysOfWeek.isEmpty())
    }

    @Test
    fun delayedDeliveryRevalidatesOptInDayQuietHoursDriftAndAvailability() {
        val thu1900 = ZonedDateTime.of(2026, 12, 31, 19, 0, 0, 0, utc) // Thursday = 4
        val thu2030 = ZonedDateTime.of(2026, 12, 31, 20, 30, 0, 0, utc) // +90 min drift
        val fri1900 = ZonedDateTime.of(2027, 1, 1, 19, 0, 0, 0, utc) // Friday = 5
        val base = PracticeReminderSettings(enabled = true, hour = 19, minute = 0, daysOfWeek = setOf(4))

        assertTrue(PracticeReminderReceiver.shouldDeliverNow(base, thu1900))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base.copy(enabled = false), thu1900))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base, fri1900))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base, thu2030))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base.copy(appNotificationsEnabled = false), thu1900))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base.copy(channelEnabled = false), thu1900))
        assertFalse(PracticeReminderReceiver.shouldDeliverNow(base.copy(permissionGranted = false), thu1900))
        assertTrue(PracticeReminderScheduler.statusSummary(base.copy(appNotificationsEnabled = false)).contains("App notifications are blocked"))
        assertTrue(PracticeReminderScheduler.statusSummary(base.copy(channelEnabled = false)).contains("channel is muted"))
    }
}
