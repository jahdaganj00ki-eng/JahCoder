using ArenaAIAgent.Windows.ViewModels;
using Microsoft.UI.Xaml.Controls;

namespace ArenaAIAgent.Windows.Views;

public sealed partial class ShellPage : Page
{
    public ShellViewModel ViewModel { get; }

    public ShellPage()
    {
        ViewModel = new ShellViewModel();
        DataContext = ViewModel;
        InitializeComponent();
        ShellContentFrame.Navigate(typeof(AgentPage));
    }
}