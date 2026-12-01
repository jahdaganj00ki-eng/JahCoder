using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;

namespace ArenaAIAgent.Windows.ViewModels;

public sealed partial class AgentViewModel : ObservableObject
{
    public string[] SuggestionChips { get; } =
    {
        "Suggest improvements to my repo",
        "Help me organize my Drive files",
        "Find this week's important emails",
        "Connect more apps"
    };

    [ObservableProperty] private string _prompt = string.Empty;
    [ObservableProperty] private string _selectedAgent = "Agent";
    [ObservableProperty] private string _selectedModel = "Model";
    [ObservableProperty] private bool _isBusy;

    // D7: Run/Stream bis M5 gedeferred (R6) — kein erfundener Endpunkt.
    [RelayCommand]
    private async Task SendAsync()
    {
        if (string.IsNullOrWhiteSpace(Prompt)) return;
        IsBusy = true;
        // TODO(M5): Chat/Run/Stream-Endpunkt nach autorisiertem Mitschnitt verdrahten.
        await Task.CompletedTask;
        IsBusy = false;
    }
}