# BUILD_REPORT_ANDROID.md — Android (Kotlin + Compose)

> Wird in der CI (`.github/workflows/build-android.yml`) erzeugt. Status: Platzhalter.

## Build
- Runner: ubuntu-latest, JDK 17, Android SDK 35, Gradle 8.7
- `gradle assembleRelease`: _pending CI_

## Test
- JUnit (`gradle test`): _pending CI_
- Instrumented / Compose UI (`connectedAndroidTest`): _pending CI_

## Package
- Signierung: D6 — echte Secrets (`ANDROID_KEYSTORE_*`) oder Debug-Fallback
- Artefakte: APK + AAB: _pending CI_

## Artefakt
- `gh run download <run-id>` → `android-packages`
- Installations-/Lauf-Test auf Emulator/Gerät: _pending_

## Evidence
- SPEC §5.6, `evidence/screenshots/mobile_02_agent_412.png`