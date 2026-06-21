package com.jackson.workoutapp

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScheduleResolverTest {
    @Test
    fun selectsTodaysWorkout() {
        val today = ScheduleResolver.today(sampleProgram(), LocalDate(2026, 6, 8))

        assertEquals(Weekday.Monday, today.day)
        assertEquals("Full Body", today.workout?.name)
    }

    @Test
    fun returnsRestDayWhenNoWorkoutScheduled() {
        val today = ScheduleResolver.today(sampleProgram(), LocalDate(2026, 6, 9))

        assertEquals(Weekday.Tuesday, today.day)
        assertNull(today.workout)
    }

    @Test
    fun replacedProgramChangesSchedule() {
        val replacement = sampleProgram().copy(
            workouts = listOf(sampleProgram().workouts.first().copy(id = "strength", name = "Strength Day")),
            schedule = listOf(ScheduledWorkout(Weekday.Tuesday, "strength")),
        )

        val monday = ScheduleResolver.today(replacement, LocalDate(2026, 6, 8))
        val tuesday = ScheduleResolver.today(replacement, LocalDate(2026, 6, 9))

        assertNull(monday.workout)
        assertEquals("Strength Day", tuesday.workout?.name)
    }
}
