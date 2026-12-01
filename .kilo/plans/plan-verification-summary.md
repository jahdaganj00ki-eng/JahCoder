# plan-verification-summary.md — Verifikations- & Abnahmeplan

> Normativ: `SPEC_DUAL_TARGET.md`. Evidence: `RE_REPORT.md`.
> Verbindliche Abnahme: beide Apps erfüllen die Spec 1:1; UI exakt zur jeweiligen Browser-Ansicht.

## 1. UI-Exaktheit (verbindlich)

- **Windows = 1:1 Desktop-Browser-Ansicht.** Visuelle Vorlage:
  `evidence/screenshots/desktop_02_agent_1440.png` + `evidence/dom_desktop.json`
  + Tokens `evidence/styles_cssvars_parsed.json` (SPEC §5.6).
- **Android = 1:1 Mobile-Browser-Ansicht.** Vorlage:
  `evidence/screenshots/mobile_02_agent_412.png` + `evidence/dom_mobile.json`
  (SPEC §5.6).
- **Prüfung:** Pro View Screenshot-Vergleich (native App vs. Browser-Vorlage).
  Toleranz: Layout/Abstände/Farben/Typografie exakt; nur Font-Rendering-Delta.
- **Nachweis:** Vergleichs-Report je View (Shell, Agent, History, Auth, Security,
  Cookie, Leaderboard) als Evidence.

## 2. Feature-Abdeckung (gegen SPEC §4-Checkliste)

| Feature (SPEC §4) | Windows | Android | Nachweis |
|---|---|---|---|
| Sidebar-Navigation (240px fix / Drawer) | ShellPage/NavigationView | ShellScreen/ModalNavigationDrawer | UI-Test |
| New Chat (`/agent`) | AgentPage | AgentScreen | Route-Test |
| Leaderboard (`/leaderboard`, 403-State) | LeaderboardPage | LeaderboardScreen | Contract-Test |
| Search (`/history/search`) | HistoryPage | HistoryScreen | Contract-Test |
| History-Liste (`history/unified`) | HistoryViewModel | HistoryViewModel | API-Test |
| Chat/Agent (Agent+Model+Input, SSE) | AgentPage + SseReader | AgentScreen + OkHttp-SSE | Stream-Test |
| Suggestion-Chips (4) | AgentPage | AgentScreen | UI-Test |
| Attachments (Datei-Picker) | FileOpenPicker | GetContent | Picker-Test |
| Auth (Google OAuth/Supabase) | AuthPage/WebView2 | AuthScreen/Custom Tab | Auth-Test |
| Upgrade-Karte | ShellPage | ShellScreen | UI-Test |
| Cookie-Consent (610×250 / 380×334) | Overlay | Overlay | UI-Test |
| Security (Turnstile, nicht umgehen) | SecurityPage/WebView2 | SecurityScreen/WebView | Security-Test |
| Notifications (Inbox/Events/Settings) | Contract + Sse | Contract + SSE | API-Test |
| Bug-Report (`/api/bug-reports`) | Contract | Contract | API-Test |
| i18n (en/de/fr/es/zh/ja/ar) | Ressourcen | Ressourcen | i18n-Test |
| Fehlerfälle (401/403/5xx) | Toast/Redirect | Snackbar/Redirect | Error-Test |

**Regel:** Jede Zeile muss in **beiden** Apps grün sein; Abweichung = Spec-Bruch
→ Begründung + Rückfrage.

## 3. Build-/Test-Status

- **Windows** (`.github/workflows/build.yml`): Jobs `build`→`test`→`package`
  grün; Artefakte: Release-Build + signiertes MSIX.
- **Android** (`.github/workflows/build-android.yml`): Jobs `build`→`test`→
  `package` grün; Artefakte: APK + AAB (signiert).
- **Nachweis:** `gh run list`/`gh run view`, Artifact-Download via `gh run download`.
- **Installations-Test (Verifikation, kein Build):** MSIX installierbar; APK/AAB
  installierbar + Start auf Emulator/Gerät.

## 4. Abnahmekriterien (Definition of Done)

1. Beide CI-Pipelines grün (Build+Test+Package) auf `main`.
2. Artefakte signiert, heruntergeladen, installiert, gestartet.
3. UI 1:1 je View (Screenshot-Vergleich bestanden).
4. Feature-Checkliste §2 vollständig grün (beide Apps).
5. Keine Secrets im Repo; Signierung via `secrets:`/Environments.
6. `BUILD_REPORT.md` (Windows) + `BUILD_REPORT_ANDROID.md` (Android) vorhanden.
7. Offene Punkte §5 dokumentiert (mit Begründung/Rückfrage), soweit nicht blockierend.

## 5. Offene Punkte / Rückfragen (evidence-basiert, SPEC §7)

1. **Vollständige JSON-Schemata** der Contract-Routen (SPEC §7.1) — anonym nicht
   sichtbar. → **Rückfrage/Freigabe** für autorisierten Login-Mitschnitt (M5).
2. **Agent-Run-/Chat-Payloads, Modell-Liste, Streaming-Event-Formate**
   (SPEC §7.2–3) — nach Login. → M5.
3. **Auth-Header nach Session / CSRF** (SPEC §7.4) — anonym nicht beobachtet. → M5.
4. **Secrets** (Windows-Zertifikat, Android-Keystore) — müssen vom Auftraggeber
   als GitHub-Secrets/Environments bereitgestellt werden. → **Rückfrage**.
5. **Dark-Mode-Tokens**: SPEC §5.1 listet Light; Dark-Werte nur falls in
   `styles_cssvars_parsed.json` vorhanden → vor Dark-Umsetzung verifizieren.
6. **`.kilocode/` vs `.kilo/`**: Task nennt `.kilocode/`, Repo nutzt `.kilo/`
   (kanonisch). → als Kompat-Spiegel optional; **Rückfrage** nur falls Legacy
   zwingend.
7. **Cloudflare/Turnstile**: darf nicht umgangen werden (SPEC §3.3/§7.7) →
   WebView-basierter Login ist Pflicht; **kein** reiner API-Client. Bestätigung,
   dass dies gewünscht ist (statt Umgehung).

> Diese Punkte sind **nicht blockierend** für M0–M3 (Gerüst/UI/API-Basis), aber
> blockierend für vollständige Feature-Abnahme (M4/M5), bis geklärt.

## 6. Evidence

SPEC §2.5/§5.6/§6/§7; RE_REPORT §5/§9/§10; `evidence/screenshots/*`;
`evidence/dom_*.json`; `evidence/styles_cssvars_parsed.json`;
`plan-windows-app.md` §4–§7; `plan-android-app.md` §5–§9.