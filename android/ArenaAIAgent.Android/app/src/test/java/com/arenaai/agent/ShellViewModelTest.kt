package com.arenaai.agent

import com.arenaai.agent.ui.state.ShellRoute
import com.arenaai.agent.ui.state.ShellViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellViewModelTest {

    @Test
    fun toggleDrawer_flipsState() {
        val vm = ShellViewModel()
        assertFalse(vm.state.value.drawerOpen)
        vm.toggleDrawer()
        assertTrue(vm.state.value.drawerOpen)
    }

    @Test
    fun acceptCookies_hidesBanner() {
        val vm = ShellViewModel()
        assertTrue(vm.state.value.showCookieBanner)
        vm.acceptCookies()
        assertFalse(vm.state.value.showCookieBanner)
    }

    @Test
    fun navigate_setsRouteAndClosesDrawer() {
        val vm = ShellViewModel()
        vm.toggleDrawer()
        vm.navigate(ShellRoute.HISTORY)
        assertEquals(ShellRoute.HISTORY, vm.state.value.route)
        assertFalse(vm.state.value.drawerOpen)
    }
}