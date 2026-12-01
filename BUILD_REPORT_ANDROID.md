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
- Job `package`: ✓
- Signierung: D10 — **immer signiert** (Keystore aus `ANDROID_KEYSTORE_*`-Secrets,
  sonst `keytool`-Debug-Fallback) → `app-release.apk` (signiert, installierbar).
- Artefakte: `app-release.apk` + `app-release.aab`.

## Release (D9)
- Prerelease `ci-<run_id>`: `app-release.apk` + `app-release.aab`.
- Run: https://github.com/jahdaganj00ki-eng/JahCoder/actions/runs/46745367125
- Hinweis: Fallback-Keystore pro Lauf neu → für Updates stabilen Keystore als Secret.

## Evidence
- SPEC §5.6, `evidence/screenshots/mobile_02_agent_412.png`