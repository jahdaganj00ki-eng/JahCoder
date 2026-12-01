# plan-windows-app.md — Native Windows-App (WinUI 3 / Windows App SDK, .NET)

> Normativ: `SPEC_DUAL_TARGET.md`. Evidence: `RE_REPORT.md`.
> UI = 1:1 Desktop-Browser-Ansicht (SPEC §5.6). Build/Test/Package nur in CI.

## 1. Projektstruktur (WinUI 3, .NET 8, Windows App SDK 1.5+)

```
windows/ArenaAIAgent.Windows/
  ArenaAIAgent.Windows.csproj
  Package.appxmanifest
  app.manifest
  App.xaml / App.xaml.cs
  MainWindow.xaml / .cs            // NavigationView-Host (Sidebar 240px)
  Views/
    ShellPage.xaml                 // App-Shell (Sidebar + Content)
    AgentPage.xaml                 // /agent (Hero + Chips + Input) [SPEC §5.4]
    HistoryPage.xaml               // /history/search
    LeaderboardPage.xaml           // /leaderboard (403-Challenge-State)
    AuthPage.xaml                  // Login/Signup (WebView2)
    SecurityPage.xaml              // Turnstile (WebView2)
  ViewModels/
    ShellViewModel.cs  AgentViewModel.cs  HistoryViewModel.cs
    LeaderboardViewModel.cs  AuthViewModel.cs  SecurityViewModel.cs
  Models/                        // SPEC §1 (User, Chat, HistoryItem, Notification, Formulare)
  Services/
    Api/ArenaApiClient.cs         // SPEC §2 (HttpClient)
    Api/ContractEndpoints.cs      // SPEC §2.3 (19 Routen)
    Auth/AuthSessionService.cs    // SPEC §3 (WebView2 + Cookie)
    Auth/CookieStore.cs
    Stream/SseReader.cs           // SPEC §6 (text/event-stream)
    Storage/LocalStore.cs         // arena-open-tabs:v1, Banner (SPEC §3.3)
    Telemetry/PostHogService.cs   // SPEC §2.4 (optional)
  Resources/
    Styles/Tokens.xaml            // SPEC §5.1 (Design-Tokens)
    Styles/Controls.xaml          // Buttons, Chips, Cards (SPEC §5.3)
    Fonts/                        // Basel Grotesk, Inter, martina_plantijn (SPEC §5.2)
  Assets/                         // Icons (SPEC §5.2)
tests/ArenaAIAgent.Windows.Tests/ // xUnit + WinUI UI-Tests
.github/workflows/build.yml       // Windows-Pipeline
```

- **csproj (Skizze):** `TargetFramework net8.0-windows10.0.19041.0`,
  `UseWinUI true`, `WindowsPackageType MSIX`, `RuntimeIdentifier x64`,
  `PublishReadyToRun true`, NuGet: `Microsoft.WindowsAppSDK`,
  `Microsoft.Windows.SDK.BuildTools`, `CommunityToolkit.Mvvm` (MVVM),
  `Microsoft.Extensions.Http` (HttpClientFactory), `xUnit` (Tests).
- **Package.appxmanifest (Skizze):** Identity (Name/Publisher aus
  `secrets`/Env, **nicht** hartkodiert), Capabilities: `internetClient`,
  `privateNetworkClientServer`, `documentsLibrary` (nur falls Datei-Picker
  scope es erfordert, SPEC §6), Application EntryPoint `App`, `VisualElements`
  mit Assets.
- **MVVM:** `CommunityToolkit.Mvvm` (`ObservableObject`, `[ObservableProperty]`,
  `[RelayCommand]`); `NavigationView` (Sidebar) als Shell (SPEC §5.3/§6).

## 2. API-Layer-Plan (1:1 aus SPEC §2)

- `ArenaApiClient` mit `IHttpClientFactory`; BaseAddress `https://arena.ai`
  (same-origin `/api/*`, SPEC §2.1). Optionaler Backend-Host
  `https://arena-api-stable.arena-preview.com` nur zur Klassifikation
  (SPEC §4.1) — Requests bleiben same-origin.
- **Header:** `x-arena-web-deployment`/`x-deployment-id` = `dpl_…` (optional,
  SPEC §2.1); RSC-Header `rsc:1`, `next-router-prefetch:1` nur für
  RSC-Prefetch (SPEC §2.6). **Keine** Signatur (SPEC §3.1).
- **Credentials:** Cookie-Container (`CookieContainer`) via WebView2-CookieStore
  (SPEC §3.3).
- **Endpunkte (SPEC §2.2/§2.3) — exakt umsetzen:**
  - `GET /api/me` → `{user}`; 401 → Login/Reload.
  - `POST /api/bug-reports` `{category,description}`;
    `POST /api/bug-reports/desktop` `{description}`.
  - Contract (Basis `/api`): `GET history/unified?cursor&limit`,
    `GET history/search?q&includeArchived`, `PATCH history/:type/:id`,
    `DELETE chat/:id`, `POST chat/:id/archive|unarchive`,
    `GET chat/:id/cost?includeSe…`, `GET chat/:id/run-status`,
    `GET evaluation/:id/cost`, `GET notifications/inbox`,
    `POST notifications/inbox/{seen,read,dismiss,clear}`,
    `GET notifications/events` (**SSE**, SPEC §6),
    `GET/PUT notifications/settings`, `POST me/update-tou-consent`,
    `POST me/api-invite-modal/claim`.
- **Fehler:** 401→AuthFlow, 403+`cf-mitigated:challenge`→SecurityPage
  (SPEC §2.5, §5.2), 5xx→Toast (`--destructive #d44540`, SPEC §5.1).
- **Schema-Adapter:** Da JSON-Schemata anonym unvollständig (SPEC §7.1),
  `ContractEndpoints` mit toleranter (de)serialisierung + `TODO`-Markern für
  offene Felder; Vervollständigung in M5 (autorisierter Mitschnitt).

## 3. UI-Plan (XAML, 1:1 Desktop)

Token-Quelle: SPEC §5.1 (HEX). Fonts: SPEC §5.2. Layout: SPEC §5.3.

| View (SPEC §5.4) | XAML-Page | Leitplanken (Style) |
|---|---|---|
| App-Shell (Skeleton) | `ShellPage` | `Grid` 2 Spalten: Sidebar `240px` fix (`w-[240px]`), Content `*`; Header `h-12` (48px); Sidebar einklappbar auf `3.125rem` (50px) |
| History/Search | `HistoryPage` | Sidebar-Liste, `sidebar-history-skeleton`, `rounded-md` Items |
| Chat/Agent (anonym) | `AgentPage` | Hero (H1 „Experience the frontier“), 4 Chips (`body-sm`, `p-3`, `rounded-md`, hover `surface-tertiary #f4f0eb`), Agent/Model-Buttons, Prompt-Input |
| Cookie-Consent | `ShellPage` Overlay | fixed `610×250`, `surface-primary #fcfaf8`, Buttons „Manage Cookies/Accept Cookies/Close“ |
| Security (Turnstile) | `SecurityPage` | Dialog `448×374`, WebView2 lädt Turnstile (SPEC §5.2/§6) |
| Auth (Login/Signup) | `AuthPage` | „Log in“/„Sign up for free“, WebView2 OAuth (SPEC §3.2) |
| Leaderboard | `LeaderboardPage` | 403-Challenge-State (SPEC §2.5) |
| Error/Toast | Shell | `destructive #d44540` |

- **Theming:** Light/Dark wie die Seite (SPEC §5.1 Tokens; Dark-Werte aus
  `evidence/styles_cssvars_parsed.json` falls vorhanden, sonst Light 1:1).
- **Barrierefreiheit:** `AutomationProperties.Name` je Control (Aria-Labels aus
  `evidence/dom_desktop.json`, z. B. „Toggle Sidebar“, „Open sidebar“).
- **Data-Binding:** `x:Bind` (compiled) an ViewModels; `NavigationView`
  Selection ↔ Route (SPEC §5.5).
- **Animationen:** `transition-colors`, `ease-spring` (Sidebar), `animate-in/out`
  (Dialog) aus `dom_desktop.json` nachbilden (Storyboards).
- **Hover/Focus:** Ring `#268be3` (SPEC §5.1 `interactive-link/ring`).

## 4. UI-Verifikations-Plan (1:1)

1. Build in CI (M2) → Artefakt.
2. **Screenshot-Vergleich** native App vs. `desktop_02_agent_1440.png`:
   - App unter WinUI-Screenshot (CI-fähig via WinUI-UI-Tests / `winui-ui-testing`).
   - Pixel-/Strukturvergleich (z. B. `compare-web-screenshots`-Konvention, REA §2).
   - Toleranz: Layout/Abstände/Farben exakt; nur Font-Rendering-Delta erlaubt.
3. Abweichungen → `Tokens.xaml`/`Controls.xaml` anpassen → neuer Commit → CI.
4. Pro View ein Referenzvergleich (Shell, Agent, History, Auth, Security, Cookie).

## 5. Build-Pipeline (`.github/workflows/build.yml`)

- **Runner:** `windows-latest` (x64).
- **Jobs (fail-fast):** `build` → `test` → `package`.
- **Setup:** `actions/setup-dotnet` (8.0.x), WinApp CLI (`winapp`) + Windows
  App SDK-Tools installieren; `nuget`/ workloads.
- **Build:** `dotnet restore` → `dotnet build -c Release`.
- **Test:** `dotnet test` (xUnit) + WinUI-UI-Tests (`winui-ui-testing`).
- **Package (MSIX via WinApp CLI):**
  - `winapp cert generate` (Test-Zertifikat; Signing-Key via `secrets:`).
  - Appxmanifest finalisieren (Identity/Publisher aus Env/Secret).
  - `winapp sign` → signiertes MSIX.
- **Artifacts:** `actions/upload-artifact` für Release-Build-Output **und**
  signiertes MSIX.
- **Secrets:** Zertifikat/Signierungs-Key **nur** via `secrets:` (nie hartkodiert).
- **Skizze (Auszug):**
```yaml
name: build-windows
on: [push, pull_request]
jobs:
  build:    { runs-on: windows-latest, steps: [checkout, setup-dotnet, dotnet restore, dotnet build -c Release] }
  test:     { needs: build, runs-on: windows-latest, steps: [dotnet test, winui-ui-testing] }
  package:  { needs: test, runs-on: windows-latest, steps: [winapp cert generate (secret), winapp sign, upload-artifact MSIX] }
```

## 6. Fehlerbehebung & Diagnose

- **Lokales Build verboten** → nur statisches Code-Review im Codespace.
- Bei CI-Fehler: Logs via `gh run view --log` analysieren → Code fixen →
  Commit+Push → Workflow neu triggern.
- Diagnose-Tiefe: **windbg-Skill** mit Action-Logs bei Crashes/Hangs.

## 7. Packaging & Verteilung

- MSIX-Artifact via `gh run download` abrufen.
- Installations-Test (Verifikation, **kein** Build): MSIX signiert, installierbar.
- Ergebnis in `BUILD_REPORT.md` (Build/Test/Package-Status, Artefakt-URLs).

## 8. Evidence

SPEC §1–§6; RE_REPORT §2–§9; `evidence/dom_desktop.json`;
`evidence/styles_cssvars_parsed.json`; `evidence/screenshots/desktop_02_agent_1440.png`.