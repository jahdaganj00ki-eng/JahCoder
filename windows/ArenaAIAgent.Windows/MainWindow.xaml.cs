using ArenaAIAgent.Windows.Views;
using Microsoft.UI.Xaml;

namespace ArenaAIAgent.Windows;

public sealed partial class MainWindow : Window
{
    public MainWindow()
    {
        this.InitializeComponent();
        Title = "Arena AI Agent";
        ContentFrame.Navigate(typeof(ShellPage));
    }
}