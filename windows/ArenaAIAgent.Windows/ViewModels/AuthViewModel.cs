using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;

namespace ArenaAIAgent.Windows.ViewModels;

public sealed partial class AuthViewModel : ObservableObject
{
    [ObservableProperty] private bool _isAuthenticated;
    [ObservableProperty] private string _loginUrl = "https://arena.ai/login";

    [RelayCommand]
    private void Login() { /* WebView2 OAuth (SPEC §3.2) */ }

    [RelayCommand]
    private void SignUp() { /* WebView2 OAuth (SPEC §3.2) */ }
}