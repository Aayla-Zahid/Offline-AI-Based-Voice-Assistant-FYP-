# Offline Voice Assistant — Phase 1

**Scope of this phase:** Android project foundation + GUI shell only.
No microphone, no STT, no NLU, no Android actions yet. The mic button
is a visual toggle — tapping it does not record audio. Everything else
in the UI (recent commands, suggestion, permission status) shows
placeholder text until later phases wire in the real logic.

This matches Phase 1 in the roadmap: get a working Android project and
GUI on screen before adding any pipeline component.

## 1. What's in this folder

```
VoiceAssistant/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/strings.xml
        └── java/com/fyp/voiceoffline/
            ├── MainActivity.kt
            └── ui/
                ├── MainScreen.kt
                ├── MainViewModel.kt
                ├── SettingsScreen.kt
                └── theme/
                    ├── Color.kt
                    └── Theme.kt
```

This uses **Jetpack Compose** (Android's modern declarative UI toolkit —
if you've used React or SwiftUI, the mental model is similar: you
describe *what* the UI should look like for a given state, and it
redraws itself when that state changes) rather than old-style XML
layouts. It keeps the amount of boilerplate low, which matters since
you're not an Android specialist yet.

Architecture: **MVVM**. `MainViewModel` holds all UI state (is it
listening, what was transcribed, etc.); `MainScreen` just reads that
state and renders it. Later phases add real logic to the ViewModel
without touching the screen code — that separation is the whole point
of MVVM.

## 2. Setup — exact steps

1. Install **Android Studio** (Ladybug or newer) if you don't already have it: https://developer.android.com/studio
2. Unzip this project.
3. Open Android Studio → **File → Open** → select the unzipped `VoiceAssistant` folder (the one containing `settings.gradle.kts`, not the `app` subfolder).
4. This project does **not** include a Gradle wrapper jar (it's a binary file that can't be generated outside Android Studio). When Android Studio opens the project it will detect this and either:
   - prompt you to **"create Gradle wrapper"** — click yes/OK, or
   - automatically sync using its bundled Gradle.
   If neither happens, go to **File → Sync Project with Gradle Files**.
5. Wait for the initial Gradle sync to finish (bottom status bar). First sync can take a few minutes as it downloads dependencies — this step needs internet access once; after that you can build offline.
6. If prompted about the Kotlin/AGP version not matching your Android Studio's bundled versions, let Android Studio auto-upgrade them — that's expected and fine at this stage.

## 3. How to run it

1. Connect a real Android phone via USB with **USB debugging enabled** (Settings → About phone → tap "Build number" 7 times to unlock Developer Options → Developer Options → USB debugging), or start an emulator from **Device Manager** in Android Studio.
2. Click the green **Run ▶** button in Android Studio, with your device selected in the dropdown next to it.
3. The app installs and launches automatically.

## 4. What you should see

- App title bar: "Offline Voice Assistant" with a settings gear icon top-right.
- A green pill badge reading **"Offline Mode"**.
- A blue circular microphone button.
- Below it: "Tap to speak".
- A card saying "Your speech will appear here."
- "Detected command: —"
- "Status: —"
- "Recent commands" section: "No commands yet."
- "Suggestion" section: "No suggestions yet — personalization arrives in a later phase."
- "Permission status": "Microphone permission: not requested yet (Phase 2)"

**Tap the mic button:** it turns red, the label changes to "Listening...", and the card text changes to "(listening — STT not implemented yet)". Tap again to stop — it returns to the idle state. This confirms the ViewModel/UI wiring works before we add anything real underneath it.

**Tap the settings gear:** navigates to a placeholder Settings screen with a back arrow.

## 5. Common errors and fixes

| Problem | Fix |
|---|---|
| "Unresolved reference" on Compose imports | Gradle sync hasn't finished — wait for it, or re-run **File → Sync Project with Gradle Files** |
| AGP/Kotlin version mismatch dialog | Accept the suggested upgrade; the versions pinned here are a known-good baseline but Android Studio may want newer patch versions |
| App installs but shows a blank white screen | Usually means an exception during Compose rendering — check **Logcat** (bottom panel) for a red stack trace and share it if you want help |
| "SDK not found" / missing platform | Open **Tools → SDK Manager** and install Android 14 (API 34) SDK Platform |
| Emulator very slow | Prefer a real device for this project — later phases (STT/SLM) are CPU-heavy and emulators give unrealistic performance numbers for your evaluation section |

## 6. Before moving to Phase 2

Confirm all of section 4's behavior matches what you see, on a **real
device** if possible (since Phase 2 onward needs a real microphone).
Once you confirm this works, we add: `RECORD_AUDIO` permission
declaration, the runtime permission request flow, and actual audio
capture via `AudioRecord`.
