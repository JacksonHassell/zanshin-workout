package com.jackson.workoutapp

object ProgramLibrary {
    fun activate(data: LocalData, program: ProgramConfig, nowEpochMillis: Long): LocalData {
        val withCurrentRemembered = remember(data.savedPrograms, data.activeProgram, nowEpochMillis)
        val withNextRemembered = remember(withCurrentRemembered, program, nowEpochMillis + 1)
        return data.copy(
            activeProgram = program,
            savedPrograms = withNextRemembered,
            inProgressSession = null,
        )
    }

    fun remember(entries: List<SavedProgram>, program: ProgramConfig?, nowEpochMillis: Long): List<SavedProgram> {
        if (program == null) return entries
        val existing = entries.firstOrNull { it.program == program }
        val entry = existing ?: SavedProgram(
            id = "program_${nowEpochMillis}_${program.metadata.name.slug()}",
            savedAtEpochMillis = nowEpochMillis,
            program = program,
        )
        return (listOf(entry) + entries.filterNot { it.program == program }).take(MaxSavedPrograms)
    }

    private fun String.slug(): String =
        lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "untitled" }
            .take(32)

    private const val MaxSavedPrograms = 20
}
