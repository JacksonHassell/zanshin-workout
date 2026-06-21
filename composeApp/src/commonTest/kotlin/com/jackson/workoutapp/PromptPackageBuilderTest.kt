package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PromptPackageBuilderTest {
    @Test
    fun promptIncludesProfileSchemaProgramAndProgressLogs() {
        val data = LocalData(
            profile = UserProfile(
                goals = listOf(TrainingGoal.Strength),
                equipment = listOf(Equipment.Bodyweight, Equipment.Dumbbells),
            ),
            activeProgram = sampleProgram(),
            advisorBrief = AdvisorBrief(
                intent = AdvisorIntent.AddVariety,
                mode = AdvisorPromptMode.Refine,
                notes = "More pulling work, please",
                likedExercises = "Rows and carries",
                dislikedExercises = "Burpees",
                lastFeedback = "The last plan was repetitive",
            ),
            logs = listOf(
                WorkoutSessionLog(
                    id = "session_1",
                    programName = "Sample Program",
                    workoutId = "full_body",
                    workoutName = "Full Body",
                    completedAtEpochMillis = 1L,
                    setLogs = listOf(
                        SetLog(
                            exerciseId = "push_up",
                            exerciseName = "Push-Up",
                            setNumber = 1,
                            completed = true,
                            reps = 12,
                            weight = 0.0,
                            notes = "felt good",
                        ),
                        SetLog(
                            exerciseId = "plank",
                            exerciseName = "Plank",
                            setNumber = 1,
                            completed = false,
                            seconds = 20,
                            notes = "skipped early",
                        ),
                    ),
                    skippedExerciseIds = listOf("plank"),
                ),
            ),
        )

        val prompt = PromptPackageBuilder.build(data)

        assertTrue(prompt.contains("Return JSON only"))
        assertTrue(prompt.contains("schemaVersion"))
        assertTrue(prompt.contains("Dumbbells"))
        assertTrue(prompt.contains("Advisor brief"))
        assertTrue(prompt.contains("PlanPatch"))
        assertTrue(prompt.contains("planPatch"))
        assertTrue(prompt.contains("AddExerciseBlock requires operation.block"))
        assertTrue(prompt.contains("\"op\": \"AddExerciseBlock\""))
        assertTrue(prompt.contains("\"block\""))
        assertTrue(prompt.contains("Current active program summary"))
        assertTrue(prompt.contains("Refine"))
        assertTrue(prompt.contains("More pulling work"))
        assertTrue(prompt.contains("Burpees"))
        assertTrue(prompt.contains("Sample Program"))
        assertTrue(prompt.contains("felt good"))
        assertTrue(prompt.contains("skipped early"))
        assertFalse(prompt.contains("Expected JSON shape example"))
    }
}
