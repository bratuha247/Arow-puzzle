# Build & Test Instructions — ArrowMind: Puzzle Quest

## Prerequisites
- **JDK 17+** (Gradle handles the Android toolchain)
- **Android SDK** with `compileSdk 37` / `minSdk 24` / `targetSdk 37`
- No external API keys or Firebase configuration are required for offline gameplay.

## Building the Debug APK
From the project root directory:

```bash
./gradlew :app:assembleDebug
```

Output APK location:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Installing on a Device or Emulator
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Running Automated Validation Tests
The test suite validates all 1,000 levels (uniqueness, bounds, zero overlap, full forward solvability), collision raycasting, lives regeneration & clock-rollback protection, interstitial frequency capping, shop catalog counts, achievements count, and offline JSON serialization/parsing:

```bash
./gradlew :app:testDebugUnitTest
```

## Regenerating `levels_1000.json`
The pre-validated 1,000-level dataset is stored at `app/src/main/assets/levels_1000.json`. Running `./gradlew :app:testDebugUnitTest` validates the entire dataset deterministically.
