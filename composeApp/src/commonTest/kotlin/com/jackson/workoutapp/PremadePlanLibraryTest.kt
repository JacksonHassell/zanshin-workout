package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PremadePlanLibraryTest {
    @Test
    fun allPremadePlansPassStrictValidation() {
        val profile = UserProfile(
            goals = listOf(TrainingGoal.Strength, TrainingGoal.GeneralFitness),
            workoutDays = listOf(Weekday.Monday, Weekday.Wednesday, Weekday.Friday),
            equipment = listOf(Equipment.Bodyweight, Equipment.Dumbbells),
        )

        val plans = PremadePlanLibrary.plansFor(profile)

        assertEquals(3, plans.size)
        plans.forEach { plan ->
            val errors = ProgramValidator.validate(plan.config)
            assertTrue(errors.isEmpty(), "${plan.title} failed validation: $errors")
        }
    }
}
