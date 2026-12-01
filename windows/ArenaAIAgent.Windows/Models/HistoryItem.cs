using System.Text.Json.Serialization;

namespace ArenaAIAgent.Windows.Models;

public sealed record HistoryItem(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("type")] string Type,
    [property: JsonPropertyName("title")] string Title,
    [property: JsonPropertyName("archived")] bool Archived,
    [property: JsonPropertyName("cursor")] string? Cursor);

public sealed record HistoryPageResult(
    [property: JsonPropertyName("items")] List<HistoryItem>? Items,
    [property: JsonPropertyName("nextCursor")] string? NextCursor);