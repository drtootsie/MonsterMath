# MonsterMath — Product Requirements Document (PRD)

## Purpose & Target User

- **Purpose:** Gamified preschool math trainer and screen-time guard that interrupts passive video playback with quick, character-themed math breaks and includes a standalone Potty Timer launcher.
- **Target User:** Theo (age ~4, preschool/pre-K), with parent configuration protected behind a parent gate dialog in `MainScreen`.
- **Experience Goal:** Turn passive YouTube Kids / Netflix screen time into short, rewarding micro-learning moments while reinforcing potty routines with visual countdowns.

## Core Capabilities

### 1. YouTube Kids / Streaming Screen Guard (`ScreenIntermissionService`)
- Polls foreground `UsageEvents` every second against `monitoredPackages` (`com.google.android.apps.youtube.kids`, `com.google.android.youtube`, `com.netflix.ninja`, `com.netflix.mediaclient`).
- Accumulates active watch seconds and launches full-screen `IntermissionActivity` (`MODE_MATH`) at `intervalMinutes` (default `3`) via a high-priority full-screen intent notification and `startActivity`.

### 2. Floating Countdown Overlay (`FloatingTimerManager`)
- Displays a draggable `TYPE_APPLICATION_OVERLAY` pill (`⏳ mm:ss`) over video playback when `isFloatingPillEnabled` is true.
- Hides automatically when the child exits monitored video apps.

### 3. Standalone Potty Timer Launcher (`PottyTimerActivity`)
- Separate launcher entry (`"Potty Timer"`, translucent theme) that starts a `5`-minute timer (`pottyDefaultMinutes`), speaks `"Five minute potty timer started! Happy potty time, Theo!"`, and opens YouTube Kids/YouTube.
- Renders an interactive overlay pill (`🚽 mm:ss`) and foreground notification actions with `➕1m` extend and `🧼` done controls, triggering `MODE_POTTY` hand-washing check at `0:00`.

### 4. Adaptive Preschool Math & Themes (`QuestionGenerator`, `CharacterTheme`)
- Supports 5 character themes (`DOG_MAN`, `NUMBERBLOCKS`, `ALPHABLOCKS`, `COLORBLOCKS`, `MONSTER`) with themed emoji visual aids and `SoundSpeechManager` TTS narration.
- Generates Addition, Subtraction, Counting/Phonics (`maxLimit` 5 or 10), and fallback doubles questions.

### 5. Star Rewards & Parent Controls (`PreferencesManager`, `SettingsDialog`)
- Tracks daily (`getStarsToday()`) and cumulative (`totalStars`) stars and supports `MODE_FREE_PLAY` practice.
- Exposes parent toggles for break interval (`2/3/5/10` min), difficulty (`maxLimit`), subjects, floating pill, and system permission checks.

## Non-Goals & Guardrails

- **Child Device Fleet Isolation:** Strictly targets Theo's Pixel 7a (`lynx`, serial `35161JEHN05573`); NEVER deploy to Paul's Pixel 10 Pro (`57261FDCH003E7`).
- **Back-Button Lockout:** `IntermissionActivity` blocks back navigation during `MODE_MATH` and `MODE_POTTY` so the child completes the prompt (`MODE_FREE_PLAY` permits back exit).
- **Offline & Ad-Free:** Zero network permissions, zero ads, and zero cloud dependencies; all preferences and star counts stay local.
- **No Unattended Bypass:** Parent settings remain gated behind a parent prompt in `MainScreen` (`showParentGate`).
- **Preschool Scope:** `QuestionGenerator` caps multiplication to simple doubles for 4-year-old readiness even when enabled.

## Success Metrics

- **Special Permission Grant:** `SYSTEM_ALERT_WINDOW` and `GET_USAGE_STATS` are pre-granted via `appops` on `35161JEHN05573` so foreground tracking and overlays work immediately.
- **Intermission Reliability:** Watching a monitored package for `intervalMinutes` reliably triggers `IntermissionActivity` (`MODE_MATH`) and increments star counts upon completion.
- **Potty Timer Flow:** Tapping `"Potty Timer"` starts the countdown, surfaces `+1m`/`Done` controls on both the overlay pill and notification, and launches `MODE_POTTY` at `0:00`.
- **Launcher Pinning:** Both `"Monster Math"` and `"Potty Timer"` support `PIN_TO_HOME` shortcut creation on Theo's home screen.
- **Audio Encouragement:** `SoundSpeechManager` speaks math prompts and potty cues cleanly without blocking UI interaction.
