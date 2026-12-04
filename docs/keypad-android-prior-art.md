# Prior art: keypad-first Android apps and adjacent projects

**Date:** 2026-10-21
**Status:** Research — public sources only; no hands-on device testing
**Scope:** Software that targets, or materially serves, small-screen Android phones with a D-pad and T9 keypad: the Doov R77 Pro, Qin F21/F22/F25, CAT S22 Flip, Dumber Mini and similar devices.
**Question:** For each role covered by this family, does an existing app or project already fill it?
**Related:** [guidelines.md](guidelines.md)

## Method and limitations

- This is a targeted public-source review: project sites, F-Droid and Play Store listings, GitHub repositories, issue trackers, changelogs and community posts. It is not an exhaustive Play Store or F-Droid survey.
- No app was installed or exercised on a Doov, Qin or CAT handset for this note. Claims about D-pad behaviour come from project documentation, issue reports and user reports; they are marked **VERIFY** where they need a device walk.
- The distinction that matters throughout is **designed for** versus **usable on**:
  - **Designed for** means the app is built around a small screen and hardware keys; touch is secondary or optional.
  - **Usable on** means the app runs on the device and may be partly navigable with a D-pad, but its layout, focus order and primary flows assume touch.
- The ecosystem changes quickly. Every claim here is dated 2026-10-21 and should be re-checked before it is used as a release or positioning decision.

## 1. Executive summary

- **No single existing product matches the family.** There is no installable suite that covers these ten roles with one hardware-key contract, one small-screen layout language, and local-first defaults.
- **The closest existing layer is DumberOS**, an open-source LineageOS fork that adds D-pad navigation to several system apps and supplies a keypad-navigable notification/quick-settings panel. It overlaps most with Settings, Launcher, Gallery and the system UX — but it is a ROM, not an app suite.
- **The input and launcher layers are mature.** TT9 is the de facto T9 IME; keypad launchers are a crowded category; Key Mapper covers remapping.
- **The app layer is thin.** Browser, podcasts, RSS, notes, files, weather, email, calendar and contacts are served by general-purpose apps that are only partly hardware-key friendly. Some projects explicitly decline to support keypad devices.
- **The launcher is the family's least differentiated app.** Clock and Sudoku are also commodity categories. Browser, Podcasts, RSS, Notes, Files and the Settings panel are the most defensible.
- **The biggest strategic overlap is DumberOS.** If it keeps adding D-pad support and curating compatible apps, it could absorb more of the basic-phone role. It remains ROM- and hardware-bound and does not attempt the full app set.
- **The family's moat is the contract, not the novelty of each app:** 480×640 layout, every action on the D-pad/T9, Call/`*`/`#` roles, held-key repeat, IME gating, numbered shortcuts, local-first data and consistent behaviour across apps.

## 2. The existing stack

### 2.1 OS and system UX: DumberOS

[DumberOS](https://github.com/miki151/dumberos_build) is the closest single project to the family's premise. It is an open-source LineageOS fork built for keypad phones, initially the Dumber Mini. Its [changelog](https://dumbermini.com/blogs/news/learn-about-dumbdroid-development) records:

- D-pad navigation added or improved in Settings, Recents, Messaging, Gallery and the camera.
- A simple notification/quick-settings panel navigable entirely with the D-pad, mapped to the menu key by default.
- Traditional T9 bundled in the ROM and enabled by the user.
- A curated set of preinstalled or recommended apps, including Organic Maps and a music player.

The [Dumber Mini documentation](https://docs.dumbermini.com/) is explicit that not all third-party apps render correctly on the small screen and recommends a "zoom out screen" workaround. DumberOS can be flashed onto several Qin/Doov devices; the [Qin/Doov hacking guide](https://github.com/xsmh/qin-doov-hacking) lists the Doov R77 Pro as officially supported and the Qin F25 Pro as "works but no official support".

**Assessment:** strong overlap with the family's Settings panel, Launcher, Gallery and system-level navigation. It does not provide first-party keypad-first versions of Browser, Podcasts, RSS, Notes, Files, Email, Calendar, Contacts or Weather.

### 2.2 Input: T9 IMEs and key mapping

| Project | What it is | Relevance |
|---|---|---|
| [Traditional T9 (TT9)](https://github.com/sspanak/tt9) | Open-source Nokia-style 12-key IME; predictive text, hotkeys, clipboard, undo/redo; Play Store lists 100k+ downloads | The de facto standard for these devices; the family's own device work uses it |
| [TyNi T9](https://play.google.com/store/apps/details?id=com.starklyte.tyni.t9.keyboard) | T9 keyboard aimed at dumbphones; includes a defective-keypad fix for devices such as the CAT S22 Flip and Qin F22 Pro | Alternative when TT9 does not fit the keypad |
| [Keypad9](https://github.com/denzilferreira/keypad9) | Modernised fork of the TT9 codebase | Another TT9-family option |
| [Key Mapper](https://play.google.com/store/apps/details?id=io.github.sds100.keymapper) | Remaps hardware keys and buttons; macros and per-app constraints | Useful when a device's keys do not reach the app as expected |

TT9's own compatibility list is conservative: it names the CAT S22 Flip, Unihertz Atom L, Qin F21 Pro+ and a few others, not the F25 or Doov. The local device checklists record the practical caveat that TT9 consumes Back as backspace while a text field is focused. That is an IME-level constraint every app in the family has to design around, not something an app can fix.

### 2.3 Launchers: the most crowded role

| Project | Notes |
|---|---|
| [Key Launcher](https://www.keylauncher.app/) | T9-focused launcher with an on-screen keypad, quick-launch slots and shortcuts; reviewed by [Android Authority](https://www.androidauthority.com/key-launcher-android-launcher-3658970) in 2026. It is a touch T9 launcher, not a hardware-keypad-first launcher. |
| [T9 App Dialer](https://github.com/officialdad/t9-app-dialer) | Minimal launcher with T9 search; small GitHub project |
| [D-Pad Launcher](https://github.com/Fleishigs/D-Pad-Launcher) | Explicitly "D-pad-only" for Android flip phones without touchscreens; favorites, notifications, app management |
| [SimpleLauncher](https://github.com/DustinRoundy/SimpleLauncher) | D-pad-first launcher for flip phones, three pages, tested mainly on the Vortex V3 |
| [FPLauncher](https://github.com/Francesco6n/FPLauncher) | Simple T9 keypad-phone launcher, forked from MicroLauncher |
| [Molla](https://github.com/sinusinu/Molla) | D-pad-first launcher originally aimed at handheld gaming devices |
| [KISS](https://f-droid.org/en/packages/fr.neamar.kiss/) | Keyboard-friendly search launcher; not specifically D-pad-first |

**Assessment:** the family's Launcher has the most prior art and the least novelty. Its differentiators are the nine fixed home slots, notification filtering, and the family contract — not the existence of a keypad launcher.

### 2.4 Messaging: purpose-built keypad apps do exist

- [Operator](https://www.turingsgate.com/p/49) is a 2026 messaging app for dumbphones and transition devices: D-pad and T9 driven, Beeper/Matrix backed, no Google services required. It was announced as a one-person beta and is not yet a broad ecosystem.
- [DPAD-Messaging](https://github.com/jbriones95/DPAD-Messaging) is a small open-source SMS/MMS app designed for D-pad navigation.

These are outside the family's ten roles, but they are evidence that the pattern is being built elsewhere — and that messaging is further ahead than the family's other app categories.

### 2.5 General-purpose apps that are only partly keypad-friendly

These apps are feature-complete and often excellent, but they are not designed around a 480×640 screen and a D-pad:

| App | What it covers | Keypad caveat |
|---|---|---|
| [AntennaPod](https://antennapod.org/) | Podcasts | Hardware media shortcuts exist, but its D-pad navigation issue has been open since 2014 ([#445](https://github.com/AntennaPod/AntennaPod/issues/445)); subscribing and searching remain touch-oriented |
| [K-9 Mail](https://f-droid.org/en/packages/com.fsck.k9/) | Email | Keyboard shortcuts exist, but the UI is touch-first |
| [FairEmail](https://github.com/M66B/FairEmail) | Email | The README says it is supported on smartphones and tablets, not TVs or E Ink devices; no D-pad-first claim |
| [Fossify suite](https://www.fossify.org/apps/) | Calendar, contacts, files, gallery, notes, clock, phone, messages and more | The maintainer says keypad devices "won't be officially supported by Fossify" ([#274](https://github.com/FossifyOrg/General-Discussion/issues/274)); individual apps vary, and Clock is reported to work well with a D-pad |
| [Feeder](https://f-droid.org/en/packages/com.nononsenseapps.feeder/) | RSS | Feature-complete and local-only; no evidence of a hardware-key-first UI |
| [Read You](https://github.com/ReadYouApp/ReadYou) | RSS | Material You reader; no hardware-key-first claim |
| [Aves](https://play.google.com/store/apps/details?id=deckers.thibault.aves) | Gallery | Advertises Android TV support, which implies D-pad navigation; **VERIFY** on a 480×640 handset |
| [Breezy Weather](https://github.com/breezy-weather/breezy-weather) | Weather | No keypad-first claim; DumberOS removed it from its app set because of technical issues |

## 3. Role-by-role assessment

| Role | Closest existing option(s) | Verdict | Notes |
|---|---|---|---|
| **Browser** | Mainstream Chromium-based browsers; Via for a lightweight WebView | **No keypad-first equivalent found** | No existing browser combines a 480×640 layout, D-pad focus traversal, ad blocking and a reader mode. Keyboard shortcut support varies by browser and firmware. |
| **Clock** | Fossify Clock; AOSP-derived clock apps | **Close / commodity** | A user report in Fossify's D-pad issue says Clock works well with a D-pad; **VERIFY** across devices. Timers and alarms are a crowded category. |
| **Files** | Material Files; Fossify File Manager | **Partial** | List navigation is plausible, but multi-select, copy/move, rename and the document-provider flow are not keypad-designed. |
| **Launcher** | Key Launcher, T9 App Dialer, D-Pad Launcher, SimpleLauncher, FPLauncher, Molla, KISS | **Crowded** | Multiple dedicated projects, several explicitly D-pad-first. The family's nine-slot model and notification filtering are the differentiators. |
| **Notes** | Notally; Fossify Notes | **Partial** | No voice-first, T9-first notes app found. |
| **Podcasts** | AntennaPod | **Partial** | Hardware media shortcuts exist, but D-pad navigation has a long-standing gap and subscription/search flows are touch-oriented. |
| **RSS** | Feeder; Read You; Capy Reader | **Partial** | Good local-first feature sets; no evidence of a hardware-key-first UI. |
| **Settings** | DumberOS panel; stock Android notification shade | **Strong, but only on DumberOS** | No standalone third-party keypad-first notification/quick-settings app found. On stock Android the shade depends on the ROM's own key handling. |
| **Sudoku** | Many generic Sudoku apps | **Commodity** | Keyboard support varies; nothing specifically keypad-first. |
| **Weather** | Breezy Weather; Forecastie | **Partial** | No keypad-first weather app found. Breezy was removed from DumberOS for technical reasons. |

### Planned roles

| Role | Closest existing option(s) | Verdict | Notes |
|---|---|---|---|
| **Gallery** | Aves; Fossify Gallery; DumberOS Gallery | **Partial** | Aves advertises Android TV support, so D-pad navigation is plausible but **VERIFY** on a 480×640 phone. DumberOS adds D-pad navigation to its own Gallery. |
| **Calendar** | Etar; Fossify Calendar | **Partial** | Fossify has known D-pad gaps, including reaching top bars on some layouts. |
| **Contacts** | Fossify Contacts; Google Contacts | **Partial** | Touch-first layouts; no keypad-first contacts app found. |
| **Email** | K-9 Mail; FairEmail | **Partial** | Keyboard shortcuts exist, but no D-pad-first email client found; FairEmail explicitly targets phones and tablets rather than TV/e-ink-style navigation. |

## 4. Where the gap actually is

The niche is already served at three layers:

1. **Typing** — TT9, TyNi, Keypad9.
2. **Launching** — a crowded set of keypad launchers.
3. **System navigation** — DumberOS for Settings, Recents, notifications, Gallery, Messaging and the camera.

What no one offers is a **consistent, installable app suite** that:

- is designed for roughly 270×360 dp rather than merely running there;
- makes every action reachable with Up/Down/OK/Back plus Call/`*`/`#`;
- handles held-key repeat and IME focus correctly;
- is local-first and account-free by default;
- and behaves the same across ten different app roles.

That contract — not the individual feature list — is the family's actual differentiator.

### Most and least defensible roles

| Position | Roles | Why |
|---|---|---|
| **Most defensible** | Browser, Podcasts, RSS, Notes, Files, Settings panel | The existing options are either general-purpose and touch-first, or absent entirely. The family can win on the hardware-key contract and small-screen layout. |
| **Moderately defensible** | Weather, Gallery, Calendar, Contacts, Email | General apps exist, but none are keypad-first; the family can win on consistency and device fit. |
| **Least defensible** | Launcher, Clock, Sudoku | Crowded or commodity categories. Parity is table stakes; the family's own contract is the only reason to choose these over an existing app. |

### The DumberOS risk

DumberOS is the one project that could make several family apps redundant for users who are willing to flash a ROM. It already owns the system UX and has added D-pad support to Gallery and Messaging. If it continues to add first-party apps and a curated compatibility list, the "basic phone" role could be covered without the family.

The limits of that risk are important:

- DumberOS is tied to specific hardware and ROM flashing.
- It does not attempt Browser, Podcasts, RSS, Notes, Files, Email, Calendar, Contacts or Weather as full apps.
- It depends on third-party apps that may not be keypad-first, and its own documentation warns about small-screen rendering.
- The family's apps install on stock Android and are not ROM-bound.

## 5. Implications for the family

1. **Position the family as a suite, not a collection of firsts.** "The only keypad-first app for X" is not defensible in the launcher, clock or Sudoku categories. "The only suite of local-first, keypad-first apps designed for this screen and key map, installable on stock Android" is.
2. **Treat the contract as the product.** The 480×640 layout, Call/`*`/`#` roles, HintBar, held-key repeat, IME gating, numbered shortcuts, list wrap and local-first defaults are the repeatable advantage.
3. **Prioritise the differentiated roles.** Browser, Podcasts, RSS, Notes, Files and the Settings panel have the clearest gap. Launcher, Clock and Sudoku should be treated as parity work, not differentiators.
4. **Watch DumberOS, do not dismiss it.** It is the closest existing answer to the family's premise. A hands-on comparison on the Doov R77 Pro and Qin F25 would be more useful than more public-source reading.
5. **Use device evidence as the tie-breaker.** The public sources cannot tell us whether Aves, K-9, Feeder or Fossify Calendar are genuinely usable on a 480×640 keypad phone. A short device walk of each closest competitor would settle the remaining questions.

## 6. Open questions

- Does DumberOS actually run well on the Doov R77 Pro and Qin F25, and how much of its D-pad support survives on those devices?
- Do Aves, K-9 Mail, Feeder and Fossify Calendar work with a D-pad on a 480×640 screen in practice, or only on Android TV/large screens?
- Will DumberOS add more first-party apps, or remain a ROM plus curated third-party apps?
- Will AntennaPod, Fossify or K-9 close their D-pad gaps?
- Are there regional or non-English keypad-first apps that this English-language review missed?

## 7. Sources

### OS, input and launchers

- DumberOS build repository: <https://github.com/miki151/dumberos_build>
- DumberOS documentation: <https://docs.dumbermini.com/>
- DumberOS changelog: <https://dumbermini.com/blogs/news/learn-about-dumbdroid-development>
- Qin/Doov hacking and DumberOS compatibility: <https://github.com/xsmh/qin-doov-hacking>
- Traditional T9: <https://github.com/sspanak/tt9> and <https://f-droid.org/en/packages/io.github.sspanak.tt9>
- TyNi T9: <https://play.google.com/store/apps/details?id=com.starklyte.tyni.t9.keyboard>
- Keypad9: <https://github.com/denzilferreira/keypad9>
- Key Mapper: <https://play.google.com/store/apps/details?id=io.github.sds100.keymapper>
- Key Launcher: <https://www.keylauncher.app/> and <https://www.androidauthority.com/key-launcher-android-launcher-3658970>
- T9 App Dialer: <https://github.com/officialdad/t9-app-dialer>
- D-Pad Launcher: <https://github.com/Fleishigs/D-Pad-Launcher>
- SimpleLauncher: <https://github.com/DustinRoundy/SimpleLauncher>
- FPLauncher: <https://github.com/Francesco6n/FPLauncher>
- Molla: <https://github.com/sinusinu/Molla>
- KISS Launcher: <https://f-droid.org/en/packages/fr.neamar.kiss/>

### Messaging

- Operator: <https://www.turingsgate.com/p/49>
- DPAD-Messaging: <https://github.com/jbriones95/DPAD-Messaging>

### General apps and evidence of keypad gaps

- AntennaPod D-pad issue: <https://github.com/AntennaPod/AntennaPod/issues/445>
- AntennaPod hardware shortcuts: <https://antennapod.org/documentation/playback/shortcuts>
- Fossify D-pad issue: <https://github.com/FossifyOrg/General-Discussion/issues/274>
- Fossify apps: <https://www.fossify.org/apps/>
- K-9 Mail: <https://f-droid.org/en/packages/com.fsck.k9/>
- FairEmail README: <https://github.com/M66B/FairEmail>
- Feeder: <https://f-droid.org/en/packages/com.nononsenseapps.feeder/>
- Read You: <https://github.com/ReadYouApp/ReadYou>
- Aves Gallery: <https://play.google.com/store/apps/details?id=deckers.thibault.aves>
- Breezy Weather: <https://github.com/breezy-weather/breezy-weather>

### Adjacent non-Android products

- KaiOS glossary: <https://www.dumbphoneguide.com/glossary/kaios>
- Light Phone: <https://www.lightphone.com/>
- Punkt MP02: <https://punkt.ch/>
- Mudita: <https://mudita.com/>
- Dumber Mini: <https://dumbermini.com/>
