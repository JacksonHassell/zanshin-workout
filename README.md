# Zanshin

Zanshin is a personal Android workout app built with Kotlin and Compose. It is designed for local use: create a profile, copy a configuration API prompt package into your preferred AI app, paste the generated JSON back into Zanshin, review the plan, and run workouts with a guided player for prep, effort, rest, and set logging.

The name (残心, "lingering mind") refers to the state of relaxed, sustained awareness that continues after an action — the follow-through that the app is built around: showing up, logging, and refining over time.

## Features

- Guided profile setup for goals, experience, workout days, session length, equipment, constraints, and units.
- Local starter plan generated from the saved profile.
- Premade plans for beginner bodyweight, dumbbell strength, and short low-impact reset use cases.
- Strict JSON program import with review-before-activation.
- Today view, weekly schedule, workout player, progress history, settings, and a Create Plan page for premade plans, config API export, and JSON import.
- Set-level workout logging for reps, seconds, weight, completion/skips, and notes.
- Built-in bodyweight, dumbbell, gym-machine, cardio, yoga, and mobility exercise vocabulary plus support for custom exercises in imported JSON.
- Fully local storage with Android SharedPreferences.

## Build

Open the repo in Android Studio and let Gradle sync. The runnable Android module is `composeApp`.

Prerequisites:

- Android Studio
- JDK 17
- Android SDK 35

Point Gradle at your local Android SDK. Opening the project in Android Studio generates `local.properties` for you on sync; if you build from the command line, create it yourself (it is intentionally not committed):

```sh
echo "sdk.dir=/path/to/your/Android/sdk" > local.properties
```

Useful tasks once Gradle is available:

```sh
./gradlew :composeApp:assembleDebug
./gradlew :composeApp:testDebugUnitTest
```

Install the debug APK on your Android phone for personal use.

## Release Signing

Release signing is local-only. Copy `keystore.properties.example` to `keystore.properties`, point it at your private keystore, and keep both the properties file and keystore out of Git.

```sh
cp keystore.properties.example keystore.properties
./gradlew :composeApp:assembleRelease
```

## AI Config Flow

1. Complete or edit your profile.
2. Open `Create` and tap `Copy Configuration API`.
3. Paste it into an AI app and ask for a personalized program.
4. Copy the returned JSON.
5. Stay on `Create`, paste the JSON, validate, review the preview, and activate it.
6. Run workouts and log set-level progress.
7. Copy the configuration API again when you want the AI to refine your plan using recent progress.

The app does not call any AI API.

## Privacy

Zanshin stores app data locally on device. It does not create accounts, include analytics, or call an AI API.

See [PRIVACY.md](PRIVACY.md) for the local-only privacy model.

## Assets And Licenses

Zanshin is licensed under the [MIT License](LICENSE). Bundled fonts are licensed separately under the SIL Open Font License; see `composeApp/licenses/`.
