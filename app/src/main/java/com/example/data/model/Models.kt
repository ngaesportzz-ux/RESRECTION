package com.example.data.model

import androidx.compose.runtime.Immutable

enum class UserRole(val label: String) {
    PLAYER("Player"),
    ADMIN("Admin"),
}

enum class GameModeType(
    val title: String,
    val shortCode: String,
    val teamSize: Int,
    val subtitle: String,
) {
    SOLO("Solo", "1V1", 1, "Every operator for themselves"),
    DUO("Duo", "2V2", 2, "Synchronized tactical pairs"),
    SQUAD("Squad", "4V4", 4, "Full brigade battle royale"),
    CLASH_SQUAD("Clash Squad", "CS 4V4", 4, "Round-based close-quarters"),
    LONE_WOLF("Lone Wolf", "LW 1V1", 1, "Pure mechanical duel arena"),
}

enum class TournamentStatus(val label: String) {
    LIVE("LIVE"),
    OPEN("OPEN"),
    UPCOMING("UPCOMING"),
    COMPLETED("ENDED"),
    DRAFT("DRAFT"),
}

enum class RegistrationStatus(val label: String) {
    NOT_REGISTERED("Not Registered"),
    REGISTERED("Registered"),
    CHECKED_IN("Checked In"),
    WAITLIST("Waitlist"),
}

enum class TransactionCategory(val label: String) {
    DEPOSITED("Demo Deposited"),
    REWARD("Reward Credits"),
    BONUS("Bonus Credits"),
    ENTRY_FEE("Match Entry"),
    REFUND("Refund"),
}

enum class TransactionStatus(val label: String) {
    VERIFIED("VERIFIED"),
    PENDING("PENDING"),
    COMPLETED("COMPLETED"),
    FAILED("FAILED"),
}

enum class NotificationType(val label: String) {
    TOURNAMENT("Tournament"),
    REGISTRATION("Registration"),
    MATCH_REMINDER("Reminder"),
    RESULT("Result"),
    ACCOUNT("Account"),
    WALLET("Wallet"),
}

enum class AuthProvider(val label: String) {
    EMAIL("Email"),
    GOOGLE("Google"),
    DEMO("Demo Guest"),
}

@Immutable
data class TeamInfo(
    val id: String,
    val name: String,
    val tag: String,
    val inviteCode: String,
    val captainName: String,
    val members: List<String>,
    val maxMembers: Int = 4,
    val wins: Int = 0,
    val points: Int = 0,
)

@Immutable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val tier: String, // GOLD, CRIMSON, SILVER
    val unlocked: Boolean,
    val progressText: String,
)

@Immutable
data class MatchHistoryItem(
    val id: String,
    val tournamentTitle: String,
    val mode: GameModeType,
    val dateLabel: String,
    val placement: Int,
    val kills: Int,
    val rewardCredits: Int,
    val pointsEarned: Int,
)

@Immutable
data class PlayerProfile(
    val uid: String,
    val username: String,
    val displayName: String,
    val email: String,
    val freeFireId: String,
    val role: UserRole,
    val authProvider: AuthProvider,
    val rankTier: String,
    val globalRank: Int,
    val totalPoints: Int,
    val matchesPlayed: Int,
    val wins: Int,
    val totalKills: Int,
    val winRatePercent: Int,
    val kdRatio: String,
    val team: TeamInfo?,
    val achievements: List<Achievement>,
    val matchHistory: List<MatchHistoryItem>,
    val isVerified: Boolean = true,
    val isFlagged: Boolean = false,
)

@Immutable
data class MatchScheduleItem(
    val id: String,
    val roundTitle: String,
    val mapName: String,
    val timeLabel: String,
    val status: TournamentStatus,
)

@Immutable
data class MatchResultRow(
    val rank: Int,
    val playerOrTeam: String,
    val kills: Int,
    val placementPts: Int,
    val totalPts: Int,
    val rewardCredits: Int,
)

@Immutable
data class Tournament(
    val id: String,
    val title: String,
    val subtitle: String,
    val mode: GameModeType,
    val mapName: String,
    val status: TournamentStatus,
    val startTimeLabel: String,
    val entryFeeCredits: Int,
    val prizePoolCredits: Int,
    val registeredSlots: Int,
    val maxSlots: Int,
    val isFeatured: Boolean,
    val isPublished: Boolean,
    val rules: List<String>,
    val roomId: String,
    val roomPassword: String,
    val roomRevealed: Boolean,
    val schedule: List<MatchScheduleItem>,
    val results: List<MatchResultRow>,
    val bannerKey: String, // "hero", "squad", "clash"
)

@Immutable
data class LeaderboardEntry(
    val rank: Int,
    val uid: String,
    val username: String,
    val teamTag: String,
    val mode: GameModeType,
    val points: Int,
    val wins: Int,
    val kills: Int,
    val delta: Int, // positive = moved up
    val tournamentId: String? = null,
)

@Immutable
data class RankHistoryPoint(
    val label: String,
    val rank: Int,
    val points: Int,
)

@Immutable
data class WalletSummary(
    val depositedCredits: Int,
    val rewardCredits: Int,
    val bonusCredits: Int,
    val serverSyncTimestamp: String,
    val authoritativeSource: String = "Server Ledger (Demo Simulation)",
) {
    val totalCredits: Int get() = depositedCredits + rewardCredits + bonusCredits
}

@Immutable
data class WalletTransaction(
    val id: String,
    val referenceCode: String,
    val title: String,
    val subtitle: String,
    val category: TransactionCategory,
    val status: TransactionStatus,
    val amountCredits: Int, // positive credit, negative entry fee
    val timestampLabel: String,
    val statementPeriod: String,
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestampLabel: String,
    val isRead: Boolean,
    val targetTournamentId: String? = null,
)

@Immutable
data class GameModeConfig(
    val mode: GameModeType,
    val isEnabled: Boolean,
    val activeTournaments: Int,
    val defaultMaxSlots: Int,
    val mapPool: String,
)

@Immutable
data class AnnouncementItem(
    val id: String,
    val title: String,
    val body: String,
    val audience: String,
    val publishedAt: String,
    val pinned: Boolean,
)

@Immutable
data class AdminAuditLog(
    val id: String,
    val actor: String,
    val action: String,
    val target: String,
    val timestampLabel: String,
    val severity: String, // INFO, WARN, CRITICAL
)

@Immutable
data class AuthAccountSettings(
    val matchRemindersEnabled: Boolean = true,
    val roomCredentialsAlerts: Boolean = true,
    val resultAnnouncements: Boolean = true,
    val twoFactorReady: Boolean = false,
    val regionServer: String = "IND-South",
)
