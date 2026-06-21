package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BuiltInExerciseLibraryTest {
    @Test
    fun builtInExerciseIdsAreUnique() {
        val ids = BuiltInExerciseLibrary.exercises.map { it.id }

        assertEquals(ids.toSet().size, ids.size, "Duplicate built-in exercise ids: ${ids.duplicates()}")
    }

    @Test
    fun builtInExercisesHaveMinimumUsableMetadata() {
        assertTrue(BuiltInExerciseLibrary.exercises.size >= 150)
        BuiltInExerciseLibrary.exercises.forEach { exercise ->
            assertTrue(exercise.id.matches(Regex("^[a-z][a-z0-9_]*$")), "${exercise.id} is not a valid id")
            assertTrue(exercise.name.isNotBlank(), "${exercise.id} needs a name")
            assertTrue(exercise.muscleGroups.isNotEmpty(), "${exercise.id} needs muscleGroups")
            assertTrue(exercise.equipment.isNotEmpty(), "${exercise.id} needs equipment")
            assertTrue(exercise.instructions.isNotEmpty(), "${exercise.id} needs instructions")
        }
    }

    @Test
    fun exerciseRelationshipsReferenceKnownExercises() {
        val ids = BuiltInExerciseLibrary.byId().keys
        BuiltInExerciseLibrary.exercises.forEach { exercise ->
            val missingRegressions = exercise.regressionIds.filterNot { it in ids }
            val missingProgressions = exercise.progressionIds.filterNot { it in ids }
            assertTrue(missingRegressions.isEmpty(), "${exercise.id} has missing regressions: $missingRegressions")
            assertTrue(missingProgressions.isEmpty(), "${exercise.id} has missing progressions: $missingProgressions")
        }
    }

    private fun List<String>.duplicates(): List<String> =
        groupingBy { it }.eachCount().filterValues { it > 1 }.keys.toList()
}
