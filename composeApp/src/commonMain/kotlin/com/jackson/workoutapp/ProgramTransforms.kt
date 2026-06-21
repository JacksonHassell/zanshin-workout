package com.jackson.workoutapp

import kotlin.math.roundToInt

object ProgramTransforms {
    /**
     * Rebuilds the schedule onto a new set of weekdays, keeping the existing
     * workout rotation (in scheduled-day order) so a profile day change actually
     * moves the week instead of silently doing nothing.
     */
    fun remapSchedule(program: ProgramConfig, days: List<Weekday>): ProgramConfig {
        if (days.isEmpty()) return program
        val rotation = program.schedule
            .sortedBy { it.day.ordinal }
            .map { it.workoutId }
            .distinct()
            .ifEmpty { program.workouts.map { it.id } }
        if (rotation.isEmpty()) return program
        return program.copy(
            schedule = days.sortedBy { it.ordinal }.mapIndexed { index, day ->
                ScheduledWorkout(day, rotation[index % rotation.size])
            },
        )
    }

    /** Converts every prescribed weight in the program between unit systems. */
    fun convertWeights(program: ProgramConfig, from: UnitSystem, to: UnitSystem): ProgramConfig {
        if (from == to) return program
        fun ExerciseBlock.converted() = copy(targetWeight = targetWeight?.let { convertWeight(it, from, to) })
        return program.copy(
            workouts = program.workouts.map { workout ->
                workout.copy(
                    warmup = workout.warmup.map { it.converted() },
                    exercises = workout.exercises.map { it.converted() },
                    cooldown = workout.cooldown.map { it.converted() },
                )
            },
        )
    }

    /** Converts saved-plan weights so reactivating an old plan stays in the user's units. */
    fun convertSavedWeights(saved: List<SavedProgram>, from: UnitSystem, to: UnitSystem): List<SavedProgram> {
        if (from == to) return saved
        return saved.map { it.copy(program = convertWeights(it.program, from, to)) }
    }

    /** Converts logged weights so history stays truthful after a unit switch. */
    fun convertLogWeights(logs: List<WorkoutSessionLog>, from: UnitSystem, to: UnitSystem): List<WorkoutSessionLog> {
        if (from == to) return logs
        return logs.map { log ->
            log.copy(
                setLogs = log.setLogs.map { set ->
                    set.copy(weight = set.weight?.let { convertWeight(it, from, to) })
                },
            )
        }
    }

    /** lb↔kg, rounded to the nearest 0.5 since that's the finest plate/dumbbell step. */
    fun convertWeight(value: Double, from: UnitSystem, to: UnitSystem): Double {
        if (from == to) return value
        val converted = when (to) {
            UnitSystem.Metric -> value / LbPerKg
            UnitSystem.Imperial -> value * LbPerKg
        }
        return (converted * 2).roundToInt() / 2.0
    }

    private const val LbPerKg = 2.2046226
}
