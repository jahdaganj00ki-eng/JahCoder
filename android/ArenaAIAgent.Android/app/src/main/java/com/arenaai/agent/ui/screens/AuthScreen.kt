package com.arenaai.agent.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.arenaai.agent.ui.components.OutlineButton
import com.arenaai.agent.ui.components.PrimaryButton

/// Auth (Login/Signup) — Custom Tab/WebView OAuth (SPEC §3.2). Kein Cloudflare-Bypass.
@Composable
fun AuthScreen(loginUrl: String = "https://arena.ai/login") {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(24.dp)) {
            PrimaryButton("Log in", onClick = {})
            OutlineButton("Sign up for free")
        }
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    loadUrl(loginUrl)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}