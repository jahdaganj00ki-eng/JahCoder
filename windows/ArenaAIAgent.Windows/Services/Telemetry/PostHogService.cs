namespace ArenaAIAgent.Windows.Services.Telemetry;

/// <summary>
/// Optional: PostHog Feature-Flags (SPEC §2.4). Anonym: isAuthenticated=false.
/// Keine harte Abhängigkeit — nur Flags-Cache.
/// </summary>
public sealed class PostHogService
{
    public string? CachedFlagsRaw { get; private set; }
    public void SetFlags(string? raw) => CachedFlagsRaw = raw;
}