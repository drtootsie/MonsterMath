# AI-DLC Units: Triage and ship uncommitted FloatingTimerManager and ScreenIntermissionService changes

> Human approval required before running Construction bolts.

| Unit ID | Title | Mode | Target Files | Verification Command | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `U1` | Triage and ship uncommitted FloatingTimerManager and ScreenI | `A` | `FloatingTimerManager.kt`, `ScreenIntermissionService.kt`, `PreferencesManager.kt`, `QuestionGenerator.kt`, `Question.kt`, `IntermissionScreen.kt`, `SettingsDialog.kt`, `QuestionGeneratorTest.kt` | `./gradlew testDebugUnitTest --no-daemon` | `DONE` |

## Acceptance Criteria
- **U1**: Implementation passes `./gradlew testDebugUnitTest --no-daemon` on branch `aidlc/triage-and-ship-uncommitted-floatingtime-U1` with no unintended file modifications.
