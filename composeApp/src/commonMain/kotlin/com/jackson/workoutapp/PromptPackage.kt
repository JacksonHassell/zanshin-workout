package com.jackson.workoutapp

object PromptPackageBuilder {
    fun build(data: LocalData, recentLogCount: Int = 8): String {
        val profile = data.profile ?: UserProfile()
        val profileJson = AppJson.encodeToString(UserProfile.serializer(), data.profile ?: UserProfile())
        val advisorJson = AppJson.encodeToString(AdvisorBrief.serializer(), data.advisorBrief)
        val programJson = data.activeProgram?.let { AppJson.encodeToString(ProgramConfig.serializer(), it) } ?: "null"
        val recentLogs = data.logs.takeLast(recentLogCount)
        val logsJson = AppJson.encodeToString(ListSerializerWorkoutSessionLog, recentLogs)
        val schemaExample = AppJson.encodeToString(ProgramConfig.serializer(), StarterProgramFactory.create(data.profile ?: UserProfile()))
        val patchExample = AppJson.encodeToString(PlanPatch.serializer(), samplePatch())
        val modeInstruction = data.advisorBrief.mode.instruction()
        val intentInstruction = data.advisorBrief.intent.instruction()
        val usePatch = data.activeProgram != null && data.advisorBrief.mode.prefersPatch()
        val builtInExercises = relevantBuiltIns(profile, data.activeProgram)
            .joinToString(separator = "\n") { it.promptSummary() }

        return if (usePatch) """
You are generating a compact plan patch for the Zanshin workout app.

Return JSON only. Do not wrap it in Markdown. Do not include comments.

Advisor request:
- Mode: ${data.advisorBrief.mode}
- Intent: ${data.advisorBrief.intent}
- Mode guidance: $modeInstruction
- Intent guidance: $intentInstruction
- Respect the user's advisor notes, preferences, feedback, and coaching style below.

Patch response rules:
- Return a PlanPatch JSON object, not a full ProgramConfig.
- Use schemaVersion $CurrentSchemaVersion and type "planPatch".
- Keep operations small and specific. Do not restate unchanged workouts.
- Use only these op names: ${PlanPatchOp.entries.joinToString()}.
- Use section "Main" unless changing warmup or cooldown.
- Prefer built-in exercise ids from the inventory. Only use DefineCustomExercise when no suitable built-in exists.
- If defining a custom exercise, include a complete ExerciseDefinition in operation.exercise.
- For UpdateBlock, include only fields that should change.
- AddExerciseBlock requires operation.block with a complete ExerciseBlock object. Do not put sets, targetReps, targetSeconds, targetWeight, restSeconds, substitutions, or notes at the operation top level for AddExerciseBlock.
- Flat block fields like sets, targetReps, targetSeconds, targetWeight, restSeconds, substitutions, and notes apply only to UpdateBlock.
- To change a rep-based block into a timed block, set targetSeconds. To change timed into reps, set targetReps.
- The app applies the patch to the active plan and then validates the full result.

PlanPatch JSON shape example:
$patchExample

Available equipment vocabulary:
${BuiltInExerciseLibrary.equipmentVocabulary()}

Relevant built-in exercises:
$builtInExercises

Current user profile:
$profileJson

Advisor brief:
$advisorJson

Current active program summary:
${data.activeProgram?.compactSummary() ?: "No active program"}

Recent progress logs:
$logsJson
""".trimIndent() else """
You are generating a personal workout program JSON file for the Zanshin workout app.

Return JSON only. Do not wrap it in Markdown. Do not include comments.

Advisor request:
- Mode: ${data.advisorBrief.mode}
- Intent: ${data.advisorBrief.intent}
- Mode guidance: $modeInstruction
- Intent guidance: $intentInstruction
- Respect the user's advisor notes, preferences, feedback, and coaching style below.

Rules:
- Use schemaVersion $CurrentSchemaVersion.
- Use only valid JSON.
- The app is local only and will strictly reject invalid structure.
- Use ONLY the fields shown in the example below. Do not add any extra keys (no "reasoning", "description" on exercises, etc.) — a single unknown field rejects the whole program.
- You may use built-in exercise ids or define custom exercises in the exercises array.
- Every workout exerciseId and substitution must reference either a built-in or config-defined exercise.
- Sets must be positive. Rest seconds cannot be negative. Target seconds and target weights must be positive if present.
- Each weekday may appear at most once in the schedule.
- Each ExerciseBlock must define targetReps or targetSeconds.
- Do not prescribe movements that conflict with the user's constraints.
- The app records progress but does not auto-progress plans. Use the progress logs below to adjust the next config.
- For strength/rep work use targetReps; for timed work (yoga holds, planks, cardio-machine intervals) use targetSeconds. Each block needs exactly one of them.
- Strength and gym-machine moves are supported (use targetWeight for loaded work). Yoga and mobility are supported as timed holds — only prescribe equipment the user actually selected.
- Custom exercises may set "category" to one of: ${BuiltInExerciseLibrary.categoryVocabulary()}.

Built-in equipment vocabulary:
${BuiltInExerciseLibrary.equipmentVocabulary()}

Relevant built-in exercises:
$builtInExercises

Current user profile:
$profileJson

Advisor brief:
$advisorJson

Current active program:
$programJson

Recent progress logs:
$logsJson

Expected JSON shape example:
$schemaExample
""".trimIndent()
    }
}

private val ListSerializerWorkoutSessionLog = kotlinx.serialization.builtins.ListSerializer(WorkoutSessionLog.serializer())

private fun AdvisorPromptMode.instruction(): String = when (this) {
    AdvisorPromptMode.Generate -> "Create a complete program that fits the profile and advisor brief."
    AdvisorPromptMode.Refine -> "Return a PlanPatch that revises the active program using recent logs and feedback; keep what is working."
    AdvisorPromptMode.Repair -> "Return a PlanPatch that fixes invalid or unsuitable details in the active program."
    AdvisorPromptMode.Substitute -> "Return a PlanPatch that replaces unsuitable exercises while preserving the overall training intent."
    AdvisorPromptMode.Deload -> "Return a PlanPatch that reduces fatigue and difficulty for a short deload while preserving the workout habit."
    AdvisorPromptMode.Progress -> "Return a PlanPatch that progresses the current plan intelligently for the next training block."
}

private fun AdvisorPromptMode.prefersPatch(): Boolean = this != AdvisorPromptMode.Generate

private fun AdvisorIntent.instruction(): String = when (this) {
    AdvisorIntent.BuildNewPlan -> "The user wants a fresh plan."
    AdvisorIntent.AdjustCurrentPlan -> "The user wants to keep the current plan's spirit but improve the fit."
    AdvisorIntent.MakeEasier -> "Reduce difficulty, volume, complexity, or recovery burden."
    AdvisorIntent.MakeHarder -> "Increase challenge without ignoring constraints or recovery."
    AdvisorIntent.WorkAroundIssue -> "Work around constraints, discomfort, travel, or equipment limits."
    AdvisorIntent.BreakPlateau -> "Use logs to identify a practical progression or variation strategy."
    AdvisorIntent.AddVariety -> "Add novelty while keeping the plan coherent and easy to follow."
}

private fun relevantBuiltIns(profile: UserProfile, program: ProgramConfig?): List<ExerciseDefinition> {
    val selectedEquipment = profile.equipment.toSet()
    val currentExerciseIds = program?.workouts.orEmpty()
        .flatMap { workout -> workout.warmup + workout.exercises + workout.cooldown }
        .flatMap { block -> listOf(block.exerciseId) + block.substitutions }
        .toSet()
    return BuiltInExerciseLibrary.exercises.filter { exercise ->
        exercise.id in currentExerciseIds || exercise.equipment.all { it in selectedEquipment }
    }
}

private fun ExerciseDefinition.promptSummary(): String {
    val patterns = movementPatterns.joinToString().ifBlank { "unspecified" }
    val regions = bodyRegions.joinToString().ifBlank { "unspecified" }
    val primary = primaryMuscles.ifEmpty { muscleGroups }.joinToString()
    val tags = contraindicationTags.joinToString().ifBlank { "none" }
    return "- $id: $name; category=$category; difficulty=$difficulty; patterns=$patterns; regions=$regions; equipment=${equipment.joinToString()}; primary=$primary; impact=$impact; unilateral=$unilateral; cautionTags=$tags"
}

private fun ProgramConfig.compactSummary(): String {
    fun section(name: String, blocks: List<ExerciseBlock>): String {
        if (blocks.isEmpty()) return ""
        val lines = blocks.joinToString(separator = "\n") { block ->
            val target = block.targetReps ?: block.targetSeconds?.let { "${it}s" } ?: "open"
            val load = block.targetWeight?.let { ", weight=$it" }.orEmpty()
            "    - ${block.exerciseId}: sets=${block.sets}, target=$target, rest=${block.restSeconds}s$load, substitutions=${block.substitutions.joinToString()}"
        }
        return "  $name:\n$lines"
    }
    val scheduleText = schedule
        .sortedBy { it.day.ordinal }
        .joinToString { "${it.day}=${it.workoutId}" }
    val customExercises = exercises.joinToString(separator = "\n") { exercise ->
        exercise.promptSummary()
    }.ifBlank { "None" }
    val workoutText = workouts.joinToString(separator = "\n") { workout ->
        listOf(
            "Workout ${workout.id}: ${workout.name}; focus=${workout.focus}; notes=${workout.notes}",
            section("Warmup", workout.warmup),
            section("Main", workout.exercises),
            section("Cooldown", workout.cooldown),
        ).filter { it.isNotBlank() }.joinToString(separator = "\n")
    }
    return """
Program: ${metadata.name}
Schedule: $scheduleText
Custom exercises:
$customExercises
Workouts:
$workoutText
""".trimIndent()
}

private fun samplePatch(): PlanPatch = PlanPatch(
    summary = "Reduce lower-body fatigue and replace an exercise the user dislikes.",
    operations = listOf(
        PlanPatchOperation(
            op = PlanPatchOp.ReplaceExercise,
            workoutId = "full_body",
            section = ExerciseSection.Main,
            from = "reverse_lunge",
            to = "bodyweight_squat",
        ),
        PlanPatchOperation(
            op = PlanPatchOp.UpdateBlock,
            workoutId = "full_body",
            section = ExerciseSection.Main,
            exerciseId = "push_up",
            sets = 2,
            targetReps = "6-10",
            restSeconds = 75,
        ),
        PlanPatchOperation(
            op = PlanPatchOp.AddExerciseBlock,
            workoutId = "full_body",
            section = ExerciseSection.Main,
            index = 2,
            block = ExerciseBlock(
                exerciseId = "dead_bug",
                sets = 2,
                targetReps = "6-10 each side",
                restSeconds = 30,
                notes = "Move slowly and keep the low back quiet.",
            ),
        ),
    ),
)
