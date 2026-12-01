using System.Text.Json;

namespace ArenaAIAgent.Windows.Services.Api;

/// <summary>
/// Contract-Client (Basis /api) — 1:1 aus SPEC §2.3 / shared/api-contract.md.
/// Schemas teils offen (SPEC §7) → TODO-Marker; Vervollständigung in M5.
/// </summary>
public sealed class ContractEndpoints
{
    private readonly ArenaApiClient _api;
    public ContractEndpoints(ArenaApiClient api) => _api = api;

    // Next.js Route-Handler (SPEC §2.2)
    public Task<JsonDocument?> GetMe(CancellationToken ct = default) => _api.GetAsync("/api/me", ct);
    public Task<JsonDocument?> PostBugReport(object body, CancellationToken ct = default) => _api.PostAsync("/api/bug-reports", body, ct);
    public Task<JsonDocument?> PostDesktopFeedback(object body, CancellationToken ct = default) => _api.PostAsync("/api/bug-reports/desktop", body, ct);

    // History (SPEC §2.3)
    public Task<JsonDocument?> HistoryUnified(string? cursor, int? limit, CancellationToken ct = default)
        => _api.GetAsync($"/api/history/unified?cursor={cursor}&limit={limit}", ct);
    public Task<JsonDocument?> HistorySearch(string q, bool? includeArchived, CancellationToken ct = default)
        => _api.GetAsync($"/api/history/search?q={Uri.EscapeDataString(q)}&includeArchived={includeArchived}", ct);
    public Task<JsonDocument?> HistoryPatch(string type, string id, object body, CancellationToken ct = default)
        => _api.PatchAsync($"/api/history/{type}/{id}", body, ct);

    // Chat (SPEC §2.3)
    public Task<JsonDocument?> ChatDelete(string id, CancellationToken ct = default) => _api.DeleteAsync($"/api/chat/{id}", ct);
    public Task<JsonDocument?> ChatArchive(string id, CancellationToken ct = default) => _api.PostAsync($"/api/chat/{id}/archive", null, ct);
    public Task<JsonDocument?> ChatUnarchive(string id, CancellationToken ct = default) => _api.PostAsync($"/api/chat/{id}/unarchive", null, ct);
    public Task<JsonDocument?> ChatCost(string id, bool? includeSession, CancellationToken ct = default)
        => _api.GetAsync($"/api/chat/{id}/cost?includeSession={includeSession}", ct);
    public Task<JsonDocument?> ChatRunStatus(string id, CancellationToken ct = default) => _api.GetAsync($"/api/chat/{id}/run-status", ct);
    // TODO(M5): Endpunkt "Chat erstellen / Prompt senden / Run starten / Token-Stream" ist nicht rekonstruiert (R6). Nicht erfinden.

    // Evaluation (SPEC §2.3)
    public Task<JsonDocument?> EvaluationCost(string id, CancellationToken ct = default) => _api.GetAsync($"/api/evaluation/{id}/cost", ct);

    // Notifications (SPEC §2.3 / §6)
    public Task<JsonDocument?> NotificationsInbox(CancellationToken ct = default) => _api.GetAsync("/api/notifications/inbox", ct);
    public Task<JsonDocument?> NotificationsSeen(object body, CancellationToken ct = default) => _api.PostAsync("/api/notifications/inbox/seen", body, ct);
    public Task<JsonDocument?> NotificationsRead(object body, CancellationToken ct = default) => _api.PostAsync("/api/notifications/inbox/read", body, ct);
    public Task<JsonDocument?> NotificationsDismiss(object body, CancellationToken ct = default) => _api.PostAsync("/api/notifications/inbox/dismiss", body, ct);
    public Task<JsonDocument?> NotificationsClear(CancellationToken ct = default) => _api.PostAsync("/api/notifications/inbox/clear", null, ct);
    public System.IO.Stream NotificationsEvents(CancellationToken ct = default) => _api.StreamAsync("/api/notifications/events", ct).GetAwaiter().GetResult();
    public Task<JsonDocument?> NotificationsSettings(CancellationToken ct = default) => _api.GetAsync("/api/notifications/settings", ct);
    public Task<JsonDocument?> NotificationsSettingsPut(object body, CancellationToken ct = default) => _api.PutAsync("/api/notifications/settings", body, ct);

    // Me (SPEC §2.3)
    public Task<JsonDocument?> MeUpdateTouConsent(CancellationToken ct = default) => _api.PostAsync("/api/me/update-tou-consent", null, ct);
    public Task<JsonDocument?> MeClaimApiInvite(CancellationToken ct = default) => _api.PostAsync("/api/me/api-invite-modal/claim", null, ct);
}