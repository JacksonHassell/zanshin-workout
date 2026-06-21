package com.jackson.workoutapp

object BuiltInExerciseLibrary {
    private val coreExercises: List<ExerciseDefinition> = listOf(
        ExerciseDefinition(
            id = "push_up",
            name = "Push-Up",
            muscleGroups = listOf("chest", "triceps", "shoulders", "core"),
            instructions = listOf("Start in a high plank.", "Lower until your chest is near the floor.", "Press back up while keeping your body straight."),
        ),
        ExerciseDefinition(
            id = "bodyweight_squat",
            name = "Bodyweight Squat",
            muscleGroups = listOf("quads", "glutes", "hamstrings"),
            instructions = listOf("Stand with feet about shoulder width.", "Sit hips back and down.", "Drive through your feet to stand tall."),
        ),
        ExerciseDefinition(
            id = "plank",
            name = "Plank",
            muscleGroups = listOf("core", "shoulders"),
            instructions = listOf("Brace on forearms and toes.", "Keep hips level.", "Breathe steadily until the timer ends."),
        ),
        ExerciseDefinition(
            id = "dumbbell_floor_press",
            name = "Dumbbell Floor Press",
            muscleGroups = listOf("chest", "triceps", "shoulders"),
            equipment = listOf(Equipment.Dumbbells, Equipment.AdjustableDumbbells),
            instructions = listOf("Lie on the floor with dumbbells over elbows.", "Press the weights up.", "Lower until upper arms touch the floor."),
        ),
        ExerciseDefinition(
            id = "dumbbell_row",
            name = "One-Arm Dumbbell Row",
            muscleGroups = listOf("back", "biceps", "rear delts"),
            equipment = listOf(Equipment.Dumbbells, Equipment.AdjustableDumbbells, Equipment.Bench),
            instructions = listOf("Brace one hand on a stable surface.", "Row the dumbbell toward your ribs.", "Lower under control."),
        ),
        ExerciseDefinition(
            id = "dumbbell_rdl",
            name = "Dumbbell Romanian Deadlift",
            muscleGroups = listOf("hamstrings", "glutes", "back"),
            equipment = listOf(Equipment.Dumbbells, Equipment.AdjustableDumbbells),
            instructions = listOf("Hold dumbbells in front of thighs.", "Hinge hips back with soft knees.", "Stand by squeezing glutes."),
        ),
        ExerciseDefinition(
            id = "reverse_lunge",
            name = "Reverse Lunge",
            muscleGroups = listOf("quads", "glutes", "hamstrings"),
            instructions = listOf("Step one foot backward.", "Lower until both knees bend.", "Push through the front foot to stand."),
        ),
        ExerciseDefinition(
            id = "band_pull_apart",
            name = "Band Pull-Apart",
            muscleGroups = listOf("upper back", "rear delts"),
            equipment = listOf(Equipment.ResistanceBands),
            instructions = listOf("Hold a band at chest height.", "Pull hands apart until the band meets your chest.", "Return slowly."),
        ),
        ExerciseDefinition(
            id = "pull_up",
            name = "Pull-Up",
            muscleGroups = listOf("back", "biceps"),
            equipment = listOf(Equipment.PullUpBar),
            instructions = listOf("Hang from the bar.", "Pull chest toward the bar.", "Lower with control."),
        ),
        ExerciseDefinition(
            id = "jumping_jack",
            name = "Jumping Jack",
            muscleGroups = listOf("conditioning", "shoulders", "calves"),
            instructions = listOf("Jump feet out while raising arms.", "Jump back to start.", "Keep a steady rhythm."),
            category = ExerciseCategory.Conditioning,
        ),
        // ----- Gym machines -----
        ExerciseDefinition(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            muscleGroups = listOf("back", "biceps"),
            equipment = listOf(Equipment.LatPulldownMachine, Equipment.CableMachine),
            instructions = listOf("Sit tall and grip the bar wider than shoulders.", "Pull the bar to your upper chest.", "Return under control without shrugging."),
        ),
        ExerciseDefinition(
            id = "seated_cable_row",
            name = "Seated Cable Row",
            muscleGroups = listOf("back", "biceps", "rear delts"),
            equipment = listOf(Equipment.SeatedRowMachine, Equipment.CableMachine),
            instructions = listOf("Sit with a tall spine and soft knees.", "Row the handle to your waist, squeezing the shoulder blades.", "Extend the arms slowly."),
        ),
        ExerciseDefinition(
            id = "chest_press_machine",
            name = "Chest Press Machine",
            muscleGroups = listOf("chest", "triceps", "shoulders"),
            equipment = listOf(Equipment.ChestPressMachine),
            instructions = listOf("Set the seat so the handles meet mid-chest.", "Press forward until arms are nearly straight.", "Return with control."),
        ),
        ExerciseDefinition(
            id = "leg_press",
            name = "Leg Press",
            muscleGroups = listOf("quads", "glutes", "hamstrings"),
            equipment = listOf(Equipment.LegPressMachine),
            instructions = listOf("Place feet shoulder width on the platform.", "Lower until knees reach about 90 degrees.", "Press back without locking the knees."),
        ),
        ExerciseDefinition(
            id = "leg_curl",
            name = "Seated Leg Curl",
            muscleGroups = listOf("hamstrings", "calves"),
            equipment = listOf(Equipment.LegCurlMachine),
            instructions = listOf("Set the pad just above the heels.", "Curl your heels toward the seat.", "Lower slowly to full extension."),
        ),
        ExerciseDefinition(
            id = "cable_tricep_pushdown",
            name = "Cable Tricep Pushdown",
            muscleGroups = listOf("triceps"),
            equipment = listOf(Equipment.CableMachine),
            instructions = listOf("Stand tall with elbows tucked at your sides.", "Press the handle down until arms are straight.", "Let it rise to mid-chest under control."),
        ),
        // ----- Cardio machines -----
        ExerciseDefinition(
            id = "treadmill_intervals",
            name = "Treadmill Intervals",
            muscleGroups = listOf("conditioning", "legs"),
            equipment = listOf(Equipment.Treadmill),
            instructions = listOf("Warm up at an easy pace.", "Alternate a hard effort with an easy recovery.", "Keep your posture tall throughout."),
            category = ExerciseCategory.Cardio,
        ),
        ExerciseDefinition(
            id = "stationary_bike",
            name = "Stationary Bike",
            muscleGroups = listOf("conditioning", "quads"),
            equipment = listOf(Equipment.StationaryBike),
            instructions = listOf("Set the seat to a comfortable height.", "Hold a steady cadence at moderate resistance.", "Breathe in a relaxed rhythm."),
            category = ExerciseCategory.Cardio,
        ),
        ExerciseDefinition(
            id = "rowing_machine",
            name = "Rowing Machine",
            muscleGroups = listOf("back", "legs", "conditioning"),
            equipment = listOf(Equipment.RowingMachine),
            instructions = listOf("Drive with the legs first.", "Swing the torso back, then pull the handle to the ribs.", "Reverse the order on the return."),
            category = ExerciseCategory.Cardio,
        ),
        // ----- Yoga & mobility -----
        ExerciseDefinition(
            id = "downward_dog",
            name = "Downward-Facing Dog",
            muscleGroups = listOf("shoulders", "hamstrings", "calves"),
            equipment = listOf(Equipment.YogaMat),
            instructions = listOf("From hands and knees, lift the hips up and back.", "Press the chest toward the thighs with long arms.", "Breathe steadily and pedal the heels."),
            category = ExerciseCategory.Yoga,
        ),
        ExerciseDefinition(
            id = "warrior_two",
            name = "Warrior II",
            muscleGroups = listOf("legs", "hips", "shoulders"),
            equipment = listOf(Equipment.YogaMat),
            instructions = listOf("Step the feet wide and turn the front foot out.", "Bend the front knee over the ankle.", "Reach the arms long and gaze over the front hand."),
            category = ExerciseCategory.Yoga,
        ),
        ExerciseDefinition(
            id = "childs_pose",
            name = "Child's Pose",
            muscleGroups = listOf("back", "hips"),
            equipment = listOf(Equipment.YogaMat),
            instructions = listOf("Kneel and sit the hips back to the heels.", "Fold forward and reach the arms long.", "Soften the breath and the shoulders."),
            category = ExerciseCategory.Yoga,
        ),
        ExerciseDefinition(
            id = "cat_cow",
            name = "Cat–Cow",
            muscleGroups = listOf("spine", "core"),
            equipment = listOf(Equipment.YogaMat),
            instructions = listOf("Start on hands and knees.", "Inhale and arch into cow.", "Exhale and round into cat; flow with the breath."),
            category = ExerciseCategory.Mobility,
        ),
        ExerciseDefinition(
            id = "seated_forward_fold",
            name = "Seated Forward Fold",
            muscleGroups = listOf("hamstrings", "back"),
            equipment = listOf(Equipment.YogaMat),
            instructions = listOf("Sit with legs extended.", "Hinge from the hips and reach toward the feet.", "Let the spine lengthen with each exhale."),
            category = ExerciseCategory.Yoga,
        ),
    )

    val exercises: List<ExerciseDefinition> =
        coreExercises +
            BodyweightDumbbellExerciseCatalog.exercises +
            BandsMachinesExerciseCatalog.exercises +
            CardioMobilityExerciseCatalog.exercises

    fun byId(): Map<String, ExerciseDefinition> = exercises.associateBy { it.id }

    fun equipmentVocabulary(): String = Equipment.entries.joinToString(", ") { it.name }

    fun categoryVocabulary(): String = ExerciseCategory.entries.joinToString(", ") { it.name }
}
