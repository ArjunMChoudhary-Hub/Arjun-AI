# Arjun AI — Native Android App (Kotlin + Jetpack Compose)

**Arjun AI (v1.0)** is a native Android personal assistant built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, **DataStore**, and **Firebase AI Logic (Gemini)**.

---

## Key Features
- **Multilingual Voice & Chat**: Supports **English**, **Hindi (हिन्दी)**, **Marathi (मराठी)**, and **Marwari (मारवाड़ी)** with automatic language detection and matching replies.
- **Voice Interaction**: Uses Android `SpeechRecognizer` (with explicit `RECORD_AUDIO` permission rationale) and `TextToSpeech` with adjustable speech speed.
- **Keyless Gemini Security**: Calls Gemini (`gemini-3.8-flash`) via **Firebase AI Logic** + **Firebase App Check**. No Gemini API keys are hardcoded or packaged in frontend code.
- **Phone & Offline Hub**: Local clock, saved offline profile info, offline notes/reminders (Room), and safe Android intent shortcuts (Clock Alarms/Timers, Calendar, Dialer, Messages, Camera, Browser, Settings).
- **Android 15 Ready**: Built with edge-to-edge system bars, `WindowInsets.safeDrawing`, adaptive navigation (`NavigationBar` / `NavigationRail`), and Play-compliant `<queries>` manifest declarations.

---

## Project Structure
- `app/src/main/java/com/example/MainActivity.kt` — App Check wiring + edge-to-edge Compose host
- `app/src/main/java/com/example/ai/` — `AppCheckInitializer.kt`, `ArjunAiRepository.kt`, `LanguageSupport.kt`
- `app/src/main/java/com/example/voice/` — `VoiceInputManager.kt`, `TextToSpeechManager.kt`
- `app/src/main/java/com/example/phone/` — `PhoneAssistantManager.kt`
- `app/src/main/java/com/example/data/` — Room database (`ArjunDatabase.kt`), `ArjunDataRepository.kt`, `UserPreferencesRepository.kt`, `NetworkMonitor.kt`
- `app/src/main/java/com/example/ui/` — `ArjunApp.kt`, `ArjunViewModel.kt`, screens (`HomeScreen.kt`, `PhoneActionsScreen.kt`, `SettingsScreen.kt`), animated `ArjunOrb.kt`, and Material 3 theme

---

## Phone-Only Install (No PC / No Android Studio Needed)

If you only have your Android phone and do not see a direct APK download button in Google AI Studio:

1. **Push to GitHub** from Google AI Studio's menu in Chrome on your phone.
2. This repository includes `.github/workflows/build-apk.yml`, which automatically builds `app-debug.apk` in the cloud and publishes it directly under **Releases** (`latest-apk`).
3. On your phone in Chrome, open your GitHub repository → tap **Releases** → tap **`app-debug.apk`** to download it directly (no `.zip` extraction needed).
4. Open the downloaded `app-debug.apk` from Chrome **Downloads** or **Files**, allow **Install unknown apps** if prompted, and tap **Install**.

---

## Building the Debug APK in Android Studio

### 1. Export & Open in Android Studio
1. In **Google AI Studio**, open the project menu and choose **Download as ZIP** (or **Export / Push to GitHub**).
2. Extract the ZIP and open the root folder in **Android Studio** (Meerkat / Ladybug or newer with JDK 11+ / 17+).
3. Ensure `app/google-services.json` is present in the `app/` directory.

### 2. Ensure `debug.keystore` Exists in the Project Root
`app/build.gradle.kts` signs debug builds with `${rootDir}/debug.keystore`.
If `debug.keystore` is not already in the project root after exporting, decode the included `debug.keystore.base64`:
- **macOS / Linux**:
  ```bash
  base64 -d debug.keystore.base64 > debug.keystore
  ```
- **Windows (PowerShell)**:
  ```powershell
  [IO.File]::WriteAllBytes("debug.keystore", [Convert]::FromBase64String((Get-Content -Raw debug.keystore.base64)))
  ```

### 3. Build the Debug APK
- **Via Android Studio**: Go to **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
  The APK will be generated at:
  `app/build/outputs/apk/debug/app-debug.apk`
- **Via Command Line (Gradle)**:
  ```bash
  gradle :app:assembleDebug
  ```

---

## Installing & Running on Your Vivo Android 15 Phone

### Option A: Direct APK Install on Vivo Phone
1. Copy `app/build/outputs/apk/debug/app-debug.apk` to your Vivo phone (via USB file transfer or cloud drive).
2. On your Vivo phone, open **Files**, tap `app-debug.apk`.
3. If prompted, enable **Install unknown apps** for the Files app under **Settings → Apps → Special app access → Install unknown apps**.
4. Tap **Install**, then open **Arjun AI**.

### Option B: Install Directly from Android Studio (USB Debugging)
1. On your Vivo phone: open **Settings → About phone → Software information** and tap **Build number** 7 times to enable **Developer options**.
2. Go to **Settings → System → Developer options** and turn on **USB debugging** (and **Install via USB** if shown on Funtouch OS).
3. Connect your Vivo phone to your computer with a USB cable and tap **Allow** on the RSA debugging prompt.
4. Click **Run ▶** in Android Studio (or run `adb install -r app/build/outputs/apk/debug/app-debug.apk`).

### Notes for Physical Devices (Voice & Firebase App Check)
- **Voice Input**: Ensure **Google** / **Speech Recognition & Synthesis from Google** is installed and enabled so Hindi and English speech recognition and TTS voices work smoothly.
- **Firebase App Check on Physical Phone**: When launching a debug build directly on your phone outside AI Studio, `DebugAppCheckProviderFactory` logs a debug secret in Android Studio **Logcat** (search for `DebugAppCheckProvider`). Register that UUID once under **Firebase Console → App Check → Apps → Manage debug tokens** for project `gen-lang-client-0426398176` so Gemini requests pass App Check attestation on your Vivo phone.
