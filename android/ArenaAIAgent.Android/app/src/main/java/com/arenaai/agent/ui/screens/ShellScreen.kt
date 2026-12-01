package com.arenaai.agent.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.arenaai.agent.ui.components.CookieBanner
import com.arenaai.agent.ui.components.SidebarItem
import com.arenaai.agent.ui.state.ShellRoute
import com.arenaai.agent.ui.state.ShellViewModel
import com.arenaai.agent.ui.theme.ArenaColors
import kotlinx.coroutines.launch

/// App-Shell (SPEC §5.4): Scaffold + ModalNavigationDrawer (Mobile-Drawer).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShellScreen(vm: ShellViewModel) {
    val state by vm.state.collectAsState()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet {
                SidebarItem("New Chat") { scope.launch { drawer.close() }; vm.navigate(ShellRoute.AGENT) }
                SidebarItem("Leaderboard") { vm.navigate(ShellRoute.LEADERBOARD) }
                SidebarItem("Search") { vm.navigate(ShellRoute.HISTORY) }
                SidebarItem("See more") {}
                SidebarItem("Cookies") {}
                SidebarItem("Log In") {}
            }
        },
    ) {
        Scaffold { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (state.route) {
                    ShellRoute.AGENT -> AgentScreen()
                    ShellRoute.HISTORY -> HistoryScreen()
                    ShellRoute.LEADERBOARD -> LeaderboardScreen()
                }

                Text(
                    "Open sidebar",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .semantics { contentDescription = "Open sidebar" },
                    color = ArenaColors.Foreground,
                )

                if (state.showCookieBanner) {
                    Box(Modifier.align(Alignment.Center)) {
                        CookieBanner(onAccept = { vm.acceptCookies() }, onManage = { vm.acceptCookies() })
                    }
                }
            }
        }
    }
}