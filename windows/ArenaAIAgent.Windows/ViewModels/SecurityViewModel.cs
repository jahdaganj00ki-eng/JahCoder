using CommunityToolkit.Mvvm.ComponentModel;

namespace ArenaAIAgent.Windows.ViewModels;

public sealed partial class SecurityViewModel : ObservableObject
{
    [ObservableProperty] private string _turnstileUrl = "https://challenges.cloudflare.com";
    [ObservableProperty] private bool _isVisible = true;
}