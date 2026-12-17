# Guidelines for building small-screen, keypad-first Android apps

**Status:** living document. Started 2026-09-19 from the Podcasts project, distilling
decisions from it and its siblings (RSS, Notes, Browser, Weather, Clock,
Launcher, Panel, Files, Gallery, Games, Contacts).
**Canonical home:** this repo (`../family-ui/docs/guidelines.md` from any sibling app). Do not
copy it into app repos — stale copies are how drift happened (2026-09-21).
**Purpose:** make the next app — and the one after that — faster to build and less
prone to repeating old mistakes.
**How to use:** open it by path when working in a sibling app and adapt it as
decisions change. Append-mostly: when you make a new decision, add it to the relevant
section with a one-line rationale. Delete rules that stop being true rather than
letting them rot.

This file describes *conventions*, not code. Concrete code lives in the apps; when a
snippet here and the app disagree, update whichever is wrong and record why in §14.

Tags on rules: `(App, YYYY-MM-DD)` is provenance — where a rule was learned; it applies
family-wide unless the rule is marked **media-only**, which applies solely to apps that
play media. `**VERIFY:**` marks a claim nobody has checked; confirm it on real
hardware or in a sibling repo, then delete the marker.

---

## 0. The 60-second version

- Portrait, 480×640-ish screens with a D-pad and T9 keypad (the Qin is 640×960 —
  design for the 270 dp-wide Doov first). Touch is secondary; every action must be
  reachable with hardware keys.
- Key map by role: Call = primary global action, `#` = secondary, `*` = the
  screen-contextual menu (§1). The `HintBar` documents every shortcut; lists wrap.
- Compose only, single `:app` module, custom navigator, Room as the source of truth,
  Hilt for wiring, WorkManager for background work, Media3 where the app plays media.
  The stack is a default, not a mandate: dropping a piece is a decision to justify and
  record in §14 (Panel ships on NotificationManager + DataStore alone).
- Pure helpers for policy/formatting, services for real work, thin ViewModels.
- All user-facing text in string resources, with plurals where counts appear.
- The gate is two Gradle invocations — `:app:testDebugUnitTest` (Robolectric JVM, no
  device) then `:app:lintDebug` (§6). TDD, red→green.
- **The suite's gold standard is its JVM integration tier** (§6 layers 4–5: real Hilt
  graph, real Room, real key events). Green unit tests alone have twice hidden a
  broken app; when time is short, write these.
- No secrets in git, privacy-first by default.
- Ship a device checklist with the first feature, and walk it before release.

**Reading order for a new app:** §0 → §1 → §12, then only the sections the app
touches. §13 is a reference, not a read-through. Consume shared UI primitives from
`family-ui` (`com.crowleysimon.family:family-ui`, §4), and copy app-architecture
patterns (`Navigator`, `AppController`) from migrated sibling repos (`Clock`), never
from prose in this file.

---

## 1. Hardware and interaction contract

### Target devices

| Device | Screen | Notes |
|---|---|---|
| Doov R77 Pro | 480×640 portrait, ~270×360 dp usable | Android 14 GSI (DumberOS/Lineage), D-pad + T9 + Call/`*`/`#`. The original target. |
| Qin F25 | 640×960, ~320×480 dp | Android 14, D-pad + T9 with `*`/`#`; verify the Call keycode reaches the app. |
| Any modern phone | — | Touch works, but never as the only path. |

Always design for the smallest of these first; a layout that works at 270 dp wide works
everywhere. Lock the activity to portrait — it is a deliberate product decision, not an
accident — and suppress `LockedOrientationActivity`/`DiscouragedApi` with
`tools:ignore` plus a comment explaining why.

### Key map

Up/Down, Left/Right, OK and Back are the same in every app. Call and `#` are the two
global slots: map them by **role**, not by literal action, so muscle memory carries
across the family even when the domain differs. `*` stays the screen-contextual menu.

| Key | All screens | Text fields |
|---|---|---|
| Up/Down | move focus between rows/controls, wrap at the ends | IME cursor |
| Left/Right | context-specific: tabs, filters, settings values, pickers | IME cursor |
| OK | activate the focused row/control | confirm |
| Back | up one screen | close IME first |
| Call | the app's **primary global action** | disabled |
| `*` | screen-contextual menu ("More" in most apps) | disabled |
| `#` | the app's **secondary global action** | disabled |

The slots map to each app's own domain. Append a row when an app's design starts
(§12 step 1); record an unused slot as unassigned rather than leaving it blank:

| App | Call — primary action | `#` — secondary action |
|---|---|---|
| Podcasts | play/pause | open/close the player |
| RSS | — (unassigned) | Search |
| Notes | start voice capture | Find |
| Weather | refresh | cycle the active location |
| Clock | new alarm / timer entry | — (unassigned) |
| Launcher | open the dialer | Settings |
| Browser | open the address bar | toggle night mode |
| Panel | flip to the other root page (pops pushes) | open/close Settings |
| Files | Open / Select | Search |
| Gallery | play/slideshow (video autoplay on Call) | Search |
| Contacts | new contact | Search |
| Games | New game of the selected game (Hub) / Hint (Game) / New game (Sudoku menu) | Stats (Hub and Sudoku menu) / Toggle notes (Game) |

Rules that came from real feedback:

- **The `HintBar` documents non-obvious actions only; it is not part of D-pad
  navigation, and hides when empty.** Keep hardware global/contextual keys (`Call`,
  `*`, `#`, `0`, on-page digit shortcuts), non-obvious directional actions (`←→`
  Adjust/Frames/Repeat, `←`/`→` Dismiss/Undo, `▲` Gallery tabs, `▲▼` Radar zoom,
  `▼` IME exit), `OK` only on buttonless entry/canvas screens (e.g. `AlarmEdit`,
  `TimerEntry`, `Rename`, `Ringing`), and `Back` only when its behaviour is
  non-obvious (`Back · Hide keyboard` / `Back · Erase` while typing). Omit
  self-evident controls (`OK` Open/Select on lists, `1–9` Jump already printed on
  rows, `←→` Tabs when `HomeTabs` is visible, `↑↓` Scroll, and `Back` Exit/Close).
  When a screen has no non-obvious hints (`HintBar(emptyList())`), the dock hides
  while still preserving the bottom navigation-bar inset (2026-11-25). Every
  displayed hint stays tappable (`onClick` wired to the same shared action) for
  touch users, and lists wrap at their ends (below) so focus can never wander into
  the bar. If the OS or an IME swallows a key, the tappable hint is the fallback —
  an inert hint is a silent contract violation, and Weather shipped one until
  review caught it (2026-09-21).
- **Hardware shortcuts are disabled while a text field has IME focus**, and the first
  Back closes the IME. **T9 IMEs eat Back as backspace while text is present** — never
  make Back the sole way to commit or save a focused text field (Notes' `EditScreen`
  promised "Back saves" while TT9 deleted the note character by character until it
  saved empty, 2026-10-16); auto-save drafts live / on dispose and provide an explicit
  OK / IME-action or D-pad Up commit path.
- **Key repeat: navigation repeats, actions do not.** Held keys emit repeat events
  (`repeatCount > 0`); Up/Down/Left/Right act on every one so holding a direction
  scrolls, while OK, Call, `*` and `#` fire only on the initial press — a repeating
  Call would toggle play/pause at key-repeat rate. Long-press is not an affordance
  unless a screen documents otherwise.
- **Global keys publish their outcome as observable state.** Weather's Call refresh
  originally ran in the activity with no channel back to the screen, so a failed
  refresh was completely silent; a singleton `RefreshState` shared by the Call
  handler, the hint and the screen fixed it (2026-09-21).
- **Lists wrap at the ends** (Down on the last row goes to the first and vice versa) so
  the user never gets stuck. The exception: when a control sits above the list (a filter
  bar or error banner), Up from the first row reaches it instead of wrapping.
- **Numbered menus:** prefix the first nine actions with `1`–`9`; pressing that key
  while the list has focus runs the action immediately and moves the highlight there.
  Numbers type digits in text fields. **Cap numbered lists at nine** — if a tenth entry
  is needed, move a secondary entry elsewhere (Statistics went to Settings in Podcasts
  for exactly this reason) rather than shipping an unnumbered row.
- **Focus must always be visible and never colour-only:** 2 dp primary border +
  container fill + shape morph. A list draws its focus ring only while it owns focus,
  so a row never looks selected while another control has focus.
- **Focus memory and `SaveableStateHolder` cleanup on pop:** each screen restores its
  previously focused row when revisited (Back or a number shortcut), via
  `rememberSaveable` + a stable `Screen.saveKey()`. Player screens are the exception
  and always open on their primary control. **Evict popped screens from the root's
  `SaveableStateHolder` (`removeState(poppedKey)`) when `Navigator.pop()` removes a
  route from the back stack** — keeping saved state for a screen that is still on the
  back stack preserves focus memory on return, whereas keeping it after the screen is
  popped causes transient entry screens (`TimerEntry`, `Address`) to resurrect stale
  typed input on their next push (Clock, Browser, 2026-10-16).
- **Dialogs are for confirming destructive actions only.** Cancel is focused by
  default; the dialog must be fully OK/Cancel navigable. Prefer pushed screens over
  bottom sheets: focus must never enter an overlay that the D-pad cannot leave.
- **Touch is a second input path.** No action is touch-only; rows are tappable, but the
  same action is always reachable from the D-pad.
- **Read-only screens** (Stats, Licences, long text) use focusable rows purely so
  Up/Down scrolls, with OK doing nothing and an empty `HintBar(emptyList())` (no
  dock chrome, bottom inset preserved). Do not invent fake actions to make a
  read-only screen feel interactive.
- **Sanctioned screen-contextual Up/Down: Radar (Weather).** The screen has no rows —
  its canvas owns the viewport — so ▲/▼ zoom the map, clamping at the ladder ends like
  a map at its limit (it is not a list, so no wrap); ◄/► already step frames there.
  Record similar Up/Down reuse per screen only where nothing would otherwise receive
  focus (2026-09-23).

### Screen recipes

- Header: `ScreenHeader(title, subtitle?)`; flexible content next; `HintBar` last —
  pinned to the bottom edge of the window with its background running down behind
  the navigation bar (§4 inset contract). **Height contract:** every screen's root is
  `Column(Modifier.fillMaxSize())`, and the flexible middle takes
  `Modifier.weight(1f)` — the list itself, or a trailing `Spacer(Modifier.weight(1f))`
  when the body is text or an empty/loading state. A root that wraps its content
  (`fillMaxWidth()` with no weighted child) leaves the HintBar floating mid-screen on
  short screens (Weather, 2026-09-23). **The weight must land on a direct child of
  the root Column.** A content composable that accepts `modifier` and never applies
  it silently drops the `weight(1f)` its screen passed — the identical floating-bar
  symptom with a different cause, invisible to a test that only exercises the
  composable with its default modifier (Panel's `SettingsContent`/`SetupContent`,
  2026-10-04). Regression-guard both the root and the handoff: host the screen (or
  the weighted content composable) in a full-size Column with a marker after it and
  assert the marker sits at the root bottom.
- Lists: one focusable `DpadList` with numbered shortcuts and wrapping.
- Empty states: a short message plus a muted hint pointing at where to go next
  ("Press ► for New releases"); never leave a blank screen. **Do not auto-navigate
  from an empty state** — a push driven by "no rows yet" races the first
  seeding/loading emission and surprises users on transient empties; make the way
  forward an explicit first action row (or OK) instead, which is deterministic and
  testable (Weather, 2026-09-21).
- Text entry (search, add-by-name, rename, editor):
  - **Field focus + round-trip D-pad:** the field takes focus on entry so the keypad
    can type immediately, Down moves to the results list (or action row below) **even
    when the list is empty** — drop any `items.isNotEmpty()` guard on the focus
    handoff: a guarded Down leaves the IME up, the hardware shortcuts disabled and the
    field's own OK swallowed, while the list container is focusable even when empty
    (Podcasts' Search, RSS's Folders, 2026-10-16) — **Up
    from row 0 of the list returns focus to the field** (`wrapUp = false` +
    `onVerticalMove`), and a `DisposableEffect` restores
    `hardwareShortcutsEnabled = true` on dispose. Weather's first Add location screen
    omitted the entry focus and Down path and was touch-only while 142 tests stayed
    green (2026-09-21); its later version gained both the Up-from-row-0 return path
    (`AddLocationScreen`'s `onVerticalMove`, 2026-10-16) and unguarded Down into the
    empty `DpadList` container.
  - **Wire both `onPreviewKeyEvent(Key.DirectionCenter / Key.Enter)` AND
    `keyboardOptions` + `keyboardActions`:** on physical T9 handsets, pressing `OK`
    while the IME is active dispatches an IME editor action (`ImeAction.Done` /
    `Go` / `Search`) through the `InputConnection` instead of a raw `KeyEvent`. A
    `BasicTextField` / `OutlinedTextField` that listens only to `onPreviewKeyEvent`
    silently drops `OK` on device (Podcasts' `AddUrl`/`Search` and RSS's
    `Folders`/`FeedDetail`, 2026-10-16).
  - **Digits type literal digits, never T9 letters** — the required contract, specified
    2026-10-16 from the F25 measurements and **not yet implemented in any field**
    (tracked as `podcasts:1f1bcb3fd3` and `rss:fda363a739`): in URL, search and name
    fields, consume `Key.Zero`–`Key.Nine` in `onPreviewKeyEvent` (a `literalDigit():
    Char?` helper beside `numberShortcut()`), append the character on the initial press
    and return `true` so the T9 IME never remaps `2026` to `a am` or corrupts numeric
    feed URLs (`…/feed2.xml`, `?id=123`); held digits consume without appending, and
    letters still reach the IME (observed on Podcasts' Search/AddUrl and RSS's four
    fields, 2026-10-16).
  - **Never rely on `Back` as the sole commit/save path:** T9 IMEs consume hardware
    `Back` as backspace while text is present, so a "Back saves" editor deletes the
    user's draft character by character (Notes' `EditScreen`, 2026-10-16). Auto-save
    drafts live / on dispose and provide an explicit `OK` / IME-action or D-pad `Up`
    commit control.
  - **The hint bar follows the focus owner honestly:** while a text field owns IME focus
    the bar advertises the working exit — a `▼ Results` / `▼ Save` hint (its tap moves
    focus out of the field) and `Back Erase` while text remains — never keys the IME
    swallows (`Back Close` lies while Back is backspace); once the list owns focus the
    action hints (`OK … / Back Close`) return (RSS's Folders and Podcasts' Search landed
    it 2026-10-16; Weather's Add location and Launcher's Rename are specified but not
    yet landed — `Weather:71faa68d25`, `Launcher:6db4beb134`).
  - **Give every text field a visible focus container and an internal placeholder:**
    use `OutlinedTextField` (Weather's `AddLocation`, Launcher's `Rename`) or wrap
    `BasicTextField` in a `FocusableRow`-styled container with its hint rendered inside
    `decorationBox` only when `text.isEmpty()`. Never place a static `Text("Search or
    type URL")` sibling beside `BasicTextField` in a `Row` — typed text runs directly
    into the label and starves the field of width on 270 dp screens (Browser's
    `AddressScreen`, 2026-10-16).
  - **Prefilled fields select the seed:** when a field opens carrying text (a rename, an
    edit seeded with a value), seed the `TextFieldValue` selection as
    `TextRange(0, text.length)` so the first typed key replaces the seed; a caret at
    position 0 splices new text in front of it (landed in Launcher's Rename —
    `TextRange(0, label.length)` on the editor seed, 2026-10-16).
- Long text (show notes, licence texts): focus blocks/paragraphs so Up/Down scroll; a
  block taller than the viewport scrolls in place before focus advances.
- Mini-players/status strips are non-focusable so the D-pad skips them.

---

## 2. Project skeleton

```
app/src/main/java/<package>/
  di/          Hilt modules: database, network, work, playback (media apps), bindings,
               app (the Clock binding)
  data/        Room entities, DAOs, database, repositories, projections
  network/     HTTP client, fetchers, API clients, network status
  work/        background refresh/tasks
  settings/    DataStore-backed settings store
  ui/          components/, nav/, screens/<feature>/, theme/, <App>Root.kt

  # domain packages — add only what the app needs; these four are media/RSS-era
  playback/    service, connection, coordinator, queue sync, pure rules
  downloads/   downloader, workers, scheduler, storage manager, notifier
  feed/        parser wrappers, normalisation, OPML, date/duration parsing
  reader/      HTML sanitising and block parsing

# repo root
benchmark/     dev-only macrobenchmarks and baseline profile generation
tools/         dev scripts (spike helpers, fixture generation)
```

Rules of thumb:

- **Single `:app` module** plus the dev-only `:benchmark` module. Split modules only
  when build times or team boundaries demand it; this stack builds in seconds.
- **No Navigation Compose.** Use a small custom `Navigator` (a `SnapshotStateList` of a
  sealed `Screen`) plus `AppController` for hardware-key routing. It gives explicit
  control over focus, saveable state and D-pad behaviour that is awkward with the
  library. `Screen` entries get a stable `saveKey()`.
- **The stack survives process death.** Hold it in `rememberSaveable` with a `Saver`
  over `Screen.saveKey()` (or in `SavedStateHandle`): this hardware kills background
  processes routinely, and a user returning to a reset root has lost their place. An
  app that resets deliberately records it in §14.
- **Back goes through `OnBackPressedDispatcher`/`BackHandler`**, never the deprecated
  `onBackPressed()` override — the §6 test recipe drives it exactly that way.
  Predictive back is a deliberate non-issue here: Back is a hardware key.
- **No fragments, no activities beyond one.** One `MainActivity`, one Compose tree.
- **Screens are composables** under `ui/screens/<feature>/`, each with a `ViewModel`
  when it has state, and a ViewModel-less content composable for rendering tests.

### Version pins

Keep one `gradle/libs.versions.toml`. Pin everything; bump deliberately (one stable
bump per commit, suite + build gate). A known-good stack as of 2026-11-24 — before
pinning a new app, diff this table against `gradle/libs.versions.toml` in this repo or
`Clock/gradle/libs.versions.toml` and correct the table when they disagree:

| Tool | Version |
|---|---|
| Gradle wrapper / AGP / Kotlin / KSP | 9.6.0 / 9.5.1 / 2.4.21 / 2.3.14 |
| Compose BOM / Material3 | 2026.11.01 (stable) / 1.5.0 via BOM |
| `family-ui` (local composite build) | `com.crowleysimon.family:family-ui:0.1.0` (`../family-ui`) |
| compileSdk / minSdk / targetSdk | 37.1 (`release(37) { minorApiLevel = 1 }`) / 34 / 37 |
| Hilt / Hilt Compose+Work | 2.60.1 / 1.4.0 |
| Room / WorkManager / DataStore | 2.8.5 / 2.11.2 / 1.2.1 |
| Media3 | 1.11.1 |
| OkHttp / Coil / jsoup / rssparser | 5.5.0 / 3.6.3 / 1.23.2 / 6.1.8 |
| Sentry SDK / Sentry Gradle plugin | 8.58.0 / 6.27.0 |
| Robolectric / coroutines-test / JUnit4 | 4.17 / 1.11.0 / 4.13.2 |

Why so new? Material 3 Expressive (`MaterialExpressiveTheme`, `MotionScheme.expressive()`,
`LinearWavyProgressIndicator`) graduated to stable in Compose BOM `2026.11.01` /
Material 3 `1.5.0`, letting the family move off `compose-bom-alpha`. Android 14+
(`minSdk 34`) is a deliberate choice for a modern GSI device; older devices would need
fallbacks for foreground service types and media APIs.

### Mandatory manifest bits

- `usesCleartextTraffic="false"`; HTTPS-only by policy (reject non-https media).
- `POST_NOTIFICATIONS`; `FOREGROUND_SERVICE` plus the matching per-type permission
  (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `FOREGROUND_SERVICE_DATA_SYNC`, …) and the
  service's `android:foregroundServiceType` for anything long-running — with
  targetSdk 34+ you need the permission *and* the type, and a missing type
  permission fails at runtime, not at build time.
- WorkManager initializer removed if you provide your own `Configuration.Provider`.
- No new permission without a discussion: each one is a user-facing decision.

---

## 3. Architecture rules

These rules describe the default stack. When an app genuinely has no use for a piece,
drop it — but the deviation is a decision: justify it and log it in §14 (Panel runs
with no Room, WorkManager or media stack; its notifications are
live system state and its config is a single DataStore key).

- **Room is the single source of truth.** UI observes Flows; services and workers read
  and write Room, never the other way around. Everything durable lives there — in
  Podcasts, for example, queue order, download state and playback position.
- **Services own real work.** Long-running state lives in a foreground service (a
  `MediaSessionService` in media apps) with background watchers; the UI never touches
  it directly, only a connection/coordinator facade (`PlaybackConnection`/
  `Coordinator`) exposing `Flow`s.
- **Pure helpers for decisions and formatting** (`PlaybackRules`, `SmartDownloadPolicy`,
  `Formatters`, parsers). Anything with branching logic and no Android dependencies
  belongs in a pure function so it can be unit tested exhaustively. This single rule is
  the highest-return testability decision in the whole stack.
- **Thin ViewModels**: map Flows to UI state, expose intents; no Android `Context`
  unless unavoidable (if you need strings there, see §5 and prefer passing data to the
  UI).
- **Repositories wrap DAOs.** Make them interfaces with `@Binds` implementations when
  tests need fakes (fetchers, downloaders, schedulers, notifiers); keep simple
  `@Singleton` classes for straight DAO access.
- **Inject `Clock`** everywhere time is read; never call `System.currentTimeMillis()`
  in logic. Tests use fixed/mutable clocks.
- **Time-windowed reads recompute their window inside the flow.** An "hours from now"
  query that captures `now`/end-of-day once at flow creation goes stale the moment the
  window passes — Weather's Today screen kept showing yesterday's hours after local
  midnight in an app left open. Compute the window from the injected `Clock` inside a
  ticker `flatMapLatest` (2026-09-21).
- **Third-party quotas are budgeted by a pure, tested rule, not prose.** Weather's
  radar computes how many frames fit the free tier's 100 req/min from the real
  viewport geometry (`RadarRules.framesWithinBudget`); the plan's prose estimate of
  request counts was wrong by 2× and would have burst the limit mid-load
  (2026-09-21).
- **IO on IO dispatchers**; UI state on Main. WorkManager for anything that must
  outlive the process.
- **Threading contract at boundaries**: document which thread a component mutates
  state on, especially for services where player callbacks and coroutines both run on
  Main. Documentation alone doesn't serialize anything: a shared state machine must
  *own one dispatcher* — bind the production scope to `Dispatchers.Main.immediate` so
  every entry point (service callbacks, UI actions, tick loops) lands on the same
  thread, and make harness tests use the same dispatcher. The clock app shipped
  mutations racing on `Dispatchers.Default` against `ring()` on Main until a
  whole-branch review caught it (2026-09-21).

### Data conventions

- UUID string primary keys, `createdAt`/`updatedAt`, soft delete via `deletedAt`, all
  reads as `Flow`, queries filter `deletedAt IS NULL`. Cascading cleanup of child rows
  lives in the DAO as an `@Transaction` default method (Weather's `deleteForecastFor`
  wiped current + hourly + daily) so multi-table atomicity never leaks into callers
  (2026-09-21).
- Hand-written migrations, one per version bump, matched to Room's generated schema
  exactly. Every migration gets a test that creates the old version's schema,
  migrates, and proves rows survive. Export the schema (`exportSchema = true`) and
  commit the JSON: its diff is free review of schema drift and feeds
  `MigrationTestHelper`. Never `fallbackToDestructiveMigration` in release — a failed
  migration is a bug to fix, not user data to drop.
- Test DAO queries against in-memory Room with `allowMainThreadQueries()` and
  `setQueryExecutor { it.run() }` for deterministic ordering.
- Settings: one `SettingsStore` over `DataStore<Preferences>`, one `Flow` + one setter
  per key, defaults in a companion. Constructor-testable; no Android context needed.
- Aggregate/read-time calculations belong in SQL or pure Kotlin, never in stored
  counters that can't be recomputed (e.g. listening stats store raw sessions and sum at
  read time so future metrics need no migration).

---

## 4. UI kit (`family-ui`)

**Canonical source (2026-11-24): `family-ui` (`com.crowleysimon.family:family-ui:0.1.0`).**
Shared Material 3 Expressive theme tokens and core keypad primitives live in the local
Gradle composite build at `../family-ui` (see `README.md` for
the full API surface and `icon-kit/README.md` for the 14-app palette map). Include it in each app's `settings.gradle.kts`
via the worktree-safe `includeBuild(familyUiDir)` block (reference: `Clock`) and depend
on `implementation(libs.family.ui)`.

- **Strict library boundary:** `family-ui` owns **only** `FamilyTheme` / `FamilyAccent`
  (shared neutral `#F7F7F5` / `#101418` canvas + per-app light/dark accent + M3
  Expressive motion/shapes/typography), the 10 core primitives (`Keycap`, `HintBar`,
  `FocusableRow`, `DpadList`, `HomeTabs`, `ScreenHeader`, `ConfirmDialog`, `FilterBar`,
  `SectionHeader`, `MutedText`), and pure input helpers (`KeyRepeat`, `NumberShortcuts`).
  It carries **zero** Hilt, Room, DataStore, `Navigator`, domain rows, or Android string
  resources.
- **Per-app palette contract:** Each app defines its own `FamilyAccent` in its own
  `Theme.kt` (matching its dark glyph colour in `icon-kit/generate_icons.py`)
  and wraps `FamilyTheme(accent = ...)`. Apps with extra semantic roles (`Weather` rain
  highlights, `notes`/`podcasts`/`Gallery` badges) use `colorSchemeOverride` rather than
  forking the theme.
- **App-architecture reference implementations:** For non-UI pieces (`Navigator` with
  Bundle persistence, `AppController`, `MainActivity` key dispatch + edge-to-edge),
  copy from a migrated sibling (`Clock`) rather than rewriting from prose.

Summary of the `family-ui` primitives (authoritative code lives in `family-ui/`):

- `DpadList` — the one list primitive: lazy list, stable keys, wrapping, numbered
  shortcuts (`firstNumberedIndex`), optional `onHorizontal`, optional `isSelectable`,
  optional `selectionVisible` and scrollable `header`, anchored `selectedIndex`, its own
  `LazyListState`. Automatically provides `LocalListPosition` per contiguous selectable
  run so non-selectable `SectionHeader`s split segmented card groups cleanly.
- `FocusableRow` — Material 3 Expressive segmented card (`20 dp` outer / `6 dp` inner
  corners, springing to `20 dp` + `2 dp` primary ring on focus; `6 dp` inner vertical
  padding preserves 7 visible rows on 270×360 dp Doov). Pass `shortcutNumber` (1–9 via
  `shortcutNumberFor(position)`) to render Games' left-aligned `Keycap` badge before
  the row content, paired with `hideShortcutSemantics = true` + `Modifier.numberedSemantics`
  where existing tests or accessibility read `"<digit> <label>"` (2026-11-25). When a row
  has a leading `shortcutNumber` keycap, place any avatar, thumbnail, or type badge on the
  trailing edge rather than stacking a second badge between the keycap and the title;
  keep small inline status marks (such as a favourite star) next to the title or before
  the trailing badge (2026-12-09).
- `EmptyState` — centred `surfaceContainerLow` rounded pill (`18 dp` corners) with
  `title` and optional `subtitle`, sized to fill the flexible `weight(1f)` body on empty
  lists across all apps (2026-11-25).
- `HintBar` / `Hint` / `Keycap` — Option C refined rounded bottom dock (`18 dp` top
  corners, `14 dp` side padding, borderless tonal `Keycap` badges with crisp `FamilyIcons`
  vectors for directional keys including `"Down"`/`"Up"`/`"Left"`/`"Right"` and `*`,
  `FlowRow` wrapping with `< 212 dp` content-width 1-per-row stacking and full-width lone
  hints). Maps each app's persisted `HintBarStyle` to `FamilyHintBarStyle` via
  `LocalFamilyHintBarStyle`. Always the last child of a `fillMaxSize` screen column whose
  flexible area takes `weight(1f)` (§1 height contract); its background owns the bottom
  safe inset (see the inset contract below). A label is capped at two lines with
  `TextOverflow.Ellipsis`.
- `ScreenHeader` — title and subtitle each render exactly one line, ellipsised, through
  a small two-pass `Layout`: the title may take up to half the row (ellipsised if
  longer) and the subtitle then takes everything the title leaves, so a short title
  widens the subtitle instead of leaving half the row empty (Compose's weighted
  children only ever get a fixed single-pass share, which is what this replaces). Keep
  the `"  $subtitle"` two-space prefix.
- `FilterBar` — a focusable control, not chips: labels pair `maxLines = 1` with
  `TextOverflow.Ellipsis`; RSS's two-field bar formats `State: %s` / `Source: %s`
  itself and drops to the bare values below ~220 dp so each chip shows its value whole
  where it fits (the longest value still ellipsises rather than clips; 2026-10-16).
- `SectionHeader`, `ConfirmDialog`, `EpisodeRow`-style row templates.
- `NumberShortcuts` — `numberedLabel(position, label)`, `shortcutNumberFor(position)`
  (1–9 for positions 0..8), and `Modifier.numberedSemantics(position, label)` for
  left-aligned `Keycap` rows.
- `ConfirmDialog` — **Call is swallowed, not wired to confirm.** Its
  `onPreviewKeyEvent` returns the Call test itself, so a Call press is consumed
  and does nothing. That is deliberate: an accidental Call must not confirm a
  destructive action, and it must not fall through to the screen's global Call
  action behind the modal. Cancel takes focus on entry, and OK and Cancel are
  both reachable. Only `KeyDown` is consumed, so Call's `KeyUp` is not —
  unconfirmed on hardware; check it when the device checklist is next walked.
  **The key path IS provable on the JVM — but only under the non-`v2` compose
  rule.** With `androidx.compose.ui.test.junit4.createComposeRule`,
  `performKeyInput { pressKey(Key.Call) }` on a node inside the dialog reaches the
  dialog's `onPreviewKeyEvent`: verified 2026-09-30 by mutating the modifier to call
  `onConfirm()` on Call and watching the assertion fail. With
  `androidx.compose.ui.test.junit4.v2.createComposeRule` the dialog's window never
  takes focus and the same input reaches nothing — a false negative that cost this
  family a round and a wrong note in this file. **The load-bearing difference is the
  rule, not the test runner**: `AndroidJUnit4` delegates to `RobolectricTestRunner`
  on the JVM, and four further apps reached the dialog with the non-`v2` rule using
  the runner they already had — the runner is not the variable. `Activity.dispatchKeyEvent` cannot reach the dialog window
  under either rule.
  The rule that reaches the dialog is the **deprecated** one wherever a newer
  `v2` rule exists: use it for this one test class and say why, and record that
  if `v2` ever becomes the only option the key path returns to device-only.
  What no JVM test can show is that Call does not fall through to the screen's
  global Call action *behind* the modal; that stays on the device checklist.
  (All seven copies verified behaviourally identical, 2026-09-30.)
  **One recorded divergence:** Panel's copy alone carries
  `.semantics { selected = focused }` on its row. It is a genuine accessibility
  improvement — `focused` is `index == selectedIndex && hasFocus`, so the property
  is single-valued and a screen reader announces the selected row — and it was
  added because rows are not focusable, so selection was otherwise unassertable at
  tier 3. The other seven copies do not carry it. Propagating it is a separate
  change with its own review, not drift to correct silently.

**Edge-to-edge inset contract (2026-10-03).** Targeting 35+ is edge-to-edge whether
you ask for it or not, so the insets are owned deliberately and split in two: the root
pads **Top + Horizontal** only
(`windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))`)
— without the top padding the status bar eats the first header — and the **`HintBar`
owns the bottom**. The shown bar's background takes `safeDrawing.only(Bottom)` *before*
its content padding, so its rounded surface reaches the very bottom of the screen —
where the bar is pinned by the §1 height contract, not floating after short content —
instead of stopping at the navigation-bar inset and letting the screen background show
through the strip below it; the `OFF` style returns a `fillMaxWidth()` spacer with the
same bottom inset, so content stays clear of the navigation bar while the bar is
hidden. Regression-guard it with a native-pixel test (§6): inject a navigation-bar
inset via `DeviceConfigurationOverride.OverriddenWindowInsets` and assert the
bottom-edge pixel matches the bar's colour. Clock `9f2b19c` is the reference; the
siblings carry the same three edits (2026-10-03). Do not pad the bottom at the root
again.

Gotchas learned the hard way (§13's Compose section is the catalogue — read it before
touching list state, keys or focus):

- **Key rows by the list identity when focus appearance must reset on a swap** (e.g.
  Home tabs): recreating the row composition stops the old row's focus ring animating
  off while the new one animates in.
- **Do not `key()` the whole list** to achieve that: recreating the list with a shared
  `FocusRequester` broke navigation/focus in the podcast app's tests. Key the rows.
- **Always pair `maxLines` with `overflow = TextOverflow.Ellipsis`:** any constrained
  `Text` (`MutedText`, `EpisodeRow`, `ArticleRow`, `FilterBar`) that sets `maxLines`
  without `TextOverflow.Ellipsis` hard-clips mid-glyph on narrow 270 dp viewports
  (Browser, Podcasts, RSS, 2026-10-16).
- Companion helpers called by tests should take labels as parameters rather than
  becoming composable.

---

## 5. Strings and accessibility

**Rule: every user-facing string is a string resource.** No exceptions in UI code.
This is cheap while the app is small and painful to retrofit (we did it at ~180
strings).

- One `values/strings.xml` is fine; keep a section order mirroring the screens and
  prefix keys: `title_*` for screen titles, `common_*` for shared words, `<screen>_*`
  for the rest. Shared actions live once (`action_share_episode`, `hint_open`).
- **Plurals for counts** (`<plurals>`): `one` = "Downloading %d episode", `other` =
  "Downloading %d episodes". Never ship the "episode(s)" hedge — that is a hand-rolled
  `if (n == 1)` in another form.
- **Quote values with leading/trailing spaces** (`"Search: "`) or Android trims them —
  a classic test-breaking, silent bug.
- Escape `%1$s`-style placeholders in Kotlin *test literals* as `%1\$s`; unescaped `$s`
  is a template expression.
- Content descriptions live in resources too; every icon needs one
  (`cd_playing`, `cd_downloaded`, …).
- Keep ViewModel-generated status text out of scope initially; when you do localise it,
  inject resources or return data and format in the UI. Same for number/date formatting
  in shared `Formatters` — document it as a known gap rather than half-doing it.
- Tests should assert the literal English text. It pins the copy and catches accidental
  changes; if the copy changes, updating the test is the point.
- A useful drift test: parse `libs.versions.toml` and fail if a declared library isn't
  covered by the in-app open-source licences screen.

---

## 6. Testing playbook

The gate is two Gradle invocations — `./gradlew :app:testDebugUnitTest` (Robolectric
JVM tests, no device), then `./gradlew :app:lintDebug`; never combine them in one
invocation (see §13 Toolchain).
Aim for roughly as many lines of test as production code; the podcast app sits at
~13k main / ~17k test. That is a rough heuristic for coverage, not the goal — the
tier below matters far more than the volume.

**The gold standard is the integration tier: layers 4–5.** Not the fastest tests and
not necessarily the most numerous, but the most important in the suite — they boot the
real Hilt graph, the real Room database and the real key path. Twice now a fully green
suite has hidden a broken app (the clock's missing alarm wiring behind 138 green unit
tests; Weather's touch-only screen behind 142) and twice this tier is what caught it.
When time is short, write these; unit tests without them prove very little. They run
on the JVM like everything else here — "integration" means real graph, not on
device. It is still a *simulated* framework: key dispatch, IME interplay and focus
order are Robolectric shadows of the real thing, so the §11 device walkthrough stays
the final gate for keypad behaviour.

**Between Robolectric and the handset sits the prepared F25 emulator.** `foreman
emu-prepare` gives it device parity — the vendored TT9 selected with `key_backspace =
KEYCODE_BACK` (Back erases) and phone-order digits (`2=abc`) — and `emu-sanity
--smoke` proves the IME still composes letters rather than inserting `2`. `foreman
roam --serial emulator-5554` then drives an app with real Android key dispatch, and
`serve --probe-serial emulator-5554` points agent probes at it. This is a *cheaper
gate*, not a replacement: the emulator's IME and framework are real, but its
firmware and keypad feel are not, so §11 remains the final word on the handset.

Layers:

1. **Pure unit tests** for rules, parsers, formatters, policies (fast, exhaustive).
2. **Room tests** with in-memory databases, including every migration.
3. **Compose screen tests** with `createComposeRule` and constructed ViewModels;
   assert rendered text, focus and state.
4. **Flow/integration tests** with `createAndroidComposeRule<MainActivity>` + Hilt +
   real Room; drive the real D-pad and navigation. The family's integration tier and
   the suite's gold standard: load-bearing, not decoration — the clock shipped 138
   green unit tests while the production DI graph omitted the alarm wiring entirely,
   and only the real-graph flow test caught it (2026-09-21). Canonical recipe lives
   in the sibling repos' test dirs: `@HiltAndroidTest` + `HiltTestApplication` +
   `TestInstallIn` (in-memory Room, unique-file DataStore),
   `testImplementation(libs.hilt.android.testing)`.
5. **Service harness tests** — the same integration tier for service behaviour (media
   apps: a test-owned playback looper and a generated test tone) with condition-based
   `pumpUntil` polling — never a fixed settle. The prohibition is on sleeping a
   fixed interval and then asserting, which is a race. Polling *is* the
   requirement: a loop that spins on a predicate until a deadline, sleeping a few
   milliseconds between checks, is the correct idiom. A real sleep inside such a
   loop is not a smell — some conditions advance the wall clock rather than the
   test scheduler, so only real time can satisfy them.

Ground rules:

- **TDD**: write the failing test, watch it fail for the right reason, then implement.
  Bug fixes get a regression test first.
- **Every screen composable renders in a test, and every one that takes focus
  proves a keypad path through the focused node.** Render and ViewModel tests can
  all be green while the keypad path is impossible — Weather's touch-only Add
  location screen passed 142 green tests (§1, Text entry) before the whole-branch
  review caught it (2026-09-21). Drive keys with `performKeyInput`/`pressKey` on
  the node that owns focus, not `performClick` on a row.
- **The two halves are not equally achievable through Compose's test API, and
  conflating them wastes effort every audit.** A missing *render* test is a real,
  fixable gap: write the test. A missing *real key event* is a different thing,
  and the route to it is the Activity, not the Compose rule.
  `performKeyInput` sends `repeatCount = 0` on both `pressKey` and `keyDown` and
  has no repeat overload, so it cannot express a held key. `Activity.dispatchKeyEvent`
  is the real path the app uses, and it accepts a `repeatCount`, but **a single
  event carrying `repeatCount = 3` is one delivery, not a hold** — it proves a
  guard rejects a repeat and says nothing about how many actions a real hold
  collapses to. A real hold is a *stream*: `DOWN(0), DOWN(1), …, UP(last)`, one
  event per frame, with **no `UP` between repeats**. Build it with the app's stream
  helper — `held()`, `holdKeyEvents`, `heldKeyEvents` or `holdHardwareKey`,
  whichever that repo carries (`Browser`'s `testing/FlowTestBase.held()` is the
  canonical shape) — and dispatch one event per frame:

  ```kotlin
  // DOWN(0), DOWN(1), …, UP(last); one event per frame.
  held(KeyEvent.KEYCODE_DPAD_CENTER, repeats = 3)
  ```

  Use the single-event `dispatchKey(code, repeatCount = 3)` form only as a
  **guard probe** ("the guard sees a repeat"), never as a model of a hold. Four of
  this family's eight repos had it wrong until 2026-09-30: their helpers looped a
  press helper that sends `ACTION_DOWN` *and* `ACTION_UP`, producing
  `DOWN(0),UP(0),DOWN(1),UP(1),…` — a burst no device produces. The split is
  diagnostic: every correct helper was a dedicated stream builder, every wrong one
  looped a press helper. That reaches the real `dispatchKeyEvent` override, the
  real key handling and the real `isInitialPress` guard — which is what the 7-of-8
  unguarded-action-key bug needed and never had. Only genuine multi-key chords,
  D-pad *feel*, and anything about the physical handset remain device-walkthrough
  work (§11).
  A screen exercised with `performClick` is not a finding on its own —
  `performClick` reaches the same click path a centre press does. What *is* a
  finding is a screen reachable only by touch in the integration tier, or one
  with no render test at all.
- **Determinism over realism**: seed state directly and assert conditions; don't race
  real audio or real time. The known flakes are all timing-sensitive integration tests;
  the cure is deterministic setup (e.g. load an episode paused with the position seeded)
  rather than longer timeouts.
- **An await must target text unique to the destination screen.** A wait whose
  condition is already true where the user started is not a wait: it returns
  immediately, the following assertion carries all the weight, and a later async
  regression surfaces as a flake in that assertion instead of being absorbed by the
  wait. Browser had **21** `awaitText(str(R.string.more_title))` sites — `more_title`
  is `"More"`, and so is Home's `*` hint label `hint_more`, so the condition was
  satisfied while still on Home. The waits were decorative and the assertions they
  preceded were unguarded. Before writing a wait, name the string and the origin
  screen it does **not** appear on (2026-09-30).
- **Await loaded async data, not just the screen title** (2-vCPU CI rule,
  2026-12-15). Titles (`"Browser"`, `"Bookmarks"`, `"History"`) render
  synchronously on frame 1 while Room/DataStore/Flow queries are still queued on
  a background executor. After `awaitHome()`, `openBookmarks()`, `openHistory()`,
  or typing into a search/address field, await a row/suggestion that only exists
  once the query completes (e.g. `awaitText("1 Alpha")`, `awaitText("Search for ...")`)
  before pressing list keys or clicking a row.
- **Keep async tests and `StateFlow` updates race-free** (2026-12-15):
  - Never mix `runTest` virtual time with real `Dispatchers.IO`, DataStore, or
    `ContentProvider` work (virtual time can advance past delayed auto-clear
    timers while IO is still running); use `runBlocking` with `withTimeout(...)`
    or inject a `TestDispatcher`.
  - In Robolectric integration tests with `SettingsStore`/`SettingsViewModel`,
    share a single `FamilyPreferencesClient.observe(context)` stream via
    `.shareIn(scope, SharingStarted.Eagerly, replay = 1)` (or inject a fake flow)
    and await flows inside `withContext(Dispatchers.IO)` so multiple collectors
    do not race on `ShadowContentResolver`.
  - In `ViewModel`s, always mutate `MutableStateFlow` via `_state.update { ... }`,
    never `_state.value = _state.value.copy(...)`, so concurrent collectors
    cannot overwrite each other's updates.
- **One rerun before investigating** a full-suite-only failure is a reasonable policy,
  but record recurring flakes and fix them when they bite twice.
- **Enable animations when testing animations**: Robolectric collapses motion to a
  single frame. Pass a `MotionDurationScale(1f)` effect context to the test rule, and
  sample frames with `mainClock.autoAdvance = false` + `advanceTimeByFrame()`.
- **Lint must be clean** (`:app:lintDebug`): fix findings or suppress with a comment
  explaining why. No baseline file; it hides new issues. A surprising amount of
  correctness (missing intent filters, wrong constants) hides in lint.
- Shared test helpers worth copying: `MainDispatcherRule` (UnconfinedTestDispatcher),
  `ActivityTestSupport` key dispatch, fake schedulers/notifiers, `PlaybackServiceRule`,
  an in-memory database module for Hilt tests.
- **Dispatch Back in JVM flow tests without Espresso**:
  `activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }` —
  `Espresso.pressBack()` needs espresso on the unit-test classpath, which the family
  test deps don't carry (Weather, 2026-09-21).
- **Bottom-pinned UI can be clipped out of Robolectric's default viewport**, making
  `performClick` on `HintBar` hints a silent no-op; give such tests
  `@Config(qualifiers = "w360dp-h800dp")` (Weather, 2026-09-21). That qualifier is far
  bigger than the real 270×360 dp screen, so also assert layout at the target
  qualifiers — otherwise short-screen bugs pass unnoticed.

---

## 7. Background work, downloads and notifications

- One unique WorkManager job per unit of work (`"download-<id>"`,
  `ExistingWorkPolicy.KEEP`), constraints derived from settings (e.g. Wi-Fi-only →
  `UNMETERED`), exponential backoff, and a worker that re-checks the setting at start.
  User-initiated work is `setExpedited` (with an `OutOfQuotaPolicy`) so a tapped
  download starts now instead of waiting for scheduler batching.
- Own the downloader (okhttp) rather than a library: write to `.part`, rename on
  success, validate content type, cap concurrency with a fair semaphore, and write
  progress to Room at most once per 512 KiB or 1 s.
- Keep Room as the state machine (`NONE → QUEUED → DOWNLOADING → DOWNLOADED/FAILED`)
  and let every UI surface derive from it.
- One aggregate foreground notification for concurrent work; no per-item notifications,
  no completion notifications.
- **Media-only:** when a file-backed variant of the playing media completes, rebuild
  the player item at the current position so playback switches source without
  restarting; guard internal seeks from being recorded as user seeks.
- **Media-only:** own audio focus and `ACTION_AUDIO_BECOMING_NOISY` — headphones
  unplugged pauses playback instead of filling the room, and focus loss ducks or
  pauses per the app's own rule.
- Channels and all notification text come from string resources, with plurals.
- **A wall-clock schedule survives reboots and clock changes.** Re-arm from
  `RECEIVE_BOOT_COMPLETED`; recompute on `TIMEZONE_CHANGED`/`TIME_CHANGED` (07:00 in
  a new zone is a different instant, and DST can skip or repeat an hour); and pick
  the exact-alarm permission deliberately — `USE_EXACT_ALARM` for alarm/timer apps
  (granted), `SCHEDULE_EXACT_ALARM` otherwise (default-denied on 13+) — surfaced as a
  live-state Settings row like the other grants.
- **Full-screen interruptions** (learned building the clock's alarms/timers,
  2026-09-21): the system auto-launches a notification's full-screen intent only with
  the screen off/locked AND `USE_FULL_SCREEN_INTENT` granted; when the app is visible
  the *app* must present the face itself — observe the ringing/alert state under
  `repeatOnLifecycle(STARTED)` and `startActivity` it (a cold open while it persists
  pops too via the initial emission). Never try to launch from the background; the
  FSI owns that path.
- **Sideloaded apps start with `POST_NOTIFICATIONS` and full-screen intents denied.**
  Request `POST_NOTIFICATIONS` at first launch, and surface both grants as live-state
  Settings rows with jump intents (`ACTION_APP_NOTIFICATION_SETTINGS`,
  `ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT`) — the exact-alarm row's pattern
  generalizes to every permission the app needs the user to walk over and grant.
  **VERIFY:** the per-permission API levels behind this (`POST_NOTIFICATIONS` is a
  runtime permission from Android 13; the full-screen-intent grant change is
  attributed to 14) are unchecked — confirm on the Doov, then delete this marker.
- **A foreground service needs an explicit stop condition.** Stop foreground +
  `stopSelf()` when nothing is running; drive periodic loops event-driven (a wake
  channel that mutations trigger, with a slow idle poll) instead of a forever 1 Hz
  tick. The clock's review caught a service that never stopped and ticked 1 Hz
  forever while the process lived.

---

## 8. Performance

- **Cold start to interactive ≤ 1 s** with cached data: render from Room immediately,
  never block on network or a service connection; let optional chrome (a mini-player)
  appear when the connection completes.
- Size-constrained image requests (48–96 dp), memory/disk caches capped, and a "clear
  image cache" setting.
- `LazyColumn` with stable keys everywhere; avoid composing full-size artwork in rows.
- Throttle writes: playback position every 10 s and on transitions; download progress
  ≤ 1 Hz; queue mutations in single transactions.
- Generate and commit a **baseline profile** and a **startup profile**
  (`includeInStartupProfile = true` rules; all eight apps shipped both on 2026-10-16 —
  Panel's earlier exemption is reversed); run macrobenchmarks where the device allows (the
  GSI's `profman` segfaults, so generate on an emulator and record that; on the F25 the
  ROM's trace thread-naming blocks the scroll `FrameTimingMetric` — record it BLOCKED
  with a trace-derived supplement).
- Fixed screen orientation and small viewports make animation mistakes more visible:
  test list swaps and focus transitions frame by frame when they matter.

---

## 9. Privacy and security defaults

- No accounts, no server, no analytics, no ads, no tracking. If a later feature needs
  a third party, it is a decision to document (privacy policy + Data Safety + listing
  wording all change).
- HTTPS only; cleartext disabled; reject non-https media and feeds with a visible
  reason. Reject cross-scheme redirects. **Identify the app in one shared
  `User-Agent`** (a `HttpDefaults` helper) so every client sends it and tests can
  verify it where it is set — required by OSM's tile policy, and courteous everywhere
  else (Weather, 2026-09-21).
- Sanitise HTML before rendering; links open in the system browser, never an in-app
  WebView.
- Keep data local: app-private storage for files, no external-storage permissions.
  Decide explicitly whether the database is included in cloud backup — the default
  (`allowBackup=true`) uploads it to the user's Google account, which may contradict
  your privacy copy.
- Crash reporting is optional; if added, compare the free tiers before choosing a
  PII-off SDK, and update the policy paperwork in the same wave.

---

## 10. Release and open-source checklist

Before the first public release:

- [ ] A LICENSE (Apache-2.0 is the Android norm; MIT is simpler).
- [ ] README: what it is, features, privacy stance, requirements, build/test commands,
      project layout, design notes explaining unusual decisions, and screenshots.
- [ ] CONTRIBUTING, SECURITY, THIRD_PARTY_LICENSES, issue/PR templates, CI running the
      JVM suite (as the two gate invocations, §6).
- [ ] `.gitignore` covers `local.properties`, `keystore*`, `*.jks`, IDE files;
      **nothing secret has ever been committed** (check all history).
- [ ] **New siblings sign with the shared family keystore from day one**: copy a
      sibling's release keystore to `keystore/<app>-release.jks` (same key, per-app
      filename), add a gitignored `keystore.properties` plus a tracked `.example`, a
      `signingConfigs { create("release") }` block that falls back to debug signing
      when the properties are absent (so `assembleRelease` still runs on a fresh
      checkout), and the keystore entries in `.gitignore`. One identity across the
      family means one key to back up and builds of the same app always upgrade in
      place (launcher, 2026-09-21). **VERIFY:** the launcher note is recorded as
      "installs update over each other" between *different* apps, which shared signing
      alone does not provide — check what launcher actually needed and restate it.
- [ ] `.idea/` and generated caches untracked; no debug logging or TODOs left.
- [ ] Lint clean; release build verified; `bundleRelease` (AAB) produced; R8 mapping
      upload path known.
- [ ] Version code/name strategy; each upload bumps the code.
- [ ] Privacy policy URL, Data Safety form, content rating, store assets (icon, feature
      graphic, ≥2 screenshots), category and contact details.
- [ ] Device checklist walked; known device caveats documented.
- [ ] If crash reporting or analytics was added: policy/listing updated, no "no
      tracking" claim left standing.

---

## 11. Process and documentation

- **One wave = one spec + one plan + implemented tasks + a handover.** Design first
  (`docs/superpowers/specs/`), then break it into tasks with exact code and tests
  (`docs/superpowers/plans/`), then execute with TDD and a commit per task. Small
  changes skip the spec.
- Keep a **manual device checklist** (`docs/testing/manual-device-checklist.md`) and
  append a section per wave from day one; mark sections pending until walked on
  hardware. Release notes should not claim what the checklist hasn't verified.
- Keep **handover notes** as dated `*-handover.md` files with: state, what shipped,
  pending device verification, parked follow-ups, and test-suite health. Write them
  for a stranger.
- **Recovering a session that lost context mid-task: trust the task ledger and
  `git log` over memory.** The ledger is the checklist in the current
  `docs/superpowers/plans/` file, where each task's completion is recorded as it
  lands. Losing context mid-task can leave uncommitted drafts inside main sources —
  Weather's recovery
  found an unreferenced `com/rubbish/Scratch.kt` half-file and an incomplete DAO set.
  Compare the working tree against the last completed task, delete drafts nothing
  references, re-run the gate, then continue (2026-09-21).
- Commit hygiene: lower-case conventional prefixes (`feat:`, `fix:`, `refactor:`,
  `docs:`, `chore:`), one logical change per commit, path-scoped staging.
- Park findings instead of losing them: when you notice a small issue mid-task, write
  it in the handover rather than expanding scope.
- Refactoring decisions that affect future apps go into this file, dated if the
  rationale might otherwise be lost.
- **Device flavours (2026-10-15):** every app's debug build is a side-by-side
  `.debug` package (`applicationIdSuffix = ".debug"`, `-debug` version name,
  `(dev)` label overlay in `app/src/debug/res/`). Probes drive the debug copy —
  Foreman builds and installs it before each probe session. The rail's **Done
  working** button removes every `.debug` package and reinstalls the latest
  release builds. Grants are per-applicationId, so the debug copies need their
  own enabling once: exact alarms (Clock, notes), accessibility service +
  WRITE_SETTINGS (Panel), notification listener (Launcher). A build from
  before the suffix (debug-signed, base package) refuses the first release
  upgrade with a signature mismatch — one manual uninstall per app; Foreman
  reports it and never uninstalls a release package.

---

## 12. Starting a new app: order of work

1. **Key map first**: decide this app's Call/`#`/`*` roles and append the §1 row before
   designing screens — the hints and the action wiring both follow from it.
2. **Skeleton**: version catalog pins, Hilt/Compose/Room dependencies, one activity,
   theme, `gradle.properties`, `.gitignore`, lint-clean build, test suite runnable.
3. **UI kit and navigation**: copy the §4 kit in full (`DpadList`, `FocusableRow`,
   `HintBar`, `ScreenHeader`, `SectionHeader`, `FilterBar`, `ConfirmDialog`,
   `NumberShortcuts`, `Navigator`/`Screen`/`AppController`), focus memory. Get one
   dummy list working with the D-pad before any real feature.
4. **Settings store + one screen**: proves DataStore, ViewModel wiring and the
   Settings row pattern, including Left/Right adjustment.
5. **Data layer** (or a recorded decision that the app stores nothing): first
   entity/DAO/repository + migration machinery and tests.
6. **First vertical feature end to end** (data → service/work → screen), with a flow
   test that drives the real activity.
7. **Then waves**: each with a short spec, a plan, tests, and a device-checklist
   section.
8. **Release work**: the §10 checklist, and walk the device checklist on every
   supported device you can get your hands on.

---

## 13. Pitfall catalogue

Append here whenever something costs you an hour.

**Compose / UI**
- Animations are frozen in Robolectric unless you force a `MotionDurationScale`.
- `animateItem` tweens shared keys when a "different" list reuses one `LazyListState`
  — give each logical list its own state.
- Hoisting a `FocusRequester` through a recreated list can break focus/navigation —
  key rows, not lists.
- Event lambdas cannot call `stringResource`; read resources in composition and hoist
  the labels into `val`s.
- `joinToString`/`buildList` are not composable hosts for resource calls unless inlined
  first (use `let`, or compute before the lambda).
- An empty-list selection clamp must be `coerceIn(0, maxOf(0, lastIndex))`; the natural
  `0.coerceAtMost(lastIndex)` is −1 when the list is empty, and every later arrow press
  then starts from the wrong row (launcher, 2026-09-21).
- `LaunchedEffect(key) { selected = 0 }` also fires on re-entry from another screen and
  wipes focus memory; keep the last key in `rememberSaveable` and reset only when it
  actually changed (launcher, 2026-09-21).
- Ripple is drawn unclipped over the node's bounds. On a fixed grid tile a lingering
  press/long-press highlight looks exactly like a stuck focus background — give grid
  tiles immediate focus colours and `indication = null` (or clip the ripple)
  (launcher, 2026-09-21).
- **Compose autofocus is not an action path.** Pressing OK does nothing until the
  screen registers an OK handler — a HintBar hint is not a handler — so every screen
  with a primary action needs an explicit OK path. Register key/D-pad handlers
  owner-keyed (`setX(owner, handler)` / `clearX(owner)`) so a departing screen's
  `onDispose` cannot clear the incoming screen's (launcher, 2026-09-21).
- **A screen root without a weighted child floats the HintBar mid-screen.** With
  `fillMaxWidth()` (or no modifier) the root Column shrinks to its content, so the bar
  sits after the last row instead of at the bottom — obvious on empty/loading states,
  easy to miss in tests that host the screen without a full-height parent. Fix and
  regression-guard per the §1 height contract (Weather, 2026-09-23).
- **A composable that takes a `modifier` and never applies it silently drops its
  caller's `weight(1f)`** — the bar then floats after the content with dead space
  below, the same symptom as a root without a weighted child (Panel's
  Settings and Setup screens, 2026-10-04). When a screen passes `Modifier.weight(1f)` to a
  `*Content` composable, verify it reaches that composable's root layout node, and
  pin the handoff in a test (host it in a full-size Column with a marker after it).
- **`onPreviewKeyEvent` alone on a text field misses `OK` when a T9 IME is active.**
  Physical T9 IMEs dispatch `OK` as an IME editor action (`ImeAction.Done`/`Go`/
  `Search`) over `InputConnection`, not a raw `KeyEvent`. Always wire `keyboardOptions`
  and `keyboardActions` alongside `onPreviewKeyEvent` (Podcasts, RSS, Weather,
  2026-10-16).
- **T9 IMEs consume hardware `Back` as backspace while text is non-empty.** An editor
  whose only save path is `BackHandler` forces the user to delete their entire draft
  before `Back` can close the screen (Notes' `EditScreen`, 2026-10-16). Auto-save
  drafts live / on dispose and provide an explicit `OK` / IME-action or D-pad `Up`
  commit control — and make the bar say so: while the field owns focus render
  `▼ Results`/`▼ Save` + `Back Erase`, not `Back Close` (Weather, Launcher,
  2026-10-16).
- **A text field whose Down/Up branch guards on `items.isNotEmpty()` traps the keypad on
  empty results.** The IME never drops, the hardware shortcuts stay disabled and the
  field's OK is the one key the IME swallows, so the only way on is the field's own
  tappable hint — unreachable via the keypad alone on the F25. Request the list focus
  unconditionally; the list container is focusable even when empty (Podcasts' Search,
  RSS's Folders, 2026-10-16).
- **T9 IMEs remap `0`–`9` to letters (and `0` to a space) in any field that does not
  consume them.** Consume `Key.Zero`–`Key.Nine` in `onPreviewKeyEvent` and append the
  literal character on the initial press; otherwise `9to5` renders `Wtoj` and numeric
  feed URLs are silently corrupted (RSS, Podcasts, 2026-10-16; the fix is specified but
  not yet landed — `podcasts:1f1bcb3fd3`, `rss:fda363a739`).
- **A sibling `Text("Search: ")` beside a `BasicTextField` in a `Row` creates run-on
  text and starves narrow screens.** Put placeholders inside `BasicTextField`'s
  `decorationBox` (shown only when `text.isEmpty()`) or use `OutlinedTextField`, and
  give the field a visible focus container (`2.dp` primary border when focused)
  (Browser, Notes, Podcasts, RSS, 2026-10-16).
- **`maxLines` without `overflow = TextOverflow.Ellipsis` hard-clips mid-glyph.**
  Pair every `maxLines` constraint with `TextOverflow.Ellipsis` in row templates,
  `MutedText`, and `FilterBar` chips (Browser, Podcasts, RSS, 2026-10-16).
- **`SaveableStateHolder` retains popped screens unless `removeState` is called on
  pop.** Wrapping screens in `stateHolder.SaveableStateProvider(screen.saveKey())` at
  the root preserves focus memory while a screen stays on the back stack, but if
  `removeState(poppedKey)` is not called when `Navigator.pop()` removes a route,
  re-pushing a transient entry screen (`TimerEntry`, `Address`) restores stale input
  from the previous visit (Clock, Browser, 2026-10-16).

**Strings**
- Unquoted leading/trailing spaces are trimmed by the resource compiler.
- **Unescaped apostrophes break resource flattening** ("Invalid unicode escape
  sequence in string") — escape as `\'` or quote the whole value (Weather, 2026-09-21).
- `%1$s` in Kotlin test strings must escape the `$`.
- Lint will flag `LocalContext.current.getString(...)` inside composables — use
  `stringResource`.

**Android platform**
- Portrait-lock and fixed-orientation warnings are deliberate; suppress with a comment.
- Exported media services: don't invent a permission; document why they're exported.
- **Media-only:** a missing `MEDIA_PLAY_FROM_SEARCH` intent filter silently breaks
  Android Auto voice search.
- `profman` segfaults on the Doov GSI: generate baseline profiles on an emulator.
- Benchmark root probes crash on the GSI; use the documented workarounds or skip on
  device.
- Notification `PendingIntent`s set mutability explicitly (`FLAG_IMMUTABLE`; use
  `FLAG_MUTABLE` only when the system fills in extras, and say why) — Clock and Panel
  live on notification intents.
- A `NotificationChannel`'s id and importance freeze the first time it is created;
  changing either in a later release silently does nothing until the app is
  uninstalled.
- **Accessibility key filtering needs both halves**: `canRequestFilterKeyEvents="true"`
  (the capability) *and* `accessibilityFlags="flagRequestFilterKeyEvents"` (the
  request). With only the capability the framework silently never calls `onKeyEvent`
  — the panel button was unlearnable on every device until this was found on the Qin
  (Panel, 2026-10-04). A reinstall alone does not refresh the framework's parsed
  service info; re-enable the service.
- **`values-night` can silently override a theme's parent.** Panel's night theme
  used `DarkActionBar` while the day theme was `NoActionBar`, so dark mode grew an
  ActionBar the design never had: a second title band above the screen's own header
  and ~93 px of lost height (2026-10-04). Keep day and night parents identical, and
  pin it with a test that resolves the theme's `windowActionBar`/`windowNoTitle` in
  both configurations.

**Toolchain**
- `:app:lintDebug` co-run with `:app:testDebugUnitTest` in one Gradle invocation
  intermittently crashes in lint's K2 FIR analysis of test sources ("Unexpected
  failure during lint analysis"); it passes reliably alone. Run the gate as two
  invocations until upstream fixes it (2026-09-21).
- Constructing compose `Key` values from runtime ints (`Key(keyCode)`) in *test*
  sources trips the same FIR crash — stick to the named constants (`Key.Direction*`)
  or drive digits through `performKeyInput` with system keycodes at the activity
  level instead (2026-09-21).

**Libraries**
- `hiltViewModel` moved to `androidx.hilt:hilt-lifecycle-viewmodel-compose`; drop
  `hilt-navigation-compose` if you use a custom navigator.
- `kspTest` resolves Hilt qualifiers (`@ApplicationContext`, …) in test
  `@TestInstallIn` modules to `error.NonExistentClass` unless `hilt-android` is
  explicitly on `testImplementation` — even with `hilt-android-testing` present
  (its transitive dependency is not always enough) (2026-09-21).
- Media3 `PlaybackLooperProvider` is a restricted API — a deliberate test seam, so
  suppress with a comment. Opt into `UnstableApi` explicitly.
- **Media-only (Podcasts):** only https media is playable (`playableEpisode` gate), so
  an http fixture can never exercise the positive path. **VERIFY:** the source note
  ("drive the symmetric direction or use a local http server") is ambiguous — restate
  what it means the next time harness tests are touched, then delete this marker.
- `Response.body` and jsoup `body()` are non-null in current versions; dead elvis
  operators are compiler warnings worth cleaning.

**Testing**
- Full-suite timing flakes live in real-harness playback tests; fix by seeding state,
  not by raising timeouts. One rerun before digging in.
- **A fixed `settle()` before a positive assertion is a race.** Wait for the condition
  (`pumpUntil`) and then assert, keeping the message for diagnostics. An equality
  assertion that can observe a transient value must wait for convergence first
  (e.g. "tail appears exactly once"), or it will flake with `expected 1 but was 2`.
- Negative assertions ("nothing was queued") have no condition to wait for; a short
  settle is acceptable there because they can only false-pass, not false-fail.
- **Tear down in dependency order: cancel test and ViewModel scopes in `@After`
  first, then `database.close()`.** A ViewModel still collecting when the DB closes
  throws later — `CompletionHandlerException`, or "uncaught exceptions before the test
  started" — and surfaces in an *unrelated* test (Weather, 2026-09-21).
- **Robolectric shares the app data directory across test classes in a run.** Never
  share a preference (or any) file between tests. Keep the production `DataStore`
  provider in its own Hilt module so a `@TestInstallIn` module can replace it with a
  real store on a uniquely named file per test (see `TestSettingsModule`), and give
  non-Hilt tests a unique-file helper (`testSettingsStore`). Resetting in `@After`
  works but only if every future test remembers to do it.
- Compose test timeouts are 5 s by default; under load a complex flow can exceed it.
- `hasText` is exact-match by default (`substring = false`) — index-prefixed rows
  like `2 Exact alarms: Denied` will never match `hasText("Exact alarms:")`; pass
  `substring = true` (or match the full numbered text) (2026-09-21).
- **Screen tests that exercise ViewModel writes need `MainDispatcherRule`** (with an
  `UnconfinedTestDispatcher`): without it `viewModelScope.launch` never runs under
  Robolectric's paused main looper and `waitUntil`-style assertions time out. These
  tests also need the teardown order above.
- **Robolectric needs a pinned test SDK**:
  `app/src/test/resources/robolectric.properties` with `sdk=34`
  (`application=android.app.Application`); without it Robolectric 4.17
  crashes in environment setup against compileSdk 37 ("raw FileDescriptor internals")
  (Weather, 2026-09-21). The cost of the pin: three API levels of platform behaviour
  never run in tests — the device walkthrough covers the gap.
- **A Hilt flow test that launches MainActivity needs fakes for every long-lived
  binding the activity touches.** `HiltTestApplication` is not your
  `Configuration.Provider`, so `WorkManager.getInstance()` throws in tests; bind a
  fake `RefreshScheduler` via `@TestInstallIn` rather than initialising WorkManager
  per test (Weather, 2026-09-21).
- **Robolectric's default (legacy) graphics makes `captureToImage()` return a fully
  transparent image**, so a pixel-assert regression test "fails" against a blank
  capture — a plausible red that proves nothing, because the same test would also
  pass vacuously later. Annotate the class `@GraphicsMode(GraphicsMode.Mode.NATIVE)`
  (the nativeruntime jars are already in the Gradle cache) to get real
  rasterization, and sanity-check a capture (sample a known background colour)
  before trusting any pixel assertion (Weather, 2026-09-23).

---

## 14. Decision log (newest first)

Add entries here when a decision might be questioned later.

| Date | Decision | Why |
|---|---|---|
| 2026-12-01 | Contacts v1 ships on `ContactsContract` with no Room, OAuth or network; it is registered in Foreman's registry, so the Factory no longer offers it as an unregistered bootstrap app. Search asks the IME for a numeric keypad and also has a pre-IME digit handler so T9 digits stay literal; the raw-contact query falls back when a provider rejects `RAW_CONTACT_IS_READ_ONLY` | The system provider already owns Google sync, so a cache or OAuth client would be a second source of truth. A T9 IME otherwise turns a hardware `2` into `a` before Compose sees it, and the emulator provider rejects one documented column, which turned detail into “Contact not found” until the fallback existed |
| 2026-11-24 | Shared UI library `family-ui` (`com.crowleysimon.family:family-ui:0.1.0`, local Gradle composite build) on stable Compose BOM `2026.11.01` / Material 3 `1.5.0` Expressive; shared neutral canvas (`#F7F7F5` / `#101418`) + distinct per-app accent hue synced with `icon-kit` (Clock → signal orange `#FF8243`, RSS → emerald `#6CD9A6`); Option C rounded `FlowRow` `HintBar` with tonal `Keycap`s; `Clock` migrated first as proving ground | Copying 10+ UI files across 11 repos caused visual and behavioural drift while tinted warm-white canvases made sibling apps look identical; scoping `family-ui` strictly to theme tokens, 10 core keypad primitives, and input helpers (zero DI/persistence/domain UI/strings) propagates M3 Expressive polish everywhere without pulling the library in 20 directions, while Maven coordinates preserve a one-line swap to standalone publishing later |
| 2026-11-08 | The prepared F25 emulator + real TT9 is the tier between Robolectric and the handset for keypad/IME behaviour: `foreman emu-prepare` writes device-parity prefs (Back=KEYCODE_BACK erases, digits phone-order), `emu-sanity --smoke` proves TT9 composes, `roam --serial emulator-5554` walks apps with real key dispatch, and `serve --probe-serial emulator-5554` targets probes there | The 2026-11-05 spike showed the whole TT9-IME interplay class reproduces on the AVD once parity prefs are applied; Robolectric cannot exercise the IME, and the handset walk is expensive. Live check on 2026-11-08: Clock/Weather/Files walks reached 5/6/2 screens on the emulator, and the smoke caught a sleeping-AVD regression (fixed: wake + dismiss keyguard first) |
| 2026-10-21 | Gallery v1 is local-only: MediaStore is the source of truth, Favorites is the only Room table, the tab roots are reached with Up from the grid (Left/Right belongs to the grid), and video is foreground-only in-process Media3 with no MediaSessionService/WorkManager/Paging 3; Google Photos sync is deferred | A gallery must start instantly and never upload by accident; the family keymap keeps Call/# muscle memory (Call = play/slideshow, # = Search), and avoiding a service/background stack makes the first version small and honest on the Doov/F25 |
| 2026-10-20 | T9 numeric entry on TT9 64.2 (F22Pro): 2–9 type letters in ABC/Predictive mode by design; use 123 mode or hold the digit. Files' device checklist now records this, and the literal-digit `onPreviewKeyEvent` path is not treated as a substitute for the IME mode | A physical F22Pro walk produced `a am` for `2026` and `.mpg` for `.mp4`; TT9's manual confirms the mode behaviour. This supersedes the unconditional “digits stay literal” wording for IMEs that consume keypad digits |
| 2026-10-20 | Files ships recents-first with independent Recent/Files tab state, All Files Access in v1, a custom `ACTION_OPEN_DOCUMENT`/`GET_CONTENT` picker plus a read-only `DocumentsProvider` fallback; SAF tree browsing is deferred, not rejected | The custom picker keeps the whole flow keypad-first and avoids sending users into the system DocumentsUI; the provider keeps other apps able to read exposed files; SAF remains the next step once the v1 device walk is done |
| 2026-10-20 | Files' JVM integration tier boots the real `MainActivity` through Hilt with real Room and DataStore, covering 23 flows (tabs, folders, open/search, actions/details, create/rename/delete, hints, pickers, state, insets, key repeat); picker-intent classes use a custom `AndroidComposeTestRule` because the stock factory cannot pass an Activity intent | The audit found every Compose test constructed callbacks directly; the picker launcher is a deliberate harness deviation, not a fake Activity, and the §11 device walk remains the keypad/IME gate |
| 2026-10-20 | Files generates baseline + startup profiles on the F25 AVD (Android 14) and commits them under `app/src/main/generated/baselineProfiles/`; release signing falls back to a local `keystore.properties` and benchmark/non-minified variants use the debug key | Profiles must be generated on a device/emulator, never invented; the fallback keeps a fresh checkout buildable while release credentials stay untracked |
| 2026-10-16 | All eight apps generate and commit baseline + startup profiles (Panel's no-profile exemption reversed); generated on a dedicated `F25` AVD (Android 14, 640×960 @ 266 dpi — the handset's live geometry) and measured on the F25 via `StartupBenchmark` + a `CompilationMode.None` A/B; per-app records in each repo's `docs/perf/` | §8 mandates profiles; generation must be emulator-side (GSI `profman` segfault) and measurement hardware-side (androidx.benchmark refuses emulators); matching the AVD to the device's density/API keeps the collected paths representative; measured cold-start deltas ~12–18 % on the F25 |
| 2026-10-16 | The F25's ROM traces leave the RenderThread (WARM) or the whole process (COLD) unnamed, so androidx.benchmark 1.5.0's `FrameTimingMetric` cannot run there — scroll jank is recorded BLOCKED plus a trace-derived supplement (host trace processor over the zip-compressed perfetto traces) | Verified against benchmark 1.5.0's SQL (`thread.name like "RenderThread"`) and reproduced WARM/COLD; the frame data itself is complete (frame-timeline tables), so the supplement is honest evidence, never a suppressed number |
| 2026-10-16 | Text-field T9 IME contract specified and partly landed (§1, §13): Down/Up leave the field even when the list is empty (landed: RSS's Folders, Podcasts' Search; pending: `Weather:71faa68d25`); digits insert literal digits on the initial press (pending: `podcasts:1f1bcb3fd3`, `rss:fda363a739`); the hint bar follows the focus owner (landed: RSS, Podcasts; pending: `Weather:71faa68d25`, `Launcher:6db4beb134`); prefilled fields seed with the full text selected (landed: Launcher's Rename) | A guarded Down left the IME up with the hardware shortcuts dead; T9 remapped digits to letters; a static bar advertised keys the IME swallowed; a caret at 0 spliced new text in front of a seed |
| 2026-10-16 | 200 dp UI kit layout contract (§4): HintBar single-hint rows claim full width and stack one per row below 240 dp content width; ScreenHeader ellipsises title + subtitle on one line each, the subtitle taking all the width a short title leaves; FilterBar labels ellipsise and RSS drops the `State:`/`Source:` prefixes below ~220 dp | The F25 binds at 200 dp; two half-width cells cannot seat a key + label, long title/URL pairs doubled the header, and clipped filter chips violated the §4 ellipsis rule |
| 2026-10-16 | Text-entry + T9 IME contract (§1, §13): wire both `keyboardOptions`/`keyboardActions` and `onPreviewKeyEvent(Key.DirectionCenter)` on every text field; never rely on `Back` as the sole save/commit path; render placeholders inside `decorationBox` (or `OutlinedTextField`) with a visible focus ring | Physical T9 IMEs send `OK` as an IME action (swallowing `onPreviewKeyEvent`) and eat `Back` as backspace while text is present; sibling `Text` prefixes run into typed queries |
| 2026-10-16 | Evict popped routes from the root's `SaveableStateHolder` (`removeState(poppedKey)`) when `Navigator.pop()` removes a screen (§1, §13) | Keeping `SaveableStateProvider` state after a screen is popped resurrects stale typed input on the next push of `TimerEntry` / `Address` |
| 2026-10-16 | Always pair `maxLines` with `overflow = TextOverflow.Ellipsis` on constrained `Text`s (§4, §13) | Omitting `TextOverflow.Ellipsis` hard-clips URLs, titles and filter chips mid-glyph on narrow viewports |
| 2026-09-24 | Key-repeat policy (§1): held navigation keys act on every repeat, action keys (OK, Call, `*`, `#`) fire only on `repeatCount == 0`; long-press is not an affordance unless a screen documents one | Hardware keys auto-repeat — a repeating Call would toggle play/pause at repeat rate — while held directions must scroll |
| 2026-09-24 | A wall-clock schedule survives reboots and clock changes (§7): re-arm on `RECEIVE_BOOT_COMPLETED`, recompute on `TIMEZONE_CHANGED`/`TIME_CHANGED`, exact-alarm permission chosen per app type | 07:00 in a new zone is a different instant, DST skips or repeats an hour, and a reboot forgets every alarm the app does not re-arm |
| 2026-09-24 | Room schemas exported and committed; `fallbackToDestructiveMigration` banned in release | The schema JSON diffs on review and feeds `MigrationTestHelper`; a failed migration is a bug, not user data to drop |
| 2026-09-24 | The integration tier's boundary is stated (§6): Robolectric is a simulated framework, so keypad behaviour's final gate is the §11 device walkthrough | "Real graph" is real Hilt/Room/Compose; key dispatch, IME interplay and focus order are shadows until walked on hardware |
| 2026-09-24 | The JVM/Robolectric integration tier (§6 layers 4–5: real Hilt graph, real Room, real keys) is the gold standard and the most important test investment — prioritise it over unit-test volume | Green suites hid broken apps twice (clock: 138 green tests with the alarm wiring missing from the DI graph; Weather: 142 green tests with a touch-only screen) and only real-graph/real-key tests caught both |
| 2026-09-24 | Panel adopts the family stack value-justified: no Room, WorkManager, media stack, or baseline profile — system NotificationManager is the source of truth, DataStore holds settings, there is no background work or network | An empty Room schema and unused workers would be ceremony; panel config is one relearnable DataStore key and notifications are live system state |
| 2026-09-24 | Panel HintBar shows only non-obvious keys: Call/`#` on every screen plus ← Dismiss / → Undo on notifications; conventional keys (OK, Back, slider steps) stay unhinted; hints are tappable and obey the learning gate (key-learning capture: while `KeyLearningState.learning`, Call/`*`/`#` and their hint taps are inert so the user's teaching press is never hijacked) | A summoned panel can't spend vertical space documenting universal keys, but the invisible hardware slots still need discovery |
| 2026-09-24 | Panel specs/plans/handovers live under `docs/superpowers/`, the checklist under `docs/testing/` — §11's `docs/specs` prose is stale | Sibling practice: podcasts uses docs/superpowers/{specs,plans} + dated `*-handover.md` + docs/testing/manual-device-checklist.md |
| 2026-09-23 | Weather radar zoom ladder via ▲/▼: rungs −3…+2 around the z7 default. Zoom-out fetches real z4–z7 tiles. Zoom-in uses the free tier's real 512 px z7 tiles (rung +1), then one ×2 client-side upscale (rung +2) under a crisp OSM z8/z9 basemap. Both layers share one world scale per rung, so rain stays on the map | RainViewer caps tiles at z7 (verified: above z7 every coordinate returns the identical tile) and offers no paid API tier (Patreon perks ended Dec 2025), so +2 is the maximum honest detail. Rung +1 is genuinely finer than the old default; rung +2 matches its rain resolution with a street-level map |
| 2026-09-23 | Weather accents follow the active location's current WMO family (six families + indigo fallback); brightness stays the manual System/Light/Dark setting; neutral surfaces and the amber rain highlight are fixed | Weather meaning without touching contrast or the "never colour alone" rule; palette choice is presentation, not semantics |
| 2026-09-23 | Key map generalised: Call = the app's primary global action, `#` = its secondary action, `*` = screen-contextual menu; per-app mappings recorded in §1. The HintBar is documentation, not D-pad-navigable — lists wrap instead | The old rows were player-specific (play/pause, toggle the player) and read as violations for RSS/Notes/Weather/Clock, which had already mapped the slots by analog. Notes' "make the hint bar focusable" fix came from the same misreading and is reverted |
| 2026-09-21 | Weather: Call key = global refresh; `#` = cycle the active location (no player in a weather app) | The family key map assumes a player; the analogs keep muscle memory while every shortcut stays documented in the HintBar. Recorded in the Weather spec §3 |
| 2026-09-21 | Weather radar fetches the newest frames that fit a 90-request budget rather than always all 13 | A 480×640 viewport can need 12 tiles/frame; a full 2 h loop would exceed RainViewer's 100 req/min free tier and 429 mid-load. Cost: ~1 h loop for large grids (README design notes) |
| 2026-09-21 | Weather tile cache: disk LRU, 24 MB cap, URL-digest keys, write-then-rename, null on failure | Many small radar/OSM images need an honest offline story without the full downloader machinery |
| 2026-09-21 | ONCE alarms fire tomorrow when today's time has passed and auto-disable at fire time (not dismissal); snooze persistence rides an in-memory `snoozeUntil` map passed into every wholesale re-arm | A ONCE alarm set after its time today silently never fired (nextFire returned null); wholesale re-arms ate pending snoozes unless the recompute consulted the map |
| 2026-09-20 | Reference-implementation rule added to §4 (open the sibling repo, copy the file) | Browser v1 rebuilt the kit from this file's prose; insets, HintBar, focus ring and the AppController/IME split all diverged from the working podcasts code before the reference was ever opened |
| 2026-09-19 | All UI strings are resources, plurals for counts | Cheap now, painful later; enables translation and copy review |
| 2026-09-19 | Licence list kept honest by a drift test against the version catalog | Prevent silent licence gaps |
| 2026-09-19 | Stats and Smart download live in Settings, not as 10th More rows | Numbered lists cap at nine; keep keypad muscle memory |
| 2026-09-19 | `hiltViewModel` from the lifecycle artifact; no navigation-compose | Custom navigator doesn't need Navigation |
| 2026-09-18 | Raw listening sessions, savings computed at read time | Future metrics need no migration |
| 2026-09-18 | Player source switches stream↔download by rebuilding at position | Local file is instant; avoids unstable Media3 source-swap APIs |
| 2026-09-17 | No Superpowers plugin; skills registered natively in OpenCode V2 | V1 plugin API is broken on V2 |
| 2026-09-15 | Robolectric JVM suite replaces instrumented tests | Fast, deterministic, no device; service harness covers the rest |
| 2026-09-14 | Custom navigator instead of Navigation Compose | Focus, saveable state and D-pad control |
| 2026-09-13 | Android 14+ only (`minSdk 34`) | Targets a modern GSI; avoids legacy fallbacks |
| 2026-09-13 | Portrait lock | Small keypad devices; layout assumes narrow width |
