# shared/data-model.md — Datenmodell (Single Source)

> Quelle: `SPEC_DUAL_TARGET.md` §1 (normativ). Evidence: `RE_REPORT.md` §4.
> C# `record` (Windows) bzw. Kotlin `data class` (Android).

## User (`GET /api/me` → `{ user }`)
| Feld | Typ | Pflicht |
|---|---|---|
| id | string(uuid) | ja |
| supabaseUserId | string | ja |
| email | string | ja |
| displayName | string? | nein |
| avatarUrl | string? | nein |
| touConsent | bool | ja |
| buildBucket | enum(stable,canary,staging) | ja |

## Chat / Agentic Session
| Feld | Typ | Pflicht |
|---|---|---|
| id | string(uuid) | ja |
| title | string | ja |
| archived | bool | ja |
| createdAt | int64(epoch ms) | ja |
| updatedAt | int64(epoch ms) | ja |
| runStatus | enum(idle,running,failed,done) | ja |
| cost | object? | nein |

## History-Item
| Feld | Typ | Pflicht |
|---|---|---|
| id | string | ja |
| type | enum(chat,evaluation,…) | ja |
| title | string | ja |
| archived | bool | ja |
| cursor | string? | nein |

## Notification
| Feld | Typ | Pflicht |
|---|---|---|
| id | string | ja |
| ids | string[] | ja (seen) |
| category | string | ja |
| channel | enum | ja |
| read | bool | ja |
| seen | bool | ja |
| dismissed | bool | ja |

## Formulare
- Bug-Report: `{ category: string, description: string }`.
- Desktop-Feedback: `{ description: string }`.
- Attachment: Datei (File-Picker).
- Security: `cf-turnstile-response`, `g-recaptcha-response` (Widgets).

## Validierung
- Strings für category/description; Contract-Client typisiert (ts-rest). Offene Felder: M5.