# plan-android-app.md — Native Android-App (Kotlin + Jetpack Compose)

> Normativ: `SPEC_DUAL_TARGET.md`. Evidence: `RE_REPORT.md`.
> UI = 1:1 Mobile-Browser-Ansicht (SPEC §5.6). Build/Test/Package nur in CI.

## 1. Architektur-Entscheidung

**Gewählt: Option A — Kotlin + Jetpack Compose** (verbindlich; Begründung in
`plan-overview.md` §2: Desktop≠Mobile-Layout, kein UI-Code-Sharing-Vorteil,
maximal nativer Charakter, `ModalNavigationDrawer` für Mobile-Drawer).
**Option B (.NET MAUI)** ist in §10 als Alternative dokumentiert, nicht gewählt.

## 2. Projektstruktur (Gradle, Kotlin, Compose)

```
android/ArenaAIAgent.Android/
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  app/
    build.gradle.kts
    proguard-rules.pro
    src/main/AndroidManifest.xml
    src/main/java/com/arenaai/agent/
      MainActivity.kt
      ArenaApp.kt                    // NavHost + Scaffold
      ui/
        theme/Tokens.kt              // SPEC §5.1 (HEX)
        theme/Type.kt                // SPEC §5.2 (baselGrotesk/inter)
        components/ (Sidebar, Chips, CookieBanner, AgentInput, ModelSelect)
        screens/
          ShellScreen.kt             // Scaffold + ModalNavigationDrawer
          AgentScreen.kt             // /agent (Hero + Chips + Input)
          HistoryScreen.kt           // /history/search
          LeaderboardScreen.kt       // /leaderboard (403-Challenge)
          AuthScreen.kt              // Login/Signup (Custom Tab/WebView)
          SecurityScreen.kt          // Turnstile (WebView)
      data/
        model/ (User, Chat, HistoryItem, Notification, Forms) // SPEC §1
        remote/ (ArenaApi, ContractApi, SseApi)               // SPEC §2
        local/ (DataStore: arena-open-tabs:v1, Banner)        // SPEC §3.3
        auth/ (AuthSession, CookieJar)
      domain/ (UseCases)
      ui/state/ (ViewModels + StateFlow)
  src/test/ (JUnit)  src/androidTest/ (Compose UI-Tests)
.github/workflows/build-android.yml
```

- **Gradle (Skizze):** AGP 8.x, Kotlin 2.x, `compileSdk 35`, `minSdk 26`,
  `targetSdk 35`; Compose BOM + Material3; Navigation-Compose; Retrofit + OkHttp
  (+ `okhttp-sse`); kotlinx-serialization; DataStore; Hilt (DI); JUnit +
  Compose-UI-Test.
- **MVVM:** `ViewModel` + `StateFlow`/`Compose State` (SPEC §6).

## 3. API-Layer-Plan (1:1 aus SPEC §2)

- **Retrofit** (OkHttp) mit BaseUrl `https://arena.ai` (same-origin `/api/*`,
  SPEC §2.1). Optionaler Backend-Host `arena-api-stable.arena-preview.com` nur
  zur Klassifikation (SPEC §4.1).
- **Header:** `x-arena-web-deployment`/`x-deployment-id` optional (SPEC §2.1);
  RSC-Header nur für Prefetch (SPEC §2.6). **Keine** Signatur (SPEC §3.1).
- **Credentials:** OkHttp `CookieJar` + WebView/Custom-Tab-CookieStore (SPEC §3.3).
- **Endpunkte (SPEC §2.2/§2.3) — exakt:**
  - `GET /api/me` → `{user}`; 401 → Auth.
  - `POST /api/bug-reports` `{category,description}`;
    `POST /api/bug-reports/desktop` `{description}`.
  - Contract (Basis `/api`): `history/unified?cursor&limit`,
    `history/search?q&includeArchived`, `PATCH history/:type/:id`,
    `DELETE chat/:id`, `POST chat/:id/archive|unarchive`,
    `GET chat/:id/cost`, `GET chat/:id/run-status`,
    `GET evaluation/:id/cost`, `GET notifications/inbox`,
    `POST notifications/inbox/{seen,read,dismiss,clear}`,
    `GET notifications/events` (**SSE**, OkHttp-SSE, SPEC §6),
    `GET/PUT notifications/settings`, `POST me/update-tou-consent`,
    `POST me/api-invite-modal/claim`.
- **Fehler:** 401→Auth, 403+`cf-mitigated:challenge`→SecurityScreen
  (SPEC §2.5/§5.2), 5xx→Toast/Snackbar (`destructive #d44540`).
- **Schema-Adapter:** tolerante (de)serialisierung + `TODO` für offene Felder
  (SPEC §7.1); Vervollständigung M5.

## 4. UI-Plan (Compose, 1:1 Mobile)

Token-Quelle SPEC §5.1, Fonts §5.2, Layout §5.3 (Mobile 412×915).

| View (SPEC §5.4) | Compose-Screen | Leitplanken (Mobile) |
|---|---|---|
| App-Shell | `ShellScreen` | `Scaffold` + `ModalNavigationDrawer` (Sidebar als Drawer, „Open sidebar“-Button) |
| History/Search | `HistoryScreen` | Drawer-Liste, `sidebar-history-skeleton` |
| Chat/Agent (anonym) | `AgentScreen` | Hero (H1), 4 Chips gestapelt (`w-full`, `p-3`, `rounded-md`, hover `surface-tertiary`), Agent/Model, Prompt |
| Cookie-Consent | Overlay in `ShellScreen` | `380×334` (fast vollbreit), `surface-primary #fcfaf8` |
| Security (Turnstile) | `SecurityScreen` | full-screen WebView (SPEC §5.3) |
| Auth | `AuthScreen` | „Log in“/„Sign up for free“, Custom Tab/WebView OAuth |
| Leaderboard | `LeaderboardScreen` | 403-Challenge-State |
| Error | Snackbar | `destructive #d44540` |

- **Material 3** zur Nachbildung (SPEC §5.3), aber **Farben/Abstände exakt aus
  Tokens** (nicht Material-Defaults), um 1:1 zu bleiben.
- **Navigation:** `NavHost` entsprechend Mobile-Navigation-Graph (SPEC §5.5).
- **Typografie:** baselGrotesk/inter (SPEC §5.2), Base 16/24.
- **A11y:** `contentDescription` je Icon (Aria aus `dom_mobile.json`).

## 5. UI-Verifikations-Plan (1:1)

1. Build in CI → Artefakt (APK/AAB).
2. **Screenshot-Vergleich** native App vs. `mobile_02_agent_412.png`
   (Compose-UI-Tests / Emulator-Screenshot in CI).
3. Toleranz: Layout/Abstände/Farben exakt; Font-Delta erlaubt.
4. Abweichungen → `Tokens.kt`/`Type.kt`/Components → Commit → CI.
5. Pro View ein Referenzvergleich (Shell, Agent, History, Auth, Security, Cookie).

## 6. Plattform-spezifische Anpassungen (SPEC §6, ohne Optik-Änderung)

- **Permissions (AndroidManifest):** `INTERNET`, `POST_NOTIFICATIONS` (API 33+),
  ggf. `READ_MEDIA_IMAGES`/File-Access nur falls Datei-Picker es erfordert.
- **Datei-Picker:** `ActivityResultContracts.GetContent` (SPEC §6).
- **OAuth-Login:** Custom Tabs / WebView (SPEC §3.2), **kein** Cloudflare-Bypass.
- **Turnstile/reCAPTCHA:** WebView (Pflicht, SPEC §5.2/§6).
- **Notifications:** Android Notification/FCM (SPEC §6).
- **SSE:** OkHttp-SSE (SPEC §6).
- **Persistenz:** DataStore (`arena-open-tabs:v1`, Banner, SPEC §3.3).
- **Offline:** Fehler/Snackbar (SPEC §6) — **Optik bleibt 1:1**.

## 7. Build-Pipeline (`.github/workflows/build-android.yml`)

- **Runner:** `ubuntu-latest`.
- **Jobs (fail-fast):** `build` → `test` → `package`.
- **Setup:** `actions/setup-java` (JDK 17), `android-actions/setup-android`
  (SDK + Lizenzen), Gradle-Cache.
- **Build:** `./gradlew assembleRelease` (bzw. `bundleRelease` für AAB).
- **Test:** `./gradlew test` (JUnit) + `connectedAndroidTest`/Compose-UI-Tests.
- **Package (Signierung via Secrets):** Keystore aus `secrets:` (BASE64) +
  `storePassword`/`keyPassword`/`keyAlias` via Env; Signing-Config im Gradle.
- **Artifacts:** `actions/upload-artifact` für APK **und** AAB.
- **Secrets:** Keystore/Keys **nur** via `secrets:` (nie hartkodiert).
- **Skizze (Auszug):**
```yaml
name: build-android
on: [push, pull_request]
jobs:
  build:   { runs-on: ubuntu-latest, steps: [checkout, setup-java, setup-android, ./gradlew assembleRelease] }
  test:    { needs: build, runs-on: ubuntu-latest, steps: [./gradlew test, connectedAndroidTest] }
  package: { needs: test, runs-on: ubuntu-latest, steps: [decode keystore (secret), ./gradlew bundleRelease, upload-artifact APK/AAB] }
```

## 8. Fehlerbehebung & Verifikation

- **Lokales Gradle-/dotnet-Build verboten** → nur statisches Code-Review.
- Bei CI-Fehler: Logs via `gh run view --log` → Code fixen → Commit+Push → neu.
- Installations-/Lauf-Test auf Emulator/Gerät (Verifikation, kein Build).

## 9. Packaging & Verteilung

- APK/AAB-Artifact via `gh run download` abrufen, signiert, installierbar.
- Ergebnis in `BUILD_REPORT_ANDROID.md`.

## 10. Option B (Alternative, nicht gewählt): .NET MAUI

- Struktur: `android/ArenaAIAgent.MAUI/` mit `MainPage.xaml`, `ViewModels`
  (CommunityToolkit.Mvvm `ObservableObject`), `HttpClient`.
- Nachteil (evidence): kein UI-Code-Sharing-Vorteil (Desktop≠Mobile, SPEC §5.3),
  Compose nativer. Nur wählen, falls künftig expliziter .NET-Code-Sharing
  gefordert wird (dann Rückfrage).

## 11. Evidence

SPEC §1–§6; RE_REPORT §2–§9; `evidence/dom_mobile.json`;
`evidence/styles_cssvars_parsed.json`; `evidence/screenshots/mobile_02_agent_412.png`.