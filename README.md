# FreeTime

**A planner that starts from your free time, not your meetings.**

Most calendars show you what you're busy with. FreeTime does the opposite: tell it once
when you work, sleep and do your weekly routine, and it shows you the time that's actually
yours, then helps you fill it with the things you keep saying you'll get round to.

> **Status: early days.** The app is designed and the codebase is being set up. What's in
> `main` today is the Kotlin Multiplatform starter for Android and iOS. The screens below
> describe what's being built.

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
- Built with the [Kotlin Toolchain](https://kotlin-toolchain.org/dev/), driven by the
  `module.yaml` files rather than Gradle scripts.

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

| Path | What's in it |
| --- | --- |
| `androidApp/` | The Android application |
| `iosApp/` | The iOS application |
| `shared/` | Code shared by both apps: Compose UI, logic, and platform code in `src@android` / `src@ios` |
| `project.yaml` | The list of modules |
| `libs.versions.toml` | Dependency versions |
