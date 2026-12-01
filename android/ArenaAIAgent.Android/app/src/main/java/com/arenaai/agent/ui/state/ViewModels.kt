package com.arenaai.agent.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenaai.agent.data.model.HistoryItem
import com.arenaai.agent.data.remote.ArenaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ShellRoute { AGENT, HISTORY, LEADERBOARD }

data class ShellUiState(
    val route: ShellRoute = ShellRoute.AGENT,
    val drawerOpen: Boolean = false,
    val showCookieBanner: Boolean = true,
)

class ShellViewModel : ViewModel() {
    private val _state = MutableStateFlow(ShellUiState())
    val state: StateFlow<ShellUiState> = _state.asStateFlow()

    fun navigate(route: ShellRoute) { _state.value = _state.value.copy(route = route, drawerOpen = false) }
    fun toggleDrawer() { _state.value = _state.value.copy(drawerOpen = !_state.value.drawerOpen) }
    fun acceptCookies() { _state.value = _state.value.copy(showCookieBanner = false) }
}

data class AgentUiState(
    val prompt: String = "",
    val selectedAgent: String = "Agent",
    val selectedModel: String = "Model",
    val busy: Boolean = false,
) {
    val chips = listOf(
        "Suggest improvements to my repo",
        "Help me organize my Drive files",
        "Find this week's important emails",
        "Connect more apps",
    )
}

class AgentViewModel : ViewModel() {
    private val _state = MutableStateFlow(AgentUiState())
    val state: StateFlow<AgentUiState> = _state.asStateFlow()

    fun onPromptChange(value: String) { _state.value = _state.value.copy(prompt = value) }

    // D7: Run/Stream bis M5 gedeferred (R6) — kein erfundener Endpunkt.
    fun send() {
        if (_state.value.prompt.isBlank()) return
        _state.value = _state.value.copy(busy = true)
        // TODO(M5): Chat/Run/Stream-Endpunkt nach autorisiertem Mitschnitt verdrahten.
        _state.value = _state.value.copy(busy = false)
    }
}

data class HistoryUiState(
    val query: String = "",
    val includeArchived: Boolean = false,
    val items: List<HistoryItem> = emptyList(),
    val busy: Boolean = false,
)

class HistoryViewModel(private val api: ArenaApi) : ViewModel() {
    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    fun search() {
        _state.value = _state.value.copy(busy = true)
        viewModelScope.launch {
            try {
                val resp = api.historySearch(_state.value.query, _state.value.includeArchived)
                // TODO(M5): exakte JSON-Schemata (SPEC §7.1).
                _state.value = _state.value.copy(busy = false)
            } catch (t: Throwable) {
                _state.value = _state.value.copy(busy = false)
            }
        }
    }
}