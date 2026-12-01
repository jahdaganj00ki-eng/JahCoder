using System.Net;

namespace ArenaAIAgent.Windows.Services.Auth;

/// <summary>Shared CookieContainer für den ArenaApiClient (SPEC §3.3).</summary>
public static class CookieStore
{
    public static readonly CookieContainer Shared = new();
}