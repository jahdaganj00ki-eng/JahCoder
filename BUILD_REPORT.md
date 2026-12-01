# BUILD_REPORT.md — Windows (WinUI 3 / MSIX)

> Wird in der CI (`.github/workflows/build.yml`) erzeugt. Status: Platzhalter.

## Build
- Runner: windows-latest (x64)
- dotnet: 8.0.x
- Ergebnis: _pending CI_

## Test
- xUnit (ViewModel-Tests): _pending CI_
- WinUI UI-Tests / Screenshot-Vergleich (SPEC §5.6): _pending CI_

## Package
- Signierung: D6 Test-Signing (`winapp cert generate` + `winapp sign`)
- MSIX-Artefakt: _pending CI_

## Artefakt
- `gh run download <run-id>` → `windows-msix`
- Installations-Test (Verifikation, kein Build): _pending_

## Evidence
- SPEC §5.6, `evidence/screenshots/desktop_02_agent_1440.png`