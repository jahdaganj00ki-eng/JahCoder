using System.Text;

namespace ArenaAIAgent.Windows.Services.Stream;

/// <summary>Minimaler SSE-Reader (text/event-stream, SPEC §6).</summary>
public static class SseReader
{
    public static async IAsyncEnumerable<string> ReadAsync(System.IO.Stream stream, [System.Runtime.CompilerServices.EnumeratorCancellation] CancellationToken ct = default)
    {
        using var reader = new StreamReader(stream, Encoding.UTF8);
        while (!reader.EndOfStream)
        {
            var line = await reader.ReadLineAsync(ct);
            if (line is null) break;
            if (line.StartsWith("data:", StringComparison.Ordinal))
                yield return line["data:".Length..].TrimStart();
        }
    }
}