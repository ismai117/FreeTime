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
| **Getting the AI, in Settings** | <img src="docs/screenshots/get-ai-light.png" width="260"> | <img src="docs/screenshots/get-ai-dark.png" width="260"> |

---

## Built with

- **Android and iOS** from one codebase, using
  [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).
- **AI on the phone** with [Llamatik](https://github.com/llamatik/Llamatik), which runs
  open models like [Gemma 4](https://huggingface.co/ggml-org/gemma-4-E2B-it-GGUF) on the
  device.
- **[Ktor](https://ktor.io)** to download the AI model.
- **Everything stays on your phone.** Your week, your plans and what you type into
  "Plan for me" are kept on the device, and nothing is sent anywhere. The only thing
  FreeTime ever downloads is the AI model, and only when you ask for it.

## Running it

You don't need to install anything first. The `kotlin` script downloads what it needs the
first time you run it.

```sh
./kotlin run -m androidApp     # run on Android
./kotlin run -m iosApp         # run on iOS (needs a Mac with Xcode)
./kotlin test                  # run the tests
```

You can also open the project in IntelliJ IDEA or Android Studio and run it from there.

### Which AI model

FreeTime picks the model that suits the phone. Phones with 8 GB of memory or more get
Gemma 4 E2B (2.8 GB), which gave the best answers in testing. Smaller phones get Qwen 3.5 2B
(1.3 GB), which is lighter but less accurate.
