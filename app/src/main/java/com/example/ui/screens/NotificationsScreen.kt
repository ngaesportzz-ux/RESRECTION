package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.NotificationType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ResrectionCard
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenTournament: (String) -> Unit,
) {
    var filter by remember { mutableStateOf<NotificationType?>(null) }
    val filtered = remember(notifications, filter) {
        if (filter == null) notifications else notifications.filter { it.type == filter }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("NOTIFICATIONS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("notifications_mark_all_read"),
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("READ ALL", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = filter == null,
                        onClick = { filter = null },
                        label = { Text("ALL", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonContainer,
                            selectedLabelColor = GoldBright,
                            containerColor = ObsidianSurfaceHigh,
                            labelColor = TextSecondary,
                        ),
                    )
                }
                items(NotificationType.entries) { type ->
                    FilterChip(
                        selected = filter == type,
                        onClick = { filter = if (filter == type) null else type },
                        label = { Text(type.label.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonContainer,
                            selectedLabelColor = GoldBright,
                            containerColor = ObsidianSurfaceHigh,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = "All caught up",
                            subtitle = "No notifications in this category yet.",
                            icon = Icons.Outlined.NotificationsNone,
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { nt ->
                        NotificationItemCard(
                            item = nt,
                            onClick = {
                                onMarkRead(nt.id)
                                nt.targetTournamentId?.let(onOpenTournament)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(item: AppNotification, onClick: () -> Unit) {
    val (icon, tint, bg) = when (item.type) {
        NotificationType.TOURNAMENT -> Triple(Icons.Rounded.Campaign, CrimsonBright, CrimsonContainer)
        NotificationType.REGISTRATION -> Triple(Icons.Rounded.CheckCircle, EmeraldLive, EmeraldContainer)
        NotificationType.MATCH_REMINDER -> Triple(Icons.Rounded.Schedule, GoldBright, GoldContainer)
        NotificationType.RESULT -> Triple(Icons.Rounded.EmojiEvents, GoldBright, GoldContainer)
        NotificationType.WALLET -> Triple(Icons.Rounded.AccountBalanceWallet, GoldMetallic, GoldContainer)
        NotificationType.ACCOUNT -> Triple(Icons.Rounded.ManageAccounts, SkyInfo, SkyContainer)
    }

    ResrectionCard(
        onClick = onClick,
        borderColor = if (!item.isRead) GoldDark.copy(alpha = 0.75f) else ObsidianBorder,
        containerColor = if (!item.isRead) Color(0xFF15151E) else ObsidianSurface,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!item.isRead) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(CrimsonBright))
                    }
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                    Text(item.timestampLabel, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                Spacer(Modifier.height(4.dp))
                Text(item.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                if (item.targetTournamentId != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("TAP TO OPEN TOURNAMENT →", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                }
            }
        }
    }
}
