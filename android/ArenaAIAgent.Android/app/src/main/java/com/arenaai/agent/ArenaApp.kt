package com.arenaai.agent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.arenaai.agent.ui.screens.ShellScreen
import com.arenaai.agent.ui.state.ShellViewModel

/// Root. Manuelle DI (kein Hilt): ViewModel + API-Client.
@Composable
fun ArenaApp() {
    val vm = remember { ShellViewModel() }
    ShellScreen(vm)
}