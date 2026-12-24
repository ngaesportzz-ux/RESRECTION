package com.example.data.repository

/**
 * Firebase-compatible Firestore collection paths and Cloud Function contracts.
 * Swap DemoResrectionRepository with a live Firestore/Auth implementation once
 * google-services.json and Cloud Functions are deployed.
 */
object FirebaseSchemaSpec {
    const val USERS = "users"
    const val WALLETS = "wallets"               // Read-only for clients; mutated by Cloud Functions
    const val TRANSACTIONS = "transactions"     // Append-only ledger; mutated by Cloud Functions
    const val TOURNAMENTS = "tournaments"
    const val TEAMS = "teams"
    const val MATCHES = "matches"
    const val LEADERBOARD = "leaderboard"
    const val GAME_MODES = "game_modes"
    const val ANNOUNCEMENTS = "announcements"
    const val NOTIFICATIONS = "notifications"
    const val AUDIT_LOGS = "audit_logs"         // Admin read-only; append-only server log

    // Planned server-side callable Cloud Functions
    const val FN_REGISTER_TOURNAMENT = "registerForTournament"
    const val FN_REQUEST_DEMO_CREDITS = "requestDemoCreditGrant"
    const val FN_REVEAL_ROOM_DETAILS = "getVerifiedRoomCredentials"
    const val FN_PUBLISH_RESULTS = "publishMatchResultsAndCredits"
}

sealed interface ActionResult {
    data class Success(val message: String) : ActionResult
    data class Error(val message: String) : ActionResult
}
