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
  <img src="docs/screenshots/suggestions-light.png" width="240" alt="Plan for me suggesting sessions">
</p>

---

## Screenshots

Every screen comes in light and dark. Switch between them in Settings.

### On a phone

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
| **Getting the AI, in Settings** | <img src="docs/screenshots/get-ai-light.png" width="260"> | <img src="docs/screenshots/get-ai-dark.png" width="260"> |

### On a computer

On a computer, FreeTime shows the whole week at once, with a panel beside it for Plan for me
and for whatever plan you have open.

| | Light | Dark |
| --- | --- | --- |
| **Set up: work hours, with your day shown beside it** | <img src="docs/screenshots/desktop-setup-work-light.png" width="400"> | <img src="docs/screenshots/desktop-setup-work-dark.png" width="400"> |
| **Set up: what you'd do with free time** | <img src="docs/screenshots/desktop-setup-ideas-light.png" width="400"> | <img src="docs/screenshots/desktop-setup-ideas-dark.png" width="400"> |
| **Your week, with Plan for me beside it** | <img src="docs/screenshots/desktop-schedule-light.png" width="400"> | <img src="docs/screenshots/desktop-schedule-dark.png" width="400"> |
| **Adding a plan to a free slot** | <img src="docs/screenshots/desktop-add-plan-light.png" width="400"> | <img src="docs/screenshots/desktop-add-plan-dark.png" width="400"> |
| **A plan, clicked open** | <img src="docs/screenshots/desktop-plan-light.png" width="400"> | <img src="docs/screenshots/desktop-plan-dark.png" width="400"> |
| **"Can't make it": FreeTime finds another time** | <img src="docs/screenshots/desktop-move-light.png" width="400"> | <img src="docs/screenshots/desktop-move-dark.png" width="400"> |
| **Suggested sessions, before anything is added** | <img src="docs/screenshots/desktop-suggestions-light.png" width="400"> | <img src="docs/screenshots/desktop-suggestions-dark.png" width="400"> |
| **Settings, with the part you're changing beside the list** | <img src="docs/screenshots/desktop-settings-light.png" width="400"> | <img src="docs/screenshots/desktop-settings-dark.png" width="400"> |

---

## How it's made

- **For Android phones, iPhones and computers** (macOS, Windows and Linux). The same code
  runs on all of them, written in Kotlin with
  [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).
- **AI that runs on your phone,** not on a server, using
  [Llamatik](https://github.com/llamatik/Llamatik) and free AI models such as
  [Gemma 4](https://huggingface.co/ggml-org/gemma-4-E2B-it-GGUF).
- **[Ktor](https://ktor.io)** downloads the AI model when you ask for it.
- **Everything stays on your phone.** Your week, your plans and what you type into
  "Plan for me" are kept on the phone, and nothing is sent anywhere. The only thing
  FreeTime ever downloads is the AI model, and only when you ask for it.

## Which AI model

FreeTime picks the model that suits the phone. Phones with 8 GB of memory or more get
Gemma 4 E2B (2.8 GB), which gave the best answers in testing. Smaller phones get Qwen 3.5 2B
(1.3 GB), which is lighter but less accurate.

## Running it

This part is for building the app yourself from this code.

You don't need to install anything first. The first time you run the `kotlin` script, it
downloads everything it needs to build the app.

```sh
./kotlin run -m androidApp     # run on an Android phone or emulator
./kotlin run -m iosApp         # run on an iPhone or simulator (needs a Mac with Xcode)
./kotlin run -m desktopApp     # run on your computer
./kotlin test                  # run the tests
```

The end-to-end tests in `.maestro` go through the app on a phone or emulator, the way a
person would. They need [Maestro](https://maestro.dev) and the app installed:

```sh
maestro test .maestro
```

You can also open the project in IntelliJ IDEA or Android Studio and run it from there.
