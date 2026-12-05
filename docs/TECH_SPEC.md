# MonsterMath — Technical Specification

## Architecture & Stack

- **Package / Application ID:** `com.pancoast.monstermath` (`compileSdk = 36`, `minSdk = 26`, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0"`).
- **Language & Toolchain:** Kotlin `2.3.20`, AGP `9.0.1`, Java/JVM `17` (`jvmToolchain(17)`), Compose Compiler & `kotlin-serialization` plugins, `buildConfig = false`.
- **UI & Libraries:** Jetpack Compose (`Compose BOM 2026.03.01`), Material 3, Navigation 3 (`navigation3-ui`, `navigation3-runtime`, `lifecycle-viewmodel-navigation3`), plus legacy Android `WindowManager` Views (`LinearLayout`, `TextView`, `Button`) for system overlays.
- **Lifecycle & Core KTX:** `androidx.core:core-ktx:1.18.0`, `activity-compose:1.13.0`, `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` (`2.10.0`).
- **Permissions (`AndroidManifest.xml`):** `SYSTEM_ALERT_WINDOW`, `PACKAGE_USAGE_STATS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` (`specialUse` FGS), `POST_NOTIFICATIONS`, `VIBRATE`.

## Key Modules & Data Flow

- **Entry Activities:**
  - `MainActivity`: Hosts `MainScreen` and pins `"Monster Math"` shortcut when `PIN_TO_HOME = true`.
  - `PottyTimerActivity`: Separate `LAUNCHER` activity (`Theme.Translucent.NoTitleBar`) that invokes `ScreenIntermissionService.startPotty()`, speaks via `SoundSpeechManager`, opens YouTube Kids/YouTube, and calls `finish()`.
  - `IntermissionActivity`: `singleTop`, `showWhenLocked`, `turnScreenOn` Compose host routing `MODE_MATH`, `MODE_FREE_PLAY`, and `MODE_POTTY` to `IntermissionScreen` or `PottyIntermissionScreen`.
- **`service/ScreenIntermissionService.kt`:**
  - Foreground service (`START_STICKY`) with two notification channels (`monster_math_service_channel`, `monster_math_alert_channel`).
  - Runs a 1s coroutine loop (`Dispatchers.Default`) managing Potty countdowns or querying `UsageStatsManager.queryEvents()` (`ACTIVITY_RESUMED`) for `monitoredPackages`, updating `FloatingTimerManager` on the main `Handler`, and firing full-screen `IntermissionActivity` alerts.
  - Exposes companion actions (`ACTION_STOP`, `ACTION_TRIGGER_NOW`, `ACTION_POTTY_START`, `ACTION_POTTY_EXTEND`, `ACTION_POTTY_STOP`).
- **`service/FloatingTimerManager.kt`:**
  - Draggable `WindowManager` overlay (`TYPE_APPLICATION_OVERLAY`, `FLAG_NOT_FOCUSABLE`) showing `⏳`/`🚽` countdowns and Potty `➕1m` / `🧼` controls.
- **`data/PreferencesManager.kt` & `data/QuestionGenerator.kt`:**
  - `SharedPreferences` (`monster_math_prefs`) config/star/timer store and procedural themed math/counting generator (`Subject`, `CharacterTheme`).
- **`ui/monster/` & `ui/sound/`:**
  - `BuddyAvatarView`, `MonsterView`, `SettingsDialog`, and `SoundSpeechManager` (`TextToSpeech`, pitch `1.35f`, rate `0.95f`).

## Build, Test & Deploy Commands

- **Debug Build & Unit Tests:** `./gradlew assembleDebug testDebugUnitTest`
- **Deploy & Pre-Grant Permissions on Theo's Pixel 7a (`35161JEHN05573`):**
  ```bash
  ./gradlew assembleDebug
  adb -s 35161JEHN05573 install -r app/build/outputs/apk/debug/app-debug.apk
  adb -s 35161JEHN05573 shell appops set com.pancoast.monstermath SYSTEM_ALERT_WINDOW allow
  adb -s 35161JEHN05573 shell appops set com.pancoast.monstermath GET_USAGE_STATS allow
  adb -s 35161JEHN05573 shell am start -n com.pancoast.monstermath/.MainActivity --ez PIN_TO_HOME true
  ```

## Known Constraints

- **Empty Test Suites:** JUnit, `kotlinx-coroutines-test`, and Compose UI test dependencies are configured in `app/build.gradle.kts`, but no test files currently exist in `app/src/test` or `app/src/androidTest`.
- **Special Permission Dependency:** Foreground app detection and floating overlay pills fail silently without `GET_USAGE_STATS` and `SYSTEM_ALERT_WINDOW` grants.
- **Hardcoded Package Allowlist:** `PreferencesManager.monitoredPackages` is fixed in code to 4 video app package IDs.
- **Background Service Lifecycle:** Relies on Android `specialUse` foreground service survival against OEM battery optimization.
