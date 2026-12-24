package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NotificationType
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionStatus
import com.example.data.model.WalletTransaction
import com.example.ui.components.DemoCreditsNoticeBanner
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
fun WalletScreen(
    uiState: ResrectionUiState,
    onRequestDemoCredits: (Int, TransactionCategory) -> Unit,
    contentPadding: PaddingValues,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 History, 1 Statements, 2 Alerts
    var showAddCoinsDialog by remember { mutableStateOf(false) }

    val wallet = uiState.wallet
    val totalIn = uiState.transactions.filter { it.amountCredits > 0 }.sumOf { it.amountCredits }
    val totalOut = uiState.transactions.filter { it.amountCredits < 0 }.sumOf { -it.amountCredits }
    val walletAlerts = uiState.notifications.filter { it.type == NotificationType.WALLET }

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
                        Text("CREDIT LEDGER", style = MaterialTheme.typography.labelMedium, color = GoldMetallic)
                        Text("RESRECTION WALLET", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                    }
                    GoldBadge("DEMO ONLY")
                }
            }

            item { DemoCreditsNoticeBanner() }

            // Obsidian & Gold Hero Vault Balance Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GoldMetallic.copy(alpha = 0.8f)),
                    color = ObsidianSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.linearGradient(
                                listOf(Color(0xFF281F0C), Color(0xFF141218), Color(0xFF280B13))
                            )
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("TOTAL DEMO BALANCE", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("READ-ONLY LEDGER", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${formatCredits(wallet.totalCredits)} COINS",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Display ref: 1 coin = ₹1 (≈ ₹${formatCredits(wallet.totalCredits)} fictional reference)",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright.copy(alpha = 0.9f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = wallet.serverSyncTimestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Spacer(Modifier.height(16.dp))
                            PrimaryCrimsonButton(
                                text = "Add Demo Coins (Testnet)",
                                icon = Icons.Rounded.AddCircle,
                                onClick = { showAddCoinsDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "wallet_add_demo_coins_button",
                            )
                        }
                    }
                }
            }

            // 3 Separate Balance Categories (Deposited / Reward / Bonus)
            item {
                SectionHeader("Balance Categories", accentColor = GoldMetallic)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BalanceCategoryCard(
                        title = "Deposited",
                        amount = wallet.depositedCredits,
                        subtitle = "Demo grant",
                        accent = TextPrimary,
                        icon = Icons.Rounded.Savings,
                        modifier = Modifier.weight(1f),
                    )
                    BalanceCategoryCard(
                        title = "Reward",
                        amount = wallet.rewardCredits,
                        subtitle = "Match wins",
                        accent = GoldBright,
                        icon = Icons.Rounded.EmojiEvents,
                        modifier = Modifier.weight(1f),
                    )
                    BalanceCategoryCard(
                        title = "Bonus",
                        amount = wallet.bonusCredits,
                        subtitle = "Streaks",
                        accent = CrimsonBright,
                        icon = Icons.Rounded.CardGiftcard,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Ledger Tabs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("History", "Statements", "Alerts (${walletAlerts.size})").forEachIndexed { idx, label ->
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
                            modifier = Modifier.testTag("wallet_tab_$idx"),
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> items(uiState.transactions, key = { it.id }) { tx ->
                    TransactionRowCard(tx)
                }

                1 -> item {
                    ResrectionCard(borderColor = GoldDark.copy(alpha = 0.6f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = GoldBright)
                            Spacer(Modifier.width(10.dp))
                            Text("DECEMBER 2026 STATEMENT", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Spacer(Modifier.height(14.dp))
                        StatementMetricRow("Total Demo Credits In", "+${formatCredits(totalIn)} COINS", EmeraldLive)
                        HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
                        StatementMetricRow("Entry Fee Credits Used", "-${formatCredits(totalOut)} COINS", CrimsonBright)
                        HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
                        StatementMetricRow("Net Activity", "${formatCredits(totalIn - totalOut)} COINS", GoldBright)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Statements are generated from server-verified ledger records once Cloud Firestore is connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                        )
                    }
                }

                2 -> if (walletAlerts.isEmpty()) {
                    item {
                        ResrectionCard {
                            Text("No wallet alerts right now.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                } else {
                    items(walletAlerts, key = { it.id }) { alert ->
                        ResrectionCard(borderColor = GoldDark.copy(alpha = 0.5f)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = GoldBright)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(alert.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(alert.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(alert.timestampLabel, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCoinsDialog) {
        AddDemoCoinsDialog(
            onDismiss = { showAddCoinsDialog = false },
            onGrant = { amount, category ->
                onRequestDemoCredits(amount, category)
                showAddCoinsDialog = false
            },
        )
    }
}

@Composable
private fun BalanceCategoryCard(
    title: String,
    amount: Int,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        Text(
            text = formatCredits(amount),
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = accent,
            maxLines = 1,
        )
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextTertiary, maxLines = 1)
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransaction) {
    val positive = tx.amountCredits >= 0
    val (statusFg, statusBg) = when (tx.status) {
        TransactionStatus.VERIFIED -> EmeraldLive to EmeraldContainer
        TransactionStatus.COMPLETED -> GoldBright to GoldContainer
        TransactionStatus.PENDING -> AmberPending to AmberContainer
        TransactionStatus.FAILED -> CrimsonBright to CrimsonContainer
    }
    ResrectionCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (positive) EmeraldContainer else CrimsonContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (positive) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = if (positive) EmeraldLive else CrimsonBright,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                Text("${tx.category.label} • ${tx.referenceCode}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(tx.timestampLabel, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (positive) "+" else ""}${formatCredits(tx.amountCredits)} c",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (positive) EmeraldLive else CrimsonBright,
                )
                Spacer(Modifier.height(4.dp))
                StatusPill(tx.status.label, statusFg, statusBg)
            }
        }
    }
}

@Composable
private fun StatementMetricRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun AddDemoCoinsDialog(
    onDismiss: () -> Unit,
    onGrant: (Int, TransactionCategory) -> Unit,
) {
    var selectedAmount by remember { mutableIntStateOf(250) }
    var selectedCategory by remember { mutableStateOf(TransactionCategory.DEPOSITED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text("ADD DEMO CREDITS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Fictional practice credits only (1 coin = ₹1 display reference). No real-money payments, UPI, or deposits are executed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright,
                )
                Text("Select Credit Amount", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(100, 250, 500, 1000).forEach { amt ->
                        FilterChip(
                            selected = selectedAmount == amt,
                            onClick = { selectedAmount = amt },
                            label = { Text("+$amt", fontFamily = MonoFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonContainer,
                                selectedLabelColor = GoldBright,
                            ),
                        )
                    }
                }
                Text("Target Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        TransactionCategory.DEPOSITED to "Deposited",
                        TransactionCategory.BONUS to "Bonus",
                        TransactionCategory.REWARD to "Reward",
                    ).forEach { (cat, lbl) ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(lbl, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldBright,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryCrimsonButton(
                text = "Grant +$selectedAmount",
                onClick = { onGrant(selectedAmount, selectedCategory) },
                testTag = "confirm_demo_credit_button",
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}
