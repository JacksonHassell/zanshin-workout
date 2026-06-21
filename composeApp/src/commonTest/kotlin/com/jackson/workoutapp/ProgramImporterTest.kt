package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ProgramImporterTest {
    private val importer = ProgramImporter()

    @Test
    fun validProgramImports() {
        val raw = AppJson.encodeToString(ProgramConfig.serializer(), sampleProgram())

        val result = importer.parseAndValidate(raw)

        assertIs<ImportResult.Success>(result)
        assertEquals(ImportKind.FullProgram, result.kind)
        assertEquals("Sample Program", result.config.metadata.name)
    }

    @Test
    fun planPatchImportsByApplyingToActiveProgram() {
        val patch = PlanPatch(
            summary = "Shorten push-up work.",
            operations = listOf(
                PlanPatchOperation(
                    op = PlanPatchOp.UpdateBlock,
                    workoutId = "full_body",
                    exerciseId = "push_up",
                    sets = 1,
                    targetReps = "5-8",
                ),
            ),
        )

        val result = importer.parseAndValidate(AppJson.encodeToString(PlanPatch.serializer(), patch), sampleProgram())

        val success = assertIs<ImportResult.Success>(result)
        assertEquals(ImportKind.PlanPatch, success.kind)
        assertEquals("Shorten push-up work.", success.summary)
        assertEquals(1, success.config.workouts.first().exercises.first().sets)
        assertEquals("5-8", success.config.workouts.first().exercises.first().targetReps)
    }

    @Test
    fun builtInOnlyProgramsDoNotNeedExerciseDefinitions() {
        val builtInOnly = sampleProgram().copy(exercises = emptyList())

        val result = importer.parseAndValidate(AppJson.encodeToString(ProgramConfig.serializer(), builtInOnly))

        assertIs<ImportResult.Success>(result)
    }

    @Test
    fun malformedJsonFailsClearly() {
        val result = importer.parseAndValidate("{ nope")

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.first().contains("Invalid JSON"))
    }

    @Test
    fun missingRequiredFieldsFailClearly() {
        val result = importer.parseAndValidate("""{"schemaVersion":1}""")

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.first().contains("missing", ignoreCase = true))
    }

    @Test
    fun unknownFieldFailsWithGuidance() {
        val raw = AppJson.encodeToString(ProgramConfig.serializer(), sampleProgram())
            .replaceFirst("{", """{"surprise": true,""")

        val result = importer.parseAndValidate(raw)

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.first().contains("unexpected field", ignoreCase = true))
    }

    @Test
    fun invalidReferencesFail() {
        val invalid = sampleProgram().copy(
            workouts = listOf(
                sampleProgram().workouts.first().copy(
                    exercises = listOf(ExerciseBlock("missing_exercise", sets = 1, targetReps = "8", restSeconds = 30)),
                ),
            ),
        )

        val result = importer.parseAndValidate(AppJson.encodeToString(ProgramConfig.serializer(), invalid))

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.any { it.contains("unknown exercise") })
    }

    @Test
    fun impossibleValuesFail() {
        val invalid = sampleProgram().copy(
            workouts = listOf(
                sampleProgram().workouts.first().copy(
                    exercises = listOf(ExerciseBlock("push_up", sets = -1, targetReps = "-8", restSeconds = -10)),
                ),
            ),
        )

        val result = importer.parseAndValidate(AppJson.encodeToString(ProgramConfig.serializer(), invalid))

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.any { it.contains("sets greater than 0") })
        assertTrue(result.errors.any { it.contains("negative restSeconds") })
        assertTrue(result.errors.any { it.contains("negative targetReps") })
    }

    @Test
    fun duplicateScheduleDaysFail() {
        val invalid = sampleProgram().copy(
            schedule = listOf(
                ScheduledWorkout(Weekday.Monday, "full_body"),
                ScheduledWorkout(Weekday.Monday, "full_body"),
            ),
        )

        val result = importer.parseAndValidate(AppJson.encodeToString(ProgramConfig.serializer(), invalid))

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.any { it.contains("more than once") })
    }

    @Test
    fun blocksCannotMixRepAndTimedTargets() {
        val invalid = sampleProgram().copy(
            workouts = listOf(
                sampleProgram().workouts.first().copy(
                    exercises = listOf(ExerciseBlock("push_up", sets = 1, targetReps = "8", targetSeconds = 30, restSeconds = 30)),
                ),
            ),
        )

        val result = importer.parseAndValidate(AppJson.encodeToString(ProgramConfig.serializer(), invalid))

        assertIs<ImportResult.Failure>(result)
        assertTrue(result.errors.any { it.contains("only one of targetReps or targetSeconds") })
    }
}

fun sampleProgram(): ProgramConfig = ProgramConfig(
    metadata = ProgramMetadata(name = "Sample Program"),
    exercises = emptyList(),
    workouts = listOf(
        WorkoutDefinition(
            id = "full_body",
            name = "Full Body",
            exercises = listOf(
                ExerciseBlock("push_up", sets = 2, targetReps = "8-12", restSeconds = 60),
                ExerciseBlock("plank", sets = 1, targetSeconds = 30, restSeconds = 30),
            ),
        ),
    ),
    schedule = listOf(ScheduledWorkout(Weekday.Monday, "full_body")),
)
