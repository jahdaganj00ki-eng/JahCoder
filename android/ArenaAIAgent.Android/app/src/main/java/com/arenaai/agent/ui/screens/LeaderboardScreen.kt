package com.arenaai.agent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arenaai.agent.ui.theme.ArenaColors

/// Leaderboard — 403-Challenge-State (SPEC §2.5).
@Composable
fun LeaderboardScreen() {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Leaderboard", fontWeight = FontWeight.SemiBold)
        Text("Security Verification required (Cloudflare).", color = ArenaColors.TextSecondary)
    }
}