# AGENTS.md

This file provides guidance to Codex (Codex.ai/code) when working with code in this repository.

## What this is

Zanshin — a personal, local-only Android-first workout app built with Kotlin Multiplatform + Compose Multiplatform. There is no backend and no AI API integration in v1: the user copies a "configuration prompt package" out of the app, pastes it into an external AI tool, and pastes the AI's JSON response back in to generate/refine a workout program. See [README.md](README.md) and [planning/product-plan.md](planning/product-plan.md) for full product context.

## Build & test

```sh
./gradlew :composeApp:assembleDebug      # build debug APK
./gradlew :composeApp:testDebugUnitTest  # run common + android unit tests (the usual test command)
./gradlew :composeApp:testDebugUnitTest --tests "com.jackson.workoutapp.SomeTest"   # single test class
```

Note: `:composeApp:allTests` links iOS test binaries and fails without a full Xcode install — use `testDebugUnitTest` unless specifically verifying iOS. `:composeApp:compileKotlinIosSimulatorArm64` works without Xcode for checking that iOS `actual` declarations compile.

The runnable module is `composeApp`. iOS targets (`iosX64`, `iosArm64`, `iosSimulatorArm64`) are scaffolded but verifying them requires a full Xcode/`xcodebuild` setup. Local Gradle/Android SDK are pointed at via `local.properties`/`.gradle-home`/`.android-sdk` per the product plan.

## Architecture

All shared logic and UI lives in `composeApp/src/commonMain/kotlin/com/jackson/workoutapp/`:

- **Models.kt** — `@Serializable` data model: `LocalData` (the entire persisted blob: profile, active program, logs, plus any `InProgressSession` snapshot of a live workout), `UserProfile`, and the `ProgramConfig` JSON config tree (metadata, exercises, workouts, weekly schedule).
- **Repository.kt** — `AppStorage` interface (platform-provided read/write of a single string blob) and `WorkoutRepository`, which (de)serializes `LocalData` through it. Android's implementation is `AndroidAppStorage` in `androidMain`, backed by `SharedPreferences`.
- **Serialization.kt** — shared `AppJson` (kotlinx.serialization Json instance) used everywhere configs/data are encoded or decoded.
- **ProgramValidation.kt** — strict validation of imported `ProgramConfig` JSON (schema version, duplicate/unknown IDs, missing fields, invalid set/rep/rest/weight values, etc.). Any change to the config schema must be reflected here.
- **PromptPackage.kt** — builds the "configuration API" text package the user copies out to paste into an external AI app (profile + recent progress logs → prompt text).
- **BuiltInExerciseLibrary.kt** — the small fixed set of built-in exercises (push-up, squat, plank, etc.) referenceable by ID from configs without being redefined.
- **PremadePlans.kt** / **StarterProgram.kt** — bundled `ProgramConfig`s: premade plans the user can activate directly, and the locally-generated starter plan derived from a fresh profile.
- **Schedule.kt** — maps weekdays to workout IDs / resolves "today's workout" from the active program + schedule.
- **ProgramTransforms.kt** — pure transforms applied when the profile changes: remapping the schedule onto new workout days and converting lb↔kg weights across the program and logs.
- **PlatformEffects.kt** — `expect` composables (`PlatformBackHandler`, `KeepScreenOn`) with Android/iOS actuals; `TextClipboard.kt` similarly abstracts clipboard read/write.
- **App.kt** — all Compose UI: the single `App(storage: AppStorage)` entry composable, screen-level composables (`SetupScreen`, `TodayScreen`, `ScheduleScreen`, `ProgressScreen`, `CreatePlanScreen`, `WorkoutPlayerScreen`), bottom navigation, and a large set of shared/decorative composables (cards, chips, the "rain chain"/"lotus" brand ornaments, etc.).

Platform-specific code is minimal: `androidMain` has `MainActivity` and `AndroidAppStorage` (SharedPreferences-backed, key-based `AppStorage`). iOS is a future target — `iosMain` is scaffolded but currently has no entry point.

## Key flows to keep in mind when changing things

- **Persistence is one JSON blob, with a rolling backup**: `LocalData` is the single serialized unit round-tripped through the key-based `AppStorage`/`WorkoutRepository`. `save()` copies the previous primary blob into a backup key before overwriting; `load()` falls back to that backup if the primary is unreadable, and never silently overwrites. Persistence uses the lenient `StorageJson` (ignores unknown keys) — distinct from the strict `AppJson` used for imports/prompt. Changes to any nested model still affect this blob's shape — consider backwards-compat for existing saved data.
- **`ExerciseDefinition` carries a `category`** (`ExerciseCategory`: Strength/Cardio/Core/Mobility/Yoga/Conditioning) and the `Equipment` enum includes gym machines and yoga gear. The built-in library ships strength, machine, cardio-machine, and yoga/mobility exercises. A block is "timed" when it has `targetSeconds` (yoga holds, cardio intervals, planks) and "rep-based" when it has `targetReps`; the guided `WorkoutPlayerScreen` runs each accordingly.
- **Imported programs go through strict validation** (`ProgramValidation.kt`) before preview/activation — keep validation rules in sync with the `ProgramConfig` schema and with what `PromptPackage.kt` instructs the AI to produce.
- **Exercises are referenced by ID** from workouts, and may be either built-in (`BuiltInExerciseLibrary`) or custom-defined inline in an imported config — substitution and reference checks in validation must account for both sources.
- **A live workout session is persisted as it runs**: `WorkoutPlayerScreen` writes an `InProgressSession` snapshot into `LocalData` after every recorded set, and `App` offers resume (Today card + FAB) when one exists. Finishing, saving partial progress, or discarding clears it — any new exit path from the player must clear it too.
