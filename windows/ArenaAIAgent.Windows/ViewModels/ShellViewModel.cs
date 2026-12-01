using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;

namespace ArenaAIAgent.Windows.ViewModels;

public enum ShellRoute { Agent, History, Leaderboard }

public sealed partial class ShellViewModel : ObservableObject
{
    [ObservableProperty] private bool _isSidebarCollapsed;
    [ObservableProperty] private ShellRoute _currentRoute = ShellRoute.Agent;
    [ObservableProperty] private bool _showCookieBanner = true;
    [ObservableProperty] private string _cookieBannerWidth = "610";

    [RelayCommand]
    private void ToggleSidebar() => IsSidebarCollapsed = !IsSidebarCollapsed;

    [RelayCommand]
    private void AcceptCookies() => ShowCookieBanner = false;

    [RelayCommand]
    private void Navigate(ShellRoute route) => CurrentRoute = route;
}