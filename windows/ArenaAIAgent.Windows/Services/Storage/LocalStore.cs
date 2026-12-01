using System.Text.Json;
using Windows.Storage;

namespace ArenaAIAgent.Windows.Services.Storage;

/// <summary>
/// Persistenz (SPEC §3.3): arena-open-tabs:v1, app_banner_state.
/// Plattform: ApplicationData.LocalFolder (SPEC §6).
/// </summary>
public sealed class LocalStore
{
    private readonly ApplicationDataContainer _local = ApplicationData.Current.LocalSettings;

    public void SaveOpenTabs(object value) => _local.Values["arena-open-tabs:v1"] = JsonSerializer.Serialize(value);
    public string? LoadOpenTabs() => _local.Values["arena-open-tabs:v1"] as string;

    public void SaveBannerState(object value) => _local.Values["app_banner_state"] = JsonSerializer.Serialize(value);
    public string? LoadBannerState() => _local.Values["app_banner_state"] as string;
}