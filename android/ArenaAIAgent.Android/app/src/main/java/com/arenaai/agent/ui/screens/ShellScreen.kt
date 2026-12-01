package com.arenaai.agent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.arenaai.agent.ui.theme.ArenaDimens

/// App-Shell (SPEC §5.4): Mobile-Drawer als state-getriebener Overlay (kein
/// experimentelles Material3-Drawer-API nötig).
@Composable
fun ShellScreen(vm: ShellViewModel) {
    val state by vm.state.collectAsState()

    Box(Modifier.fillMaxSize()) {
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
                        .semantics { contentDescription = "Open sidebar" }
                        .clickable { vm.toggleDrawer() },
                    color = ArenaColors.Foreground,
                )

                if (state.showCookieBanner) {
                    Box(Modifier.align(Alignment.Center)) {
                        CookieBanner(onAccept = { vm.acceptCookies() }, onManage = { vm.acceptCookies() })
                    }
                }
            }
        }

        if (state.drawerOpen) {
            Row(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .width(ArenaDimens.SidebarWidth)
                        .fillMaxHeight()
                        .background(ArenaColors.SidebarBackground),
                ) {
                    SidebarItem("New Chat") { vm.navigate(ShellRoute.AGENT) }
                    SidebarItem("Leaderboard") { vm.navigate(ShellRoute.LEADERBOARD) }
                    SidebarItem("Search") { vm.navigate(ShellRoute.HISTORY) }
                    SidebarItem("See more") {}
                    SidebarItem("Cookies") {}
                    SidebarItem("Log In") {}
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(ArenaColors.Foreground.copy(alpha = 0.2f))
                        .clickable { vm.toggleDrawer() },
                )
            }
        }
    }
}