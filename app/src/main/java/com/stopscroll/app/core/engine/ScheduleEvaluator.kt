package com.stopscroll.app.core.engine

import com.stopscroll.app.data.model.BlockSchedule
import java.time.ZonedDateTime

object ScheduleEvaluator {

    /**
     * Evaluates whether [schedule] is active at [now].
     * Correctly handles overnight schedules such as 22:00 – 07:00.
     */
    fun isScheduleActive(schedule: BlockSchedule, now: ZonedDateTime): Boolean {
        if (!schedule.enabled || schedule.daysOfWeek.isEmpty()) return false

        val startMinutes = schedule.startHour * 60 + schedule.startMinute
        val endMinutes = schedule.endHour * 60 + schedule.endMinute
        val currentMinutes = now.hour * 60 + now.minute
        val today = now.dayOfWeek.value // 1=Mon .. 7=Sun
        val yesterday = if (today == 1) 7 else today - 1

        return if (startMinutes <= endMinutes) {
            today in schedule.daysOfWeek && currentMinutes in startMinutes until endMinutes
        } else {
            // Overnight window: either late tonight (today) or early morning (started yesterday)
            (today in schedule.daysOfWeek && currentMinutes >= startMinutes) ||
                (yesterday in schedule.daysOfWeek && currentMinutes < endMinutes)
        }
    }

    fun activeSchedules(schedules: List<BlockSchedule>, now: ZonedDateTime): List<BlockSchedule> =
        schedules.filter { isScheduleActive(it, now) }

    fun hasActiveStrictSchedule(schedules: List<BlockSchedule>, now: ZonedDateTime): Boolean =
        schedules.any { it.strictOverride && isScheduleActive(it, now) }
}
