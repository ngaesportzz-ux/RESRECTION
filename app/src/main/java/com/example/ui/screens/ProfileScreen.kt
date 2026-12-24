package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GoldBadge
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.ResrectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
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
fun ProfileScreen(
    uiState: ResrectionUiState,
    onUpdateProfile: (String, String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenAdmin: () -> Unit,
    contentPadding: PaddingValues,
) {
    val player = uiState.currentUser
    var showEditDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().background(ObsidianVoid),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Hero Player Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, GoldDark.copy(alpha = 0.7f)),
                    color = ObsidianSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.verticalGradient(listOf(Color(0xFF280B13), ObsidianSurface))
                        )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Image(
                                        painter = painterResource(R.drawable.img_player_avatar_1798085869678),
                                        contentDescription = "Player avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, GoldMetallic, CircleShape),
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(player.username.uppercase(), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = GoldBright, modifier = Modifier.size(18.dp))
                                        }
                                        Text(player.rankTier, style = MaterialTheme.typography.bodySmall, color = GoldBright)
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            GoldBadge("#${player.globalRank} GLOBAL")
                                            StatusPill(player.role.label, CrimsonBright, CrimsonContainer)
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { showEditDialog = true },
                                    modifier = Modifier.testTag("profile_edit_button"),
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = GoldBright)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianSurfaceHigh)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("FREE FIRE PLAYER ID", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(player.freeFireId, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                    }
                                }
                                StatusPill("BOUND", EmeraldLive, EmeraldContainer)
                            }
                        }
                    }
                }
            }

            // Action Buttons (Account Settings, Auth, Role-Protected Admin Console)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GoldOutlineButton(
                        text = "Settings",
                        icon = Icons.Outlined.Settings,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_settings_button",
                    )
                    GoldOutlineButton(
                        text = if (uiState.isAuthenticated) "Switch Auth" else "Sign In",
                        icon = Icons.Outlined.Login,
                        onClick = onOpenLogin,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_auth_button",
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryCrimsonButton(
                    text = if (uiState.isAdmin) "Open Admin Console" else "Admin Console (Role Protected)",
                    icon = Icons.Outlined.AdminPanelSettings,
                    onClick = onOpenAdmin,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_admin_button",
                )
            }

            // Career Stats Grid
            item {
                SectionHeader("Operator Statistics")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile("Matches", "${player.matchesPlayed}", TextPrimary, Modifier.weight(1f))
                    StatTile("Wins", "${player.wins}", GoldBright, Modifier.weight(1f))
                    StatTile("Kills", "${player.totalKills}", CrimsonBright, Modifier.weight(1f))
                    StatTile("K/D", player.kdRatio, EmeraldLive, Modifier.weight(1f))
                }
            }

            // Team Info
            player.team?.let { team ->
                item {
                    SectionHeader("Squad Roster", accentColor = GoldMetallic)
                    Spacer(Modifier.height(10.dp))
                    ResrectionCard(borderColor = GoldDark.copy(alpha = 0.55f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("${team.name} [${team.tag}]", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Text("Code: ${team.inviteCode} • ${team.members.size}/${team.maxMembers} Members", style = MaterialTheme.typography.bodySmall, color = GoldBright)
                                }
                            }
                            Text("${team.wins} WINS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = CrimsonBright)
                        }
                        Spacer(Modifier.height(10.dp))
                        team.members.forEach { m ->
                            Text("• $m", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }

            // Achievements
            item {
                SectionHeader("Achievements")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    player.achievements.forEach { ach ->
                        ResrectionCard(
                            borderColor = if (ach.unlocked) GoldDark.copy(alpha = 0.7f) else ObsidianBorder,
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (ach.unlocked) GoldContainer else ObsidianSurfaceHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = if (ach.unlocked) GoldBright else TextTertiary,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(ach.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                StatusPill(
                                    text = if (ach.unlocked) "UNLOCKED" else ach.progressText,
                                    color = if (ach.unlocked) GoldBright else TextSecondary,
                                    backgroundColor = if (ach.unlocked) GoldContainer else ObsidianSurfaceHigh,
                                )
                            }
                        }
                    }
                }
            }

            // Tournament History
            item {
                SectionHeader("Tournament History", accentColor = GoldMetallic)
                Spacer(Modifier.height(10.dp))
                ResrectionCard {
                    player.matchHistory.forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.tournamentTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${item.mode.title} • ${item.dateLabel} • ${item.kills} Kills", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "RANK #${item.placement}",
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.placement == 1) GoldBright else TextPrimary,
                                )
                                Text(
                                    text = "+${item.rewardCredits} demo c",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = EmeraldLive,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var newName by remember { mutableStateOf(player.username) }
        var newFfId by remember { mutableStateOf(player.freeFireId) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("EDIT OPERATOR PROFILE", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Username") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonCore,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_username_input"),
                    )
                    OutlinedTextField(
                        value = newFfId,
                        onValueChange = { newFfId = it.filter(Char::isDigit) },
                        label = { Text("Free Fire Player ID") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldMetallic,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_ffid_input"),
                    )
                }
            },
            confirmButton = {
                PrimaryCrimsonButton(
                    text = "Save",
                    onClick = {
                        onUpdateProfile(newName, newFfId)
                        showEditDialog = false
                    },
                    testTag = "save_profile_button",
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }
}
