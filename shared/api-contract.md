# shared/api-contract.md — API-Contract (Single Source)

> Quelle: `SPEC_DUAL_TARGET.md` §2 (normativ). Evidence: `RE_REPORT.md` §4.
> Plattform-Implementierungen: `windows/.../Services/Api`, `android/.../data/remote`.

## Basis & Transport
- Origin (Browser): `https://arena.ai` — same-origin `/api/*`.
- Backend-Host (nur Klassifikation): `https://arena-api-stable.arena-preview.com` (`deploymentEnv: stable`).
- Content-Type: `application/json`; Streams: `text/event-stream`.
- Credentials: Session-Cookie (same-origin). **Keine** Custom-Signierung (SPEC §3.1).
- Optionale Header: `x-arena-web-deployment`, `x-deployment-id` = `dpl_…`; RSC-Prefetch: `rsc:1`, `next-router-prefetch:1`.

## Next.js Route-Handler
| Methode | Pfad | Body | Antwort | Fehler |
|---|---|---|---|---|
| GET | `/api/me` | – | `{ user }` | 401 → Login |
| POST | `/api/bug-reports` | `{ category, description }` | 200/201 | 4xx/5xx |
| POST | `/api/bug-reports/desktop` | `{ description }` | 200/201 | 4xx/5xx |

## Contract-Client (Basis `/api`)
| Methode | Pfad | Params | Body/Query |
|---|---|---|---|
| GET | `/history/unified` | – | `cursor?, limit?` |
| GET | `/history/search` | – | `q, includeArchived?` |
| PATCH | `/history/:type/:id` | `type,id` | patch body |
| DELETE | `/chat/:id` | `id` | – |
| POST | `/chat/:id/archive` | `id` | – |
| POST | `/chat/:id/unarchive` | `id` | – |
| GET | `/chat/:id/cost` | `id` | `includeSession?` |
| GET | `/chat/:id/run-status` | `id` | query |
| GET | `/evaluation/:id/cost` | `id` | – |
| GET | `/notifications/inbox` | – | query |
| POST | `/notifications/inbox/seen` | – | `{ ids: string[] }` |
| POST | `/notifications/inbox/read` | – | `{ id }` |
| POST | `/notifications/inbox/dismiss` | – | `{ id }` |
| POST | `/notifications/inbox/clear` | – | – |
| GET | `/notifications/events` | – | → **SSE** |
| GET | `/notifications/settings` | – | – |
| PUT | `/notifications/settings` | – | `{ category, channel }` |
| POST | `/me/update-tou-consent` | – | – |
| POST | `/me/api-invite-modal/claim` | – | – |

## Statuscodes
- 200 OK; 202 Accepted (Datadog); 401 (ohne Session); **403 + `cf-mitigated: challenge`** (Cloudflare, nicht umgehen).

## Offen (M5, SPEC §7)
- Vollständige JSON-Schemas; Chat/Agent-Run- & Token-Stream-Endpunkt (R6); Auth-Header nach Session.
- **Keine** Endpunkte erfinden — Adapter mit `TODO` bis autorisierter Mitschnitt.

## Externe Dienste
PostHog (`/rpc/flags/`, `/rpc/api/surveys/`), Datadog RUM, Trigger.dev, Cloudflare Turnstile, Google OAuth.