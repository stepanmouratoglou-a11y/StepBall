package com.stepan.stepball

import com.stepan.stepball.data.StreakReminderManager
import com.stepan.stepball.data.StreakReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class StreakReminderSchedulerTest {

    private val utc = ZoneId.of("UTC")

    @Test
    fun schedulesLaterTodayWhenTargetTimeIsInFuture() {
        val now = ZonedDateTime.of(2026, 12, 27, 14, 30, 15, 0, utc)
        val triggerMillis = StreakReminderManager.computeNextTriggerMillis(
            hour = 20,
            minute = 15,
            now = now
        )
        val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMillis), utc)

        assertEquals(2026, trigger.year)
        assertEquals(12, trigger.monthValue)
        assertEquals(27, trigger.dayOfMonth)
        assertEquals(20, trigger.hour)
        assertEquals(15, trigger.minute)
        assertEquals(0, trigger.second)
    }

    @Test
    fun schedulesTomorrowWhenTargetTimeHasPassedOrMatchesNow() {
        val now = ZonedDateTime.of(2026, 12, 27, 20, 15, 0, 0, utc)
        val triggerMillis = StreakReminderManager.computeNextTriggerMillis(
            hour = 20,
            minute = 15,
            now = now
        )
        val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMillis), utc)

        assertEquals(28, trigger.dayOfMonth)
        assertEquals(20, trigger.hour)
        assertEquals(15, trigger.minute)
    }

    @Test
    fun forceNextDayAlwaysPushesToTomorrow() {
        val now = ZonedDateTime.of(2026, 12, 27, 8, 0, 0, 0, utc)
        val triggerMillis = StreakReminderManager.computeNextTriggerMillis(
            hour = 20,
            minute = 0,
            now = now,
            forceNextDay = true
        )
        val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMillis), utc)

        assertEquals(28, trigger.dayOfMonth)
        assertEquals(20, trigger.hour)
        assertEquals(0, trigger.minute)
    }

    @Test
    fun hasPlayedTodayChecksIsoLocalDate() {
        val today = LocalDate.of(2026, 12, 27)
        assertTrue(StreakReminderManager.hasPlayedToday("2026-12-27", today))
        assertFalse(StreakReminderManager.hasPlayedToday("2026-12-26", today))
        assertFalse(StreakReminderManager.hasPlayedToday("", today))
        assertFalse(StreakReminderManager.hasPlayedToday("invalid", today))
    }

    @Test
    fun formattedTimeRespects24HourSetting() {
        val settings = StreakReminderSettings(enabled = true, hour = 20, minute = 5)
        assertEquals("20:05", settings.formattedTime(is24Hour = true))
        assertTrue(settings.formattedTime(is24Hour = false).startsWith("8:05"))
    }
}
