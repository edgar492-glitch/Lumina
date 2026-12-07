# Lumina

Lumina is a low-friction mood companion for people navigating depression, anxiety, or overwhelming days. It replaces demanding productivity systems with compassionate micro-steps, a three-second mood check-in, and quiet encouragement.

## Features

- **Energy-based micro-tasks:** choose Low, Medium, or High energy and receive a small, achievable action.
- **Frictionless mood check-in:** a Canvas-powered visual spectrum captures a feeling without a written journal entry.
- **Gentle insights:** a weekly visual connects completed micro-wins with mood trends.
- **5–4–3–2–1 grounding:** an animated breathing companion guides a sensory reset.
- **Privacy-first foundation:** no account is needed; the shared project includes local SQLDelight storage infrastructure.

## Architecture

```
shared/commonMain
├── Compose Multiplatform UI and interaction state
├── Canvas mood selector and insight chart
└── SQLDelight local database schema
        ↓
androidApp             desktopApp
Android Activity       Compose Desktop window
```

## Run

```bash
# Desktop
./gradlew :desktopApp:run

# Android APK
./gradlew :androidApp:assembleDebug
```

## Demo path

1. Choose an energy level on **Today** and complete a micro-task.
2. Open **A tiny check-in** and tap the mood spectrum.
3. Visit **Insights** to see the weekly relationship between mood and micro-wins.
4. Open **Breathe** for the animated 5–4–3–2–1 grounding exercise.

> Lumina is a wellbeing companion, not medical advice or a replacement for professional care.
