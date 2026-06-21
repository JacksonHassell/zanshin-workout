package com.jackson.workoutapp

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class TodayWorkout(
    val day: Weekday,
    val workout: WorkoutDefinition?,
)

object ScheduleResolver {
    fun today(
        program: ProgramConfig?,
        date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    ): TodayWorkout {
        val weekday = date.dayOfWeek.toAppWeekday()
        if (program == null) return TodayWorkout(weekday, null)
        val scheduled = program.schedule.firstOrNull { it.day == weekday } ?: return TodayWorkout(weekday, null)
        return TodayWorkout(weekday, program.workouts.firstOrNull { it.id == scheduled.workoutId })
    }

    fun week(program: ProgramConfig?): List<TodayWorkout> {
        return Weekday.entries.map { day ->
            val workout = program?.schedule
                ?.firstOrNull { it.day == day }
                ?.let { scheduled -> program.workouts.firstOrNull { it.id == scheduled.workoutId } }
            TodayWorkout(day, workout)
        }
    }
}

private fun kotlinx.datetime.DayOfWeek.toAppWeekday(): Weekday = when (this) {
    kotlinx.datetime.DayOfWeek.MONDAY -> Weekday.Monday
    kotlinx.datetime.DayOfWeek.TUESDAY -> Weekday.Tuesday
    kotlinx.datetime.DayOfWeek.WEDNESDAY -> Weekday.Wednesday
    kotlinx.datetime.DayOfWeek.THURSDAY -> Weekday.Thursday
    kotlinx.datetime.DayOfWeek.FRIDAY -> Weekday.Friday
    kotlinx.datetime.DayOfWeek.SATURDAY -> Weekday.Saturday
    kotlinx.datetime.DayOfWeek.SUNDAY -> Weekday.Sunday
}
