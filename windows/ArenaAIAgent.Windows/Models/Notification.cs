using System.Text.Json.Serialization;

namespace ArenaAIAgent.Windows.Models;

public sealed record NotificationItem(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("category")] string Category,
    [property: JsonPropertyName("channel")] string Channel,
    [property: JsonPropertyName("read")] bool Read,
    [property: JsonPropertyName("seen")] bool Seen,
    [property: JsonPropertyName("dismissed")] bool Dismissed);

public sealed record NotificationSettings(
    [property: JsonPropertyName("category")] string Category,
    [property: JsonPropertyName("channel")] string Channel);