# Lumina

**Lumina** is a gentle mood-lifting companion built with **Kotlin Multiplatform**, designed for people dealing with depression, anxiety, or overwhelming days. It replaces demanding productivity systems with small, achievable steps, a three-second mood check-in, and supportive encouragement.

## ✨ Key Features

* **Energy-Based Micro-Tasks:** Choose between *Low*, *Medium*, or *High* energy levels and receive a small, manageable action tailored to how you feel.
* **Frictionless Mood Check-In:** A visual, Canvas-powered mood spectrum captures your emotional state in seconds—no journaling required.
* **Gentle Weekly Insights:** A visual chart correlates your small wins with weekly mood trends to highlight gradual progress.
* **5–4–3–2–1 Grounding Companion:** An animated breathing guide walks you through a calming sensory reset.
* **AI Encouragement:** Context-aware supportive messages powered by Google Gemini.
* **Privacy-First & Offline-Ready:** No account required; all personal data stays locally on your device using **SQLDelight**.

## 🏗️ Architecture

Lumina shares its UI, business logic, custom Canvas components, and local database across Android and Desktop:

```text
shared/commonMain
├── Compose Multiplatform UI and interaction state
├── Custom Canvas mood spectrum selector & insight chart
├── Correlation math & AI repository
└── SQLDelight local database schema
        ↓
┌───────────────────┐   ┌───────────────────────┐
│    androidApp     │   │      desktopApp       │
│ Android Activity  │   │ Compose Desktop Window│
└───────────────────┘   └───────────────────────┘
```

## 🚀 How to Run

### Prerequisites
* JDK 17 or higher
* Android Studio (Ladybug or newer) or IntelliJ IDEA

### 1. Configure Gemini API Key (Optional for AI features)
To enable AI-powered encouragement, add your own Google Gemini API key in:
* `shared/src/commonMain/kotlin/com/example/proyectokotlin/ChatRepository.kt`
* `shared/src/androidMain/kotlin/com/example/proyectokotlin/GeminiConfig.android.kt`

### 2. Run on Desktop (JVM)
```bash
./gradlew :desktopApp:run
```

### 3. Build Android APK
```bash
./gradlew :androidApp:assembleDebug
```
Or open the project in Android Studio and run the `androidApp` configuration on an emulator or physical device.

## 🎯 Demo Walkthrough

1. **Today:** Select your current energy level and complete a suggested micro-task.
2. **Check-In:** Tap across the interactive Canvas mood spectrum to log how you feel.
3. **Insights:** Open the Analytics/Insights view to see the weekly correlation between completed micro-tasks and mood trends.
4. **Breathe:** Launch the animated 5–4–3–2–1 sensory grounding exercise.

---

> *Disclaimer: Lumina is a personal wellness companion and is not intended to provide medical advice or replace professional mental health care.*

