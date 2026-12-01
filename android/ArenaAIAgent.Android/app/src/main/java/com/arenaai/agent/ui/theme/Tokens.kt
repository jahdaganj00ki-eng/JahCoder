package com.arenaai.agent.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/// Design-Tokens (SPEC §5.1 / shared/tokens.jsonc — Single Source).
object ArenaColors {
    val Background = Color(0xFFFCFAF8)
    val Foreground = Color(0xFF2E2B29)
    val Primary = Color(0xFF252522)
    val PrimaryForeground = Color(0xFFFCFAF8)
    val Border = Color(0xFFEEEDEC)
    val BorderStrong = Color(0xFFD8D4D0)
    val TextSecondary = Color(0xFF413D39)
    val TextTertiary = Color(0xFF67625B)
    val TextMuted = Color(0xFF8B867E)
    val Card = Color(0xFFFFFFFF)
    val SurfaceTertiary = Color(0xFFF4F0EB)
    val Accent = Color(0xFFF4F0EB)
    val Muted = Color(0xFFE4DFD7)
    val BrandYellow = Color(0xFFF4C006)
    val BrandGreen = Color(0xFF41BE4B)
    val BrandBlue = Color(0xFF299BFF)
    val BrandRed = Color(0xFFF25550)
    val BrandTeal = Color(0xFF31B9B7)
    val InteractiveLink = Color(0xFF268BE3)
    val Ring = Color(0xFF268BE3)
    val Destructive = Color(0xFFD44540)
    val SidebarBackground = Color(0xFFFCFAF8)
}

/// Layout-Tokens (SPEC §5.3, Mobile 412x915).
object ArenaDimens {
    val SidebarWidth = 240.dp
    val HeaderHeight = 48.dp
    val CookieBannerMobileWidth = 380.dp
    val CookieBannerMobileHeight = 334.dp
    val RadiusMd = 6.dp
    val PaddingChip = 12.dp
}

/// Typografie (SPEC §5.2): baselGrotesk/inter, Base 16/24.
object ArenaText {
    val BaseSize = 16.sp
    val BaseLineHeight = 24.sp
}