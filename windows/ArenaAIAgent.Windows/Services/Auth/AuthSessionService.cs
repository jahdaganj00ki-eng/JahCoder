using System.Net;
using Microsoft.Web.WebView2.Core;

namespace ArenaAIAgent.Windows.Services.Auth;

/// <summary>
/// Session-Verwaltung (SPEC §3.3). Login läuft in WebView2 (Google OAuth/Supabase),
/// danach werden die Cookies in den CookieContainer des HttpClient übernommen.
/// Cloudflare/Turnstile werden NICHT umgangen (SPEC §3.3/§7.7).
/// </summary>
public sealed class AuthSessionService
{
    private readonly CookieContainer _cookies;

    public AuthSessionService(CookieContainer cookies) => _cookies = cookies;

    public async Task<bool> IsAuthenticatedAsync(CoreWebView2 webView, CancellationToken ct = default)
    {
        var jar = webView.CookieManager;
        var arena = await jar.GetCookiesAsync("https://arena.ai");
        return arena.Count > 0;
    }

    /// <summary>Übernimmt WebView2-Cookies in den HttpClient-CookieContainer.</summary>
    public async Task SyncCookiesAsync(CoreWebView2 webView, CancellationToken ct = default)
    {
        var arena = await webView.CookieManager.GetCookiesAsync("https://arena.ai");
        foreach (var c in arena)
        {
            var cookie = new Cookie(c.Name, c.Value, c.Path, "arena.ai");
            _cookies.Add(new Uri("https://arena.ai"), cookie);
        }
        await Task.CompletedTask;
    }
}