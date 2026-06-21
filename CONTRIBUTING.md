# Contributing

Thanks for taking a look at Zanshin. This is a small Android-first app, so the best contributions are focused, easy to review, and keep the local-only product shape intact.

## Development

Use Android Studio or the Gradle wrapper from the repository root.

```sh
./gradlew :composeApp:testDebugUnitTest
./gradlew :composeApp:assembleDebug
```

The runnable Android module is `composeApp`.

## Guidelines

- Keep user data local unless a change explicitly discusses privacy and storage implications.
- Add or update focused tests for importer, scheduling, program transforms, and persistence behavior.
- Keep generated build outputs, local SDKs, signing files, and planning assets out of Git.
- Avoid committing personal workout data, prompt outputs, or local screenshots that include private information.

## Release Signing

Release signing is intentionally local. Copy `keystore.properties.example` to `keystore.properties` and point it at your private keystore. The real `keystore.properties` and keystore files are ignored by Git.
