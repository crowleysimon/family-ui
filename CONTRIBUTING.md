# Contributing to `family-ui`

Contributions are welcome. Because every sibling app in the suite depends on `family-ui`, keep changes focused, backward-compatible where practical, and thoroughly tested.

## Local setup

1. Clone this repository:
   ```bash
   git clone https://github.com/crowleysimon/family-ui.git
   cd family-ui
   ```
2. Ensure JDK 21 and the Android SDK (`minSdk` 34, `compileSdk` 37.1) are available (either via `ANDROID_HOME` or a gitignored `local.properties` containing `sdk.dir=...`).
3. If you are testing changes alongside a sibling app, keep `family-ui` as a sibling directory (`../family-ui`) next to the app repository so its `settings.gradle.kts` picks up your local checkout automatically.

## Verification

Run Android Lint and Robolectric unit tests as **separate** Gradle invocations. Co-running K2 FIR lint analysis with test sources can intermittently crash:

```bash
./gradlew :family-ui:lintDebug --console=plain
./gradlew :family-ui:testDebugUnitTest --console=plain
```

Both commands must pass before submitting a pull request.

## Guidelines

- Target the `main` branch and keep pull requests scoped to a single fix or component improvement.
- Design for **keypad-first navigation** (D-pad focus traversal, explicit focus rings, `1`–`9` hardware number shortcuts, and no touch-only controls).
- Preserve `rootProject.name = "family-ui-build"` in `settings.gradle.kts`, which sibling apps rely on for included-build isolation.
- Add or update Robolectric / Compose unit tests in `family-ui/src/test/` for any UI, key-handling, or contract changes.

## License

By contributing to `family-ui`, you agree that your contributions will be licensed under the [Apache License, Version 2.0](LICENSE).
