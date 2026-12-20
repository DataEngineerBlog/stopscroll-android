package com.stopscroll.app

import com.stopscroll.app.core.engine.ScheduleEvaluator
import com.stopscroll.app.data.model.BlockSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ScheduleEvaluatorTest {

    @Test
    fun daytimeWeekdaySchedule_matchesCorrectly() {
        val schedule = BlockSchedule(
            id = "work",
            name = "Work",
            startHour = 9,
            startMinute = 0,
            endHour = 17,
            endMinute = 0,
            daysOfWeek = setOf(1, 2, 3, 4, 5),
            enabled = true
        )
        // Monday 10:30
        val monMorning = ZonedDateTime.of(2026, 12, 21, 10, 30, 0, 0, ZoneId.of("UTC"))
        // Saturday 10:30
        val satMorning = ZonedDateTime.of(2026, 12, 19, 10, 30, 0, 0, ZoneId.of("UTC"))
        // Monday 18:00
        val monEvening = ZonedDateTime.of(2026, 12, 21, 18, 0, 0, 0, ZoneId.of("UTC"))

        assertTrue(ScheduleEvaluator.isScheduleActive(schedule, monMorning))
        assertFalse(ScheduleEvaluator.isScheduleActive(schedule, satMorning))
        assertFalse(ScheduleEvaluator.isScheduleActive(schedule, monEvening))
    }

    @Test
    fun overnightSchedule_matchesLateNightAndEarlyMorning() {
        val bedtime = BlockSchedule(
            id = "bed",
            name = "Bedtime",
            startHour = 22,
            startMinute = 0,
            endHour = 7,
            endMinute = 0,
            daysOfWeek = setOf(1, 2, 3, 4, 5),
            enabled = true
        )
        // Monday 23:15 -> active
        assertTrue(ScheduleEvaluator.isScheduleActive(bedtime, ZonedDateTime.of(2026, 12, 21, 23, 15, 0, 0, ZoneId.of("UTC"))))
        // Tuesday 06:30 (started Monday night) -> active
        assertTrue(ScheduleEvaluator.isScheduleActive(bedtime, ZonedDateTime.of(2026, 12, 22, 6, 30, 0, 0, ZoneId.of("UTC"))))
        // Saturday 06:30 (started Friday night!) -> active
        assertTrue(ScheduleEvaluator.isScheduleActive(bedtime, ZonedDateTime.of(2026, 12, 26, 6, 30, 0, 0, ZoneId.of("UTC"))))
        // Sunday 06:30 (started Saturday, not in set) -> inactive
        assertFalse(ScheduleEvaluator.isScheduleActive(bedtime, ZonedDateTime.of(2026, 12, 27, 6, 30, 0, 0, ZoneId.of("UTC"))))
    }

    @Test
    fun scheduleEncodeDecode_roundTripsCleanly() {
        val original = BlockSchedule(
            id = "abc123",
            name = "Deep Study",
            startHour = 18,
            startMinute = 30,
            endHour = 21,
            endMinute = 15,
            daysOfWeek = setOf(1, 3, 5),
            enabled = true,
            strictOverride = false
        )
        val decoded = BlockSchedule.decode(original.encode())
        assertEquals(original, decoded)
    }
}
