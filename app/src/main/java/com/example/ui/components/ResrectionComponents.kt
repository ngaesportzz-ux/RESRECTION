package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.CrimsonDark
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

@DrawableRes
fun tournamentBannerRes(key: String): Int = when (key) {
    "clash" -> R.drawable.img_mode_clash_1798085870442
    "squad" -> R.drawable.img_mode_squad_1798085871113
    else -> R.drawable.img_hero_tournament_1798085869432
}

@Composable
fun ResrectionEmblem(
    size: Dp = 40.dp,
    showGlow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        if (showGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                CrimsonCore.copy(alpha = 0.42f),
                                GoldMetallic.copy(alpha = 0.14f),
                                Color.Transparent,
                            )
                        )
                    )
            )
        }
        Image(
            painter = painterResource(R.drawable.img_resrection_custom_logo),
            contentDescription = "RESRECTION emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.22f)),
        )
    }
}

@Composable
fun ResrectionCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    borderWidth: Dp = 1.dp,
    containerColor: Color = ObsidianSurface,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = CrimsonCore,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = actionLabel.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldMetallic,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = GoldMetallic,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    backgroundColor: Color,
    pulsingDot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val alpha by if (pulsingDot) {
        rememberInfiniteTransition(label = "pulse").animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
            label = "pulseAlpha",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        if (pulsingDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha)),
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun GoldBadge(text: String, modifier: Modifier = Modifier) {
    StatusPill(
        text = text,
        color = GoldBright,
        backgroundColor = GoldContainer,
        modifier = modifier,
    )
}

@Composable
fun PrimaryCrimsonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CrimsonCore,
            contentColor = TextPrimary,
            disabledContainerColor = ObsidianSurfaceHigh,
            disabledContentColor = TextTertiary,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, GoldMetallic),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = GoldBright,
            containerColor = GoldContainer.copy(alpha = 0.45f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    accent: Color = GoldMetallic,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceHigh)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DemoCreditsNoticeBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GoldContainer.copy(alpha = 0.55f))
            .border(1.dp, GoldDark.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = "Demo credits disclaimer",
            tint = GoldBright,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "DEMO CREDITS ONLY • 1 coin = ₹1 display reference. No real-money deposits, UPI, withdrawals, or cash payouts.",
            style = MaterialTheme.typography.bodySmall,
            color = GoldBright.copy(alpha = 0.92f),
        )
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    ResrectionCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = ObsidianBorder,
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CrimsonContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                GoldOutlineButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun LoadingStatePanel(label: String = "Syncing arena data...", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = CrimsonCore, trackColor = ObsidianSurfaceHigh)
        Spacer(Modifier.height(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonContainer)
            .border(1.dp, CrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.WarningAmber, contentDescription = "Error", tint = CrimsonBright, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@Composable
fun ResrectionWordmark(modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        ResrectionEmblem(size = 34.dp, showGlow = true)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "RESRECTION",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = TextPrimary,
            )
            Text(
                text = "RISE. COMPETE. CONQUER.",
                fontFamily = DisplayFontFamily,
                fontSize = 9.sp,
                letterSpacing = 1.4.sp,
                color = GoldMetallic,
            )
        }
    }
}

data class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

val mainBottomDestinations = listOf(
    BottomNavDestination("home", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavDestination("events", "Events", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_events"),
    BottomNavDestination("ranks", "Ranks", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard, "nav_ranks"),
    BottomNavDestination("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    BottomNavDestination("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
)

@Composable
fun ResrectionBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianVoid)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(ObsidianBorder, CrimsonDark.copy(alpha = 0.8f), GoldDark.copy(alpha = 0.7f), ObsidianBorder)
                    )
                )
        )
        NavigationBar(
            containerColor = ObsidianVoid,
            contentColor = TextPrimary,
            windowInsets = WindowInsets.navigationBars,
        ) {
            mainBottomDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(dest.route) },
                    modifier = Modifier.testTag(dest.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            fontFamily = DisplayFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CrimsonBright,
                        selectedTextColor = GoldBright,
                        indicatorColor = CrimsonContainer,
                        unselectedIconColor = TextTertiary,
                        unselectedTextColor = TextTertiary,
                    ),
                )
            }
        }
    }
}

@Composable
fun ResrectionNavRail(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        containerColor = ObsidianVoid,
        contentColor = TextPrimary,
        header = {
            Spacer(Modifier.height(12.dp))
            ResrectionEmblem(size = 38.dp, showGlow = true)
            Spacer(Modifier.height(12.dp))
        },
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        mainBottomDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                modifier = Modifier.testTag(dest.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                    )
                },
                label = {
                    Text(
                        text = dest.label,
                        fontFamily = DisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CrimsonBright,
                    selectedTextColor = GoldBright,
                    indicatorColor = CrimsonContainer,
                    unselectedIconColor = TextTertiary,
                    unselectedTextColor = TextTertiary,
                ),
            )
        }
    }
}

fun formatCredits(amount: Int): String {
    val absStr = kotlin.math.abs(amount).toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return if (amount < 0) "-$absStr" else absStr
}

fun statusColor(status: com.example.data.model.TournamentStatus): Pair<Color, Color> = when (status) {
    com.example.data.model.TournamentStatus.LIVE -> CrimsonBright to CrimsonContainer
    com.example.data.model.TournamentStatus.OPEN -> EmeraldLive to Color(0xFF0C261E)
    com.example.data.model.TournamentStatus.UPCOMING -> GoldBright to GoldContainer
    com.example.data.model.TournamentStatus.COMPLETED -> TextSecondary to ObsidianSurfaceHigh
    com.example.data.model.TournamentStatus.DRAFT -> Color(0xFFF59E0B) to Color(0xFF2B200B)
}
