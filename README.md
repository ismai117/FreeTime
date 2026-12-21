# FreeTime

**Make the most of the time that's actually yours.**

Everyone has things they keep meaning to get to: learning a language, training Muay Thai,
getting to the gym three times a week, finishing that book. The time is usually there.
It's just scattered across the week in gaps you don't notice: an evening here, a free
morning there, the hour between getting home and dinner.

FreeTime finds those gaps and helps you use them. Tell it once how your week looks (work,
sleep, the things you do every week) and it shows you the time that's left. Then it helps
you fill that time with what matters to you, and moves things around when life gets in
the way.

<p align="center">
  <img src="docs/screenshots/schedule-light.png" width="240" alt="The schedule in light mode">
  <img src="docs/screenshots/schedule-dark.png" width="240" alt="The schedule in dark mode">
  <img src="docs/screenshots/suggestions-light.png" width="240" alt="Plan for me suggesting sessions">
</p>

### What it's for

- **Learning new skills.** Find regular slots for a language, coding, a martial
  art or a course, and keep coming back to them week after week.
- **Fitting in exercise.** See where a run, a class or a gym session actually fits,
  instead of hoping you'll find the time.
- **Reading, hobbies and people.** Make room for the things that slip first when a week
  gets busy: a book, a side project, seeing friends.
- **Moving things around.** Plans change. When something comes up, FreeTime finds
  another time that works, so the plan moves instead of disappearing.
- **Knowing your week.** See at a glance how your days are made up: how much goes to work,
  to routine, and how much is really free.

It isn't about filling every minute. It's about choosing what your free time goes to,
rather than letting it drift.

### Why I'm building it

FreeTime is, first of all, an app for me. I want one place that organises my week and
helps me fit in the things I want to do, not just the things I have to do.

- **It will keep changing.** I'll keep improving it, with the aim of making it really
  flexible. If something in my schedule changes, updating FreeTime should take seconds,
  not a rethink of the whole week.
- **Simple comes first.** The most important thing is that FreeTime feels sleek and easy
  to use, never clunky. A feature only goes in if it fits naturally. If it makes the app
  harder to use, it waits until it can be done well, or it doesn't go in at all.
- **The design was made with Claude.** Every screen started as a design I made with
  Claude, and the design will keep evolving along with the app.
- **It's how I'm learning AI.** FreeTime is also my project for learning agentic AI and
  running LLMs locally on the device. "Plan for me" is where that starts, and more AI
  features will follow.

> **Status: early days.** Every screen from the design is built and the whole flow works:
> setup, the schedule, adding and moving plans, "Plan for me" and settings. Your week and
> plans are saved on the device.
>
> **The AI behind "Plan for me" isn't built yet.** Today it reads what you type with simple
> text matching and places sessions with fixed rules. See the [To do](#to-do) list for
> what's next.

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

- Say what you want in plain words, like **"Muay Thai, 3 times a week"** or **"Learn to code, 3 hours a week"**.
- FreeTime suggests sessions, using only real free slots and preferring days with nothing
  else planned. You see them on the schedule before anything is added, and you can drop
  any you don't want.
- **Nothing is added until you say yes.**

For now, "Plan for me" understands a few patterns, such as "3 hours a week", "3 times a
week" or "twice a week". Replacing this with a real AI agent is at the top of the
[To do](#to-do) list.

Plans change, so tap a plan and choose **"Can't make it"**. FreeTime finds another day
when the same time is free. If the plan repeats weekly, only this week moves.

---

## Screenshots

Every screen comes in light and dark. Switch between them in Settings.

| | Light | Dark |
| --- | --- | --- |
| **Set up: work hours** | <img src="docs/screenshots/setup-work-light.png" width="260"> | <img src="docs/screenshots/setup-work-dark.png" width="260"> |
| **Set up: what you'd do with free time** | <img src="docs/screenshots/setup-ideas-light.png" width="260"> | <img src="docs/screenshots/setup-ideas-dark.png" width="260"> |
| **Your week, with the free time shown** | <img src="docs/screenshots/schedule-light.png" width="260"> | <img src="docs/screenshots/schedule-dark.png" width="260"> |
| **Adding a plan to a free slot** | <img src="docs/screenshots/add-plan-light.png" width="260"> | <img src="docs/screenshots/add-plan-dark.png" width="260"> |
| **A plan, tapped open** | <img src="docs/screenshots/plan-light.png" width="260"> | <img src="docs/screenshots/plan-dark.png" width="260"> |
| **"Can't make it": FreeTime finds another time** | <img src="docs/screenshots/move-light.png" width="260"> | <img src="docs/screenshots/move-dark.png" width="260"> |
| **Plan for me** | <img src="docs/screenshots/plan-for-me-light.png" width="260"> | <img src="docs/screenshots/plan-for-me-dark.png" width="260"> |
| **Suggested sessions, before anything is added** | <img src="docs/screenshots/suggestions-light.png" width="260"> | <img src="docs/screenshots/suggestions-dark.png" width="260"> |
| **Jump to any date** | <img src="docs/screenshots/date-picker-light.png" width="260"> | <img src="docs/screenshots/date-picker-dark.png" width="260"> |
| **Settings** | <img src="docs/screenshots/settings-light.png" width="260"> | <img src="docs/screenshots/settings-dark.png" width="260"> |

---

## To do

FreeTime will keep growing. This is what's planned, roughly in order. Nothing here goes
in at the cost of keeping the app simple.

### AI

- [ ] **Make "Plan for me" a real AI agent.** Swap the text matching for an agent that
      understands what you ask for in your own words and plans around your actual week.
- [ ] **Run it on a local LLM.** Run the model on the phone, so your schedule never
      leaves the device.
- [ ] **Let the agent act, not just suggest.** For example, "move everything on Thursday
      evening to the weekend" or "I'm away Friday, rework my week".

### Flexibility

- [ ] **Change the schedule in one step.** Edit, move or skip anything, a single day or
      every week, without going back through setup.
- [ ] **Handle one-off changes to the routine.** A day off, a late shift or a holiday
      should change that day, not the whole routine.
- [ ] **Drag plans to move them** on the schedule.

### Understanding your time

- [ ] **Your day, as it really is.** A clear picture of where your time goes across a day
      and a week: work, routine, plans and what's left.
- [ ] **Things to improve.** Spot patterns, like plans that keep getting moved, days with
      no free time at all, or goals that haven't had a session in weeks, and suggest small
      changes.
- [ ] **Progress on goals.** Track how many hours went into "Muay Thai" or "learn to code"
      this week compared to what you aimed for.

---

## Built with

- **Android and iOS** from one codebase, using
  [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).
- **Everything stays on your phone.** Your week and plans are saved on the device, and
  nothing is sent anywhere.

## Running it

You don't need to install anything first. The `kotlin` script downloads what it needs the
first time you run it.

```sh
./kotlin run -m androidApp     # run on Android
./kotlin run -m iosApp         # run on iOS (needs a Mac with Xcode)
./kotlin test                  # run the tests
```

You can also open the project in IntelliJ IDEA or Android Studio and run it from there.

## Project layout

```
FreeTime/
├── androidApp/          The Android app
├── iosApp/              The iOS app
├── shared/              What both apps share to start up
├── core/                Moving between screens
├── designsystem/        Colours, fonts, icons, and the buttons and fields every screen uses
├── domain/              How the app works: your routine, your plans and "Plan for me"
├── data/                Saving everything on your phone
├── ui/                  The screens: setup, schedule and settings
├── docs/screenshots/    The screenshots in this README
└── templates/           Build settings the modules share
```
