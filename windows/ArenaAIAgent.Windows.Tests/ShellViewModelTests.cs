using ArenaAIAgent.Windows.ViewModels;
using Xunit;

namespace ArenaAIAgent.Windows.Tests;

public class ShellViewModelTests
{
    [Fact]
    public void ToggleSidebar_FlipsState()
    {
        var vm = new ShellViewModel();
        var before = vm.IsSidebarCollapsed;
        vm.ToggleSidebarCommand.Execute(null);
        Assert.NotEqual(before, vm.IsSidebarCollapsed);
    }

    [Fact]
    public void AcceptCookies_HidesBanner()
    {
        var vm = new ShellViewModel();
        Assert.True(vm.ShowCookieBanner);
        vm.AcceptCookiesCommand.Execute(null);
        Assert.False(vm.ShowCookieBanner);
    }
}