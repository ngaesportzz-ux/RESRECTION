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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameModeType
import com.example.ui.components.GoldBadge
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.ResrectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCredits
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.ResrectionUiState

@Composable
fun AdminScreen(
    uiState: ResrectionUiState,
    onBack: () -> Unit,
    onToggleDemoAdminRole: () -> Unit,
    onToggleTournamentPublish: (String) -> Unit,
    onCreateTournament: (String, GameModeType, Int, Int, Int) -> Unit,
    onToggleMode: (GameModeType) -> Unit,
    onUpdateMatchRoom: (String, String, String, Boolean) -> Unit,
    onTogglePlayerFlag: (String) -> Unit,
    onAdjustPoints: (String, Int) -> Unit,
    onPostAnnouncement: (String, String, Boolean) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tournaments", "Modes", "Matches", "Players", "Ranks", "Alerts", "Audit")
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 800.dp).fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("ADMIN CONSOLE", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("RBAC Protected • Server-Rule Ready", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                    }
                }
                GoldBadge(uiState.currentUser.role.label)
            }

            if (!uiState.isAdmin) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ResrectionCard(borderColor = CrimsonCore, contentPadding = PaddingValues(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(14.dp))
                            Text("ROLE-PROTECTED AREA", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Production access requires Firebase custom claim role == 'ADMIN'. Use the preview toggle below to test all admin modules in local demo mode.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Spacer(Modifier.height(18.dp))
                            PrimaryCrimsonButton(
                                text = "Enable Demo Admin Preview",
                                icon = Icons.Rounded.AdminPanelSettings,
                                onClick = onToggleDemoAdminRole,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "enable_demo_admin_button",
                            )
                        }
                    }
                }
                return@Column
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tabs.forEachIndexed { idx, label ->
                    item {
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonContainer,
                                selectedLabelColor = GoldBright,
                                containerColor = ObsidianSurfaceHigh,
                                labelColor = TextSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTab == idx,
                                selectedBorderColor = CrimsonBright,
                                borderColor = ObsidianBorder,
                            ),
                            modifier = Modifier.testTag("admin_tab_${label.lowercase()}"),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (selectedTab) {
                    // 0. TOURNAMENTS
                    0 -> {
                        item {
                            PrimaryCrimsonButton(
                                text = "Publish New Tournament",
                                icon = Icons.Rounded.Add,
                                onClick = { showCreateDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "admin_create_tournament_button",
                            )
                        }
                        items(uiState.tournaments, key = { it.id }) { t ->
                            ResrectionCard(borderColor = if (t.isPublished) GoldDark.copy(alpha = 0.55f) else ObsidianBorder) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            "${t.mode.title} • ${t.registeredSlots}/${t.maxSlots} slots • ${formatCredits(t.prizePoolCredits)} c",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Switch(
                                            checked = t.isPublished,
                                            onCheckedChange = { onToggleTournamentPublish(t.id) },
                                            colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = CrimsonContainer),
                                        )
                                        Text(
                                            if (t.isPublished) "LIVE" else "DRAFT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (t.isPublished) EmeraldLive else AmberPending,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 1. MODES
                    1 -> items(uiState.gameModeConfigs, key = { it.mode.name }) { cfg ->
                        ResrectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${cfg.mode.title.uppercase()} (${cfg.mode.shortCode})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("Maps: ${cfg.mapPool} • Cap: ${cfg.defaultMaxSlots}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Switch(
                                    checked = cfg.isEnabled,
                                    onCheckedChange = { onToggleMode(cfg.mode) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = CrimsonContainer),
                                )
                            }
                        }
                    }

                    // 2. MATCHES (Room ID / Password Management)
                    2 -> items(uiState.tournaments.filter { it.isPublished }, key = { "m_${it.id}" }) { t ->
                        var roomId by remember(t.id) { mutableStateOf(t.roomId) }
                        var roomPass by remember(t.id) { mutableStateOf(t.roomPassword) }
                        var revealed by remember(t.id) { mutableStateOf(t.roomRevealed) }
                        ResrectionCard {
                            Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = roomId,
                                    onValueChange = { roomId = it },
                                    label = { Text("Room ID") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = roomPass,
                                    onValueChange = { roomPass = it },
                                    label = { Text("Password") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = revealed, onCheckedChange = { revealed = it })
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reveal to Players", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                GoldOutlineButton(
                                    text = "Save Room",
                                    onClick = { onUpdateMatchRoom(t.id, roomId, roomPass, revealed) },
                                )
                            }
                        }
                    }

                    // 3. PLAYERS
                    3 -> items(uiState.managedPlayers, key = { it.uid }) { p ->
                        ResrectionCard(borderColor = if (p.isFlagged) CrimsonBright else ObsidianBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(p.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        if (p.isFlagged) StatusPill("FLAGGED", CrimsonBright, CrimsonContainer)
                                    }
                                    Text("FF UID: ${p.freeFireId} • Role: ${p.role.label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                GoldOutlineButton(
                                    text = if (p.isFlagged) "Clear" else "Flag",
                                    onClick = { onTogglePlayerFlag(p.uid) },
                                )
                            }
                        }
                    }

                    // 4. LEADERBOARD MANAGEMENT
                    4 -> items(uiState.leaderboard, key = { "lb_${it.uid}" }) { entry ->
                        ResrectionCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("#${entry.rank} ${entry.username}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${formatCredits(entry.points)} PTS • [${entry.teamTag}]", fontFamily = MonoFontFamily, fontSize = 12.sp, color = GoldBright)
                                }
                                Row {
                                    IconButton(onClick = { onAdjustPoints(entry.uid, -25) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Subtract 25 points", tint = CrimsonBright)
                                    }
                                    IconButton(onClick = { onAdjustPoints(entry.uid, 25) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add 25 points", tint = EmeraldLive)
                                    }
                                }
                            }
                        }
                    }

                    // 5. ANNOUNCEMENTS
                    5 -> item {
                        var title by remember { mutableStateOf("") }
                        var body by remember { mutableStateOf("") }
                        var pinned by remember { mutableStateOf(true) }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResrectionCard {
                                SectionHeader("Broadcast Announcement")
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Headline") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_announcement_title"),
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = body,
                                    onValueChange = { body = it },
                                    label = { Text("Message Body") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_announcement_body"),
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                                    Spacer(Modifier.width(8.dp))
                                    Text("Pin to Home Dashboard", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Spacer(Modifier.height(10.dp))
                                PrimaryCrimsonButton(
                                    text = "Publish Broadcast",
                                    onClick = {
                                        onPostAnnouncement(title, body, pinned)
                                        title = ""
                                        body = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_publish_announcement_button",
                                )
                            }
                            uiState.announcements.forEach { an ->
                                ResrectionCard {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(an.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        if (an.pinned) GoldBadge("PINNED")
                                    }
                                    Text(an.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(an.publishedAt, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                }
                            }
                        }
                    }

                    // 6. AUDIT LOGS
                    6 -> items(uiState.auditLogs, key = { it.id }) { log ->
                        val (fg, bg) = when (log.severity) {
                            "CRITICAL" -> CrimsonBright to CrimsonContainer
                            "WARN" -> AmberPending to AmberContainer
                            else -> EmeraldLive to EmeraldContainer
                        }
                        ResrectionCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.action, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                                    Text("${log.actor} → ${log.target}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(log.timestampLabel, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                }
                                StatusPill(log.severity, fg, bg)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var mode by remember { mutableStateOf(GameModeType.SQUAD) }
        var entry by remember { mutableStateOf("50") }
        var prize by remember { mutableStateOf("5000") }
        var slots by remember { mutableStateOf("48") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("CREATE TOURNAMENT", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameModeType.entries) { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = { mode = m },
                                label = { Text(m.shortCode, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = GoldBright),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = entry,
                            onValueChange = { entry = it.filter(Char::isDigit) },
                            label = { Text("Entry c") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        )
                        OutlinedTextField(
                            value = prize,
                            onValueChange = { prize = it.filter(Char::isDigit) },
                            label = { Text("Prize c") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        )
                        OutlinedTextField(
                            value = slots,
                            onValueChange = { slots = it.filter(Char::isDigit) },
                            label = { Text("Slots") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        )
                    }
                }
            },
            confirmButton = {
                PrimaryCrimsonButton(
                    text = "Publish",
                    onClick = {
                        onCreateTournament(title, mode, entry.toIntOrNull() ?: 50, prize.toIntOrNull() ?: 5000, slots.toIntOrNull() ?: 48)
                        showCreateDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}
