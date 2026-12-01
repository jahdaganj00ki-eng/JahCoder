package com.arenaai.agent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arenaai.agent.ui.components.OutlineButton
import com.arenaai.agent.ui.components.PrimaryButton
import com.arenaai.agent.ui.components.SuggestionChip
import com.arenaai.agent.ui.state.AgentViewModel
import com.arenaai.agent.ui.theme.ArenaColors
import com.arenaai.agent.ui.theme.ArenaText

/// Chat/Agent (anonym) — Mobile: Hero + gestapelte Chips + Input (SPEC §5.4).
@Composable
fun AgentScreen(vm: AgentViewModel = AgentViewModel()) {
    val state by vm.state.collectAsState()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Experience the frontier",
            style = ArenaTextTitle,
            color = ArenaColors.Foreground,
            textAlign = TextAlign.Center,
        )
        Text(
            "Sign up for free to access the world's top AI models for chatting, coding, and creating, all in one place.",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = ArenaColors.TextSecondary,
            textAlign = TextAlign.Center,
        )

        state.chips.forEach { chip -> SuggestionChip(chip) }

        OutlinedTextField(
            value = state.prompt,
            onValueChange = { vm.onPromptChange(it) },
            placeholder = { Text("Message Arena…") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineButton(state.selectedAgent) {}
            OutlineButton(state.selectedModel) {}
            OutlineButton("Add files and connections") {}
        }
        PrimaryButton("Send", onClick = { vm.send() })

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineButton("Log in") {}
            PrimaryButton("Sign up for free", onClick = {})
        }
    }
}

private val ArenaTextTitle = androidx.compose.ui.text.TextStyle(
    fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
    fontWeight = FontWeight.SemiBold,
    fontSize = ArenaText.BaseSize * 2f,
)