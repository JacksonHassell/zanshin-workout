package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PlanPatchApplierTest {
    @Test
    fun appliesCompactPatchToActiveProgram() {
        val patch = PlanPatch(
            summary = "Make the workout gentler.",
            operations = listOf(
                PlanPatchOperation(
                    op = PlanPatchOp.SetMetadata,
                    name = "Gentler Sample",
                    notes = "Adjusted from advisor feedback.",
                ),
                PlanPatchOperation(
                    op = PlanPatchOp.UpdateBlock,
                    workoutId = "full_body",
                    exerciseId = "push_up",
                    sets = 1,
                    targetReps = "6-8",
                    restSeconds = 75,
                ),
                PlanPatchOperation(
                    op = PlanPatchOp.ReplaceExercise,
                    workoutId = "full_body",
                    from = "plank",
                    to = "cat_cow",
                ),
            ),
        )

        val result = PlanPatchApplier.apply(sampleProgram(), patch)

        val success = assertIs<PlanPatchApplyResult.Success>(result)
        val workout = success.config.workouts.first()
        assertEquals("Gentler Sample", success.config.metadata.name)
        assertEquals(1, workout.exercises.first().sets)
        assertEquals("6-8", workout.exercises.first().targetReps)
        assertEquals(75, workout.exercises.first().restSeconds)
        assertEquals("cat_cow", workout.exercises.last().exerciseId)
    }

    @Test
    fun failsWhenPatchHasNoActiveProgram() {
        val patch = PlanPatch(
            operations = listOf(
                PlanPatchOperation(op = PlanPatchOp.SetMetadata, name = "No base"),
            ),
        )

        val result = PlanPatchApplier.apply(null, patch)

        assertIs<PlanPatchApplyResult.Failure>(result)
    }
}
