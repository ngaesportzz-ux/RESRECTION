package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LeaderboardEntry
import com.example.data.model.RankHistoryPoint
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldBadge
import com.example.ui.components.ResrectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCredits
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.DisplayFontFamily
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
fun LeaderboardScreen(
    uiState: ResrectionUiState,
    contentPadding: PaddingValues,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 Global, 1 Tournament, 2 History
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(uiState.leaderboard, selectedTab, searchQuery) {
        val base = if (selectedTab == 1) {
            uiState.leaderboard.filter { it.tournamentId == "trn_apex_s5" }
        } else uiState.leaderboard
        base.filter {
            searchQuery.isBlank() ||
                it.username.contains(searchQuery, ignoreCase = true) ||
                it.teamTag.contains(searchQuery, ignoreCase = true)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("COMPETITIVE STANDINGS", style = MaterialTheme.typography.labelMedium, color = GoldMetallic)
                        Text("LEADERBOARD", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                    }
                    GoldBadge("SEASON 5")
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Global", "Apex S5", "My History").forEachIndexed { idx, label ->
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
                            modifier = Modifier.testTag("ranks_tab_${idx}"),
                        )
                    }
                }
            }

            if (selectedTab == 2) {
                item {
                    SectionHeader("Ranking Progression", accentColor = GoldMetallic)
                    Spacer(Modifier.height(10.dp))
                    RankHistoryChartCard(uiState.rankHistory)
                }
                item {
                    SectionHeader("Weekly Breakdown")
                    Spacer(Modifier.height(10.dp))
                    ResrectionCard {
                        uiState.rankHistory.reversed().forEachIndexed { idx, point ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(point.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("Rank #${point.rank}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = CrimsonBright)
                                Text("${formatCredits(point.points)} PTS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = GoldBright)
                            }
                        }
                    }
                }
            } else {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search operator or team tag...", color = TextSecondary) },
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
                        modifier = Modifier.fillMaxWidth().testTag("ranks_search_input"),
                    )
                }

                if (searchQuery.isBlank() && filtered.size >= 3) {
                    item { PodiumRow(filtered.take(3)) }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = "No operators found",
                            subtitle = "Try another gamertag or squad tag.",
                            icon = Icons.Outlined.Leaderboard,
                        )
                    }
                } else {
                    items(filtered, key = { it.uid }) { entry ->
                        LeaderboardRowCard(
                            entry = entry,
                            isCurrentUser = entry.uid == uiState.currentUser.uid,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumRow(topThree: List<LeaderboardEntry>) {
    val ordered = listOf(topThree[1], topThree[0], topThree[2])
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        ordered.forEachIndexed { idx, entry ->
            val isFirst = idx == 1
            val accent = when (idx) {
                1 -> GoldBright
                0 -> Color(0xFFC0C8D4)
                else -> CrimsonBright
            }
            val bg = when (idx) {
                1 -> GoldContainer.copy(alpha = 0.7f)
                0 -> ObsidianSurfaceHigh
                else -> CrimsonContainer.copy(alpha = 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(if (isFirst) 1.5.dp else 1.dp, accent.copy(alpha = 0.8f)),
                modifier = Modifier.weight(1f).height(if (isFirst) 150.dp else 128.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "#${entry.rank}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isFirst) 22.sp else 18.sp,
                        color = accent,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = entry.username,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text("[${entry.teamTag}]", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text(
                        text = "${formatCredits(entry.points)} PTS",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(entry: LeaderboardEntry, isCurrentUser: Boolean) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrentUser) CrimsonContainer.copy(alpha = 0.45f) else ObsidianSurface,
        border = BorderStroke(1.dp, if (isCurrentUser) CrimsonBright else ObsidianBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ObsidianSurfaceHigh)
                    .border(1.dp, if (entry.rank <= 3) GoldMetallic else ObsidianBorder, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${entry.rank}",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.rank <= 3) GoldBright else TextPrimary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = entry.username,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isCurrentUser) {
                        Text("YOU", fontFamily = DisplayFontFamily, fontSize = 10.sp, color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "[${entry.teamTag}] • ${entry.mode.title} • ${entry.wins}W / ${entry.kills}K",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCredits(entry.points),
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = GoldBright,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (icon, tint) = when {
                        entry.delta > 0 -> Icons.Rounded.ArrowUpward to EmeraldLive
                        entry.delta < 0 -> Icons.Rounded.ArrowDownward to CrimsonBright
                        else -> Icons.Rounded.Remove to TextTertiary
                    }
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
                    Text(
                        text = if (entry.delta == 0) "0" else kotlin.math.abs(entry.delta).toString(),
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = tint,
                    )
                }
            }
        }
    }
}

@Composable
private fun RankHistoryChartCard(points: List<RankHistoryPoint>) {
    ResrectionCard(borderColor = GoldDark.copy(alpha = 0.6f)) {
        Text("POINTS TRAJECTORY", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
        Spacer(Modifier.height(12.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            if (points.size < 2) return@Canvas
            val minPts = (points.minOf { it.points } - 200).toFloat()
            val maxPts = (points.maxOf { it.points } + 200).toFloat()
            val span = (maxPts - minPts).coerceAtLeast(1f)
            val stepX = size.width / (points.size - 1).coerceAtLeast(1)

            // Subtle horizontal grid lines
            for (i in 0..3) {
                val y = size.height * (i / 3f)
                drawLine(Color(0xFF232330), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
            }

            val linePath = Path()
            val fillPath = Path()
            points.forEachIndexed { idx, pt ->
                val x = idx * stepX
                val y = size.height - ((pt.points - minPts) / span) * size.height
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                fillPath,
                brush = Brush.verticalGradient(listOf(CrimsonCore.copy(alpha = 0.35f), Color.Transparent)),
            )
            drawPath(
                linePath,
                brush = Brush.horizontalGradient(listOf(CrimsonBright, GoldBright)),
                style = Stroke(width = 6f, cap = StrokeCap.Round),
            )
            points.forEachIndexed { idx, pt ->
                val x = idx * stepX
                val y = size.height - ((pt.points - minPts) / span) * size.height
                drawCircle(ObsidianVoid, radius = 9f, center = Offset(x, y))
                drawCircle(GoldBright, radius = 6f, center = Offset(x, y))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { pt ->
                Text(pt.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}
