# plan-overview.md — Gesamtplan (ArenaAIAgent Native Apps)

> Verbindliche Grundlage: `SPEC_DUAL_TARGET.md` (die einzige normative Spec),
> `RE_REPORT.md` (Evidence). Stand: 2026-12-01.
> Plan-Modus: nur Planung, keine App-Quelle. Builds ausschließlich in CI.

## 0. Verbindliche Entscheidungen (resolved)

- **D1 – Auth & Scope: „Full parity via WebView login“** (vom Auftraggeber
  bestätigt). WebView2 (Windows) / Custom Tabs + WebView (Android) hosten den
  echten Google-OAuth/Supabase-Login; das Session-Cookie wird mit dem nativen
  HTTP-Client geteilt. **Cloudflare/Turnstile werden NICHT umgangen**
  (SPEC §3.3/§7.7). Vollständige Feature-Parität ist im Scope; M5 (autorisierter
  Login-Mitschnitt) ist **Pflicht** zur Vervollständigung der Schemata.
- **D2 – Android: Kotlin + Jetpack Compose** (siehe §2).
- **D3 – Keine Custom-Request-Signierung** (SPEC §3.1); Auth = Session-Cookie.
- **D4 – UI 1:1** je Plattform (SPEC §5.6); Plattform-Anpassungen ändern die
  Optik nicht (SPEC §6).
- **D5 – Builds nur in CI**; lokal nur statisches Review.
- **D6 – Signierung: „Test signing now, real later“** (bestätigt). CI generiert
  Test-Zertifikat (`winapp cert generate`) + Debug-Keystore → grüne package-Jobs
  mit installierbaren Test-Artefakten; echte Release-Signierung vorbereitet,
  gated auf `secrets:` (R3).
- **D7 – Chat/Agent-Run/-Stream: „Defer zu M5“** (bestätigt). Agent-UI 1:1 +
  Adapter-Interfaces mit `TODO`; nur bekannte Signale (`run-status`-Polling,
  `notifications/events`-SSE); **keine** erfundenen Endpunkte (R6). Run/Stream-
  Abnahme bis M5 gated.

## 1. Verständnis der zu entwickelnden Apps

Zwei native Apps, die die Weboberfläche `https://arena.ai/agent` 1:1 nachbilden:

- **Windows-App** (WinUI 3 / Windows App SDK, .NET, MSIX): UI = Desktop-Browser-Ansicht
  (Vorlage `evidence/screenshots/desktop_02_agent_1440.png`, SPEC §5.6).
- **Android-App** (Kotlin + Jetpack Compose): UI = Mobile-Browser-Ansicht
  (Vorlage `evidence/screenshots/mobile_02_agent_412.png`, SPEC §5.6).

**Funktionsumfang (aus SPEC §4, verbindlich):**
Sidebar-Navigation (New Chat `/agent`, Leaderboard `/leaderboard`, Search
`/history/search`, See more, Upgrade-Karte), History-Liste + Suche, Chat/Agent
(Agent-Selector, Model-Selector, Prompt-Input, SSE-Stream), 4 Suggestion-Chips,
Attachments (Datei-Picker), Auth (Login/Signup via Google OAuth/Supabase),
Cookie-Consent-Banner, Security-Verification (Cloudflare Turnstile, **nicht
umgehen**), Notifications (Inbox/Events/Settings), Bug-Report, i18n
(en/de/fr/es/zh/ja/ar), Fehlerfälle (401→Login, 403→Challenge, 5xx→Toast).

## 2. Zielarchitektur-Entscheidung Android

**Entscheidung: Option A — Kotlin + Jetpack Compose (empfohlen, verbindlich).**

Begründung (evidence-basiert):
- Die beiden Ziel-UIs sind **verschiedene Browser-Ansichten** (Desktop-Layout vs.
  Mobile-Layout, SPEC §5.3/§5.4). Ein .NET-MAUI-Code-Sharing hätte **keinen
  UI-Vorteil**, da die Optik ohnehin 1:1 pro Plattform divergiert (SPEC §6
  „Optik darf sich NICHT ändern“, aber Desktop≠Mobile).
- Compose bietet maximal nativen Charakter, Material 3 zur präzisen Nachbildung
  der Mobile-Ansicht, `ModalNavigationDrawer` für die Mobile-Drawer-Navigation
  (SPEC §5.3/§6), StateFlow/Compose-State für MVVM.
- MAUI (Option B) bleibt als **dokumentierte Alternative** in
  `plan-android-app.md` §2, wird aber nicht gewählt, da kein zwingender
  Code-Sharing-Nutzen besteht und Compose die Spec-Treue besser abbildet.

**Konsequenz:** Kein geteilter UI-Code; geteilt werden nur **Spec, Evidence,
Design-Tokens, API-Contract-Beschreibung** (plattform-neutral, SPEC §1–§3).

## 3. Verhältnis der Apps zur Spec

- `SPEC_DUAL_TARGET.md` ist normativ. Jede View/Endpoint/Token wird 1:1 aus der
  Spec abgeleitet; Abweichungen nur mit Begründung + als offener Punkt.
- Datenmodell (SPEC §1) → C# `record` bzw. Kotlin `data class`.
- API-Contract (SPEC §2) → HTTP-Client-Layer (C# `HttpClient` / Kotlin
  Retrofit+OkHttp). **Keine** Custom-Signatur (SPEC §3.1).
- Auth (SPEC §3) → **autorisierter WebView-/Session-Login** (WebView2 /
  Custom Tabs), Session-Cookie same-origin; Cloudflare/Turnstile **nicht**
  umgehen (SPEC §3.3, §7 Punkt 7).
- UI (SPEC §5) → XAML-Pages / Compose-Screens mit den Tokens (SPEC §5.1) und
  Screenshots als visuelle Referenz.

## 4. Meilensteine & Abfolge

1. **M0 – Repo-Gerüst** (`plan-shared-repo-structure.md`): `windows/`,
   `android/`, `.github/workflows/`, Secrets/Environments, Branch-Strategie.
2. **M1 – Gemeinsame Basis**: Design-Tokens (SPEC §5.1) als
   plattformneutrale Ressourcen (JSON/JSONC), API-Contract-Liste (SPEC §2),
   Datenmodell (SPEC §1) als Referenz.
3. **M2 – Windows-App** (`plan-windows-app.md`): Projekt, API-Layer, Views,
   Theming, Verifikation, CI (Build/Test/Package/MSIX).
4. **M3 – Android-App** (`plan-android-app.md`): Projekt, API-Layer, Compose-
   Screens, Material3, Verifikation, CI (Build/Test/Package/APK/AAB).
5. **M4 – Verifikation & Abnahme** (`plan-verification-summary.md`):
   UI-1:1-Vergleich, Feature-Coverage, Build/Test/Package-Status, Artifacts.
6. **M5 – Schema-Vervollständigung (Pflicht, D1)**: autorisierter
   Login-Mitschnitt (Session des Auftraggebers) zur Erfassung der offenen
   JSON-Schemata/Chat-Payloads/Model-Liste **sowie des Chat/Agent-Run- &
   Streaming-Endpunkts (R6)** (SPEC §7.1–4). Ohne M5 keine vollständige
   Feature-Abnahme (M4) für Chat/Agent.

**Fail-fast-Regel:** Jeder Meilenstein endet mit grünem CI-Lauf + Artefakt,
bevor der nächste beginnt (SPEC §2.5 Fehlerfälle; Build-Logs als Evidence).

## 5. Risiken (evidence-basiert)

- **R1 Auth/Schemata unvollständig** (SPEC §7.1–5): Contract-Felder nur aus
  `.param/.query/.json`-Aufrufen bekannt. → Schema-Adaptersschicht +
  **Pflicht-M5** (autorisierter Mitschnitt) für Full Parity.
- **R2 Cloudflare/Turnstile** (SPEC §3.2, RE_REPORT §5.2): darf nicht umgangen
  werden → WebView-basierter Login ist Pflicht, kein reiner API-Client (D1).
- **R3 Fehlende Secrets** (Zertifikat/Keystore): CI braucht `secrets:`; Fallback
  für Test-Builds = CI-generiertes Self-Signed-Test-Zertifikat (`winapp cert
  generate`) + generierter Debug-Keystore, **signierte Release-Artefakte** erst
  mit echten Secrets. Keine Hardcodierung.
- **R4 UI-1:1**: Abweichungen nur per Screenshot-Vergleich erkennbar → expliziter
  Verifikations-Plan je App.
- **R5 i18n/Dark-Mode**: Locales/Default 24h-Format, Dark-Tokens nur verifizieren,
  falls in `styles_cssvars_parsed.json` vorhanden (SPEC §5.1/§7).
- **R6 Chat/Agent-Run-Lücke (evidence-basiert)**: Das rekonstruierte Contract-
  Set umfasst nur `chat, history, me, notifications, evaluation`; `chat` bietet
  ausschließlich `delete/archive/unarchive/run-status/cost`
  (`grep` `evidence/scripts`, u. a. `28owd9vtpn7fk.js`,
  `1mssuw8ge6zt-.js`). **Kein** Endpunkt für „Chat erstellen / Prompt senden /
  Run starten / Token-Stream“; nur `notifications/events` (SSE) ist konkret.
  → Agent-UI 1:1 baubar, aber Run/Stream-Interaktion ist **M5-abhängig**; es
  werden **keine** Endpunkte erfunden.

## 6. Evidence-Referenzen (Kern)

`SPEC_DUAL_TARGET.md` §1–§7; `RE_REPORT.md` §2–§9;
`evidence/screenshots/{desktop,mobile}_02_*.png`;
`evidence/dom_{desktop,mobile}.json`; `evidence/styles_cssvars_parsed.json`;
`evidence/network_initial.json`; `evidence/scripts/` (88 Dateien).

## 7. Ausführungs-Taskliste (ordered, für den Implementierungs-Agenten)

1. **M0 Repo-Gerüst**: `windows/`, `android/`, `shared/`, `.github/workflows/`
   anlegen; `windows/ArenaAIAgent.Windows` + `android/ArenaAIAgent.Android`
   Projekt-Skelette; `shared/tokens.jsonc` aus SPEC §5.1; Branch `main` schützen.
2. **M1 Basis**: `shared/api-contract.md` (SPEC §2), `shared/data-model.md`
   (SPEC §1); Tokens in `Tokens.xaml` (Windows) + `Tokens.kt` (Android) spiegeln.
3. **M2 Windows**: `ArenaApiClient` (SPEC §2.2/§2.3, Cookie aus WebView2),
   `AuthSessionService` (WebView2, D1), `SseReader`; Views (Shell/Agent/History/
   Leaderboard/Auth/Security) 1:1 (SPEC §5.4); `build.yml` (build→test→package,
   D6 Test-Signing). Agent-Run = `TODO`/M5 (D7).
4. **M3 Android**: Retrofit/OkHttp-Client (SPEC §2), `CookieJar` + Custom-Tab-Login
   (D1), OkHttp-SSE; Compose-Screens 1:1 (SPEC §5.4, Mobile); `build-android.yml`
   (build→test→package, D6 Debug-Keystore). Agent-Run = `TODO`/M5 (D7).
5. **M4 Verifikation**: je View Screenshot-Vergleich (Windows vs. desktop, Android
   vs. mobile); Feature-Checkliste `plan-verification-summary.md` §2; Artifacts
   runterladen/installieren; `BUILD_REPORT.md` + `BUILD_REPORT_ANDROID.md`.
6. **M5 Schema-Vervollständigung (extern, Pflicht)**: autorisierter
   Login-Mitschnitt des Auftraggebers → offene Schemata + Chat/Run/Stream-Endpunkt
   (R6) ergänzen, Adapter-`TODO`s ersetzen, M4-Abnahme Chat/Agent nachziehen.
7. **Später**: echte Release-Signierung via `secrets:` (D6), Dark-Mode-Tokens
   verifizieren (R5), `.kilocode/`-Spiegel nur falls Legacy gefordert.

**Definition of Done:** Schritte 1–5 grün + Artefakte installiert; Schritt 6
erfolgt sobald der Auftraggeber die autorisierte Session liefert (blockiert nur
die Chat/Agent-Vollabnahme, nicht M0–M4-Grundgerüst/UI).