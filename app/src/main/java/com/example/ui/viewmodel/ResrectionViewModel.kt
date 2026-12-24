package com.example.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.model.AdminAuditLog
import com.example.data.model.AnnouncementItem
import com.example.data.model.AppNotification
import com.example.data.model.AuthAccountSettings
import com.example.data.model.AuthProvider
import com.example.data.model.GameModeConfig
import com.example.data.model.GameModeType
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchScheduleItem
import com.example.data.model.NotificationType
import com.example.data.model.PlayerProfile
import com.example.data.model.RankHistoryPoint
import com.example.data.model.RegistrationStatus
import com.example.data.model.TeamInfo
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionStatus
import com.example.data.model.UserRole
import com.example.data.model.WalletSummary
import com.example.data.model.WalletTransaction
import com.example.data.repository.ActionResult
import com.example.data.repository.DemoSeedData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

@Immutable
data class ResrectionUiState(
    val isAuthenticated: Boolean = true,
    val currentUser: PlayerProfile = DemoSeedData.initialPlayer,
    val accountSettings: AuthAccountSettings = AuthAccountSettings(),
    val tournaments: List<Tournament> = DemoSeedData.tournaments,
    val registeredTournamentIds: Set<String> = setOf("trn_apex_s5", "trn_lone_wolf_duel"),
    val gameModeConfigs: List<GameModeConfig> = DemoSeedData.gameModeConfigs,
    val leaderboard: List<LeaderboardEntry> = DemoSeedData.leaderboard,
    val rankHistory: List<RankHistoryPoint> = DemoSeedData.rankHistory,
    val wallet: WalletSummary = DemoSeedData.initialWallet,
    val transactions: List<WalletTransaction> = DemoSeedData.initialTransactions,
    val notifications: List<AppNotification> = DemoSeedData.initialNotifications,
    val managedPlayers: List<PlayerProfile> = DemoSeedData.managedPlayers,
    val announcements: List<AnnouncementItem> = DemoSeedData.initialAnnouncements,
    val auditLogs: List<AdminAuditLog> = DemoSeedData.initialAuditLogs,
    val selectedModeFilter: GameModeType? = null,
    val snackbarMessage: String? = null,
    val lastAuthError: String? = null,
    val isLoading: Boolean = false,
) {
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val isAdmin: Boolean get() = currentUser.role == UserRole.ADMIN
}

class ResrectionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResrectionUiState())
    val uiState: StateFlow<ResrectionUiState> = _uiState.asStateFlow()

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(lastAuthError = null) }
    }

    fun selectModeFilter(mode: GameModeType?) {
        _uiState.update { it.copy(selectedModeFilter = mode) }
    }

    fun getTournamentById(id: String): Tournament? =
        _uiState.value.tournaments.firstOrNull { it.id == id }

    fun getRegistrationStatus(tournamentId: String): RegistrationStatus {
        val state = _uiState.value
        return if (tournamentId in state.registeredTournamentIds) {
            RegistrationStatus.REGISTERED
        } else {
            RegistrationStatus.NOT_REGISTERED
        }
    }

    // ---- AUTHENTICATION (Firebase Auth-ready local demo handlers) ----

    fun signInWithEmail(email: String, password: String): ActionResult {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || password.length < 6) {
            val msg = "Enter a valid email and at least 6 characters for password."
            _uiState.update { it.copy(lastAuthError = msg) }
            return ActionResult.Error(msg)
        }
        val usernameFromEmail = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        _uiState.update { state ->
            state.copy(
                isAuthenticated = true,
                lastAuthError = null,
                currentUser = state.currentUser.copy(
                    email = cleanEmail,
                    username = if (cleanEmail == DemoSeedData.initialPlayer.email) "AaravX" else usernameFromEmail,
                    authProvider = AuthProvider.EMAIL,
                ),
                snackbarMessage = "Signed in as $cleanEmail (Demo Auth session).",
            )
        }
        return ActionResult.Success("Signed in")
    }

    fun registerWithEmail(username: String, email: String, freeFireId: String, password: String): ActionResult {
        if (username.trim().length < 3) {
            return ActionResult.Error("Gamertag must be at least 3 characters.").also { err ->
                _uiState.update { it.copy(lastAuthError = err.message) }
            }
        }
        if (!email.contains("@") || password.length < 6) {
            return ActionResult.Error("Provide a valid email and 6+ character password.").also { err ->
                _uiState.update { it.copy(lastAuthError = err.message) }
            }
        }
        if (freeFireId.trim().length < 6) {
            return ActionResult.Error("Enter a valid Free Fire Player ID (6+ digits).").also { err ->
                _uiState.update { it.copy(lastAuthError = err.message) }
            }
        }
        _uiState.update { state ->
            state.copy(
                isAuthenticated = true,
                lastAuthError = null,
                currentUser = state.currentUser.copy(
                    username = username.trim(),
                    displayName = username.trim(),
                    email = email.trim(),
                    freeFireId = freeFireId.trim(),
                    authProvider = AuthProvider.EMAIL,
                    role = UserRole.PLAYER,
                ),
                notifications = listOf(
                    newNotification(
                        title = "Welcome to RESRECTION",
                        message = "Operator ${username.trim()} initialized. Demo credits are ready for tournament practice.",
                        type = NotificationType.ACCOUNT,
                    )
                ) + state.notifications,
                snackbarMessage = "Account created in local demo mode.",
            )
        }
        return ActionResult.Success("Account created")
    }

    fun signInWithGoogleDemo(): ActionResult {
        _uiState.update { state ->
            state.copy(
                isAuthenticated = true,
                lastAuthError = null,
                currentUser = state.currentUser.copy(
                    authProvider = AuthProvider.GOOGLE,
                ),
                snackbarMessage = "Google Sign-In integration ready — Demo session active.",
            )
        }
        return ActionResult.Success("Google Sign-In demo ready")
    }

    fun requestPasswordReset(email: String): ActionResult {
        if (!email.contains("@")) {
            return ActionResult.Error("Please enter a valid account email address.")
        }
        _uiState.update {
            it.copy(
                lastAuthError = null,
                snackbarMessage = "Reset link queued for ${email.trim()} (Demo Auth simulation).",
            )
        }
        return ActionResult.Success("Reset link queued")
    }

    fun signOut() {
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                snackbarMessage = "Signed out of demo session.",
            )
        }
    }

    fun toggleDemoAdminRole() {
        _uiState.update { state ->
            val nextRole = if (state.currentUser.role == UserRole.ADMIN) UserRole.PLAYER else UserRole.ADMIN
            state.copy(
                currentUser = state.currentUser.copy(role = nextRole),
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = state.currentUser.username,
                        action = "DEMO_ROLE_PREVIEW_SWITCH",
                        target = nextRole.name,
                        timestampLabel = "Just now",
                        severity = "WARN",
                    )
                ) + state.auditLogs,
                snackbarMessage = "Role preview switched to ${nextRole.label} (Admin controls ${if (nextRole == UserRole.ADMIN) "unlocked" else "locked"}).",
            )
        }
    }

    fun updateAccountSettings(transform: (AuthAccountSettings) -> AuthAccountSettings) {
        _uiState.update { it.copy(accountSettings = transform(it.accountSettings)) }
    }

    // ---- PROFILE & TEAM ----

    fun updateProfileDetails(username: String, freeFireId: String) {
        val cleanName = username.trim()
        val cleanId = freeFireId.trim()
        if (cleanName.length < 3 || cleanId.length < 6) {
            _uiState.update { it.copy(snackbarMessage = "Username (3+ chars) and Free Fire ID (6+ digits) required.") }
            return
        }
        _uiState.update { state ->
            state.copy(
                currentUser = state.currentUser.copy(username = cleanName, freeFireId = cleanId),
                snackbarMessage = "Profile synced locally (Free Fire ID: $cleanId).",
            )
        }
    }

    fun createTeam(name: String, tag: String) {
        val cleanName = name.trim()
        val cleanTag = tag.trim().uppercase().take(4)
        if (cleanName.length < 3 || cleanTag.length < 2) {
            _uiState.update { it.copy(snackbarMessage = "Provide a team name (3+) and tag (2-4 chars).") }
            return
        }
        val code = "RES-${(100..999).random()}$cleanTag"
        _uiState.update { state ->
            val team = TeamInfo(
                id = "team_${UUID.randomUUID().toString().take(6)}",
                name = cleanName,
                tag = cleanTag,
                inviteCode = code,
                captainName = state.currentUser.username,
                members = listOf("${state.currentUser.username} (IGL)"),
                maxMembers = 4,
            )
            state.copy(
                currentUser = state.currentUser.copy(team = team),
                snackbarMessage = "Team $cleanName [$cleanTag] created • Code: $code",
            )
        }
    }

    fun joinTeamByCode(inviteCode: String) {
        val code = inviteCode.trim().uppercase()
        if (code.length < 5) {
            _uiState.update { it.copy(snackbarMessage = "Enter a valid team invite code (e.g. RES-774K).") }
            return
        }
        _uiState.update { state ->
            val joined = TeamInfo(
                id = "team_joined",
                name = "Crimson Syndicate",
                tag = "CSN",
                inviteCode = code,
                captainName = "Valkyrie_R",
                members = listOf("Valkyrie_R (IGL)", "DanteZero", "${state.currentUser.username}"),
                maxMembers = 4,
                wins = 14,
                points = 4150,
            )
            state.copy(
                currentUser = state.currentUser.copy(team = joined),
                snackbarMessage = "Joined squad ${joined.name} via code $code.",
            )
        }
    }

    // ---- TOURNAMENT REGISTRATION ----

    fun registerForTournament(tournamentId: String) {
        val state = _uiState.value
        val tournament = state.tournaments.firstOrNull { it.id == tournamentId } ?: return
        if (tournamentId in state.registeredTournamentIds) {
            _uiState.update { it.copy(snackbarMessage = "Already registered for ${tournament.title}.") }
            return
        }
        if (tournament.status == TournamentStatus.COMPLETED || tournament.status == TournamentStatus.DRAFT) {
            _uiState.update { it.copy(snackbarMessage = "Registration is closed for this tournament.") }
            return
        }
        if (tournament.registeredSlots >= tournament.maxSlots) {
            _uiState.update { it.copy(snackbarMessage = "Tournament lobby is full.") }
            return
        }
        if (state.wallet.totalCredits < tournament.entryFeeCredits) {
            _uiState.update { it.copy(snackbarMessage = "Insufficient demo credits. Request demo coins in Wallet.") }
            return
        }

        // Simulate server-side authoritative deduction priority: Bonus -> Deposited -> Reward
        var remaining = tournament.entryFeeCredits
        val newBonus = (state.wallet.bonusCredits - remaining).coerceAtLeast(0).also {
            remaining -= (state.wallet.bonusCredits - it)
        }
        val newDeposited = (state.wallet.depositedCredits - remaining).coerceAtLeast(0).also {
            remaining -= (state.wallet.depositedCredits - it)
        }
        val newReward = (state.wallet.rewardCredits - remaining).coerceAtLeast(0)

        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(6)}",
            referenceCode = "RSX-${(10000..99999).random()}",
            title = "${tournament.title} Entry",
            subtitle = "Demo slot confirmed • Server-side simulation",
            category = TransactionCategory.ENTRY_FEE,
            status = TransactionStatus.VERIFIED,
            amountCredits = -tournament.entryFeeCredits,
            timestampLabel = "Just now",
            statementPeriod = "Dec 2026",
        )

        _uiState.update { curr ->
            curr.copy(
                registeredTournamentIds = curr.registeredTournamentIds + tournamentId,
                tournaments = curr.tournaments.map {
                    if (it.id == tournamentId) it.copy(registeredSlots = it.registeredSlots + 1) else it
                },
                wallet = curr.wallet.copy(
                    depositedCredits = newDeposited,
                    rewardCredits = newReward,
                    bonusCredits = newBonus,
                    serverSyncTimestamp = "Verified • Just now",
                ),
                transactions = listOf(tx) + curr.transactions,
                notifications = listOf(
                    newNotification(
                        title = "Registration Locked: ${tournament.title}",
                        message = "Slot #${tournament.registeredSlots + 1} reserved. ${tournament.entryFeeCredits} demo credits logged.",
                        type = NotificationType.REGISTRATION,
                        targetTournamentId = tournamentId,
                    )
                ) + curr.notifications,
                snackbarMessage = "Registered for ${tournament.title} (${tournament.entryFeeCredits} demo credits).",
            )
        }
    }

    // ---- WALLET (Fictional Demo Credits — Zero Real Money Processing) ----

    fun requestDemoCredits(amount: Int, category: TransactionCategory) {
        if (amount <= 0) return
        val safeCategory = if (category == TransactionCategory.ENTRY_FEE || category == TransactionCategory.REFUND) {
            TransactionCategory.DEPOSITED
        } else category

        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(6)}",
            referenceCode = "DEMO-${(10000..99999).random()}",
            title = "Demo Credit Grant (+$amount)",
            subtitle = "Fictional credits only • No real-money charge",
            category = safeCategory,
            status = TransactionStatus.VERIFIED,
            amountCredits = amount,
            timestampLabel = "Just now",
            statementPeriod = "Dec 2026",
        )

        _uiState.update { curr ->
            val updatedWallet = when (safeCategory) {
                TransactionCategory.DEPOSITED -> curr.wallet.copy(depositedCredits = curr.wallet.depositedCredits + amount)
                TransactionCategory.REWARD -> curr.wallet.copy(rewardCredits = curr.wallet.rewardCredits + amount)
                TransactionCategory.BONUS -> curr.wallet.copy(bonusCredits = curr.wallet.bonusCredits + amount)
                else -> curr.wallet
            }.copy(serverSyncTimestamp = "Demo grant verified • Just now")

            curr.copy(
                wallet = updatedWallet,
                transactions = listOf(tx) + curr.transactions,
                notifications = listOf(
                    newNotification(
                        title = "Demo Credits Added",
                        message = "+$amount fictional ${safeCategory.label.lowercase()} credited for testing (1 coin = ₹1 display reference).",
                        type = NotificationType.WALLET,
                    )
                ) + curr.notifications,
                snackbarMessage = "+$amount demo credits posted (no real payment processed).",
            )
        }
    }

    // ---- NOTIFICATIONS ----

    fun markNotificationRead(id: String) {
        _uiState.update { curr ->
            curr.copy(
                notifications = curr.notifications.map { if (it.id == id) it.copy(isRead = true) else it }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { curr ->
            curr.copy(
                notifications = curr.notifications.map { it.copy(isRead = true) },
                snackbarMessage = "All notifications marked read.",
            )
        }
    }

    // ---- ADMIN CONSOLE (Role-Protected Operations) ----

    private fun requireAdmin(): Boolean {
        if (!_uiState.value.isAdmin) {
            _uiState.update { it.copy(snackbarMessage = "Admin privileges required for this action.") }
            return false
        }
        return true
    }

    fun adminToggleTournamentPublish(tournamentId: String) {
        if (!requireAdmin()) return
        _uiState.update { curr ->
            val updated = curr.tournaments.map { t ->
                if (t.id == tournamentId) {
                    val nowPublished = !t.isPublished
                    t.copy(
                        isPublished = nowPublished,
                        status = if (nowPublished && t.status == TournamentStatus.DRAFT) TournamentStatus.OPEN else if (!nowPublished) TournamentStatus.DRAFT else t.status,
                    )
                } else t
            }
            val target = updated.firstOrNull { it.id == tournamentId }
            curr.copy(
                tournaments = updated,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = if (target?.isPublished == true) "PUBLISHED_TOURNAMENT" else "UNPUBLISHED_TOURNAMENT",
                        target = target?.title ?: tournamentId,
                        timestampLabel = "Just now",
                        severity = "INFO",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "${target?.title} is now ${if (target?.isPublished == true) "PUBLISHED" else "DRAFT"}.",
            )
        }
    }

    fun adminCreateTournament(title: String, mode: GameModeType, entryCredits: Int, prizeCredits: Int, maxSlots: Int) {
        if (!requireAdmin()) return
        if (title.trim().length < 4) {
            _uiState.update { it.copy(snackbarMessage = "Tournament title must be at least 4 characters.") }
            return
        }
        val newT = Tournament(
            id = "trn_${UUID.randomUUID().toString().take(6)}",
            title = title.trim().uppercase(),
            subtitle = "Admin-published ${mode.title} Championship",
            mode = mode,
            mapName = if (mode == GameModeType.LONE_WOLF) "Iron Cage" else "Bermuda Remastered",
            status = TournamentStatus.OPEN,
            startTimeLabel = "Scheduled • Tonight",
            entryFeeCredits = entryCredits.coerceAtLeast(0),
            prizePoolCredits = prizeCredits.coerceAtLeast(500),
            registeredSlots = 0,
            maxSlots = maxSlots.coerceIn(8, 96),
            isFeatured = false,
            isPublished = true,
            bannerKey = when (mode) {
                GameModeType.CLASH_SQUAD, GameModeType.LONE_WOLF -> "clash"
                GameModeType.SQUAD -> "hero"
                else -> "squad"
            },
            roomId = "TBD",
            roomPassword = "Locked until T-15m",
            roomRevealed = false,
            rules = listOf("Standard RESRECTION competitive rules apply.", "Demo credits only — no real money."),
            schedule = listOf(MatchScheduleItem("ms1", "Lobby Open", "Bermuda", "21:00 IST", TournamentStatus.OPEN)),
            results = emptyList(),
        )
        _uiState.update { curr ->
            curr.copy(
                tournaments = listOf(newT) + curr.tournaments,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = "CREATED_TOURNAMENT",
                        target = newT.title,
                        timestampLabel = "Just now",
                        severity = "INFO",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "Published ${newT.title}.",
            )
        }
    }

    fun adminToggleGameMode(mode: GameModeType) {
        if (!requireAdmin()) return
        _uiState.update { curr ->
            val updated = curr.gameModeConfigs.map {
                if (it.mode == mode) it.copy(isEnabled = !it.isEnabled) else it
            }
            val nowEnabled = updated.firstOrNull { it.mode == mode }?.isEnabled ?: true
            curr.copy(
                gameModeConfigs = updated,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = if (nowEnabled) "ENABLED_MODE" else "DISABLED_MODE",
                        target = mode.title,
                        timestampLabel = "Just now",
                        severity = "INFO",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "${mode.title} mode ${if (nowEnabled) "enabled" else "disabled"}.",
            )
        }
    }

    fun adminUpdateMatchRoom(tournamentId: String, roomId: String, roomPassword: String, reveal: Boolean) {
        if (!requireAdmin()) return
        _uiState.update { curr ->
            curr.copy(
                tournaments = curr.tournaments.map {
                    if (it.id == tournamentId) {
                        it.copy(
                            roomId = roomId.trim().ifEmpty { it.roomId },
                            roomPassword = roomPassword.trim().ifEmpty { it.roomPassword },
                            roomRevealed = reveal,
                        )
                    } else it
                },
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = "UPDATED_MATCH_ROOM",
                        target = tournamentId,
                        timestampLabel = "Just now",
                        severity = "WARN",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "Match room updated (${if (reveal) "revealed to players" else "hidden"}).",
            )
        }
    }

    fun adminTogglePlayerFlag(uid: String) {
        if (!requireAdmin()) return
        _uiState.update { curr ->
            val updated = curr.managedPlayers.map {
                if (it.uid == uid) it.copy(isFlagged = !it.isFlagged) else it
            }
            val target = updated.firstOrNull { it.uid == uid }
            curr.copy(
                managedPlayers = updated,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = if (target?.isFlagged == true) "FLAGGED_PLAYER" else "CLEARED_PLAYER_FLAG",
                        target = target?.username ?: uid,
                        timestampLabel = "Just now",
                        severity = "WARN",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "${target?.username} ${if (target?.isFlagged == true) "flagged for review" else "cleared"}.",
            )
        }
    }

    fun adminAdjustLeaderboardPoints(uid: String, deltaPoints: Int) {
        if (!requireAdmin()) return
        _uiState.update { curr ->
            val updated = curr.leaderboard
                .map { if (it.uid == uid) it.copy(points = (it.points + deltaPoints).coerceAtLeast(0)) else it }
                .sortedByDescending { it.points }
                .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
            val target = updated.firstOrNull { it.uid == uid }
            curr.copy(
                leaderboard = updated,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = "ADJUSTED_POINTS ($deltaPoints)",
                        target = target?.username ?: uid,
                        timestampLabel = "Just now",
                        severity = "WARN",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "Updated points for ${target?.username}.",
            )
        }
    }

    fun adminPostAnnouncement(title: String, body: String, pinned: Boolean) {
        if (!requireAdmin()) return
        if (title.trim().isEmpty() || body.trim().isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Title and message are required.") }
            return
        }
        val item = AnnouncementItem(
            id = "an_${UUID.randomUUID().toString().take(6)}",
            title = title.trim(),
            body = body.trim(),
            audience = "All Players",
            publishedAt = "Just now",
            pinned = pinned,
        )
        _uiState.update { curr ->
            curr.copy(
                announcements = listOf(item) + curr.announcements,
                notifications = listOf(
                    newNotification(
                        title = item.title,
                        message = item.body,
                        type = NotificationType.TOURNAMENT,
                    )
                ) + curr.notifications,
                auditLogs = listOf(
                    AdminAuditLog(
                        id = "al_${UUID.randomUUID().toString().take(6)}",
                        actor = "${curr.currentUser.username} (ADMIN)",
                        action = "PUBLISHED_ANNOUNCEMENT",
                        target = item.title,
                        timestampLabel = "Just now",
                        severity = "INFO",
                    )
                ) + curr.auditLogs,
                snackbarMessage = "Announcement broadcasted to all players.",
            )
        }
    }

    private fun newNotification(
        title: String,
        message: String,
        type: NotificationType,
        targetTournamentId: String? = null,
    ) = AppNotification(
        id = "nt_${UUID.randomUUID().toString().take(6)}",
        title = title,
        message = message,
        type = type,
        timestampLabel = "Just now",
        isRead = false,
        targetTournamentId = targetTournamentId,
    )
}
