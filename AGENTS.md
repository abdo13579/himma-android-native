# AGENTS.md — هِمّة | Himma (Native Android)

Guidance for AI coding agents working in this repository.

---

## 1. Critical Workflow Rules

- **Git Policy (STRICT):** Do **NOT** run `git commit` or `git push` before explicit user permission/order. Creating or modifying files is fine; staging/committing/pushing must wait for the user's explicit instruction.
- **Language with User:** Speak with the user in **Arabic** when reporting progress, asking questions, or explaining what to test.
- **Verification Before Reporting:** Always run unit tests (`./gradlew testDebugUnitTest` or both flavors `./gradlew testGithubDebugUnitTest testStoreDebugUnitTest`) and build/install checks after edits before reporting completion.
- **Uploaded Release Artifacts Policy:** Do **NOT** upload debug APKs to GitHub Releases. Always generate and upload the **`github` production release APK** (`./gradlew assembleGithubRelease`) for GitHub Releases, and the **`store` production release AAB** (`./gradlew bundleStoreRelease`) for Google Play Store.

---

## 2. Project Overview & Open-Source Principles

- **App Name:** هِمّة | Himma (`com.himma.fitness`, namespace `com.himma.app`)
- **Current Version:** `v1.5.2` (versionCode 14)
- **Distribution Channels & Product Flavors (`distribution` dimension):**
  Both flavors share `applicationId = "com.himma.fitness"` and identical core features/data schema:
  - **`github` flavor** ([GitHub Releases](https://github.com/abdo13579/himma-android-native/releases)): Standalone APK distribution with `BuildConfig.SUPPORTS_IN_APP_UPDATES = true` and `REQUEST_INSTALL_PACKAGES` declared in `app/src/github/AndroidManifest.xml` for in-app release checks and APK installation.
  - **`store` flavor** ([Google Play Store](https://play.google.com/store/apps/details?id=com.himma.fitness)): Play Store distribution with `BuildConfig.SUPPORTS_IN_APP_UPDATES = false` and `app/src/store/AndroidManifest.xml` omitting `REQUEST_INSTALL_PACKAGES` to comply with Play's Device & Network Abuse policy; updates are managed by Google Play.
- **License:** **PolyForm Noncommercial License 1.0.0** — free for personal, educational, and non-commercial use.
- **Model:** **100% Free & Open Source (FOSS)** — no paywalls, no Pro tiers, no Google Play Billing, no ads, no analytics/telemetry, and no cloud servers or mandatory sign-in.
- **Scope:** Native Android mobile application (Jetpack Compose, Kotlin).
- **Offline-First & Privacy:** All core user data (workouts, routines, exercises, analytics) lives locally on-device using Room (SQLite) and Jetpack DataStore Preferences and works completely offline. Zero third-party analytics, ads, or tracking. Local backup/restore via Android's Storage Access Framework (SAF).

---

## 3. Tech Stack & Dependencies

- **Language & UI:** Kotlin `2.1.20`, Jetpack Compose (BOM `2025.05.00`), Material Design 3 (`material3`, `material-icons-core` + local `HimmaIcons.kt` subset)
- **Build System:** Gradle `8.11.1` (Kotlin DSL + `./gradlew`), Android Gradle Plugin (AGP) `8.10.1`, KSP `2.1.20-2.0.1`
- **Release Optimization:** R8 code shrinking/obfuscation (`isMinifyEnabled = true`) + resource shrinking (`isShrinkResources = true`) with explicit rules in `app/proguard-rules.pro`
- **SDK Targets:** `minSdk = 26` (Android 8.0 Oreo), `compileSdk = 36`, `targetSdk = 36` (Android 16), Java/Kotlin JVM target `17`
- **Architecture & DI:** Clean Architecture + MVVM + Hilt (`2.56.2`) + Navigation Compose (`2.8.5`)
- **Persistence:** Room (`2.7.1`, `DATABASE_VERSION = 13`, schema exported to `app/schemas/`) + DataStore Preferences (`1.1.1`)
- **Background Tasks & Services:** AndroidX WorkManager (`2.10.0`) + Hilt Work (`1.2.0`), `ForegroundService` (`RestTimerForegroundService`)
- **Media & Serialization:** Coil Compose (`2.7.0`) for local 2-frame WebP demo assets, Kotlinx Serialization JSON (`1.7.3`)
- **Localization & Splash:** `AppCompatActivity` (`androidx.appcompat:1.7.0`), `AppCompatDelegate.setApplicationLocales()`, `androidx.core:core-splashscreen:1.0.1`
- **CI & Testing:** JUnit 4 + Kotlinx Coroutines Test + Mockito (`libs.mockito.core`), Room `MigrationTestHelper` in `app/src/androidTest/`, and GitHub Actions CI (`.github/workflows/ci.yml`)

---

## 4. Architecture & Package Layout

Base package: `app/src/main/java/com/himma/app/`

### `core/` — Cross-cutting concerns & infrastructure
- `core/theme/`:
  - `Color.kt`: AMOLED Dark-First emerald palette (`#22C55E` / `#16A34A` on `#000000` / `#111816`), Dark, Light, System, and Frost (`#38BDF8` / `#2DD4BF` on `#060B12`).
  - `Shape.kt`: Custom Material 3 shapes (capsules, pills, rounded container cards).
  - `Type.kt`: Bundled typography (`IBM Plex Sans Arabic` and Latin-subset variable `Inter` in `res/font/`).
  - `Theme.kt`: `HimmaTheme` enforcing RTL/LTR layout direction and dynamic/color palette switching.
  - `HimmaIcons.kt`: Lightweight local `ImageVector` definitions for the 40 extended Material icons used by Himma (eliminating `material-icons-extended`).
- `core/ui/`:
  - `ExercisePickerBottomSheet.kt`: Unified single/multi-select exercise picker bottom sheet shared across Routine Editor, Active Workout, and Analytics.
- `core/database/`:
  - `HimmaDatabase.kt`: Room database (`DATABASE_VERSION = 13`) with an explicit, non-destructive `MIGRATIONS` array (`MIGRATION_1_2` through `MIGRATION_12_13`), verified by `HimmaDatabaseMigrationTest` in `app/src/androidTest/`.
  - `entity/`: `UserProfileEntity`, `ExerciseEntity`, `RoutineEntity`, `RoutineExerciseEntity`, `WeeklyScheduleEntity`, `WorkoutEntity`, `WorkoutSetEntity`, `PersonalRecordEntity`, `BodyWeightEntity`, `AiChatMessageEntity`, `AiConversationEntity`.
  - `dao/`: `UserProfileDao`, `ExerciseDao`, `RoutineDao`, `WeeklyScheduleDao`, `WorkoutDao`, `AnalyticsDao`, `AiChatDao`.
  - Repositories: `UserProfileRepository`, `ExerciseRepository`, `RoutineRepository`, `WeeklyScheduleRepository`, `WorkoutRepository`, `AnalyticsRepository`, `ExerciseSeedLoader`.
- `core/ai/` — Optional BYOK AI Fitness Coach:
  - `AiApiClient.kt`: Direct client for Gemini, OpenAI, and Custom OpenAI-compatible endpoints (user brings their own API key).
  - `AiCryptoStorage.kt`: Android Keystore-backed encrypted local storage for the user's API key.
  - `AiChatRepository.kt`: Local Room persistence for AI conversations and messages.
  - `AiWorkoutToolExecutor.kt`: Granular permission-gated tool execution (`read`, `create`, `edit`, `delete` with explicit confirmation for destructive actions).
- `core/datastore/`:
  - `UserPreferences.kt`, `UserPreferencesRepository.kt`: Stores app language, weight units, default rest interval, theme mode, animation toggle (`animationsEnabled`), week start day (`weekStartDay`), seed catalog version (`seedCatalogVersion`), auto-backup settings, AI provider/model/permissions, and updater check toggle.
- `core/backup/`:
  - `BackupRepository.kt`, `BackupSerializer.kt`: SAF-driven JSON export/import with **Smart Merge** and **Replace All** strategies.
  - `CsvWorkoutExporter.kt`: UTF-8 with BOM CSV export for Excel / Google Sheets compatibility.
  - `AutoBackupScheduler.kt`, `AutoBackupWorker.kt`: Periodic 24h snapshot backups via WorkManager.
- `core/updater/`:
  - Flavor-isolated in-app GitHub release updater (`AppUpdateRepository`, `UpdateInstaller`, `SemVerHelper`), gated by `BuildConfig.SUPPORTS_IN_APP_UPDATES` (real implementations `GitHubAppUpdateRepository` / `GitHubUpdateInstaller` in `app/src/github/`; no-op implementations `StoreAppUpdateRepository` / `StoreUpdateInstaller` in `app/src/store/`).
- **Manifest & Flavor Source Sets (`app/src/main/`, `app/src/github/`, `app/src/store/`):**
  - `app/src/main/AndroidManifest.xml` declares `INTERNET` (used strictly for opt-in, user-initiated BYOK AI Coach requests and `github` flavor update checks), `FOREGROUND_SERVICE`, `POST_NOTIFICATIONS`, and `VIBRATE`.
  - `app/src/github/AndroidManifest.xml` additionally declares `REQUEST_INSTALL_PACKAGES` and `FileProvider` for standalone APK updates; `app/src/store/AndroidManifest.xml` omits them for Google Play policy compliance.
  - UI & startup gating via `BuildConfig.SUPPORTS_IN_APP_UPDATES` in `SettingsScreen` and `TodayViewModel`.
- `core/locale/`:
  - `LocaleHelper.kt`: Idempotent in-app language switching between Arabic (RTL) and English (LTR).
- `core/di/`:
  - Hilt modules: `DatabaseModule`, `DataStoreModule`, `BackupModule`, `ServiceModule`, `UpdaterModule`.

### `service/` — Background Services
- `RestTimerForegroundService.kt`: Persistent foreground rest timer with Live Lock Screen countdown, notification quick actions (`-15s`, `+15s`, `Skip`), and Doze-mode resilient audio/vibration cues.
- `RestTimerController.kt`: Flow-based controller interfacing between active UI and service.

### `domain/` — Pure Kotlin Business Models & Logic
- `domain/model/`:
  - `Exercise.kt`: Exercise model and `ExerciseType` (`REPS`, `TIME`).
  - `WeightUnit.kt`: `WeightUnit` (`KG`, `LBS`) conversion math and `WeightUnitMode` (`WEIGHT`, `STACK_PLATES`).
  - `Workout.kt`: Workout session, `WorkoutSet`, `SetType` (`NORMAL`, `WARMUP`, `DROP_SET`, `FAILURE`), Brzycki 1RM formula.
  - `Routine.kt`: Workout routine and target configuration models.
  - `Analytics.kt`: Progression metrics, volume distribution, 1RM progression data points.
  - `UserProfile.kt`, `ThemeMode.kt`, `AppLanguage.kt`, `BackupModels.kt`, `AiModels.kt`.
- `domain/text/`:
  - `ArabicTextNormalizer.kt`: Diacritic (tashkeel) stripping and normalization for Alef, Yaa, Taa-Marbuta.

### `features/` — UI & ViewModels (MVVM)
- `shell/`: `HimmaAppShell`, `HimmaFloatingNavigationBar`, `HimmaDestination`, `TodayViewModel`, `TodayScreen`, `WeeklyScheduleSection`, `DaySchedulePickerSheet`, `PageContentEntrance` (two-stage choreographed motion).
- `ai/`: `AiAssistantScreen`, `AiAssistantViewModel`.
- `exercises/`: `ExerciseLibraryScreen`, `ExerciseLibraryViewModel`, `ExerciseDetailScreen`, `ExerciseDetailViewModel`, `CustomExerciseScreen`, `CustomExerciseViewModel`, `ExerciseUiLabels`.
- `routines/`: `RoutinesScreen`, `RoutinesViewModel`, `RoutineEditorScreen`, `RoutineHeaderFields`, `RoutineExerciseEditorCard`, `RoutineEditorViewModel`.
- `workout/`: `ActiveWorkoutScreen`, `WorkoutExerciseCard`, `WorkoutSetRow`, `RestTimerFloatingBar`, `ActiveWorkoutViewModel`, `WorkoutLauncherViewModel`.
- `analytics/`: `AnalyticsScreen`, `AnalyticsHistoryTab`, `AnalyticsPrLedgerTab`, `AnalyticsProgressionTab`, `AnalyticsBodyWeightTab`, `WorkoutDetailSheet`, `AnalyticsViewModel`, `AnalyticsCharts`.
- `settings/`: `SettingsScreen`, `SettingsCards`, `SettingsDialogs`, `AiSettingsCard`, `SettingsViewModel`.
- `onboarding/`: `OnboardingScreen`, `OnboardingViewModel`.

---

## 5. Domain Invariants & Development Guidelines

1. **Database Migrations (STRICT):**
   - Never use destructive schema updates or drop tables.
   - Any schema modification requires:
     1. Updating the corresponding entity.
     2. Bumping `HimmaDatabase.DATABASE_VERSION`.
     3. Writing a strict Room `Migration(N, N+1)` in `HimmaDatabase.kt`.
     4. Registering the migration in the `MIGRATIONS` array.
     5. Exporting updated schemas via KSP to `app/schemas/`.

2. **Weight & Time Storage Standards:**
   - **Weight Canonicalization:** All weight values must be stored canonically in **kg** in the SQLite database (`weight_kg`) and converted to user preference (`kg` / `lbs`) only at UI and export/import boundaries using `WeightUnit.toDisplayWeight()` / `WeightUnit.toStorageKg()`.
   - **Stack Plates Mode:** Exercises set to `WeightUnitMode.STACK_PLATES` record plate counts directly instead of kg/lbs.
   - **Duration Canonicalization:** All durations must be stored canonically in integer **seconds** (`duration_seconds`, `target_duration_seconds`).

3. **Arabic Text Search:**
   - Always normalize Arabic search queries and target names with `ArabicTextNormalizer.normalize()` to handle diacritics and letter variations (أ, إ, آ -> ا; ى -> ي; ة -> ه).

4. **Offline-First & Zero-Telemetry:**
   - Do NOT add third-party analytics, crash trackers, ads, or hidden background telemetry.
   - All core workout, routine, exercise, and analytics features must continue to work 100% offline. Any optional features or user-initiated actions that require network access (such as the BYOK AI Coach or `github` flavor release checks) must remain opt-in/explicitly triggered and must never degrade offline functionality.
   - In-app GitHub release checks (`GitHubAppUpdateRepository`) remain strictly isolated to the `github` flavor (`BuildConfig.SUPPORTS_IN_APP_UPDATES == true`); the `store` flavor compiles with `StoreAppUpdateRepository` and declares no `REQUEST_INSTALL_PACKAGES` permission.

5. **Gym Ergonomics & Accessibility:**
   - Interactive elements must maintain a touch target of $\ge 48\text{ dp}$.
   - Quick-increment chips were removed from `ActiveWorkoutScreen` UI per user preference in favor of cleaner set rows; `ActiveWorkoutViewModel` retains programmatic increment helpers tested in unit tests.
   - Local DB reads/writes must complete asynchronously via Coroutines/Flow in $< 10\text{ ms}$.

6. **Bilingual String Parity:**
   - Maintain 100% parity between Arabic strings (`res/values-ar/strings.xml`) and English fallback strings (`res/values/strings.xml`).

7. **Motion & Low-End Device Support:**
   - UI animations are controlled by `UserPreferences.animationsEnabled` (`true` by default, toggleable in Settings for instant response on budget devices) and exposed via `LocalAnimationsEnabled`.
   - Any new animated transitions should observe `LocalAnimationsEnabled.current` to ensure zero overhead when disabled.

---

## 6. Build, Test & Device Commands

Always export the environment variables before running Gradle commands from the terminal:

```zsh
export JAVA_HOME="$HOME/Library/Java/JavaVirtualMachines/jdk-17.0.21+9/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
```

Common commands:
- **Run Unit Tests:**
  ```zsh
  ./gradlew testDebugUnitTest
  # testDebugUnitTest aliases testGithubDebugUnitTest; run both flavors explicitly:
  ./gradlew testGithubDebugUnitTest testStoreDebugUnitTest
  ```
- **Build GitHub Production Release APK:**
  ```zsh
  ./gradlew assembleGithubRelease
  # Output: app/build/outputs/apk/github/release/app-github-release.apk
  ```
- **Build Google Play Production Release Bundle (AAB):**
  ```zsh
  ./gradlew bundleStoreRelease
  # Output: app/build/outputs/bundle/storeRelease/app-store-release.aab
  ```
- **Install Debug APK on Device:**
  ```zsh
  ./gradlew installGithubDebug
  # or ./gradlew installStoreDebug
  ```
- **Launch App via ADB:**
  ```zsh
  adb shell am start -n com.himma.fitness/com.himma.app.MainActivity
  ```
- **List Connected Devices:**
  ```zsh
  adb devices -l
  ```
