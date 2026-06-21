package com.jackson.workoutapp

object StarterProgramFactory {
    fun create(profile: UserProfile): ProgramConfig {
        val hasDumbbells = profile.equipment.any {
            it == Equipment.Dumbbells || it == Equipment.AdjustableDumbbells
        }
        val hasBands = Equipment.ResistanceBands in profile.equipment
        val hasPullUpBar = Equipment.PullUpBar in profile.equipment

        val upperBlocks = buildList {
            add(ExerciseBlock("push_up", sets = 3, targetReps = "8-12", restSeconds = 75))
            if (hasDumbbells) add(ExerciseBlock("dumbbell_row", sets = 3, targetReps = "8-12", targetWeight = 15.0, restSeconds = 90))
            if (hasDumbbells) add(ExerciseBlock("dumbbell_floor_press", sets = 3, targetReps = "8-12", targetWeight = 15.0, restSeconds = 90))
            if (hasPullUpBar) add(ExerciseBlock("pull_up", sets = 3, targetReps = "3-8", restSeconds = 120))
            if (hasBands) add(ExerciseBlock("band_pull_apart", sets = 2, targetReps = "15-20", restSeconds = 45))
            add(ExerciseBlock("plank", sets = 2, targetSeconds = 30, restSeconds = 45))
        }

        val lowerBlocks = buildList {
            add(ExerciseBlock("bodyweight_squat", sets = 3, targetReps = "12-15", restSeconds = 60))
            add(ExerciseBlock("reverse_lunge", sets = 3, targetReps = "8-12 each side", restSeconds = 75))
            if (hasDumbbells) add(ExerciseBlock("dumbbell_rdl", sets = 3, targetReps = "8-12", targetWeight = 20.0, restSeconds = 90))
            add(ExerciseBlock("plank", sets = 2, targetSeconds = 30, restSeconds = 45))
        }

        val workouts = listOf(
            WorkoutDefinition(
                id = "upper_a",
                name = "Upper Body A",
                focus = "Push, pull, and core",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 60, restSeconds = 20)),
                exercises = upperBlocks,
                cooldown = listOf(ExerciseBlock("plank", sets = 1, targetSeconds = 20, restSeconds = 0)),
            ),
            WorkoutDefinition(
                id = "lower_a",
                name = "Lower Body A",
                focus = "Legs, glutes, and trunk",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 60, restSeconds = 20)),
                exercises = lowerBlocks,
                cooldown = listOf(ExerciseBlock("plank", sets = 1, targetSeconds = 20, restSeconds = 0)),
            ),
            WorkoutDefinition(
                id = "full_body_a",
                name = "Full Body A",
                focus = "Balanced home strength",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 90, restSeconds = 20)),
                exercises = (upperBlocks.take(3) + lowerBlocks.take(3)).distinctBy { it.exerciseId },
            ),
        )

        val preferredWorkoutIds = listOf("upper_a", "lower_a", "full_body_a")
        return ProgramConfig(
            metadata = ProgramMetadata(
                name = "Starter Home Program",
                description = "A local starter plan based on your saved profile. Replace it by pasting AI-generated JSON.",
                author = "Zanshin",
                generatedFor = profile.goals.joinToString(),
            ),
            exercises = emptyList(),
            workouts = workouts,
            schedule = profile.workoutDays.mapIndexed { index, day ->
                ScheduledWorkout(day, preferredWorkoutIds[index % preferredWorkoutIds.size])
            },
        )
    }
}
