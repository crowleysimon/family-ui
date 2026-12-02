# Security Policy

## Supported versions

Security fixes are applied to the `main` branch.

## Reporting a vulnerability

Please report security issues privately through [GitHub Security Advisories](../../security/advisories/new) instead of opening a public issue. Include steps to reproduce, the affected package or contract, and any suggested mitigation.

## Scope

`family-ui` is an offline Android Jetpack Compose UI library (`minSdk = 34`):

- **Network & telemetry:** Declares no `INTERNET` or network permissions, makes no outbound requests, and includes no analytics or crash-reporting SDKs.
- **Manifest visibility (`AndroidManifest.xml`):** Declares only a `<queries>` element for `<provider android:authorities="com.crowleysimon.panel.familyprefs" />` so consuming apps on Android 11+ can read shared theme and hint-bar defaults from the Panel app.
- **Cross-app contracts:** `FamilyPreferencesClient` queries `com.crowleysimon.panel.familyprefs` read-only and returns `null` when unavailable. `FamilyStatusContract` defines read-only `ContentProvider` URIs (`com.crowleysimon.weather.status`, `com.crowleysimon.clock.status`, `com.crowleysimon.notes.status`). The library does not export any `ContentProvider`, `Service`, or `BroadcastReceiver` of its own.
