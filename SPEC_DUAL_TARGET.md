# SPEC_DUAL_TARGET.md — Plattform-neutrale Entwicklungsspezifikation

> **Verbindliche Grundlage** für die beiden nativen Apps:
> 1. **Windows** (WinUI 3 / Windows App SDK, .NET, MSIX) — UI 1:1 wie Desktop-Browser.
> 2. **Android** (Kotlin + Jetpack Compose) — UI 1:1 wie Mobile-Browser (Chrome).
>
> Jede Behauptung ist evidenzgestützt (siehe `RE_REPORT.md` + `evidence/`).
> Stand: 2026-12-01. Abweichungen nur mit Begründung + Rückfrage.

---

## 1. Datenmodell

Abgeleitet aus RSC-Payloads, Contract-Aufrufen und Formular-/DOM-Struktur.
Typen sind plattform-neutral (Kotlin `data class` / C# `record`).

### 1.1 User (`GET /api/me` → `{ user }`)
| Feld | Typ | Pflicht | Beleg |
|---|---|---|---|
| `id` | string (uuid) | ja | `fetch("/api/me")` → `t.user` |
| `supabaseUserId` | string | ja | `deleted_account_supabase_user_id` |
| `email` | string | ja | OAuth-Login-Kontext |
| `displayName` | string? | nein | i18n `profile.*` |
| `avatarUrl` | string? | nein | UI-Avatare |
| `touConsent` | bool | ja | `me/update-tou-consent` |
| `buildBucket` | enum(`stable`,`canary`,`staging`) | ja | Cookie `arena_build_bucket` |

### 1.2 Chat / Agentic Session
| Feld | Typ | Pflicht | Beleg |
|---|---|---|---|
| `id` | string (uuid) | ja | `chat[":id"]` |
| `title` | string | ja | History-List |
| `archived` | bool | ja | `chat/:id/archive` |
| `createdAt`/`updatedAt` | int64 (epoch ms) | ja | `arena-open-tabs:v1` timestamps |
| `runStatus` | enum(idle/running/failed/done) | ja | `chat/:id/run-status` |
| `cost` | object | nein | `chat/:id/cost` |

### 1.3 History-Item
| Feld | Typ | Pflicht | Beleg |
|---|---|---|---|
| `id` | string | ja | `history/:type/:id` |
| `type` | enum(chat,evaluation,…) | ja | `history[":type"]` |
| `title` | string | ja | RSC `history/search` |
| `archived` | bool | ja | query `includeArchived` |
| `cursor` | string? | nein | `history/unified?cursor` |

### 1.4 Notification
| Feld | Typ | Pflicht | Beleg |
|---|---|---|---|
| `id` | string | ja | `inbox.read {id}` |
| `ids[]` | string[] | ja (seen) | `inbox.seen {ids}` |
| `category` | string | ja | `settings {category,channel}` |
| `channel` | enum | ja | `settings.$put` |
| `read`/`seen`/`dismissed` | bool | ja | `inbox.{read,seen,dismiss}` |

### 1.5 Formulare (anonym beobachtet)
- **Bug-Report:** `{ category: string, description: string }`
  (`POST /api/bug-reports`).
- **Desktop-Feedback:** `{ description: string }`
  (`POST /api/bug-reports/desktop`).
- **Attachment/Files:** `<input type=file>` (`Add files and connections`).
- **Security:** `cf-turnstile-response` (Cloudflare), `g-recaptcha-response`
  (Google) — versteckte Felder, werden von Widgets befüllt.

### 1.6 Validierung (aus Bundle)
- `category`/`description` als Strings; `param`/`query`/`json` structs im
  Contract-Client typisiert (ts-rest). Details anonym nicht vollständig
  sichtbar → siehe §7.

---

## 2. API-Contract

### 2.1 Basis & Transport
- **Origin (Browser):** `https://arena.ai` (Next.js, same-origin `/api/*`).
- **Backend-Host (Config):** `https://arena-api-stable.arena-preview.com`
  (`deploymentEnv: "stable"`). Beleg: `evidence/scripts/09ihkrts1re5c.js`.
- **Content-Type:** `application/json` (Contract), `text/event-stream` (Streams).
- **Credentials:** same-origin Session-Cookie (Beleg: Bundle `credentials`).
- **Custom-Header:** `x-arena-web-deployment`, `x-deployment-id` = `dpl_…`
  (Vercel, optional). RSC: `rsc:1`, `next-router-prefetch:1`.

### 2.2 Next.js Route-Handler
| Methode | Pfad | Body/Query | Antwort | Fehler |
|---|---|---|---|---|
| GET | `/api/me` | – | `{user}` | 401 → Login/Reload |
| POST | `/api/bug-reports` | `{category,description}` | 200/201 | 4xx/5xx |
| POST | `/api/bug-reports/desktop` | `{description}` | 200/201 | 4xx/5xx |

### 2.3 Contract-Client (Basis `/api`)
| Methode | Pfad | Params | Body/Query |
|---|---|---|---|
| GET | `/history/unified` | – | `cursor?, limit?` |
| GET | `/history/search` | – | `q, includeArchived?` |
| PATCH | `/history/:type/:id` | `type,id` | (patch body) |
| DELETE | `/chat/:id` | `id` | – |
| POST | `/chat/:id/archive` | `id` | – |
| POST | `/chat/:id/unarchive` | `id` | – |
| GET | `/chat/:id/cost` | `id` | `includeSe…?` |
| GET | `/chat/:id/run-status` | `id` | (query) |
| GET | `/evaluation/:id/cost` | `id` | – |
| GET | `/notifications/inbox` | – | (query) |
| POST | `/notifications/inbox/seen` | – | `{ids:string[]}` |
| POST | `/notifications/inbox/read` | – | `{id}` |
| POST | `/notifications/inbox/dismiss` | – | `{id}` |
| POST | `/notifications/inbox/clear` | – | – |
| GET | `/notifications/events` | – | → **SSE** |
| GET | `/notifications/settings` | – | – |
| PUT | `/notifications/settings` | – | `{category,channel}` |
| POST | `/me/update-tou-consent` | – | – |
| POST | `/me/api-invite-modal/claim` | – | – |

### 2.4 Externe Dienste
| Dienst | Endpunkt | Zweck |
|---|---|---|
| PostHog | `POST /rpc/flags/`, `GET /rpc/api/surveys/?token=phc_…` | Flags, Surveys |
| Datadog RUM | `POST https://browser-intake-us3-datadoghq.com/api/v2/rum` | Telemetrie |
| Trigger.dev | `https://api.trigger.dev` | Background-Jobs |
| Cloudflare | `https://challenges.cloudflare.com` | Turnstile |
| Google | `https://accounts.google.com` | OAuth |

### 2.5 Statuscodes (beobachtet)
- 200 OK (Document, RSC, Flags, Surveys, history/search).
- 202 Accepted (Datadog).
- **403** mit Cloudflare Managed Challenge (`cf-mitigated: challenge`) bei
  `/leaderboard` — **nicht umgangen** (siehe §3).
- 401 (erwartet bei `/api/me` ohne Session — anonym nicht ausgelöst).

### 2.6 Request/Response-Beispiel (anonym, real)
```http
GET /history/search?_rsc=l9PbnKwvTUl8Y13f HTTP/1.1
rsc: 1
next-router-prefetch: 1
x-arena-web-deployment: dpl_3MLLCXmDdDtrt637bjwAGFiThLT9
```
Response: RSC-Stream (Flight) mit `:HL[...]`, `I[...]`, `["children",…]`.

---

## 3. Authentifizierung & Signierung

### 3.1 Befund
- **Keine Custom-Request-Signierung** (keine HMAC/Signatur-Header im Client).
  Beleg: `grep` über 87 Scripts; `signature`/`hmac` nur für On-Device-Modelle.
- **Schutz = Cloudflare Managed Challenge + Turnstile + reCAPTCHA v2.**
  Beleg: 403-Challenge-Body, `cf-turnstile-response`, `g-recaptcha-response`,
  `.recaptcha-v2-container` CSS.

### 3.2 Auth-Flow (plattform-neutral)
1. User öffnet App → `GET /api/me`.
2. 401/kein User → Login (Google OAuth via Supabase `createClient`).
3. Nach OAuth → Session-Cookie (same-origin) + `GET /api/me` → `{user}`.
4. Thereafter: Contract-Calls mit Session-Cookie.

### 3.3 Session-Verwaltung
- Cookie-basiert (same-origin). Anonym-Cookies: `arena_visit_id`,
  `arena_build_bucket`, `user_country_code`, `_dd_s`.
- localStorage: `app_banner_state`, `arena-open-tabs:v1`.
- **Plattform-Regel:** Native Apps müssen die **offizielle** Session
  (WebView-/Browser-Login oder autorisierter Token) verwenden und dürfen
  Cloudflare/Turnstile **nicht** umgehen. Ein „Signatur-Replay“ ist nicht
  möglich/erforderlich, da keine Signatur existiert.

---

## 4. Feature-Liste / Business-Logik

| Feature | Verhalten | Rendering | Beleg |
|---|---|---|---|
| **Sidebar-Navigation** | Desktop: 240px fix, einklappbar (3.125rem). Mobile: Drawer via „Open sidebar“. | `fixed w-[--sidebar-width]`; `md:flex` | `dom_*.json` |
| **New Chat** | Link `/agent`; setzt neue Session. | Sidebar-Link | `links` |
| **Leaderboard** | Link `/leaderboard` (anonym 403 Challenge). | Sidebar-Link | network |
| **Search** | Link `/history/search`; RSC-geladen. | Sidebar-Link | network |
| **History** | Liste via `history/unified?cursor&limit`; Suche `history/search?q`. | `sidebar-history-skeleton` | Contract |
| **Chat/Agent** | Agent-Selector + Model-Selector + Prompt-Input; SSE-Stream. | `Agent`/`Model` Buttons, Textarea | `dom` |
| **Suggestion Chips** | 4 Chips: „Suggest improvements to my repo“, „Help me organize my Drive files“, „Find this week's important emails“, „Connect more apps“. | Buttons | `dom` |
| **Attachments** | Datei-Picker (`Add files and connections`). | `<input type=file>` | `dom` |
| **Auth** | Login/Signup (Google OAuth/Supabase). | „Log in“, „Sign up for free“ | `dom` |
| **Upgrade** | „Unlock more with Arena“ Karte. | H3 + CTA | `dom` |
| **Cookies Consent** | Banner mit „Manage Cookies“ / „Accept Cookies“ / „Close“. | fixed 610×250 (Desktop) / 380×334 (Mobile) | `dom` |
| **Security Verification** | Cloudflare Turnstile (Pflicht vor Aktionen). | Dialog 448×374 (Desktop) / full-screen (Mobile) | `dom` |
| **Notifications** | Inbox/Events/Settings via Contract. | Inbox-UI | Contract |
| **Bug-Report** | `POST /api/bug-reports`. | Formular | Bundle |
| **i18n** | Locales en/de/fr/es/zh/ja/ar; `next-url` routing. | Text | RSC |
| **Fehlerfälle** | 401→Login/Reload; 403→Challenge; 5xx→Toast/Retry. | Toast (`--destructive`) | Bundle |

---

## 5. UI-Spec (plattform-neutrale Karte)

### 5.1 Design-Tokens (HSL → HEX)
| Token | HSL | HEX |
|---|---|---|
| background | 36 45% 98% | `#fcfaf8` |
| foreground / text-primary | 24 6% 17% | `#2e2b29` |
| primary / interactive-cta | 60 5% 14% | `#252522` |
| primary-foreground | 36 45% 98% | `#fcfaf8` |
| border / border-faint | 30 5% 93% | `#eeedec` |
| border-strong | 30 9% 83% | `#d8d4d0` |
| text-secondary | 30 7% 24% | `#413d39` |
| text-tertiary | 35 6% 38% | `#67625b` |
| text-muted | 37 5% 52% | `#8b867e` |
| card / surface-secondary | 0 0% 100% | `#ffffff` |
| surface-tertiary / accent | 33 31% 94% | `#f4f0eb` |
| muted | 33 20% 87% | `#e4dfd7` |
| brand-yellow | 47 95% 49% | `#f4c006` |
| brand-green | 125 49% 50% | `#41be4b` |
| brand-blue | 208 100% 58% | `#299bff` |
| brand-red | 2 86% 63% | `#f25550` |
| brand-teal | 179 58% 46% | `#31b9b7` |
| interactive-link / ring | 208 77% 52% | `#268be3` |
| destructive | 2 63% 54% | `#d44540` |
| sidebar-background | 36 45% 98% | `#fcfaf8` |

Beleg: `evidence/styles_cssvars_parsed.json`; Body verifiziert
`color rgb(46,43,41)=#2e2b29`, `background rgb(252,250,248)=#fcfaf8`.

### 5.2 Typografie
- Font-Familie: `baselGrotesk` (primär), `inter`, `martina_plantijn`,
  Fallback `ui-sans-serif, system-ui, sans-serif`.
- Base: 16px / 24px (1.5). H1 „Experience the frontier“, H2 „Security
  Verification“, H3 „Unlock more with Arena“.
- Verwendete Fonts (woff2): Basel Grotesk Book/Regular/Medium/Bold/Mono,
  martina_plantijn light/italic, inter 400/500.

### 5.3 Layout / Breakpoints
- Tailwind-Breakpoints: `xs, sm, md, lg, xl` (aus `r.f.xs…xl`).
- **Desktop (≥1280):** Sidebar fix 240px links (`w-[240px]`), Content rechts,
  Header `h-12`, Cookie-Banner 610×250, Challenge-Dialog 448×374.
- **Mobile (Pixel 412×915):** Sidebar als Drawer (nur „Open sidebar“-Button),
  Content vollbreit, Cookie-Banner 380×334 (fast vollbreit, gestapelt),
  Challenge full-screen; gleiche Farben/Fonts.
- Radien: `rounded-md`/`rounded-full` (Tailwind), Sidebar-Chips `rounded-md`.

### 5.4 Ansichts-/State-Katalog
| View/State | Desktop | Mobile | Beleg |
|---|---|---|---|
| App-Shell (Skeleton) | Sidebar+Content | Drawer+Content | RSC `app-shell-skeleton` |
| History/Search | Sidebar-Liste | Drawer-Liste | `history/search` |
| Chat/Agent (anonym) | Hero+Chips+Input | gestapelt | `dom` |
| Cookie-Consent | 610×250 fix | 380×334 fix | `dom` |
| Security (Turnstile) | 448×374 Dialog | full-screen | `dom` |
| Auth (Login/Signup) | Buttons/Karte | Buttons | `dom` |
| Error/Toast | `--destructive` | gleich | Bundle |

### 5.5 Navigation-Graph
```
/agent (New Chat) ──► /leaderboard (403 Challenge anonym)
     │                    └─ (nach Auth) Leaderboard
     └─► /history/search (Search)
Sidebar: New Chat | Leaderboard | Search | See more | Upgrade
Footer/Modal: Login · Sign up · Cookies · Security
```

### 5.6 UI-Exaktheits-Pflicht
- **Windows:** 1:1 Desktop-Ansicht (Sidebar 240px fix, Farben/Typografie/Abstände
  wie Tokens, Hover/Focus via `--ring #268be3`, Radien `rounded-md`).
  Vorlage: `evidence/screenshots/desktop_02_agent_1440.png` + `dom_desktop.json`.
- **Android:** 1:1 Mobile-Ansicht (Drawer-Nav, gestapelte Chips, Mobile-Banner).
  Vorlage: `evidence/screenshots/mobile_02_agent_412.png` + `dom_mobile.json`.
- Screenshot → Style-Werte → native Controls (XAML `Grid`/`StackPanel`,
  Compose `Column`/`Scaffold` + `NavigationSuiteScaffold` bzw. Drawer).

---

## 6. Plattform-Abgleich

| Feature/View | Plattform-neutral | Windows-spezifisch | Android-spezifisch |
|---|---|---|---|
| Layout | Tokens, Views, States | WinUI `Grid`, Sidebar `NavigationView` | Compose `Scaffold`+`ModalNavigationDrawer` |
| Datei-Picker | Contract `{file}` | `FileOpenPicker` (WinRT) | `ActivityResultContracts.GetContent` |
| OAuth-Login | Flow §3.2 | WebView2 / `WebAuthenticationBroker` | Custom Tabs / WebView |
| Turnstile/reCAPTCHA | Widget-Felder | WebView2 (Pflicht, nicht umgehen) | WebView (Pflicht) |
| Notifications | Contract | Windows Toast/App SDK | Android Notification/FCM |
| SSE-Stream | `text/event-stream` | `HttpClient` + Stream | OkHttp/`ByteReadChannel` |
| Persistenz | `arena-open-tabs:v1`, Banner | `ApplicationData.LocalFolder` | `SharedPreferences`/DataStore |
| Offline | Fehler/Toast | identisch | identisch |
| **Optik** | **darf sich NICHT ändern** | 1:1 Desktop | 1:1 Mobile |

> **Wichtig:** Plattform-Anpassungen (Picker, Login, Notification, Permissions,
> Offline) ändern **nicht** das Erscheinungsbild — UI bleibt visuell 1:1 zur
> jeweiligen Browser-Vorlage.

---

## 7. Offene Fragen / Unsicherheiten

1. **Vollständige JSON-Schemas** der Contract-Routen (nur Feld-Names aus
   `.param/.query/.json`-Aufrufen sichtbar; anonym kein Login).
2. **Agent-Run-/Chat-Payloads & Streaming-Event-Formate** (nach Login).
3. **Modell-Liste** (Model-Selector) — anonym nur „claude-code“-Hinweise.
4. **Auth-Header nach Session** (Cookie-Namen, Origin/CSRF-Checks) — anonym
   nicht beobachtet.
5. **Ob nach Auth eine Signatur/Nonce ergänzt wird** — anonym: nein.
6. **REA `export-web-scripts`** konnte wegen REA-Same-Origin-Retention-Policy
   nicht exportieren; stattdessen 87 Scripts direkt aus CDP-Capture exportiert
   (`evidence/scripts/`). Das ist vollständig, aber nicht REA-normalisiert.
7. **Schutz-Mechanismen** (Cloudflare/Turnstile/reCAPTCHA) dürfen laut
   Auftrag **nicht** umgangen werden → für native Apps ist ein autorisierter
   WebView-/Session-Login nötig; ein „reiner API-Client ohne Browser“ ist
   nicht zulässig.

> Diese Punkte erfordern einen **autorisierten Login-Mitschnitt** (Session des
> Auftraggebers) und werden in einem separaten, freigegebenen Schritt ergänzt.

---

## Anhang A — Evidence-Index
`RE_REPORT.md` §11 (vollständige Liste). Kern:
`evidence/network_initial.json`, `evidence/rea/capture{1,2}.json`,
`evidence/scripts/` (87), `evidence/screenshots/*.png`,
`evidence/dom_{desktop,mobile}.json`, `evidence/styles_cssvars_parsed.json`,
`tools/*.mjs`, `kilo.json`.