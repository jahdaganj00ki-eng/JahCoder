package com.arenaai.agent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arenaai.agent.ui.theme.ArenaColors
import com.arenaai.agent.ui.theme.ArenaDimens

/// Suggestion-Chip (SPEC §5.4: w-full, p-3, rounded-md, hover surface-tertiary).
@Composable
fun SuggestionChip(text: String, onClick: () -> Unit = {}) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ArenaColors.Foreground,
        modifier = Modifier
            .fillMaxWidth()
            .background(ArenaColors.Background, RoundedCornerShape(ArenaDimens.RadiusMd))
            .clickable { onClick() }
            .padding(ArenaDimens.PaddingChip),
    )
}

/// Cookie-Consent-Banner (SPEC §5.4 Mobile: 380x334, surface-primary).
@Composable
fun CookieBanner(
    width: androidx.compose.ui.unit.Dp = ArenaDimens.CookieBannerMobileWidth,
    onAccept: () -> Unit,
    onManage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(width)
            .background(ArenaColors.Card, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("This website uses cookies", fontWeight = FontWeight.SemiBold)
        Text(
            "We use cookies to personalize content and ads, provide social media features, and analyze our traffic. We also share information about your use of our site with our analytics partners.",
            style = MaterialTheme.typography.bodyMedium,
            color = ArenaColors.TextSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onManage, colors = outlineBtn()) { Text("Manage Cookies") }
            Button(onClick = onAccept, colors = primaryBtn()) { Text("Accept Cookies") }
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Button(onClick = onClick, colors = primaryBtn(), modifier = modifier) { Text(text) }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit = {}) {
    Button(onClick = onClick, colors = outlineBtn()) { Text(text) }
}

@Composable
private fun primaryBtn() = ButtonDefaults.buttonColors(
    containerColor = ArenaColors.Primary, contentColor = ArenaColors.PrimaryForeground,
)
@Composable
private fun outlineBtn() = ButtonDefaults.buttonColors(
    containerColor = Color.Transparent, contentColor = ArenaColors.Foreground,
)

/// Sidebar/Drawer-Item (SPEC §5.3).
@Composable
fun SidebarItem(text: String, onClick: () -> Unit = {}) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .semantics { contentDescription = text },
    )
}