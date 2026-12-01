using CommunityToolkit.Mvvm.ComponentModel;

namespace ArenaAIAgent.Windows.ViewModels;

public sealed partial class LeaderboardViewModel : ObservableObject
{
    [ObservableProperty] private bool _isChallenge;
    [ObservableProperty] private string _statusText = "Leaderboard";
}