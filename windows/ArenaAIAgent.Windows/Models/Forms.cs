using System.Text.Json.Serialization;

namespace ArenaAIAgent.Windows.Models;

public sealed record BugReportRequest(
    [property: JsonPropertyName("category")] string Category,
    [property: JsonPropertyName("description")] string Description);

public sealed record DesktopFeedbackRequest(
    [property: JsonPropertyName("description")] string Description);