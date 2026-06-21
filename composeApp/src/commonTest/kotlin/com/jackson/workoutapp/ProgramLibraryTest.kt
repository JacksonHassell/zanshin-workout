package com.jackson.workoutapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgramLibraryTest {
    @Test
    fun activationRemembersPreviousAndNextPlans() {
        val current = sampleProgram()
        val next = sampleProgram().copy(metadata = ProgramMetadata(name = "Next Program"))
        val data = LocalData(activeProgram = current)

        val activated = ProgramLibrary.activate(data, next, nowEpochMillis = 1000L)

        assertEquals(next, activated.activeProgram)
        assertNull(activated.inProgressSession)
        assertEquals(listOf(next, current), activated.savedPrograms.map { it.program })
    }

    @Test
    fun rememberingSamePlanDoesNotDuplicateIt() {
        val program = sampleProgram()
        val remembered = ProgramLibrary.remember(emptyList(), program, nowEpochMillis = 1000L)

        val rememberedAgain = ProgramLibrary.remember(remembered, program, nowEpochMillis = 2000L)

        assertEquals(1, rememberedAgain.size)
        assertEquals(remembered.first().id, rememberedAgain.first().id)
    }
}
