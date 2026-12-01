using System.Net;
using System.Net.Http.Json;
using System.Text.Json;

namespace ArenaAIAgent.Windows.Services.Api;

/// <summary>
/// Thin HttpClient wrapper. BaseAddress = https://arena.ai (same-origin /api/*).
/// Keine Custom-Signierung (SPEC §3.1). Credentials = Session-Cookie (SPEC §3.3).
/// </summary>
public sealed class ArenaApiClient
{
    private readonly HttpClient _http;

    public ArenaApiClient(HttpClient http)
    {
        _http = http;
        _http.BaseAddress = new Uri("https://arena.ai");
    }

    public async Task<JsonDocument?> GetAsync(string path, CancellationToken ct = default)
        => await ReadAsync(await _http.GetAsync(path, ct), ct);

    public async Task<JsonDocument?> PostAsync(string path, object? body, CancellationToken ct = default)
        => await ReadAsync(await _http.PostAsJsonAsync(path, body, ct), ct);

    public async Task<JsonDocument?> PutAsync(string path, object? body, CancellationToken ct = default)
        => await ReadAsync(await _http.PutAsJsonAsync(path, body, ct), ct);

    public async Task<JsonDocument?> PatchAsync(string path, object? body, CancellationToken ct = default)
    {
        var req = new HttpRequestMessage(HttpMethod.Patch, path) { Content = JsonContent.Create(body) };
        return await ReadAsync(await _http.SendAsync(req, ct), ct);
    }

    public async Task<JsonDocument?> DeleteAsync(string path, CancellationToken ct = default)
        => await ReadAsync(await _http.DeleteAsync(path, ct), ct);

    public async Task<System.IO.Stream> StreamAsync(string path, CancellationToken ct = default)
    {
        var req = new HttpRequestMessage(HttpMethod.Get, path);
        req.Headers.Accept.ParseAdd("text/event-stream");
        var resp = await _http.SendAsync(req, HttpCompletionOption.ResponseHeadersRead, ct);
        resp.EnsureSuccessStatusCode();
        return await resp.Content.ReadAsStreamAsync(ct);
    }

    private static async Task<JsonDocument?> ReadAsync(HttpResponseMessage resp, CancellationToken ct)
    {
        var body = await resp.Content.ReadAsStringAsync(ct);
        if (resp.StatusCode == HttpStatusCode.Unauthorized)
            throw new UnauthorizedAccessException("401: login required (SPEC §2.5)");
        if ((int)resp.StatusCode == 403 && resp.Headers.Contains("cf-mitigated"))
            throw new CloudflareChallengeException();
        resp.EnsureSuccessStatusCode();
        return string.IsNullOrWhiteSpace(body) ? null : JsonDocument.Parse(body);
    }
}

public sealed class CloudflareChallengeException : Exception
{
    public CloudflareChallengeException() : base("403 Cloudflare managed challenge (SPEC §5.2) — nicht umgehen.") { }
}