# FreeTime

**A planner that starts from your free time, not your meetings.**

Most calendars show you what you're busy with. FreeTime does the opposite: tell it once
when you work, sleep and do your weekly routine, and it shows you the time that's actually
yours, then helps you fill it with the things you keep saying you'll get round to.

> **Status: early days.** Every screen from the design is built and you can use the whole
> flow: setup, the schedule, adding and moving plans, "Plan for me" and settings. Your week
> and plans are saved on the device, so they're there when you come back. "Plan for me"
> uses simple text matching for now, not a real AI agent.

---

## How it works

### 1. Set up once

Four quick questions, and FreeTime knows the shape of your week:

| Step | You tell it | Example |
| --- | --- | --- |
| **Work** | Your hours and which days | 09:00 to 17:00, Mon to Fri |
| **Sleep** | When you sleep and wake, plus time to get ready | 22:00 to 06:00, 1 h to get ready |
| **Fixed routine** | Anything else that happens every week | Gym, 07:00 to 08:30, weekdays |
| **Ideas** | What you'd do with free time | Muay Thai, read, see friends, learn something |

While you answer, a bar fills in to show how much of a workday is still free.

### 2. Every day

The schedule is one scrolling list of days. Each day shows:

- **Work** in blue and your **fixed routine** in green.
- **Plans** you've added in yellow.
- **Free time** as a tappable yellow slot, for example "2 h 30 min free". Only gaps of
  45 minutes or more count, so you never see a pointless 10-minute slot.

Tap a free slot to add something. Pick one of your ideas or type your own, set the time,
and choose whether it repeats every week. FreeTime tells you if the plan would overlap
with something else.

You can also jump to any date, change your setup in Settings, and switch between light
and dark mode.

### 3. Plan for me

At the bottom of the schedule there's a box that asks *"What do you want time for?"*

- Say what you want in plain words, like **"Learn guitar, 3 hours a week"**.
- FreeTime suggests sessions, using only real free slots and preferring days with nothing
  else planned. You see them on the schedule before anything is added, and you can drop
  any you don't want.
- **Nothing is added until you say yes.**

Plans change, so tap a plan and choose **"Can't make it"**. FreeTime finds another day
when the same time is free. If the plan repeats weekly, only this week moves.

---

## Platforms and tech

- **Android** and **iOS**, sharing one codebase.
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) with
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) for the UI.
- [Circuit](https://slackhq.github.io/circuit/) for architecture and navigation.
- [Metro](https://zacsweers.github.io/metro/latest/) for dependency injection.
- Built with the [Kotlin Toolchain](https://kotlin-toolchain.org/dev/), driven by the
  `module.yaml` files rather than Gradle scripts.

## Architecture

Every screen is a [Circuit](https://slackhq.github.io/circuit/) screen: a presenter turns
events into state, and a composable draws that state. Each one lives in its own module under
`ui/` and always has the same four files. Settings, for example:

| File | What it is |
| --- | --- |
| `SettingsScreen.kt` | The composable that draws the state |
| `SettingsState.kt` | Everything the screen shows, plus an `eventSink` for sending events |
| `SettingsEvent.kt` | What the user can do, as a sealed interface |
| `SettingsPresenter.kt` | A composable function that holds the logic and returns the state |

Screens navigate with **screen keys** such as `SettingsScreenKey`, which live in
`core/screenkeys`. A ui module only knows the keys, never another ui module, so screens
stay independent of each other.

[Metro](https://zacsweers.github.io/metro/latest/) wires it together. `@CircuitInject` on a
presenter and a screen is all it takes: Metro's built-in Circuit support generates the
factories at compile time, with no KSP and no hand-written factories. `core/circuit` builds
the `Circuit` instance from them, and `shared` holds the app's dependency graph.

```kotlin
@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsPresenter(navigator: Navigator): SettingsState { ... }

@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsScreen(modifier: Modifier, state: SettingsState) { ... }
```

### Adding a screen

1. Add a key to `core/screenkeys`: `@CircuitSerializable(AppScope::class) data object FooScreenKey : Screen`.
2. Create `ui/foo/module.yaml` that applies `//templates/ui.module-template.yaml`.
3. Add `FooScreen`, `FooState`, `FooEvent` and `FooPresenter`, with `@CircuitInject(FooScreenKey::class, AppScope::class)` on the screen and the presenter.
4. List `./ui/foo` in `project.yaml` and add `//ui/foo` to the dependencies in `shared/module.yaml`.

The test in `shared/test/AppGraphTest.kt` checks that every screen key has a presenter and
a UI, so add your key to its list.

## Getting started

You don't need to install anything: the `kotlin` script in the project root downloads the
pinned toolchain the first time you run it.

```sh
./kotlin build                 # build everything
./kotlin run -m androidApp     # run on Android
./kotlin run -m iosApp         # run on iOS (macOS with Xcode)
./kotlin test                  # run the tests
```

You can also open the project in IntelliJ IDEA or Android Studio and use the run
configurations there.

## Project layout

```
FreeTime/
├── androidApp/              Android app: creates the dependency graph and shows the App
├── iosApp/                  iOS app: the same, for iOS
├── shared/                  The dependency graph (AppGraph) and the top-level App
├── core/
│   ├── circuit/             Builds the Circuit instance and the navigation host
│   └── screenkeys/          The screen keys used to navigate: OnboardingScreenKey, ...
├── designsystem/            Theme (colours, Geist type, icons) and the components shared by screens
├── domain/
│   ├── domain-appearance/   model/ThemeMode, repository/AppearanceRepository
│   ├── domain-routine/      model/Routine (work, sleep, fixed routine, ideas), repository/RoutineRepository
│   └── domain-schedule/     model/Plan, the day timeline and "Plan for me", repository/PlanRepository
├── data/
│   ├── data-common/         PlatformContext, the DataStore preferences file and the app's coroutine scope
│   ├── database/            The Room database: tables, DAOs and the exported schemas
│   ├── data-appearance/     AppearanceRepositoryImpl, backed by DataStore
│   ├── data-routine/        RoutineRepositoryImpl, backed by Room
│   └── data-schedule/       PlanRepositoryImpl, backed by Room
├── ui/
│   ├── onboarding/          Set up once: work, sleep, fixed routine, ideas
│   ├── schedule/            The day-by-day schedule, date picker, plan sheet, "Plan for me"
│   └── settings/            Settings
└── templates/               Shared module settings (Kotlin, Compose, Metro, domain, data, ui)
```

### Design system

`designsystem/` only holds what more than one screen uses. Components a single screen uses
stay in that screen's `components/` folder. Every design-system component starts with `Ft`
(`FtText`, `FtPrimaryButton`, `FtChip`, `FtTextField`, `FtIcon`, `FtTheme`, ...), the same
way Google's Now in Android uses `Nia`. That way a Material `TextField` and ours can never
be mixed up. Modifiers like `pressable()`, `bleed()` and `enterFrom()` have no prefix.

### Domain and data

Each feature has a `domain/domain-<feature>` module, with its `model` and `repository`
(interface) packages, and a `data/data-<feature>` module with the repository implementation,
bound with Metro's `@ContributesBinding`.

Data is stored on the device:

- **Room 3** (`data/database`) holds the routine, the fixed-routine items and the plans. Room
  runs through KSP, which the Kotlin Toolchain supports out of the box. SQLDelight isn't an
  option here because it only works through its Gradle plugin. Room writes its schema per
  platform to `data/database/schemas@<platform>`; commit those files, and bump the database
  version with a migration when a table changes.
- **DataStore Preferences** (`data/data-common`) holds app settings, for now the theme.

Repositories expose a `StateFlow` that is `null` until the data has been read from disk, and
the app waits for it before showing the first screen. Writes run one at a time, in order.

| File | What it is |
| --- | --- |
| `project.yaml` | The list of modules |
| `libs.versions.toml` | Dependency versions |
| `templates/*.module-template.yaml` | Settings that modules share through `apply:` |

Kotlin is pinned to 2.5.0 in `templates/kotlin.module-template.yaml`. Metro is a compiler
plugin that only works with Kotlin versions it supports, so check
[Metro's compatibility table](https://zacsweers.github.io/metro/latest/compatibility/)
before changing it.
