package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameModeType
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.ui.components.DemoCreditsNoticeBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldBadge
import com.example.ui.components.ResrectionCard
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ResrectionUiState

@Composable
fun EventsScreen(
    uiState: ResrectionUiState,
    onSelectMode: (GameModeType?) -> Unit,
    onOpenTournament: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<TournamentStatus?>(null) }

    val published = remember(uiState.tournaments) { uiState.tournaments.filter { it.isPublished } }
    val filtered = remember(published, uiState.selectedModeFilter, statusFilter, query) {
        published.filter { t ->
            (uiState.selectedModeFilter == null || t.mode == uiState.selectedModeFilter) &&
                (statusFilter == null || t.status == statusFilter) &&
                (query.isBlank() || t.title.contains(query, ignoreCase = true) || t.mapName.contains(query, ignoreCase = true))
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "ARENA DIRECTORY",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldMetallic,
                    )
                    Text(
                        text = "EVENTS & MODES",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search tournaments or maps...", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldMetallic) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonCore,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianSurfaceHigh,
                        unfocusedContainerColor = ObsidianSurfaceHigh,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("events_search_input"),
                )
            }

            // Dedicated Game Mode Chips (All + Solo, Duo, Squad, Clash Squad, Lone Wolf)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedModeFilter == null,
                            onClick = { onSelectMode(null) },
                            label = { Text("ALL MODES", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonContainer,
                                selectedLabelColor = GoldBright,
                                containerColor = ObsidianSurfaceHigh,
                                labelColor = TextSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.selectedModeFilter == null,
                                selectedBorderColor = CrimsonBright,
                                borderColor = ObsidianBorder,
                            ),
                        )
                    }
                    items(GameModeType.entries) { mode ->
                        val selected = uiState.selectedModeFilter == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMode(if (selected) null else mode) },
                            label = { Text(mode.title.uppercase(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonContainer,
                                selectedLabelColor = GoldBright,
                                containerColor = ObsidianSurfaceHigh,
                                labelColor = TextSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                selectedBorderColor = CrimsonBright,
                                borderColor = ObsidianBorder,
                            ),
                            modifier = Modifier.testTag("events_mode_chip_${mode.name.lowercase()}"),
                        )
                    }
                }
            }

            // Status filter row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "ALL",
                        TournamentStatus.LIVE to "LIVE",
                        TournamentStatus.OPEN to "OPEN",
                        TournamentStatus.UPCOMING to "UPCOMING",
                        TournamentStatus.COMPLETED to "RESULTS",
                    ).forEach { (st, lbl) ->
                        item {
                            FilterChip(
                                selected = statusFilter == st,
                                onClick = { statusFilter = st },
                                label = { Text(lbl, fontFamily = DisplayFontFamily, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF261F0D),
                                    selectedLabelColor = GoldBright,
                                    containerColor = Color.Transparent,
                                    labelColor = TextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = statusFilter == st,
                                    selectedBorderColor = GoldMetallic,
                                    borderColor = ObsidianBorder,
                                ),
                            )
                        }
                    }
                }
            }

            item { DemoCreditsNoticeBanner() }

            // Separate mode section header when viewing specific mode
            if (uiState.selectedModeFilter != null) {
                val activeMode = uiState.selectedModeFilter
                item {
                    SectionHeader(title = "${activeMode.title} — ${activeMode.subtitle}")
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No matching tournaments",
                        subtitle = "Try clearing your mode filter or search keyword to explore open lobbies.",
                        icon = Icons.Outlined.EmojiEvents,
                        actionLabel = "Reset Filters",
                        onAction = {
                            onSelectMode(null)
                            statusFilter = null
                            query = ""
                        },
                    )
                }
            } else {
                // Group cleanly by mode when showing all
                if (uiState.selectedModeFilter == null && statusFilter == null && query.isBlank()) {
                    GameModeType.entries.forEach { mode ->
                        val group = filtered.filter { it.mode == mode }
                        if (group.isNotEmpty()) {
                            item(key = "hdr_${mode.name}") {
                                SectionHeader(
                                    title = "${mode.title} Arena",
                                    accentColor = if (mode == GameModeType.CLASH_SQUAD || mode == GameModeType.LONE_WOLF) GoldMetallic else CrimsonCore,
                                )
                            }
                            items(group, key = { it.id }) { tournament ->
                                TournamentDirectoryCard(
                                    tournament = tournament,
                                    isRegistered = tournament.id in uiState.registeredTournamentIds,
                                    onClick = { onOpenTournament(tournament.id) },
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { tournament ->
                        TournamentDirectoryCard(
                            tournament = tournament,
                            isRegistered = tournament.id in uiState.registeredTournamentIds,
                            onClick = { onOpenTournament(tournament.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentDirectoryCard(
    tournament: Tournament,
    isRegistered: Boolean,
    onClick: () -> Unit,
) {
    val (fg, bg) = statusColor(tournament.status)
    val fill = (tournament.registeredSlots.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    ResrectionCard(
        onClick = onClick,
        borderColor = if (isRegistered) GoldDark else ObsidianBorder,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.fillMaxWidth().testTag("tournament_card_${tournament.id}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
            Image(
                painter = painterResource(tournamentBannerRes(tournament.bannerKey)),
                contentDescription = tournament.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.2f), Color(0xFF0B0B10).copy(alpha = 0.92f))
                    )
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(tournament.status.label, fg, bg, pulsingDot = tournament.status == TournamentStatus.LIVE)
                    if (isRegistered) StatusPill("REGISTERED", EmeraldLive, Color(0xFF0C261E))
                }
                GoldBadge(tournament.mode.shortCode)
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${tournament.mapName} • ${tournament.startTimeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("PRIZE POOL (DEMO)", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                    Text(
                        "${formatCredits(tournament.prizePoolCredits)} COINS",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GoldBright,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ENTRY FEE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        "${tournament.entryFeeCredits} COINS",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CrimsonBright,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("CAPACITY", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        "${tournament.registeredSlots}/${tournament.maxSlots}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { fill },
                color = if (fill >= 0.9f) CrimsonBright else GoldMetallic,
                trackColor = ObsidianSurfaceHigh,
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
            )
        }
    }
}
