package com.jackson.workoutapp

sealed interface PlanPatchApplyResult {
    data class Success(val config: ProgramConfig) : PlanPatchApplyResult
    data class Failure(val errors: List<String>) : PlanPatchApplyResult
}

object PlanPatchApplier {
    fun apply(base: ProgramConfig?, patch: PlanPatch): PlanPatchApplyResult {
        if (base == null) return PlanPatchApplyResult.Failure(listOf("A plan patch needs an active program to modify. Use Generate mode for a new full plan."))
        val errors = mutableListOf<String>()
        if (patch.schemaVersion != CurrentSchemaVersion) {
            errors += "Patch schemaVersion must be $CurrentSchemaVersion."
        }
        if (patch.type != "planPatch") {
            errors += "Patch type must be planPatch."
        }
        if (patch.operations.isEmpty()) {
            errors += "Patch must include at least one operation."
        }
        if (errors.isNotEmpty()) return PlanPatchApplyResult.Failure(errors)

        var current: ProgramConfig = base
        patch.operations.forEachIndexed { index, operation ->
            val result = applyOperation(current, operation)
            if (result.errors.isNotEmpty()) {
                errors += result.errors.map { "Operation ${index + 1} (${operation.op}): $it" }
            } else if (result.config != null) {
                current = result.config
            }
        }
        if (errors.isNotEmpty()) return PlanPatchApplyResult.Failure(errors)

        val validationErrors = ProgramValidator.validate(current)
        return if (validationErrors.isEmpty()) {
            PlanPatchApplyResult.Success(current)
        } else {
            PlanPatchApplyResult.Failure(validationErrors.map { "Patched plan is invalid: $it" })
        }
    }

    private fun applyOperation(config: ProgramConfig, operation: PlanPatchOperation): OperationResult = when (operation.op) {
        PlanPatchOp.SetMetadata -> OperationResult(
            config.copy(
                metadata = config.metadata.copy(
                    name = operation.name ?: config.metadata.name,
                    description = operation.description ?: config.metadata.description,
                    notes = operation.notes ?: config.metadata.notes,
                ),
            ),
        )
        PlanPatchOp.SetSchedule -> {
            val schedule = operation.schedule
            if (schedule.isNullOrEmpty()) {
                OperationResult(error = "schedule is required.")
            } else {
                OperationResult(config.copy(schedule = schedule))
            }
        }
        PlanPatchOp.DefineCustomExercise -> {
            val exercise = operation.exercise
            if (exercise == null) {
                OperationResult(error = "exercise is required.")
            } else {
                OperationResult(
                    config.copy(
                        exercises = (config.exercises.filterNot { it.id == exercise.id } + exercise.copy(custom = true)),
                    ),
                )
            }
        }
        PlanPatchOp.RenameWorkout -> updateWorkout(config, operation) { workout ->
            val name = operation.name
            if (name.isNullOrBlank()) {
                WorkoutUpdateResult(error = "name is required.")
            } else {
                WorkoutUpdateResult(workout.copy(name = name))
            }
        }
        PlanPatchOp.UpdateWorkout -> updateWorkout(config, operation) { workout ->
            WorkoutUpdateResult(
                workout.copy(
                    name = operation.name ?: workout.name,
                    focus = operation.focus ?: workout.focus,
                    notes = operation.notes ?: workout.notes,
                ),
            )
        }
        PlanPatchOp.ReplaceExercise -> replaceExercise(config, operation)
        PlanPatchOp.RemoveExercise -> updateWorkout(config, operation) { workout ->
            val exerciseId = operation.exerciseId ?: operation.from
            if (exerciseId.isNullOrBlank()) {
                WorkoutUpdateResult(error = "exerciseId or from is required.")
            } else {
                val updated = workout.updateSection(operation.section) { blocks ->
                    blocks.filterNot { it.exerciseId == exerciseId }
                }
                WorkoutUpdateResult(updated)
            }
        }
        PlanPatchOp.AddExerciseBlock -> updateWorkout(config, operation) { workout ->
            val block = operation.block
            if (block == null) {
                WorkoutUpdateResult(error = "block is required.")
            } else {
                val updated = workout.updateSection(operation.section) { blocks ->
                    val insertAt = operation.index?.coerceIn(0, blocks.size) ?: blocks.size
                    blocks.take(insertAt) + block + blocks.drop(insertAt)
                }
                WorkoutUpdateResult(updated)
            }
        }
        PlanPatchOp.UpdateBlock -> updateBlock(config, operation)
    }

    private fun replaceExercise(config: ProgramConfig, operation: PlanPatchOperation): OperationResult {
        val from = operation.from ?: operation.exerciseId
        val to = operation.to
        if (from.isNullOrBlank()) return OperationResult(error = "from or exerciseId is required.")
        if (to.isNullOrBlank()) return OperationResult(error = "to is required.")
        val workoutId = operation.workoutId
        val workouts = config.workouts.map { workout ->
            if (workoutId != null && workout.id != workoutId) {
                workout
            } else {
                workout.updateSection(operation.section) { blocks ->
                    blocks.map { block ->
                        if (block.exerciseId == from) {
                            block.copy(
                                exerciseId = to,
                                substitutions = block.substitutions.map { if (it == from) to else it }.distinct(),
                            )
                        } else {
                            block.copy(substitutions = block.substitutions.map { if (it == from) to else it }.distinct())
                        }
                    }
                }
            }
        }
        if (workoutId != null && config.workouts.none { it.id == workoutId }) {
            return OperationResult(error = "workout '$workoutId' was not found.")
        }
        return OperationResult(config.copy(workouts = workouts))
    }

    private fun updateBlock(config: ProgramConfig, operation: PlanPatchOperation): OperationResult =
        updateWorkout(config, operation) { workout ->
            val exerciseId = operation.exerciseId
            if (exerciseId.isNullOrBlank()) {
                WorkoutUpdateResult(error = "exerciseId is required.")
            } else {
                var matched = false
                val updated = workout.updateSection(operation.section) { blocks ->
                    blocks.map { block ->
                        if (block.exerciseId != exerciseId) {
                            block
                        } else {
                            matched = true
                            block.copy(
                                sets = operation.sets ?: block.sets,
                                targetReps = operation.targetReps ?: if (operation.targetSeconds != null) null else block.targetReps,
                                targetSeconds = operation.targetSeconds ?: if (operation.targetReps != null) null else block.targetSeconds,
                                targetWeight = operation.targetWeight ?: block.targetWeight,
                                restSeconds = operation.restSeconds ?: block.restSeconds,
                                substitutions = operation.substitutions ?: block.substitutions,
                                notes = operation.notes ?: block.notes,
                            )
                        }
                    }
                }
                if (matched) WorkoutUpdateResult(updated) else WorkoutUpdateResult(error = "exercise '$exerciseId' was not found in ${operation.section}.")
            }
        }

    private fun updateWorkout(
        config: ProgramConfig,
        operation: PlanPatchOperation,
        update: (WorkoutDefinition) -> WorkoutUpdateResult,
    ): OperationResult {
        val workoutId = operation.workoutId
        if (workoutId.isNullOrBlank()) return OperationResult(error = "workoutId is required.")
        var error: String? = null
        var matched = false
        val workouts = config.workouts.map { workout ->
            if (workout.id != workoutId) {
                workout
            } else {
                matched = true
                val result = update(workout)
                error = result.error
                result.workout ?: workout
            }
        }
        if (!matched) return OperationResult(error = "workout '$workoutId' was not found.")
        if (error != null) return OperationResult(error = error)
        return OperationResult(config.copy(workouts = workouts))
    }

    private fun WorkoutDefinition.updateSection(
        section: ExerciseSection,
        update: (List<ExerciseBlock>) -> List<ExerciseBlock>,
    ): WorkoutDefinition = when (section) {
        ExerciseSection.Warmup -> copy(warmup = update(warmup))
        ExerciseSection.Main -> copy(exercises = update(exercises))
        ExerciseSection.Cooldown -> copy(cooldown = update(cooldown))
    }

    private data class OperationResult(
        val config: ProgramConfig? = null,
        val errors: List<String> = emptyList(),
    ) {
        constructor(error: String?) : this(errors = listOfNotNull(error))
    }

    private data class WorkoutUpdateResult(
        val workout: WorkoutDefinition? = null,
        val error: String? = null,
    )
}
