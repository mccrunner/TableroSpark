# TableroSpark

Custom Android launcher for the head unit of a Chevrolet Spark. It replaces the stock home screen with a full-screen, landscape dashboard and plays a custom intro animation once per power-on.

## Features

- Registers as the device's **Home** app (launcher), so it opens automatically when the radio boots
- Full-screen immersive mode: system bars are hidden
- Intro animation (`intro_mc.mp4`) that plays once per boot, with a smooth crossfade into the home screen
- Back button disabled on the home screen, as expected from a launcher
- Built entirely with Jetpack Compose

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Build | Gradle (Kotlin DSL), version catalog |
| Min / target SDK | 27 / 37 |

## Getting started

Requirements: Android Studio and a device or emulator running Android 8.1 (API 27) or newer.

```bash
git clone https://github.com/mccrunner/TableroSpark.git
```

Open the folder in Android Studio, let Gradle sync and press **Run**. On the device, choose **TableroSpark** when Android asks which Home app to use.

## Project structure

```
app/src/main/
├── java/com/mc/tablerospark/
│   ├── MainActivity.kt      # Launcher entry point, intro and home screen
│   └── ui/theme/            # Colors, typography and theme
└── res/
    ├── raw/intro_mc.mp4     # Boot intro animation
    └── font/                # Pinyon Script font
```

## Roadmap

- Replace the temporary home screen with the full dashboard
- App shortcuts (music, maps, phone)

## Author

Martín Camilo Corredor ([@mccrunner](https://github.com/mccrunner))
