package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals

class ProgramTransformsTest {
    @Test
    fun remapScheduleMovesWorkoutsToNewDays() {
        val program = sampleProgram()

        val remapped = ProgramTransforms.remapSchedule(program, listOf(Weekday.Thursday, Weekday.Tuesday))

        assertEquals(
            listOf(
                ScheduledWorkout(Weekday.Tuesday, "full_body"),
                ScheduledWorkout(Weekday.Thursday, "full_body"),
            ),
            remapped.schedule,
        )
    }

    @Test
    fun remapScheduleWithNoDaysKeepsProgram() {
        val program = sampleProgram()

        assertEquals(program, ProgramTransforms.remapSchedule(program, emptyList()))
    }

    @Test
    fun convertWeightsRoundTripsRoughly() {
        assertEquals(7.0, ProgramTransforms.convertWeight(15.0, UnitSystem.Imperial, UnitSystem.Metric))
        assertEquals(33.0, ProgramTransforms.convertWeight(15.0, UnitSystem.Metric, UnitSystem.Imperial))
        assertEquals(15.0, ProgramTransforms.convertWeight(15.0, UnitSystem.Imperial, UnitSystem.Imperial))
    }

    @Test
    fun convertWeightsTouchesAllSections() {
        val program = sampleProgram().copy(
            workouts = listOf(
                sampleProgram().workouts.first().copy(
                    warmup = listOf(ExerciseBlock("push_up", sets = 1, targetReps = "8", targetWeight = 10.0, restSeconds = 30)),
                    exercises = listOf(ExerciseBlock("push_up", sets = 1, targetReps = "8", targetWeight = 20.0, restSeconds = 30)),
                    cooldown = listOf(ExerciseBlock("plank", sets = 1, targetSeconds = 20, targetWeight = 30.0, restSeconds = 0)),
                ),
            ),
        )

        val converted = ProgramTransforms.convertWeights(program, UnitSystem.Imperial, UnitSystem.Metric)
        val workout = converted.workouts.first()

        assertEquals(4.5, workout.warmup.first().targetWeight)
        assertEquals(9.0, workout.exercises.first().targetWeight)
        assertEquals(13.5, workout.cooldown.first().targetWeight)
    }

    @Test
    fun convertSavedWeightsConvertsEverySavedPlan() {
        val saved = SavedProgram(
            id = "program_1_sample",
            savedAtEpochMillis = 1000L,
            program = sampleProgram().copy(
                workouts = listOf(
                    sampleProgram().workouts.first().copy(
                        exercises = listOf(ExerciseBlock("push_up", sets = 1, targetReps = "8", targetWeight = 22.0, restSeconds = 30)),
                    ),
                ),
            ),
        )

        val converted = ProgramTransforms.convertSavedWeights(listOf(saved), UnitSystem.Imperial, UnitSystem.Metric)

        assertEquals(saved.id, converted.first().id)
        assertEquals(saved.savedAtEpochMillis, converted.first().savedAtEpochMillis)
        assertEquals(10.0, converted.first().program.workouts.first().exercises.first().targetWeight)
    }

    @Test
    fun convertLogWeightsConvertsSetLogs() {
        val logs = listOf(
            WorkoutSessionLog(
                id = "session_1",
                programName = "p",
                workoutId = "w",
                workoutName = "W",
                completedAtEpochMillis = 0L,
                setLogs = listOf(
                    SetLog(exerciseId = "push_up", exerciseName = "Push-Up", setNumber = 1, completed = true, weight = 22.0),
                ),
            ),
        )

        val converted = ProgramTransforms.convertLogWeights(logs, UnitSystem.Imperial, UnitSystem.Metric)

        assertEquals(10.0, converted.first().setLogs.first().weight)
    }
}
