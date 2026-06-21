package com.jackson.workoutapp

data class PremadePlan(
    val title: String,
    val subtitle: String,
    val config: ProgramConfig,
)

object PremadePlanLibrary {
    fun plansFor(profile: UserProfile): List<PremadePlan> = listOf(
        PremadePlan(
            title = "Beginner Bodyweight",
            subtitle = "Simple full-body training with no equipment.",
            config = beginnerBodyweight(profile),
        ),
        PremadePlan(
            title = "Dumbbell Strength",
            subtitle = "Upper/lower strength work for a home dumbbell setup.",
            config = dumbbellStrength(profile),
        ),
        PremadePlan(
            title = "20-Minute Reset",
            subtitle = "Low-impact mobility, core, and light conditioning.",
            config = twentyMinuteReset(profile),
        ),
    )

    private fun beginnerBodyweight(profile: UserProfile): ProgramConfig {
        val workouts = listOf(
            WorkoutDefinition(
                id = "bodyweight_foundation_a",
                name = "Foundation A",
                focus = "Squat, push, core",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 45, restSeconds = 20)),
                exercises = listOf(
                    ExerciseBlock("bodyweight_squat", sets = 3, targetReps = "10-15", restSeconds = 60),
                    ExerciseBlock("push_up", sets = 3, targetReps = "6-12", restSeconds = 75),
                    ExerciseBlock("reverse_lunge", sets = 2, targetReps = "8-10 each side", restSeconds = 60),
                    ExerciseBlock("plank", sets = 2, targetSeconds = 30, restSeconds = 45),
                ),
            ),
            WorkoutDefinition(
                id = "bodyweight_foundation_b",
                name = "Foundation B",
                focus = "Legs, conditioning, core",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 60, restSeconds = 20)),
                exercises = listOf(
                    ExerciseBlock("reverse_lunge", sets = 3, targetReps = "8-12 each side", restSeconds = 75),
                    ExerciseBlock("bodyweight_squat", sets = 3, targetReps = "12-18", restSeconds = 60),
                    ExerciseBlock("jumping_jack", sets = 3, targetSeconds = 45, restSeconds = 45),
                    ExerciseBlock("plank", sets = 3, targetSeconds = 25, restSeconds = 40),
                ),
            ),
        )
        return ProgramConfig(
            metadata = ProgramMetadata(
                name = "Beginner Bodyweight",
                description = "A simple no-equipment plan for building consistency and basic strength.",
                author = "Zanshin",
                generatedFor = profile.goals.joinToString(),
            ),
            exercises = emptyList(),
            workouts = workouts,
            schedule = schedule(profile, workouts.map { it.id }),
        )
    }

    private fun dumbbellStrength(profile: UserProfile): ProgramConfig {
        val workouts = listOf(
            WorkoutDefinition(
                id = "dumbbell_upper",
                name = "Dumbbell Upper",
                focus = "Chest, back, shoulders, core",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 60, restSeconds = 20)),
                exercises = listOf(
                    ExerciseBlock("dumbbell_floor_press", sets = 4, targetReps = "6-10", targetWeight = 15.0, restSeconds = 90),
                    ExerciseBlock("dumbbell_row", sets = 4, targetReps = "8-12 each side", targetWeight = 15.0, restSeconds = 90),
                    ExerciseBlock("push_up", sets = 2, targetReps = "8-15", restSeconds = 75),
                    ExerciseBlock("plank", sets = 3, targetSeconds = 35, restSeconds = 45),
                ),
            ),
            WorkoutDefinition(
                id = "dumbbell_lower",
                name = "Dumbbell Lower",
                focus = "Hinge, lunge, squat",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 60, restSeconds = 20)),
                exercises = listOf(
                    ExerciseBlock("dumbbell_rdl", sets = 4, targetReps = "8-12", targetWeight = 20.0, restSeconds = 90),
                    ExerciseBlock("reverse_lunge", sets = 3, targetReps = "8-10 each side", targetWeight = 10.0, restSeconds = 75),
                    ExerciseBlock("bodyweight_squat", sets = 3, targetReps = "15-20", restSeconds = 60),
                    ExerciseBlock("plank", sets = 2, targetSeconds = 40, restSeconds = 45),
                ),
            ),
            WorkoutDefinition(
                id = "dumbbell_full_body",
                name = "Dumbbell Full Body",
                focus = "Balanced strength practice",
                warmup = listOf(ExerciseBlock("jumping_jack", sets = 1, targetSeconds = 75, restSeconds = 20)),
                exercises = listOf(
                    ExerciseBlock("dumbbell_floor_press", sets = 3, targetReps = "8-12", targetWeight = 15.0, restSeconds = 90),
                    ExerciseBlock("dumbbell_row", sets = 3, targetReps = "8-12 each side", targetWeight = 15.0, restSeconds = 90),
                    ExerciseBlock("dumbbell_rdl", sets = 3, targetReps = "8-12", targetWeight = 20.0, restSeconds = 90),
                    ExerciseBlock("reverse_lunge", sets = 2, targetReps = "8 each side", restSeconds = 60),
                ),
            ),
        )
        return ProgramConfig(
            metadata = ProgramMetadata(
                name = "Dumbbell Strength",
                description = "A home strength plan built around dumbbell presses, rows, hinges, and lunges.",
                author = "Zanshin",
                generatedFor = profile.goals.joinToString(),
            ),
            exercises = emptyList(),
            workouts = workouts,
            schedule = schedule(profile, workouts.map { it.id }),
        )
    }

    private fun twentyMinuteReset(profile: UserProfile): ProgramConfig {
        val customExercises = listOf(
            ExerciseDefinition(
                id = "worlds_greatest_stretch",
                name = "World's Greatest Stretch",
                muscleGroups = listOf("hips", "hamstrings", "thoracic spine"),
                instructions = listOf("Step into a long lunge.", "Place both hands inside the front foot.", "Rotate toward the front leg, then switch sides."),
                custom = true,
            ),
        )
        val workouts = listOf(
            WorkoutDefinition(
                id = "reset_mobility",
                name = "Mobility Reset",
                focus = "Move gently and feel better",
                exercises = listOf(
                    ExerciseBlock("worlds_greatest_stretch", sets = 2, targetSeconds = 40, restSeconds = 15),
                    ExerciseBlock("glute_bridge", sets = 3, targetReps = "10-15", restSeconds = 30),
                    ExerciseBlock("dead_bug", sets = 3, targetReps = "6-10 each side", restSeconds = 30),
                    ExerciseBlock("plank", sets = 2, targetSeconds = 25, restSeconds = 30),
                ),
            ),
            WorkoutDefinition(
                id = "reset_conditioning",
                name = "Low-Impact Conditioning",
                focus = "Short, repeatable movement",
                exercises = listOf(
                    ExerciseBlock("bodyweight_squat", sets = 3, targetReps = "10-15", restSeconds = 30),
                    ExerciseBlock("glute_bridge", sets = 3, targetReps = "10-15", restSeconds = 30),
                    ExerciseBlock("dead_bug", sets = 2, targetReps = "8 each side", restSeconds = 30),
                    ExerciseBlock("jumping_jack", sets = 3, targetSeconds = 30, restSeconds = 45),
                ),
                notes = "Step the jumping jacks instead of jumping if you want lower impact.",
            ),
        )
        return ProgramConfig(
            metadata = ProgramMetadata(
                name = "20-Minute Reset",
                description = "A short low-impact plan for mobility, core, and light conditioning.",
                author = "Zanshin",
                generatedFor = profile.goals.joinToString(),
            ),
            exercises = customExercises,
            workouts = workouts,
            schedule = schedule(profile, workouts.map { it.id }),
        )
    }

    private fun schedule(profile: UserProfile, workoutIds: List<String>): List<ScheduledWorkout> {
        val days = profile.workoutDays.ifEmpty { listOf(Weekday.Monday, Weekday.Wednesday, Weekday.Friday) }
        return days.sortedBy { it.ordinal }.mapIndexed { index, day ->
            ScheduledWorkout(day, workoutIds[index % workoutIds.size])
        }
    }
}
