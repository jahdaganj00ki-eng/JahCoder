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
- Job `package`: ✓
- Portable `.exe`: `dotnet publish` **self-contained** (`SelfContained=true` +
  `WindowsAppSDKSelfContained=true`) → läuft **ohne** zusätzliche Abhängigkeiten
  (D11). Verifiziert: `Microsoft.WindowsAppRuntime*.dll`, `Microsoft.UI.Xaml*.dll`,
  .NET-Runtime im Ordner.
- Installer: Inno Setup → `ArenaAIAgent-Setup.exe` (signiert, D6 Test-Signing).
- Artefakte: `windows-setup` (Setup.exe), `windows-portable` (exe+DLLs), `windows-msix`.

## Release (D9)
- Prerelease `ci-<run_id>`: `ArenaAIAgent-Setup.exe` + `ArenaAIAgent-Windows-x64.zip`.
- Run: https://github.com/jahdaganj00ki-eng/JahCoder/actions/runs/46745366995

## Evidence
- SPEC §5.6, `evidence/screenshots/desktop_02_agent_1440.png`