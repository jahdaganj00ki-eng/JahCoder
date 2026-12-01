# BUILD_REPORT.md — Windows (WinUI 3 / MSIX)

> Erzeugt aus CI-Lauf 46735205244 (success). Stand: 2026-12-01.

## Build
- Runner: windows-latest (x64), dotnet 8.0.x (global.json pin)
- Job `build`: ✓ (49s)
- Ergebnis: `ArenaAIAgent.Windows.dll` + AppPackages

## Test
- Job `test`: ✓ (42s)
- xUnit (ViewModel-Tests): grün
- Artefakt: `windows-test-results/.../windows-tests.trx`

## Package
- Job `package`: ✓ (1m4s)
- Signierung: D6 Test-Signing (Self-Signed-Cert + signtool)
- Artefakt: `windows-msix/.../ArenaAIAgent.Windows_0.1.0.0_x64.msix`
  (inkl. `Dependencies/Microsoft.WindowsAppRuntime.1.5.msix`)

## Artefakt
- Run: https://github.com/jahdaganj00ki-eng/JahCoder/actions/runs/46735205244
- Download: `gh run download 46735205244`
- Installations-Test (Verifikation): signiertes MSIX liegt vor.

## Evidence
- SPEC §5.6, `evidence/screenshots/desktop_02_agent_1440.png`