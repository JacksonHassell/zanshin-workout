package com.jackson.workoutapp

import kotlinx.serialization.Serializable

@Serializable
data class LocalData(
    val profile: UserProfile? = null,
    val activeProgram: ProgramConfig? = null,
    val savedPrograms: List<SavedProgram> = emptyList(),
    val logs: List<WorkoutSessionLog> = emptyList(),
    val inProgressSession: InProgressSession? = null,
    val advisorBrief: AdvisorBrief = AdvisorBrief(),
)

@Serializable
data class SavedProgram(
    val id: String,
    val savedAtEpochMillis: Long,
    val program: ProgramConfig,
)

@Serializable
data class AdvisorBrief(
    val intent: AdvisorIntent = AdvisorIntent.BuildNewPlan,
    val mode: AdvisorPromptMode = AdvisorPromptMode.Generate,
    val notes: String = "",
    val likedExercises: String = "",
    val dislikedExercises: String = "",
    val coachTone: AdvisorCoachTone = AdvisorCoachTone.Balanced,
    val progression: AdvisorProgression = AdvisorProgression.Moderate,
    val variety: AdvisorVariety = AdvisorVariety.Balanced,
    val lastFeedback: String = "",
)

@Serializable
enum class AdvisorIntent {
    BuildNewPlan,
    AdjustCurrentPlan,
    MakeEasier,
    MakeHarder,
    WorkAroundIssue,
    BreakPlateau,
    AddVariety,
}

@Serializable
enum class AdvisorPromptMode {
    Generate,
    Refine,
    Repair,
    Substitute,
    Deload,
    Progress,
}

@Serializable
enum class AdvisorCoachTone {
    Balanced,
    Direct,
    Gentle,
    Minimal,
}

@Serializable
enum class AdvisorProgression {
    Conservative,
    Moderate,
    Aggressive,
}

@Serializable
enum class AdvisorVariety {
    Familiar,
    Balanced,
    Varied,
}

// Snapshot of a live workout session, persisted after every recorded set so the
// session survives process death, rotation, and accidental exits.
@Serializable
data class InProgressSession(
    val workoutId: String,
    val startedAtEpochMillis: Long,
    val stepIndex: Int,
    val setLogs: List<SetLog> = emptyList(),
    val notes: String = "",
)

@Serializable
data class UserProfile(
    val goals: List<TrainingGoal> = listOf(TrainingGoal.GeneralFitness),
    val experienceLevel: ExperienceLevel = ExperienceLevel.Beginner,
    val workoutDays: List<Weekday> = listOf(Weekday.Monday, Weekday.Wednesday, Weekday.Friday),
    val sessionMinutes: Int = 30,
    val equipment: List<Equipment> = listOf(Equipment.Bodyweight),
    val constraints: String = "",
    val preferredUnits: UnitSystem = UnitSystem.Imperial,
)

@Serializable
enum class TrainingGoal {
    GeneralFitness,
    Strength,
    MuscleGain,
    FatLoss,
    Mobility,
    Endurance,
}

@Serializable
enum class ExperienceLevel {
    Beginner,
    Intermediate,
    Advanced,
}

@Serializable
enum class Equipment {
    Bodyweight,
    Dumbbells,
    AdjustableDumbbells,
    ResistanceBands,
    PullUpBar,
    Bench,
    YogaMat,
    YogaBlock,
    Kettlebell,
    JumpRope,
    CableMachine,
    LatPulldownMachine,
    SeatedRowMachine,
    ChestPressMachine,
    LegPressMachine,
    LegCurlMachine,
    Treadmill,
    StationaryBike,
    RowingMachine,
}

@Serializable
enum class ExerciseCategory {
    Strength,
    Cardio,
    Core,
    Mobility,
    Yoga,
    Conditioning,
}

@Serializable
enum class ExerciseDifficulty {
    Beginner,
    Intermediate,
    Advanced,
}

@Serializable
enum class MovementPattern {
    HorizontalPush,
    VerticalPush,
    HorizontalPull,
    VerticalPull,
    Squat,
    Hinge,
    Lunge,
    Carry,
    Rotation,
    AntiExtension,
    AntiRotation,
    Balance,
    Stretch,
    MobilityFlow,
    CyclicalCardio,
    Isolation,
    Other,
}

@Serializable
enum class BodyRegion {
    Upper,
    Lower,
    Core,
    FullBody,
}

@Serializable
enum class ImpactLevel {
    Low,
    Moderate,
    High,
}

@Serializable
enum class UnitSystem {
    Imperial,
    Metric,
}

@Serializable
enum class Weekday {
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday,
    Sunday,
}

@Serializable
data class ProgramConfig(
    val schemaVersion: Int = CurrentSchemaVersion,
    val metadata: ProgramMetadata,
    val exercises: List<ExerciseDefinition>,
    val workouts: List<WorkoutDefinition>,
    val schedule: List<ScheduledWorkout>,
)

const val CurrentSchemaVersion = 1

@Serializable
data class PlanPatch(
    val schemaVersion: Int = CurrentSchemaVersion,
    val type: String = "planPatch",
    val summary: String = "",
    val operations: List<PlanPatchOperation>,
)

@Serializable
data class PlanPatchOperation(
    val op: PlanPatchOp,
    val workoutId: String? = null,
    val section: ExerciseSection = ExerciseSection.Main,
    val exerciseId: String? = null,
    val from: String? = null,
    val to: String? = null,
    val index: Int? = null,
    val name: String? = null,
    val description: String? = null,
    val notes: String? = null,
    val focus: String? = null,
    val schedule: List<ScheduledWorkout>? = null,
    val exercise: ExerciseDefinition? = null,
    val block: ExerciseBlock? = null,
    val sets: Int? = null,
    val targetReps: String? = null,
    val targetSeconds: Int? = null,
    val targetWeight: Double? = null,
    val restSeconds: Int? = null,
    val substitutions: List<String>? = null,
)

@Serializable
enum class PlanPatchOp {
    SetMetadata,
    SetSchedule,
    DefineCustomExercise,
    RenameWorkout,
    UpdateWorkout,
    ReplaceExercise,
    RemoveExercise,
    AddExerciseBlock,
    UpdateBlock,
}

@Serializable
enum class ExerciseSection {
    Warmup,
    Main,
    Cooldown,
}

@Serializable
data class ProgramMetadata(
    val name: String,
    val description: String = "",
    val author: String = "External AI",
    val generatedFor: String = "",
    val notes: String = "",
)

@Serializable
data class ExerciseDefinition(
    val id: String,
    val name: String,
    val muscleGroups: List<String>,
    val equipment: List<Equipment> = listOf(Equipment.Bodyweight),
    val instructions: List<String>,
    val category: ExerciseCategory = ExerciseCategory.Strength,
    val custom: Boolean = false,
    val difficulty: ExerciseDifficulty = ExerciseDifficulty.Beginner,
    val movementPatterns: List<MovementPattern> = emptyList(),
    val bodyRegions: List<BodyRegion> = emptyList(),
    val primaryMuscles: List<String> = emptyList(),
    val secondaryMuscles: List<String> = emptyList(),
    val unilateral: Boolean = false,
    val impact: ImpactLevel = ImpactLevel.Low,
    val contraindicationTags: List<String> = emptyList(),
    val regressionIds: List<String> = emptyList(),
    val progressionIds: List<String> = emptyList(),
    val coachingCues: List<String> = emptyList(),
)

@Serializable
data class WorkoutDefinition(
    val id: String,
    val name: String,
    val focus: String = "",
    val warmup: List<ExerciseBlock> = emptyList(),
    val exercises: List<ExerciseBlock>,
    val cooldown: List<ExerciseBlock> = emptyList(),
    val notes: String = "",
)

@Serializable
data class ExerciseBlock(
    val exerciseId: String,
    val sets: Int = 1,
    val targetReps: String? = null,
    val targetSeconds: Int? = null,
    val targetWeight: Double? = null,
    val restSeconds: Int = 60,
    val substitutions: List<String> = emptyList(),
    val notes: String = "",
)

@Serializable
data class ScheduledWorkout(
    val day: Weekday,
    val workoutId: String,
)

@Serializable
data class WorkoutSessionLog(
    val id: String,
    val programName: String,
    val workoutId: String,
    val workoutName: String,
    val completedAtEpochMillis: Long,
    val setLogs: List<SetLog>,
    val skippedExerciseIds: List<String> = emptyList(),
    val notes: String = "",
)

@Serializable
data class SetLog(
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val completed: Boolean,
    val reps: Int? = null,
    val seconds: Int? = null,
    val weight: Double? = null,
    val notes: String = "",
)
