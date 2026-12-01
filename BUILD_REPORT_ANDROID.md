# BUILD_REPORT_ANDROID.md — Android (Kotlin + Compose)

> Erzeugt aus CI-Lauf 46735205248 (success). Stand: 2026-12-01.

## Build
- Runner: ubuntu-latest, JDK 17, Android SDK 35, Gradle 8.7
- Job `build` (`gradle assembleRelease`): ✓ (57s)

## Test
- Job `test` (`gradle test`, JUnit): ✓ (1m1s)
- Instrumented/Compose-UI: aus blockierender Pipeline entfernt (Emulator hing in CI);
  separat nachziehen (siehe plan-verification-summary.md).

## Package
- Job `package`: ✓ (1m13s)
- Signierung: D6 — ohne Keystore-Secret → unsigned Fallback (echte Signierung via
  `ANDROID_KEYSTORE_*` Secrets später)
- Artefakte: `android-apk/.../app-release-unsigned.apk`,
  `android-packages/.../bundle/release/app-release.aab`

## Artefakt
- Run: https://github.com/jahdaganj00ki-eng/JahCoder/actions/runs/46735205248
- Download: `gh run download 46735205248`
- Installations-/Lauf-Test auf Emulator/Gerät: _pending_ (APK/AAB liegen vor).

## Evidence
- SPEC §5.6, `evidence/screenshots/mobile_02_agent_412.png`