package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TournamentStatus
import com.example.ui.components.DemoCreditsNoticeBanner
import com.example.ui.components.GoldBadge
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.ResrectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCredits
import com.example.ui.components.statusColor
import com.example.ui.components.tournamentBannerRes
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ResrectionUiState

@Composable
fun TournamentDetailScreen(
    tournamentId: String,
    uiState: ResrectionUiState,
    onBack: () -> Unit,
    onRegister: (String) -> Unit,
    onCreateTeam: (String, String) -> Unit,
    onJoinTeam: (String) -> Unit,
    onCopyFeedback: () -> Unit,
) {
    val tournament = uiState.tournaments.firstOrNull { it.id == tournamentId }
    if (tournament == null) {
        Box(Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Tournament not found", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
                GoldOutlineButton("Back", onClick = onBack)
            }
        }
        return
    }

    val isRegistered = tournament.id in uiState.registeredTournamentIds
    val (fg, bg) = statusColor(tournament.status)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Schedule", "Team", "Room", "Results")
    val clipboard = LocalClipboardManager.current

    var teamName by remember { mutableStateOf("") }
    var teamTag by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            LazyColumn(
                modifier = Modifier.weight(1f).widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                // Cinematic Hero Banner
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(236.dp)) {
                        Image(
                            painter = painterResource(tournamentBannerRes(tournament.bannerKey)),
                            contentDescription = tournament.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.55f),
                                        Color(0xFF09090D).copy(alpha = 0.72f),
                                        ObsidianVoid,
                                    )
                                )
                            )
                        )
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 34.dp, start = 8.dp)
                                .testTag("detail_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(tournament.status.label, fg, bg, pulsingDot = tournament.status == TournamentStatus.LIVE)
                                GoldBadge(tournament.mode.shortCode)
                                if (isRegistered) StatusPill("REGISTERED", EmeraldLive, Color(0xFF0C261E))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(tournament.title, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                            Text(tournament.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }

                // Key Metrics Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatTile("Prize (Demo)", formatCredits(tournament.prizePoolCredits), GoldBright, Modifier.weight(1f))
                        StatTile("Entry", "${tournament.entryFeeCredits} c", CrimsonBright, Modifier.weight(1f))
                        StatTile("Slots", "${tournament.registeredSlots}/${tournament.maxSlots}", TextPrimary, Modifier.weight(1f))
                    }
                }

                // Section Tab Chips
                item {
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
                                    modifier = Modifier.testTag("detail_tab_${label.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }

                when (selectedTab) {
                    0 -> item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            DemoCreditsNoticeBanner()
                            ResrectionCard {
                                SectionHeader("Match Information")
                                Spacer(Modifier.height(10.dp))
                                Text("Map: ${tournament.mapName}", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text("Start: ${tournament.startTimeLabel}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("Mode: ${tournament.mode.title} (${tournament.mode.teamSize} players/team)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            ResrectionCard {
                                SectionHeader("Tournament Rules", accentColor = GoldMetallic)
                                Spacer(Modifier.height(10.dp))
                                tournament.rules.forEachIndexed { idx, rule ->
                                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Text("${idx + 1}.", fontFamily = MonoFontFamily, color = GoldBright, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(8.dp))
                                        Text(rule, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    1 -> item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SectionHeader("Match Schedule")
                            tournament.schedule.forEach { item ->
                                val (sfg, sbg) = statusColor(item.status)
                                ResrectionCard(contentPadding = PaddingValues(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = GoldMetallic)
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(item.roundTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                Text("${item.mapName} • ${item.timeLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                        }
                                        StatusPill(item.status.label, sfg, sbg)
                                    }
                                }
                            }
                        }
                    }

                    2 -> item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            uiState.currentUser.team?.let { team ->
                                ResrectionCard(borderColor = GoldDark) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = GoldBright)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${team.name} [${team.tag}]", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                            Text("Invite Code: ${team.inviteCode}", fontFamily = MonoFontFamily, color = GoldBright, fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    team.members.forEach { member ->
                                        Text("• $member", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                            }

                            ResrectionCard {
                                SectionHeader("Create Squad / Team")
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = teamName,
                                    onValueChange = { teamName = it },
                                    label = { Text("Team Name") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CrimsonCore,
                                        unfocusedBorderColor = ObsidianBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("team_name_input"),
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = teamTag,
                                    onValueChange = { teamTag = it.take(4) },
                                    label = { Text("Team Tag (e.g. RSX)") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CrimsonCore,
                                        unfocusedBorderColor = ObsidianBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("team_tag_input"),
                                )
                                Spacer(Modifier.height(12.dp))
                                PrimaryCrimsonButton(
                                    text = "Create Team",
                                    onClick = {
                                        onCreateTeam(teamName, teamTag)
                                        teamName = ""
                                        teamTag = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "create_team_button",
                                )
                            }

                            ResrectionCard {
                                SectionHeader("Join Existing Team", accentColor = GoldMetallic)
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = inviteCode,
                                    onValueChange = { inviteCode = it.uppercase() },
                                    label = { Text("Invite Code (e.g. RES-774K)") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldMetallic,
                                        unfocusedBorderColor = ObsidianBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("join_team_code_input"),
                                )
                                Spacer(Modifier.height(12.dp))
                                GoldOutlineButton(
                                    text = "Join Team",
                                    onClick = {
                                        onJoinTeam(inviteCode)
                                        inviteCode = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "join_team_button",
                                )
                            }
                        }
                    }

                    3 -> item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ResrectionCard(borderColor = if (isRegistered && tournament.roomRevealed) GoldMetallic else ObsidianBorder) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (isRegistered && tournament.roomRevealed) Icons.Rounded.Key else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (isRegistered && tournament.roomRevealed) GoldBright else TextSecondary,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("MATCH ROOM CREDENTIALS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                }
                                Spacer(Modifier.height(14.dp))
                                if (!isRegistered) {
                                    Text(
                                        "Register for this tournament to unlock verified room credentials when the lobby opens.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                } else if (!tournament.roomRevealed) {
                                    Text(
                                        "Credentials are encrypted server-side and unlock automatically 15 minutes before match start.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GoldBright,
                                    )
                                } else {
                                    RoomCredentialBox("ROOM ID", tournament.roomId) {
                                        clipboard.setText(AnnotatedString(tournament.roomId))
                                        onCopyFeedback()
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    RoomCredentialBox("PASSWORD", tournament.roomPassword) {
                                        clipboard.setText(AnnotatedString(tournament.roomPassword))
                                        onCopyFeedback()
                                    }
                                }
                            }
                        }
                    }

                    4 -> item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SectionHeader("Results & Standings", accentColor = GoldMetallic)
                            if (tournament.results.isEmpty()) {
                                ResrectionCard {
                                    Text(
                                        "Final standings will appear here after admin verification.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                }
                            } else {
                                ResrectionCard {
                                    tournament.results.forEachIndexed { idx, row ->
                                        if (idx > 0) HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "#${row.rank}",
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (row.rank == 1) GoldBright else TextSecondary,
                                                modifier = Modifier.width(36.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(row.playerOrTeam, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                Text("${row.kills} kills • ${row.placementPts} pos pts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("${row.totalPts} PTS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("+${formatCredits(row.rewardCredits)} c", fontFamily = MonoFontFamily, fontSize = 11.sp, color = GoldBright)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Sticky Registration Action Bar
            Surface(
                color = ObsidianSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("ENTRY (DEMO)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            "${tournament.entryFeeCredits} COINS",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = GoldBright,
                        )
                    }
                    if (isRegistered) {
                        GoldOutlineButton(
                            text = "Registered • Room",
                            icon = Icons.Rounded.CheckCircle,
                            onClick = { selectedTab = 3 },
                            testTag = "detail_registered_button",
                        )
                    } else {
                        PrimaryCrimsonButton(
                            text = if (tournament.status == TournamentStatus.COMPLETED) "Match Ended" else "Register Now",
                            enabled = tournament.status != TournamentStatus.COMPLETED && tournament.registeredSlots < tournament.maxSlots,
                            onClick = { onRegister(tournament.id) },
                            testTag = "detail_register_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomCredentialBox(label: String, value: String, onCopy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceHigh)
            .border(1.dp, GoldDark.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
            Text(value, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = GoldBright)
        }
    }
}
