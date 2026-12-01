package com.arenaai.agent.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/// Typografie (SPEC §5.2). baselGrotesk/inter sind als Assets vorgesehen;
/// solange nicht gebündelt, FontFamily.Default (CI verifiziert 1:1 via Screenshot).
val ArenaTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = ArenaText.BaseSize * 2f),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = ArenaText.BaseSize * 1.5),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = ArenaText.BaseSize, lineHeight = ArenaText.BaseLineHeight),
    bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = ArenaText.BaseSize * 0.875, lineHeight = ArenaText.BaseLineHeight),
    labelMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = ArenaText.BaseSize * 0.75),
)