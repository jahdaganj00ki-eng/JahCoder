using System.Collections.ObjectModel;
using ArenaAIAgent.Windows.Models;
using ArenaAIAgent.Windows.Services.Api;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;

namespace ArenaAIAgent.Windows.ViewModels;

public sealed partial class HistoryViewModel : ObservableObject
{
    private readonly ContractEndpoints _contract;
    public HistoryViewModel(ContractEndpoints contract) => _contract = contract;

    public ObservableCollection<HistoryItem> Items { get; } = new();
    [ObservableProperty] private string _query = string.Empty;
    [ObservableProperty] private bool _includeArchived;
    [ObservableProperty] private bool _isBusy;

    [RelayCommand]
    private async Task SearchAsync()
    {
        IsBusy = true;
        try
        {
            using var doc = await _contract.HistorySearch(Query, IncludeArchived);
            // TODO(M5): exakte JSON-Schemata (SPEC §7.1).
        }
        catch (UnauthorizedAccessException) { /* → Login */ }
        catch (CloudflareChallengeException) { /* → Security */ }
        finally { IsBusy = false; }
    }
}