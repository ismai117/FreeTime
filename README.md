# FreeTime

![Under development](https://img.shields.io/badge/status-under%20development-orange)

**Know where your time goes, and make the most of what's left.**

Most weeks go by without a clear picture of where the time went. FreeTime gives you that
picture: how much of each day goes to work, to sleep and to the things you do every week,
what you've planned, and how much time is really yours.

Then it helps you use that time well. Learning a language, training Muay Thai, getting to
the gym three times a week, finishing that book: the time is usually there, just scattered
across the week in gaps you don't notice. FreeTime finds those gaps, helps you fill them
with what matters to you, and moves things around when life gets in the way.

<p align="center">
  <img src="docs/screenshots/schedule-light.png" width="240" alt="The schedule in light mode">
  <img src="docs/screenshots/schedule-dark.png" width="240" alt="The schedule in dark mode">
  <img src="docs/screenshots/add-plan-light.png" width="240" alt="Adding a plan to a free slot">
</p>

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
| **Jump to any date** | <img src="docs/screenshots/date-picker-light.png" width="260"> | <img src="docs/screenshots/date-picker-dark.png" width="260"> |
| **Settings** | <img src="docs/screenshots/settings-light.png" width="260"> | <img src="docs/screenshots/settings-dark.png" width="260"> |

---

## How it's made

- **For Android phones and iPhones.** The same code runs on both, written in Kotlin with
  [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).
- **Everything stays on your phone.** Your week and your plans are kept on the phone, and
  nothing is sent anywhere.

## Running it

This part is for building the app yourself from this code.

You don't need to install anything first. The first time you run the `kotlin` script, it
downloads everything it needs to build the app.

```sh
./kotlin run -m androidApp     # run on an Android phone or emulator
./kotlin run -m iosApp         # run on an iPhone or simulator (needs a Mac with Xcode)
./kotlin test -p jvm           # run the tests
```

The tests check the screens and the logic on your computer. The end-to-end tests in
`.maestro` go through the real app on a phone or emulator, the way a person would. They
need [Maestro](https://maestro.dev) and the app installed:

```sh
maestro test -e APP_ID=org.freetime .maestro            # Android
maestro test -e APP_ID=org.freetime.FreeTime .maestro    # iOS
```

You can also open the project in IntelliJ IDEA or Android Studio and run it from there.
