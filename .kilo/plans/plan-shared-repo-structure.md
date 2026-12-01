# plan-shared-repo-structure.md — Gemeinsame Repo-Struktur

> Normativ: `SPEC_DUAL_TARGET.md`. Evidence: `RE_REPORT.md`.
> Repo: `jahdaganj00ki-eng/ArenaAIAgent` (Workspace `/workspaces/JahCoder`).

## 1. Verteilung der App-Projekte

```
/  (Repo-Root)
  windows/                 # WinUI-3-App (plan-windows-app.md)
    ArenaAIAgent.Windows/
    ArenaAIAgent.Windows.Tests/
  android/                 # Kotlin+Compose-App (plan-android-app.md)
    ArenaAIAgent.Android/
  shared/                  # plattformneutrale, generierte Basis (M1)
    tokens.jsonc           # SPEC §5.1 (HSL+HEX) als Single Source
    api-contract.md        # SPEC §2 (Endpunktliste, generiert referenziert)
    data-model.md          # SPEC §1
  docs/                    # SPEC/RE (bleiben Root: SPEC_DUAL_TARGET.md, RE_REPORT.md)
  evidence/                # Screenshots, DOM, Styles, Scripts (aus Prompt 1)
  tools/                   # CDP-Tools (aus Prompt 1)
  .github/workflows/       # build.yml (Windows), build-android.yml (Android)
  .kilo/                   # kanonische Kilo-Config (skills, plans)
  kilo.json                # MCP-Registrierung (REA)
```

- **App-Module getrennt** (`windows/`, `android/`), da unterschiedliche
  Toolchains/Runner (SPEC §6).
- **`shared/`** enthält nur **abgeleitete, plattformneutrale** Artefakte
  (Tokens/Contract/Model) — keine App-Quelle.

## 2. Gemeinsame Dateien

- `SPEC_DUAL_TARGET.md`, `RE_REPORT.md` (Root, normativ/evidenz).
- `evidence/screenshots/{desktop,mobile}_02_*.png` (visuelle Referenz, SPEC §5.6).
- `evidence/dom_{desktop,mobile}.json`, `evidence/styles_cssvars_parsed.json`
  (Style-Werte, SPEC §5.1).
- `evidence/network_initial.json`, `evidence/scripts/` (API/JS-Evidence).
- `shared/tokens.jsonc` als **Single Source** der Design-Tokens; Windows
  (`Tokens.xaml`) und Android (`Tokens.kt`) werden daraus abgeleitet.

## 3. MCP-/Skills-Konfiguration im Repo

**Abweichung (evidence-basiert, RE_REPORT §1):** Die Task-Beschreibung nennt
`.kilocode/mcp.json` + `.kilocode/skills/`. Die installierte Kilo-Version nutzt
**`.kilo/` + `kilo.json` + `mcp`-Key** (kanonisch); `.kilocode/` ist nur
Legacy-Fallback (Kilo liest beides, `.kilo/` gewinnt).

- **MCP (kanonisch):** `kilo.json` (Root) mit `mcp.rea`
  (`command: ["npx","-y","rea-agents","mcp"]`, Env `REA_BROWSER_*`). Bereits
  vorhanden (Prompt 1).
- **Skills (kanonisch):** `.kilo/skills/{reverse-engineer-anything,
  js-reverse-ops, jshook-reverse}` (je `SKILL.md`). Bereits vorhanden.
- **Legacy-Spiegel (optional, falls Task `.kilocode/` fordert):** zusätzlich
  `.kilocode/mcp.json` (`mcpServers.rea`) + `.kilocode/skills/` kopieren — nur
  als Kompatibilitätsspiegel, nicht als Quelle der Wahrheit.
- **Relevanz für beide Pläne:** REA/JS-Skills werden für **UI-Verifikation**
  (Screenshot-Vergleich via `compare-web-screenshots`-Konvention) und für
  Schema-Nachschärfung (M5) genutzt.

## 4. GitHub Actions-Organisation

- **Workflows (verpflichtend):**
  - `.github/workflows/build.yml` — Windows (winui, MSIX). Details:
    `plan-windows-app.md` §5.
  - `.github/workflows/build-android.yml` — Android (Gradle, APK/AAB). Details:
    `plan-android-app.md` §7.
- **Secrets (nie hartkodieren):**
  - Windows: `WINDOWS_SIGNING_CERT` (Base64/„winapp cert“), `WINDOWS_SIGNING_KEY`.
  - Android: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`,
    `ANDROID_KEY_PASSWORD`, `ANDROID_KEY_ALIAS`.
- **Environments (required):** `windows-release`, `android-release` (mit
  Required Reviewers; schützen Signing-Secrets).
- **Artifacts:** Windows → Release-Build + signiertes MSIX; Android → APK + AAB.
- **fail-fast:** `build`→`test`→`package`; Package nur bei grünem Test.

## 5. Commit-/Branch-Strategie

- **Default-Branch:** `main` (geschützt).
- **Feature-Branches:** `feat/windows-<topic>`, `feat/android-<topic>`,
  `chore/ci-<topic>`; PRs nach `main` mit grünem CI.
- **Commit-Style:** Conventional Commits (`feat:`, `fix:`, `ci:`, `chore:`).
- **Snapshots/Secrets:** keine Secrets im Repo; `.env*`/Keystore via Secrets.
- **Evidence-Pflege:** neue Evidence unter `evidence/` mit Manifest; Plan-Updates
  in `.kilo/plans/` bei Schema-/UI-Änderungen.

## 6. Evidence

SPEC §5.1/§5.6/§6; RE_REPORT §1/§11; `kilo.json`; `.kilo/skills/`;
`evidence/`; `plan-windows-app.md` §5; `plan-android-app.md` §7.