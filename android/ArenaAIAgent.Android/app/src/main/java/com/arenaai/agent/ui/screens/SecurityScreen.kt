package com.arenaai.agent.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.arenaai.agent.ui.theme.ArenaColors

/// Security Verification — Turnstile (Cloudflare), full-screen (SPEC §5.3/§6). Nicht umgehen.
@Composable
fun SecurityScreen(turnstileUrl: String = "https://challenges.cloudflare.com") {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.width(380.dp).padding(16.dp)) {
            Text("Security Verification", fontWeight = FontWeight.SemiBold)
            Text(
                "Please complete this quick security check to continue. This helps us keep the platform safe for everyone.",
                color = ArenaColors.TextSecondary,
            )
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        loadUrl(turnstileUrl)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}