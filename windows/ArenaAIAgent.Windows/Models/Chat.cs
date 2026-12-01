using System.Text.Json.Serialization;

namespace ArenaAIAgent.Windows.Models;

public enum RunStatus { idle, running, failed, done }

public sealed record Chat(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("title")] string Title,
    [property: JsonPropertyName("archived")] bool Archived,
    [property: JsonPropertyName("createdAt")] long CreatedAt,
    [property: JsonPropertyName("updatedAt")] long UpdatedAt,
    [property: JsonPropertyName("runStatus")] RunStatus RunStatus,
    [property: JsonPropertyName("cost")] object? Cost);

public sealed record RunStatusResult(
    [property: JsonPropertyName("status")] RunStatus Status);