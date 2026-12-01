using ArenaAIAgent.Windows.ViewModels;
using Microsoft.UI.Xaml.Controls;

namespace ArenaAIAgent.Windows.Views;

public sealed partial class AgentPage : Page
{
    public AgentViewModel ViewModel { get; }

    public AgentPage()
    {
        ViewModel = new AgentViewModel();
        DataContext = ViewModel;
        InitializeComponent();
    }
}