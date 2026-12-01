# RE_REPORT.md — Evidence-based Reverse Engineering of `https://arena.ai/agent`

> Lebendiger Bericht. Stand: 2026-12-01. Alle Aussagen sind mit einem Beleg
> (Pfad / Request / Funktionsname / Fingerprint) hinterlegt. Spekulation ist
> als solche markiert.

## 0. Ziel, Scope, Rechtsgrundlage

- **Ziel:** Vollständiges Reverse Engineering der Weboberfläche
  `https://arena.ai/agent` (Frontend-Architektur, API-Contract, Auth,
  Request/Response-Formate, UI/UX, Fehlerfälle) als Grundlage für zwei native
  Apps (Windows/WinUI 3 + Android/Compose).
- **Scope:** Ausschließlich die vom Auftraggeber autorisierte Seite
  `https://arena.ai/agent` (Origin `https://arena.ai`).
- **Rechtsgrundlage / Leitplanken (eingehalten):**
  - Keine Umgehung von Access-Controls. Die Seite ist durch **Cloudflare
    Managed Challenge + Turnstile + reCAPTCHA v2** geschützt (Belege unten).
    Diese Schutzmechanismen wurden **nicht** umgangen.
  - Keine Automatisierung gegen AGB. Es wurden nur passive Beobachtungen und
    anonyme Seitenaufrufe (kein Login, keine Credential-Nutzung) durchgeführt.
  - Nur Standard-HTTP(S)-Requests, die ein normaler Browser ebenfalls sendet.
- **Nicht getan (bewusst):** Login, Ausfüllen von Formularen mit echten Daten,
  Auslösen kostenpflichtiger/agentischer Aktionen, Umgehung von Cloudflare.

## 1. Methodik & Werkzeuge (Phase 1)

| Komponente | Wert / Pfad | Beleg |
|---|---|---|
| Node | v24.22.2 | `node --version` |
| anyrea (REA-Bridge) | `~/anyrea`, `node setup/setup.mjs` | anyrea erkennt kein Kilo → manuelle Registrierung |
| REA Engine | `rea-agents@7.0.0` (219 CLI-Kommandos) | `npx rea-agents --help` |
| MCP-Registrierung | `/workspaces/JahCoder/kilo.json` (`mcp.rea`) | Config validiert |
| Skills | `.kilo/skills/{reverse-engineer-anything,js-reverse-ops,jshook-reverse}` | je `SKILL.md` vorhanden |
| Browser | Chrome for Testing 158.0.8127.88, headless, CDP `127.0.0.1:9222` | `http://127.0.0.1:9222/json/version` |
| Eigene CDP-Tools | `tools/cdp.mjs`, `tools/record.mjs`, `tools/capture_view.mjs`, `tools/inspect_dom.mjs` | im Repo |

**Abweichung (dokumentiert):** Die Task-Beschreibung nennt legacy-Pfade
`.kilocode/mcp.json` + `mcpServers`. Die installierte Kilo-Version nutzt
`.kilo/` + `kilo.json` + `mcp`-Key. Es wurde auf das kanonische Format
adaptiert; `browser-extension-reverse` wurde zurückgestellt (nur falls die
Seite Extensions nutzt — siehe §7).

## 2. Live-Observation (REA + CDP)

### 2.1 Ziel-Target
- REA `list-browser-targets http://127.0.0.1:9222`:
  - `target_id = B6B141C2F05DFC82DD2558325C97393E`, `type = page`,
    `url = https://arena.ai/agent`, `origin = https://arena.ai`,
    `title = "Agent Mode | Autonomous AI Agents for Real-World Tasks"`.
  - Evidence: `evidence/rea/capture1.json`, `evidence/rea/capture2.json`.

### 2.2 Netzwerk (127 Requests beim anonymen Load)
Quelle: `evidence/network_initial.json` (eigener CDP-Recorder, inkl. Header/Bodies).
Verteilung: Document 3, Script 91, Stylesheet 5, Font 7, Fetch 19, Ping 1, Other 1.

**Arena-eigene Requests (ohne Static/Fonts/CSS):**
| Methode | Status | URL | Typ |
|---|---|---|---|
| GET | 200 | `https://arena.ai/agent` | Document |
| POST | 200 | `https://arena.ai/rpc/flags/?v=2&ip=0&ver=1.360.0&compression=base64` | Fetch (PostHog) |
| GET | 200 | `https://arena.ai/rpc/api/surveys/?token=phc_LG7IJbVJqBsk584rbcKca0D5lV2vHguiijDrVji7yDM&ver=1.360.0` | Fetch (PostHog) |
| GET | **403** | `https://arena.ai/leaderboard?_rsc=…` | Fetch (RSC) → **Cloudflare Challenge** |
| GET | 200 | `https://arena.ai/history/search?_rsc=…` | Fetch (RSC) |
| GET | 200 | `https://arena.ai/images/favicon-rebrand.svg` | Other |
| POST | 202 | `https://browser-intake-us3-datadoghq.com/api/v2/rum?…` (mehrfach) | Fetch (Datadog RUM) |

**Request-Header (arena.ai, anonym):**
- RSC-Navigation: `rsc: 1`, `next-router-prefetch: 1`,
  `next-router-segment-prefetch: /_tree`, `next-url: /en/agent`.
- Deployment: `x-arena-web-deployment: dpl_3MLLCXmDdDtrt637bjwAGFiThLT9`,
  `x-deployment-id: dpl_3MLLCXmDdDtrt637bjwAGFiThLT9` (Vercel).
- **Keine** Auth-/Cookie-/Signatur-Header im anonymen Zustand.

### 2.3 Session-Zeitlinie
- `capture_window` (REA): 2026-12-01T18:34:18Z … 18:34:23Z, 3.5 s.
- Zählung (REA `counts`): DOM 498, Accessibility 144, Scripts 99, Resources 39,
  Console 2 (info 1 / warning 1), Network 0 (REA attach erst nach Load),
  Storage-Keys 2, WebSocket 0.
- Eigener Recorder (Reload): 127 Requests, 0 WebSocket.

### 2.4 WebMCP
- REA `discover-webmcp-tools`: `status = available`, `tools.total = 0`
  → **keine** WebMCP-Tools deklariert.

## 3. Frontend-Architektur

- **Framework:** Next.js (App Router) mit **Turbopack**-Build
  (`/_next/static/immutable/chunks/turbopack-*.js`). Beleg: Script-Bodies in
  `evidence/scripts/turbopack-35u-62ruoxs7i.js`.
- **Rendering:** React Server Components (RSC). Beleg: `?_rsc=` Requests +
  RSC-Payload (`evidence/network_initial.json`, `history/search` Body mit
  `:HL[...]`, `I[...]`, `["children",{...}]`).
- **Server Actions:** `createServerReference("<hash>", callServer, …)`
  (z. B. `evidence/scripts/24uo2122_ggg8.js`).
- **API-Client:** typisierter Contract-Client im **ts-rest/oRPC-Stil**
  (`client.f.<resource>.<action>.$get/$post`). Beleg: `evidence/scripts/*`
  (z. B. `d.f.chat[":id"].archive.$post({param:{id}})`).
- **Styling:** Tailwind CSS (v4, `tw-*`-Variablen) + shadcn-artige
  CSS-Design-Tokens (HSL). Beleg: `evidence/styles_cssvars_parsed.json`.
- **Fonts:** `baselGrotesk` (Body), `inter`, `martina_plantijn`; Fallback
  `ui-sans-serif, system-ui`. Beleg: `getComputedStyle(body).fontFamily`.
- **Deployment:** Vercel (`dpl_…`), `deploymentEnv: "stable"`.
- **i18n:** Locales u. a. `en`, `de`, `fr`, `es`, `zh`, `ja`, `ar`
  (Segment `/$d$locale/...`, `next-url: /en/agent`).

### 3.1 Route-Baum (aus RSC-Payload)
```
/(app)/(chat-shell)/(with-sidebar)/(fade)/history/search/__PAGE__
  └ locale: [api, blog, careers, cms, company, features, nextjs-api,
             product, resources, studio]
App-Shell: Sidebar (240px, einklappbar auf 3.125rem) + Chat-Shell + History
```
Beleg: `evidence/network_initial.json` → `history/search?_rsc=l9PbnKwvTUl8Y13f`.

## 4. API-Contract (Rekonstruktion)

### 4.1 Backend-Host
- `apiUrl = "https://arena-api-stable.arena-preview.com"`,
  `deploymentEnv = "stable"`.
  Beleg: `evidence/scripts/09ihkrts1re5c.js`
  (`{isDevelopment:!1,deploymentEnv:"stable",apiUrl:"https://arena-api-stable.arena-preview.com"}`).
- Der Contract-Client wird **same-origin** (`/api/...`) gemountet; der
  `apiUrl` wird clientseitig v. a. zur Request-Klassifikation/Allowlist genutzt
  (`e.href.startsWith(d.U.apiUrl)`, `09ihkrts1re5c.js`).

### 4.2 Next.js Route-Handler (direkt beobachtet / im Bundle)
| Methode | Pfad | Zweck | Beleg |
|---|---|---|---|
| GET | `/api/me` | aktueller User (`{user}`) | `evidence/scripts/*` (`fetch("/api/me")`) |
| POST | `/api/bug-reports` | Bug-Report `{category, description}` | `q("/api/bug-reports",{...})` |
| POST | `/api/bug-reports/desktop` | Desktop-Feedback `{description}` | `q("/api/bug-reports/desktop",{...})` |

### 4.3 Contract-Client (ts-rest-Stil), Basis `/api`
| Methode | Route | Parameter | Beleg-Funktion |
|---|---|---|---|
| GET | `history/unified` | query `cursor, limit` | `m.f.history.unified.$get` |
| GET | `history/search` | query `q, includeArchived` | `m.f.history.search.$get` |
| PATCH | `history/:type/:id` | param `type,id` | `m.f.history[":type"][":id"].$patch` |
| DELETE | `chat/:id` | param `id` | `d.f.chat[":id"].$delete` |
| POST | `chat/:id/archive` | param `id` | `…archive.$post` |
| POST | `chat/:id/unarchive` | param `id` | `…unarchive.$post` |
| GET | `chat/:id/cost` | param `id`, query `includeSe…` | `…cost.$get` |
| GET | `chat/:id/run-status` | param `id`, query | `…["run-status"].$get` |
| GET | `evaluation/:id/cost` | param `id` | `…evaluation[":id"].cost.$get` |
| GET | `notifications/inbox` | query | `…inbox.$get` |
| POST | `notifications/inbox/seen` | json `ids` | `…inbox.seen.$post` |
| POST | `notifications/inbox/read` | json `id` | `…inbox.read.$post` |
| POST | `notifications/inbox/dismiss` | json `id` | `…inbox.dismiss.$post` |
| POST | `notifications/inbox/clear` | – | `…inbox.clear.$post` |
| GET | `notifications/events` | – (SSE/Stream) | `…events.$get` |
| GET/PUT | `notifications/settings` | json `category, channel` | `…settings.$get/$put` |
| POST | `me/update-tou-consent` | – | `…me["update-tou-consent"].$post` |
| POST | `me/api-invite-modal/claim` | – | `…me["api-invite-modal"].claim.$post` |

> Die konkreten JSON-Schemas der Contract-Routen konnten **anonym nicht**
> abgelesen werden (keine Auth). Die Feld-Names oben stammen aus den
> `.param/.query/.json`-Aufrufen im Bundle.

### 4.4 Analytics / Telemetrie (extern)
- **PostHog** (Feature-Flags, Surveys): `/rpc/flags/`, `/rpc/api/surveys/`,
  Token `phc_LG7IJbVJqBsk584rbcKca0D5lV2vHguiijDrVji7yDM`, `ver=1.360.0`.
  Flags-Antwort: `{"flags":{},"isAuthenticated":false,...}`.
- **Datadog RUM**: `browser-intake-us3-datadoghq.com/api/v2/rum` (dd-api-key
  `pub1365aae…`, `_dd.api=beacon/fetch`).
- **Trigger.dev**: `api.trigger.dev` (Background-Jobs).
- **Iconify/Unisvg/Simplesvg**: Icon-Auslieferung.

## 5. Authentifizierung & „Signierung“

### 5.1 Befund: **keine** Custom-Request-Signierung
- Keine `x-signature`/`x-sign`/`hmac`-Header im Client-Bundle
  (geprüft: `grep` über 87 Scripts).
- Vorkommen von `signature`/`hmac` betreffen **On-Device-Modell-Artefakte**
  (`modelSignatureSchema`, `modelSigningKeyId`, JWKS
  `ERR_JWKS…` / „signature verification failed“), **nicht** HTTP-Requests.
  Beleg: `evidence/scripts/0il9_xe8v-hoh.js`, `3lhc8lknq2xt6.js`.
- `nonce` = CSP-Reporting/Next.js, nicht Request-Signatur.

### 5.2 Tatsächlicher Schutz = Cloudflare + Turnstile + reCAPTCHA
- `/leaderboard` liefert **403** mit **Cloudflare Managed Challenge**
  („Just a moment…“, `cf-mitigated: challenge`, `cType: 'managed'`,
  `__cf_chl_tk`, `challenges.cloudflare.com`).
  Beleg: `evidence/network_initial.json` (leaderboard-Body).
- Bundle behandelt `403 && headers.get("cf-mitigated")==="challenge"`
  (`evidence/scripts/2xd31xchoyzwy.js`).
- Turnstile-Response-Feld `cf-turnstile-response` + reCAPTCHA-Feld
  `g-recaptcha-response` im DOM (`evidence/dom_desktop.json`).
- CSS `.recaptcha-v2-container iframe` (`…/chunks/3xle4tjoq0fzc.css`).

### 5.3 Session/Auth
- **Supabase** als Auth-/User-Backend (`createClient`, `supabaseUserId`,
  OAuth-Login-Konflikt `oauthLoginConflict`), **Google OAuth**
  (`accounts.google.com`).
- Session-User via `GET /api/me` → `{ user }`; Fehler → Reload
  („Auth: failed to fetch /api/me after the Google …“).
- Cookies (anonym): `arena_visit_id` (JSON `{id,started,lastSeen}`),
  `arena_build_bucket=stable`, `user_country_code`, `_dd_s` (Datadog).
  **Kein** Auth-Cookie im anonymen Zustand.

## 6. Echtzeit & Streaming
- **SSE** für Agent-/Modell-Streams: `text/event-stream`, `ReadableStream`,
  `getReader()` (138× `sse`, 35× `streaming`). Beleg: Bundle.
- **Realtime-Channels**: `subscribe`/`channel` (Supabase/Ably-Stil).
- WebSocket-Frames: im anonymen Load keine beobachtet.

## 7. Anti-Debug / Umgebungsprüfungen
- **Keine** klassischen Anti-Debug-Tricks (kein `debugger`-Loop,
  keine `devtools`-Erkennung) im anonymen Bundle gefunden.
- **Desktop-Bridge-Erkennung:** `if (window.desktop?.appVersion) return window.desktop`
  (`evidence/scripts/2awjjs_y7g88w.js`) → die Web-App erkennt, ob sie in der
  nativen Desktop-App läuft.
- **Cloudflare** ist die eigentliche „Anti-Bot“-Schicht (§5.2).
- `browser-extension-reverse`-Skill daher **nicht** installiert: keine
  Hinweise auf Extension-Nutzung durch die Seite.

## 8. UI (Desktop & Mobile) — siehe SPEC_DUAL_TARGET.md §5
- Body: `baselGrotesk` 16px/24px, Text `rgb(46,43,41)`, Bg `rgb(252,250,248)`.
- Design-Tokens (HSL): `--background 36 45% 98%`, `--foreground 24 6% 17%`,
  `--primary 60 5% 14%`, `--border 30 5% 93%`, `--text-muted 37 5% 52%`,
  Brand-Gelb/Grün/Blau/Rot/Teal/Neutral, Surface-/Interactive-Skalen.
  Beleg: `evidence/styles_cssvars_parsed.json`.
- Screenshots: `evidence/screenshots/desktop_02_agent_1440.png`,
  `evidence/screenshots/mobile_02_agent_412.png`.
- DOM-Maps: `evidence/dom_desktop.json`, `evidence/dom_mobile.json`.

## 9. Rekonstruierte Request-Logik (Pseudocode)
```text
# Anonymer Seitenaufruf (Browser):
GET /agent  -> HTML (Next.js Shell) + 91 Chunks + 5 CSS + 7 Fonts
  -> RSC-Prefetch: GET /history/search?_rsc=<id>   (rsc:1, next-router-prefetch:1)
  -> PostHog: POST /rpc/flags/  + GET /rpc/api/surveys/?token=phc_…
  -> Datadog: POST https://browser-intake-us3-datadoghq.com/api/v2/rum
  -> bei /leaderboard: 403 Cloudflare Managed Challenge (nicht umgangen)

# Authentifiziert (nicht ausgeführt, nur aus Bundle rekonstruiert):
GET  /api/me                         -> { user } | 401 -> Login/Reload
GET  /api/history/unified?cursor&limit
GET  /api/history/search?q&includeArchived
POST /api/chat/:id/archive | /unarchive ; DELETE /api/chat/:id
GET  /api/chat/:id/run-status ; GET /api/chat/:id/cost
GET  /api/notifications/events        -> SSE-Stream
POST /api/notifications/inbox/{seen,read,dismiss,clear}
GET/PUT /api/notifications/settings
POST /api/me/update-tou-consent ; POST /api/me/api-invite-modal/claim
# Auth: Supabase/Google OAuth, Session-Cookie same-origin; KEINE Signatur.
```

## 10. Vollständigkeit / Offene Fragen
- **Nicht rekonstruiert (anonym nicht zugänglich):**
  - Vollständige JSON-Schemas der Contract-Routen (nur Feld-Names aus Aufrufen).
  - Agent-Run-/Chat-Payloads, Modell-Liste, Streaming-Event-Formate (nach Login).
  - Genaue Request-Header nach Auth (Cookie-Namen, CSRF/Origin-Checks).
  - Ob nach Auth eine Signatur/Nonce ergänzt wird (anonym: nein).
- **Hinweis:** Diese Punkte erfordern einen autorisierten Login-Mitschnitt
  (Browser-Session des Auftraggebers) — aus Sicherheits-/AGB-Gründen hier
  nicht durchgeführt.

## 11. Evidence-Index
| Pfad | Inhalt |
|---|---|
| `evidence/network_initial.json` | 127 Requests inkl. Header/Bodies |
| `evidence/rea/capture1.json`, `capture2.json` | REA-Evidence (DOM, Scripts, Storage) |
| `evidence/scripts/` (87 Dateien, 1.6 MB) + `manifest.json` | exportierte JS-Bundles |
| `evidence/screenshots/desktop_02_agent_1440.png` | Desktop-Referenz |
| `evidence/screenshots/mobile_02_agent_412.png` | Mobile-Referenz |
| `evidence/dom_desktop.json`, `dom_mobile.json` | DOM-/Control-Maps |
| `evidence/styles_cssvars.json`, `styles_cssvars_parsed.json` | Design-Tokens |
| `tools/*.mjs` | verwendete CDP-Werkzeuge |
| `kilo.json` | REA-MCP-Registrierung |