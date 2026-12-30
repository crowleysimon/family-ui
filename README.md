<div align="center">

# family-ui

**Shared Jetpack Compose UI kit, "Flush Tonal Rail" v2 design system, and hardware keypad toolkit for compact Android keypad phones.**

[![CI](https://github.com/crowleysimon/family-ui/actions/workflows/ci.yml/badge.svg)](https://github.com/crowleysimon/family-ui/actions/workflows/ci.yml)
![Android 14+](https://img.shields.io/badge/Android-14%2B-3DDC84?logo=android&logoColor=white)
![Kotlin · Jetpack Compose](https://img.shields.io/badge/Kotlin_%C2%B7_Jetpack_Compose-7F52FF?logo=kotlin&logoColor=white)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

</div>

<p align="center"><img src="docs/screenshots/showcase-clock.png" width="180" alt="Clock app running active countdown timers in light theme" />&nbsp;&nbsp;<img src="docs/screenshots/showcase-panel.png" width="180" alt="Panel quick settings screen in dark theme" />&nbsp;&nbsp;<img src="docs/screenshots/showcase-weather.png" width="180" alt="Weather forecast screen in light theme" />&nbsp;&nbsp;<img src="docs/screenshots/showcase-podcasts.png" width="180" alt="Podcasts new releases list in dark theme" /></p>

Compact Android keypad phones like the Doov R77 Pro and Qin F25 pack a touchscreen alongside a physical D-pad, numeric keys, and Call/Back buttons, so apps feel best when touch stays optional and the keypad does the heavy lifting. `family-ui` gives all twelve apps in the keypad suite one coherent look and feel — clear 2 dp focus rings, numbered `1`–`9` row shortcuts, predictable bottom keycap hints, and shared light/dark surfaces tuned for small portrait screens.

## Highlights

- **Per-app Flush Tonal Rail theming** — `FamilyTheme` pairs cool-neutral light (`#F6F7F9`) and dark (`#0D0F13`) `FamilyColors` tokens with each app's `FamilyAccent`, bundled `Inter` static fonts with tabular numerals (`tnum`), compact `FamilyShapes`, and calibrated non-bouncy `FamilyMotion`.
- **Keypad-ready lists & controls** — `DpadList` (with 1-row look-ahead scrolling and optional haptics), flush `FocusableRow`, recessed segmented `HomeTabs`, `FilterBar`/`FilterStrip`, flush 1-row 3-zone `SoftkeyBar` (plus `HintBar` adapter), compact `HardwareSwitch`/`HardwareSlider`/`HardwareProgressBar`/`InlineSegmentedControl`, `UndoStrip`, `ReadingScaffold` + `ScrollRail`, and `ConfirmDialog` give every screen wrap-around D-pad navigation and responsive touch support.
- **Hardware input guards** — `KeyRepeat` and `NumberShortcuts` separate initial action presses from held navigation keys and normalize `0`–`9` hardware key handling across IMEs.
- **Cross-app preferences & status** — read-only `ContentProvider` contracts sync family-wide theme and hint-bar defaults from Panel and power Launcher's glanceable status strip.

## What's included

### Theme (`com.crowleysimon.family.ui.theme`)

- `FamilyTheme`, `FamilyColors`, `LocalFamilyColors`, `FamilyThemeTokens`, `familyLightColors`, `familyDarkColors` — Cool-neutral v2 "Flush Tonal Rail" design tokens (`#F6F7F9` light / `#0D0F13` dark canvas) parameterized by `FamilyAccent`, complete Material 3 `ColorScheme`, `FamilyShapes` (`4/6/8/10/12 dp`), `FamilyTypography` (bundled `Inter` 400/500/600/700 with `tnum`), `FamilyMotion`, and `testTagsAsResourceId` semantics.
- `familyLightColorScheme`, `familyDarkColorScheme` — Complete cool-neutral Material 3 color schemes parameterized by `FamilyAccent`.

### Components (`com.crowleysimon.family.ui.components`)

- `DpadList` — D-pad navigable `LazyColumn` with 1-row look-ahead scrolling, subtle optional haptics, continuous direction repeat, and `1`–`9` hardware number shortcuts (`ListPosition`/`LocalListPosition` retained as `@Deprecated` for source compatibility).
- `FocusableRow` — Full-width flush tonal row with animated `3 dp` left accent rail, `17 dp` shortcut badge, and optional trailing focus chevron.
- `HomeTabs` — Recessed segmented tab bar (`8 dp` track / `6 dp` elevated active segment) with optional `focused` prop for 2D-grid `↑` tab handoff.
- `SoftkeyBar` & `Softkey` — Flush 1-row, 3-zone hardware softkey footer managing bottom safe-drawing insets behind its background (`HintBar` retained as a backwards-compatible adapter delegating up to 3 hints onto `SoftkeyBar`).
- `HardwareSwitch`, `HardwareSlider`, `HardwareProgressBar`, `InlineSegmentedControl`, `FilterStrip` — Compact hardware-first controls tuned for `270×360 dp` screens.
- `FilterBar` — Compact `5 dp` filter selector bar with D-pad focus and cycling support.
- `UndoStrip` — Slim `32 dp` opt-in undo bar for triage screens (bound by host to hardware key `0`).
- `ReadingScaffold` & `ScrollRail` — Shared long-form reading container with ~⅓-viewport `↑`/`↓` scrolling and a trailing `2 dp` scroll-position rail.
- `Keycap` — Borderless `4 dp` neutral keycap badge backed by `FamilyIcons` vectors for directional and star glyphs.
- `ConfirmDialog` — Keypad-safe confirmation dialog (`12 dp` modal) that swallows `Call`, `*`, and `#`, dismisses on `Back`, auto-focuses the cancel button, and draws explicit `1.5 dp` focus borders.
- `ScreenHeader` (with right-aligned subtitle and optional `2 dp` `loading` bar), `SectionHeader` (sentence case), `MutedText`, and open-canvas `EmptyState` (with optional `icon`).

### Vector icons (`com.crowleysimon.family.ui.icons`)

- `FamilyIcons` — Unified set of 52 rounded-stroke/geometric vector icons covering navigation, files, email, media, time, weather, and system controls (zero text-box fallbacks or raw Unicode glyphs).

### Hardware keypad helpers (`com.crowleysimon.family.ui.input`)

- `isInitialPress`, `isActionKey`, `Key.numberShortcut()`, `Key.literalDigit()` — Auto-repeat guards for action vs navigation keys and explicit `0`–`9` hardware key mapping.
- `numberedLabel`, `shortcutNumberFor`, `Modifier.numberedSemantics` — `1`–`9` row shortcut labels and accessibility semantics.

### Cross-app contracts (`com.crowleysimon.family.ui.prefs` & `com.crowleysimon.family.ui.status`)

- `FamilyPreferencesContract`, `FamilyPreferences`, `FamilyThemeMode`, `FamilyPreferencesClient` — Read-only `ContentProvider` client for family-wide theme and hint-bar defaults exposed by Panel at `content://com.crowleysimon.panel.familyprefs/prefs` (returns `null` gracefully if Panel is not installed).
- `FamilyStatusContract` — Read-only `ContentProvider` summary contracts (`Weather`, `Clock`, `Notes`) used by Launcher's glanceable status strip.

## Privacy & permissions

- **Library-only manifest.** `family-ui` is an Android library module (`com.android.library`) with no launcher activity, no network permissions, no analytics, and no crash SDKs.
- **On-device queries only.** `family-ui/src/main/AndroidManifest.xml` declares only a `<queries>` entry for `com.crowleysimon.panel.familyprefs` so sibling apps can read shared theme and hint-bar defaults from Panel locally on Android 11+.

## Consuming `family-ui` in sibling apps

Sibling Android apps resolve `family-ui` as a Gradle composite included build (`../family-ui` next to the app checkout, or overridden with `-PfamilyUiDir=/path/to/family-ui` or `FAMILY_UI_DIR`):

```bash
git clone https://github.com/crowleysimon/family-ui.git
```

In a sibling app's `settings.gradle.kts`:

```kotlin
val familyUiDir = providers.gradleProperty("familyUiDir").orNull?.let(::file)
    ?: providers.environmentVariable("FAMILY_UI_DIR").orNull?.let(::file)
    ?: generateSequence(rootDir.parentFile) { it.parentFile }
        .map { File(it, "family-ui") }
        .firstOrNull { it.isDirectory }
    ?: throw GradleException(
        "Missing sibling family-ui repo. Clone https://github.com/crowleysimon/family-ui.git " +
            "next to this repo (../family-ui) or pass -PfamilyUiDir=/path/to/family-ui."
    )

includeBuild(familyUiDir) {
    dependencySubstitution {
        substitute(module("com.crowleysimon.family:family-ui")).using(project(":family-ui"))
    }
}
```

> **Note:** `settings.gradle.kts` intentionally sets `rootProject.name = "family-ui-build"` so sibling builds can identify and isolate included-build output directories if needed.

## Building from source

Requires JDK 21 and Android SDK (`compileSdk` 37 / minor API level 1, `minSdk` 34). Create a gitignored `local.properties` with `sdk.dir=/path/to/Android/Sdk` if `ANDROID_HOME` is not set.

Run Android Lint and Robolectric unit tests as **separate** Gradle invocations (co-running K2 FIR lint analysis with test sources can intermittently crash):

```bash
./gradlew :family-ui:lintDebug --console=plain
./gradlew :family-ui:testDebugUnitTest --console=plain
```

## Documentation & icon kit

Alongside the Compose library, this repository hosts the shared engineering docs and launcher-icon kit used across the suite:

- **[Keypad-first engineering guidelines](docs/guidelines.md)** — hardware key-map contract (`Call` / `*` / `#`, `HintBar`, list wrapping, `1`–`9` shortcuts, IME handling), project skeleton, architecture rules, testing playbook, and pitfall catalogue.
- **[Keypad Android prior art survey](docs/keypad-android-prior-art.md)** — landscape review of D-pad/T9 launchers, IMEs, ROMs, and general-purpose Android apps on compact keypad hardware.
- **[Shared adaptive & monochrome icon kit](icon-kit/README.md)** — Expressive Tonal launcher icon artwork ([`family-icons.svg`](icon-kit/family-icons.svg)), Android adaptive/monochrome/WebP generator ([`generate_icons.py`](icon-kit/generate_icons.py)), and unit tests ([`test_generate_icons.py`](icon-kit/test_generate_icons.py)).

<p align="center"><img src="icon-kit/exports/contact-sheet.png" width="520" alt="Expressive Tonal launcher icons contact sheet for the keypad app suite" /></p>

## Part of the keypad suite

Built for compact Android keypad phones (such as the Doov R77 Pro and Qin F25) — touch still works when you want it, but every screen is designed to be 100% usable with the physical keypad alone. All twelve apps share [`family-ui`](https://github.com/crowleysimon/family-ui):

- [Browser](https://github.com/crowleysimon/browser) — WebView browser with host ad-blocking & reader mode
- [Clock](https://github.com/crowleysimon/clock) — Alarms, timers, and stopwatch
- [Contacts](https://github.com/crowleysimon/contacts) — System address book with T9 search
- [Files](https://github.com/crowleysimon/files) — Local file manager and document picker
- [Gallery](https://github.com/crowleysimon/gallery) — Local photo and video gallery
- [Games](https://github.com/crowleysimon/games) — Offline keypad games shelf (Sudoku, 2048)
- [Launcher](https://github.com/crowleysimon/launcher) — 9-slot home screen launcher
- [Notes](https://github.com/crowleysimon/notes) — Voice-first local notes and checklists
- [Panel](https://github.com/crowleysimon/panel) — Notification & quick-settings panel
- [Podcasts](https://github.com/crowleysimon/podcasts) — Offline-capable podcast player
- [RSS](https://github.com/crowleysimon/rss) — Local RSS/Atom feed reader
- [Weather](https://github.com/crowleysimon/weather) — Local-first forecasts and radar

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for the full text.

Bundled `Inter` v4.1 static font weights (`family-ui/src/main/res/font/inter_*.ttf`) are licensed under the **SIL Open Font License, Version 1.1** (Copyright 2016 The Inter Project Authors).

- [CONTRIBUTING.md](CONTRIBUTING.md)
- [SECURITY.md](SECURITY.md)
