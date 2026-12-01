package com.arenaai.agent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/// Material 3 zur Nachbildung, aber Farben/Abstände EXAKT aus Tokens (SPEC §5.3/§5.6).
private val ArenaLightColors = lightColorScheme(
    primary = ArenaColors.Primary,
    onPrimary = ArenaColors.PrimaryForeground,
    background = ArenaColors.Background,
    onBackground = ArenaColors.Foreground,
    surface = ArenaColors.Card,
    onSurface = ArenaColors.Foreground,
    surfaceVariant = ArenaColors.SurfaceTertiary,
    onSurfaceVariant = ArenaColors.TextSecondary,
    outline = ArenaColors.Border,
    outlineVariant = ArenaColors.BorderStrong,
    error = ArenaColors.Destructive,
    onError = ArenaColors.PrimaryForeground,
)

@Composable
fun ArenaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArenaLightColors,
        typography = ArenaTypography,
        content = content,
    )
}