using System.Text.Json.Serialization;

namespace ArenaAIAgent.Windows.Models;

public enum BuildBucket { stable, canary, staging }

public sealed record User(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("supabaseUserId")] string SupabaseUserId,
    [property: JsonPropertyName("email")] string Email,
    [property: JsonPropertyName("displayName")] string? DisplayName,
    [property: JsonPropertyName("avatarUrl")] string? AvatarUrl,
    [property: JsonPropertyName("touConsent")] bool TouConsent,
    [property: JsonPropertyName("buildBucket")] BuildBucket BuildBucket);

public sealed record UserEnvelope([property: JsonPropertyName("user")] User? User);