package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameModeType
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.ui.components.GoldBadge
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.ResrectionCard
import com.example.ui.components.ResrectionWordmark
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
fun HomeScreen(
    uiState: ResrectionUiState,
    onOpenTournament: (String) -> Unit,
    onOpenMode: (GameModeType) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenRanks: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    contentPadding: PaddingValues,
) {
    val publishedTournaments = uiState.tournaments.filter { it.isPublished }
    val featured = publishedTournaments.filter { it.isFeatured }
    val upcoming = publishedTournaments.filter {
        it.status == TournamentStatus.OPEN || it.status == TournamentStatus.UPCOMING || it.status == TournamentStatus.LIVE
    }.take(4)
    val pinnedAnnouncement = uiState.announcements.firstOrNull { it.pinned } ?: uiState.announcements.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ResrectionWordmark()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationCount > 0) {
                                        Badge(containerColor = CrimsonCore, contentColor = TextPrimary) {
                                            Text("${uiState.unreadNotificationCount}", fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("home_profile_avatar"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_player_avatar_1798085869678),
                                contentDescription = "Player avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, GoldMetallic, CircleShape),
                            )
                        }
                    }
                }
            }

            // Player Greeting Banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WELCOME BACK, OPERATOR",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = uiState.currentUser.username.uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    GoldBadge("#${uiState.currentUser.globalRank} GLOBAL")
                }
            }

            // Featured Hero Carousel
            if (featured.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp),
                    ) {
                        items(featured, key = { it.id }) { tournament ->
                            FeaturedTournamentHeroCard(
                                tournament = tournament,
                                isRegistered = tournament.id in uiState.registeredTournamentIds,
                                onClick = { onOpenTournament(tournament.id) },
                                modifier = Modifier.width(316.dp),
                            )
                        }
                    }
                }
            }

            // Wallet Vault Summary Strip
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldDark.copy(alpha = 0.75f)),
                    color = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenWallet)
                        .testTag("home_wallet_card"),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.horizontalGradient(
                                listOf(GoldContainer.copy(alpha = 0.65f), ObsidianSurface, CrimsonContainer.copy(alpha = 0.45f))
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GoldContainer)
                                        .border(1.dp, GoldMetallic.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = GoldBright)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "DEMO WALLET BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                    )
                                    Text(
                                        text = "${formatCredits(uiState.wallet.totalCredits)} COINS",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "1 coin = ₹1 display ref • Fictional credits",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                            StatusPill(
                                text = "WALLET",
                                color = GoldBright,
                                backgroundColor = ObsidianVoid,
                            )
                        }
                    }
                }
            }

            // Game Mode Shortcuts (All 5 required modes)
            item {
                SectionHeader(
                    title = "Game Modes",
                    actionLabel = "All",
                    onActionClick = onOpenEvents,
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.gameModeConfigs, key = { it.mode.name }) { config ->
                        GameModeShortcutCard(
                            mode = config.mode,
                            activeCount = config.activeTournaments,
                            enabled = config.isEnabled,
                            onClick = { onOpenMode(config.mode) },
                        )
                    }
                }
            }

            // Pinned Announcement
            if (pinnedAnnouncement != null) {
                item {
                    ResrectionCard(
                        borderColor = CrimsonCore.copy(alpha = 0.45f),
                        containerColor = CrimsonContainer.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp),
                        onClick = onOpenNotifications,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pinnedAnnouncement.title.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = pinnedAnnouncement.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming & Live Matches
            item {
                SectionHeader(
                    title = "Upcoming Matches",
                    actionLabel = "Events",
                    onActionClick = onOpenEvents,
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    upcoming.forEach { t ->
                        UpcomingMatchRowCard(
                            tournament = t,
                            isRegistered = t.id in uiState.registeredTournamentIds,
                            onClick = { onOpenTournament(t.id) },
                        )
                    }
                }
            }

            // Leaderboard Preview
            item {
                SectionHeader(
                    title = "Leaderboard Preview",
                    accentColor = GoldMetallic,
                    actionLabel = "Ranks",
                    onActionClick = onOpenRanks,
                )
                Spacer(Modifier.height(12.dp))
                ResrectionCard(borderColor = GoldDark.copy(alpha = 0.45f)) {
                    uiState.leaderboard.take(3).forEachIndexed { idx, entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when (idx) {
                                            0 -> GoldContainer
                                            1 -> ObsidianSurfaceHigh
                                            else -> CrimsonContainer
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when (idx) {
                                            0 -> GoldBright
                                            1 -> Color(0xFFB8C0CC)
                                            else -> CrimsonBright
                                        },
                                        RoundedCornerShape(8.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (idx == 0) GoldBright else TextPrimary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "[${entry.teamTag}] • ${entry.wins} Wins • ${entry.kills} Kills",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            Text(
                                text = "${formatCredits(entry.points)} PTS",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GoldBright,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedTournamentHeroCard(
    tournament: Tournament,
    isRegistered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (statusFg, statusBg) = statusColor(tournament.status)
    val fillRatio = (tournament.registeredSlots.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.2.dp,
            if (tournament.status == TournamentStatus.LIVE) CrimsonCore else GoldDark.copy(alpha = 0.7f),
        ),
        color = ObsidianSurface,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("featured_card_${tournament.id}"),
    ) {
        Box(modifier = Modifier.height(216.dp)) {
            Image(
                painter = painterResource(tournamentBannerRes(tournament.bannerKey)),
                contentDescription = tournament.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color(0xFF0A0A0E).copy(alpha = 0.76f),
                                Color(0xFF08080A).copy(alpha = 0.96f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = tournament.status.label,
                        color = statusFg,
                        backgroundColor = statusBg.copy(alpha = 0.92f),
                        pulsingDot = tournament.status == TournamentStatus.LIVE,
                    )
                    GoldBadge(tournament.mode.shortCode)
                }

                Column {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${tournament.mapName} • ${tournament.startTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column {
                            Text("PRIZE POOL (DEMO)", style = MaterialTheme.typography.labelSmall, color = GoldMetallic)
                            Text(
                                text = "${formatCredits(tournament.prizePoolCredits)} COINS",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = GoldBright,
                            )
                        }
                        PrimaryCrimsonButton(
                            text = if (isRegistered) "Lobby" else "Join",
                            onClick = onClick,
                            testTag = "hero_join_${tournament.id}",
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${tournament.registeredSlots}/${tournament.maxSlots} SLOTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "ENTRY ${tournament.entryFeeCredits} COINS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonBright,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { fillRatio },
                        color = CrimsonBright,
                        trackColor = ObsidianSurfaceHigh,
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    )
                }
            }
        }
    }
}

private fun modeIcon(mode: GameModeType): ImageVector = when (mode) {
    GameModeType.SOLO -> Icons.Rounded.Person
    GameModeType.DUO -> Icons.Rounded.Groups
    GameModeType.SQUAD -> Icons.Rounded.MilitaryTech
    GameModeType.CLASH_SQUAD -> Icons.Rounded.Whatshot
    GameModeType.LONE_WOLF -> Icons.Rounded.SportsEsports
}

@Composable
private fun GameModeShortcutCard(
    mode: GameModeType,
    activeCount: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, if (enabled) ObsidianBorder else CrimsonDarkHint),
        modifier = Modifier
            .width(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("mode_shortcut_${mode.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) CrimsonContainer else ObsidianSurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = modeIcon(mode),
                    contentDescription = mode.title,
                    tint = if (enabled) CrimsonBright else TextTertiary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = mode.title.uppercase(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (enabled) TextPrimary else TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (enabled) "$activeCount lobbies" else "Offline",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) GoldMetallic else TextTertiary,
            )
        }
    }
}

private val CrimsonDarkHint = Color(0xFF3A1620)

@Composable
private fun UpcomingMatchRowCard(
    tournament: Tournament,
    isRegistered: Boolean,
    onClick: () -> Unit,
) {
    val (fg, bg) = statusColor(tournament.status)
    ResrectionCard(
        onClick = onClick,
        borderColor = if (isRegistered) GoldDark.copy(alpha = 0.6f) else ObsidianBorder,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(tournamentBannerRes(tournament.bannerKey)),
                contentDescription = tournament.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(tournament.status.label, fg, bg, pulsingDot = tournament.status == TournamentStatus.LIVE)
                    if (isRegistered) {
                        StatusPill("JOINED", EmeraldLive, Color(0xFF0C261E))
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${tournament.mode.title} • ${tournament.startTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("PRIZE", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                Text(
                    text = formatCredits(tournament.prizePoolCredits),
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GoldBright,
                )
                Text(
                    text = "${tournament.registeredSlots}/${tournament.maxSlots}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
