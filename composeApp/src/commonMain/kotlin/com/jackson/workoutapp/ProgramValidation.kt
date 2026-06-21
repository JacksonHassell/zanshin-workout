package com.jackson.workoutapp

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

sealed interface ImportResult {
    data class Success(
        val config: ProgramConfig,
        val kind: ImportKind = ImportKind.FullProgram,
        val summary: String = "",
    ) : ImportResult
    data class Failure(val errors: List<String>) : ImportResult
}

enum class ImportKind {
    FullProgram,
    PlanPatch,
}

class ProgramImporter(
    private val json: Json = AppJson,
) {
    fun parseAndValidate(rawJson: String, activeProgram: ProgramConfig? = null): ImportResult {
        val root = try {
            json.parseToJsonElement(rawJson).jsonObject
        } catch (error: SerializationException) {
            return ImportResult.Failure(listOf(friendlyParseError(error.message)))
        } catch (error: IllegalArgumentException) {
            return ImportResult.Failure(listOf(friendlyParseError(error.message)))
        }
        val isPatch = root["type"]?.jsonPrimitive?.contentOrNull == "planPatch" || root["operations"] != null
        if (isPatch) {
            val patch = try {
                json.decodeFromString(PlanPatch.serializer(), rawJson)
            } catch (error: SerializationException) {
                return ImportResult.Failure(listOf(friendlyParseError(error.message)))
            } catch (error: IllegalArgumentException) {
                return ImportResult.Failure(listOf(friendlyParseError(error.message)))
            }
            return when (val applied = PlanPatchApplier.apply(activeProgram, patch)) {
                is PlanPatchApplyResult.Failure -> ImportResult.Failure(applied.errors)
                is PlanPatchApplyResult.Success -> ImportResult.Success(
                    config = applied.config,
                    kind = ImportKind.PlanPatch,
                    summary = patch.summary,
                )
            }
        }

        val config = try {
            json.decodeFromString(ProgramConfig.serializer(), rawJson)
        } catch (error: SerializationException) {
            return ImportResult.Failure(listOf(friendlyParseError(error.message)))
        } catch (error: IllegalArgumentException) {
            return ImportResult.Failure(listOf(friendlyParseError(error.message)))
        }

        val errors = ProgramValidator.validate(config)
        return if (errors.isEmpty()) ImportResult.Success(config) else ImportResult.Failure(errors)
    }

    private fun friendlyParseError(raw: String?): String {
        val message = raw ?: "unknown error"
        val lower = message.lowercase()
        return when {
            "unknown key" in lower -> {
                val key = Regex("'([^']+)'").find(message)?.groupValues?.getOrNull(1)
                if (key != null) {
                    "The JSON contains an unexpected field '$key'. Ask the AI to remove it — only the fields in the example are allowed."
                } else {
                    "The JSON contains an unexpected field. Ask the AI to use only the fields from the example."
                }
            }
            "missing" in lower && "required" in lower -> {
                val fields = Regex("\\[([^\\]]+)\\]").find(message)?.groupValues?.getOrNull(1)
                    ?: Regex("'([^']+)'").find(message)?.groupValues?.getOrNull(1)
                if (fields != null) {
                    "Required field(s) missing from the JSON: $fields."
                } else {
                    "A required field is missing from the JSON."
                }
            }
            else -> "Invalid JSON or schema mismatch: $message"
        }
    }
}

object ProgramValidator {
    fun validate(config: ProgramConfig): List<String> {
        val errors = mutableListOf<String>()
        if (config.schemaVersion != CurrentSchemaVersion) {
            errors += "schemaVersion must be $CurrentSchemaVersion."
        }
        if (config.metadata.name.isBlank()) {
            errors += "metadata.name is required."
        }
        if (config.workouts.isEmpty()) {
            errors += "At least one workout is required."
        }
        if (config.schedule.isEmpty()) {
            errors += "At least one scheduled workout is required."
        }

        val exerciseIds = mutableSetOf<String>()
        config.exercises.forEach { exercise ->
            if (!exerciseIds.add(exercise.id)) errors += "Duplicate exercise id '${exercise.id}'."
            if (!isIdentifier(exercise.id)) errors += "Exercise id '${exercise.id}' must use lowercase letters, numbers, and underscores."
            if (exercise.name.isBlank()) errors += "Exercise '${exercise.id}' must have a name."
            if (exercise.muscleGroups.isEmpty()) errors += "Exercise '${exercise.id}' must list at least one muscle group."
            if (exercise.instructions.isEmpty() || exercise.instructions.any { it.isBlank() }) {
                errors += "Exercise '${exercise.id}' must include non-empty instructions."
            }
        }

        val allExerciseIds = BuiltInExerciseLibrary.byId().keys + exerciseIds
        val workoutIds = mutableSetOf<String>()
        config.workouts.forEach { workout ->
            if (!workoutIds.add(workout.id)) errors += "Duplicate workout id '${workout.id}'."
            if (!isIdentifier(workout.id)) errors += "Workout id '${workout.id}' must use lowercase letters, numbers, and underscores."
            if (workout.name.isBlank()) errors += "Workout '${workout.id}' must have a name."
            if (workout.exercises.isEmpty()) errors += "Workout '${workout.id}' must include at least one main exercise."
            (workout.warmup + workout.exercises + workout.cooldown).forEach { block ->
                validateBlock(workout.id, block, allExerciseIds, errors)
            }
        }

        val scheduledDays = mutableSetOf<Weekday>()
        config.schedule.forEach { scheduled ->
            if (!scheduledDays.add(scheduled.day)) {
                errors += "Schedule lists ${scheduled.day} more than once. Each weekday may have at most one workout."
            }
            if (scheduled.workoutId !in workoutIds) {
                errors += "Schedule references unknown workout '${scheduled.workoutId}' on ${scheduled.day}."
            }
        }

        return errors
    }

    private fun validateBlock(
        workoutId: String,
        block: ExerciseBlock,
        allExerciseIds: Set<String>,
        errors: MutableList<String>,
    ) {
        if (block.exerciseId !in allExerciseIds) {
            errors += "Workout '$workoutId' references unknown exercise '${block.exerciseId}'."
        }
        if (block.sets <= 0) errors += "Exercise '${block.exerciseId}' in workout '$workoutId' must have sets greater than 0."
        if (block.restSeconds < 0) errors += "Exercise '${block.exerciseId}' in workout '$workoutId' cannot have negative restSeconds."
        if (block.targetSeconds != null && block.targetSeconds <= 0) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' must have positive targetSeconds."
        }
        if (block.targetWeight != null && block.targetWeight < 0.0) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' cannot have negative targetWeight."
        }
        if (block.targetReps == null && block.targetSeconds == null) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' must define targetReps or targetSeconds."
        }
        if (block.targetReps != null && block.targetSeconds != null) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' must define only one of targetReps or targetSeconds."
        }
        if (block.targetReps != null && block.targetReps.isBlank()) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' cannot have blank targetReps."
        }
        if (block.targetReps != null && block.targetReps.trimStart().startsWith("-")) {
            errors += "Exercise '${block.exerciseId}' in workout '$workoutId' cannot have negative targetReps."
        }
        block.substitutions.forEach { substitution ->
            if (substitution !in allExerciseIds) {
                errors += "Exercise '${block.exerciseId}' in workout '$workoutId' references unknown substitution '$substitution'."
            }
        }
    }

    private fun isIdentifier(value: String): Boolean = Regex("^[a-z][a-z0-9_]*$").matches(value)
}
