package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.ResrectionBottomBar
import com.example.ui.components.ResrectionNavRail
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.GoldBright
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ResrectionTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.ResrectionViewModel

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val EVENTS = "events"
    const val RANKS = "ranks"
    const val WALLET = "wallet"
    const val PROFILE = "profile"
    const val TOURNAMENT_DETAIL = "tournament/{id}"
    const val NOTIFICATIONS = "notifications"
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"
    const val FORGOT = "auth/forgot"
    const val SETTINGS = "account/settings"
    const val ADMIN = "admin"

    fun tournamentDetail(id: String) = "tournament/$id"
}

private val bottomNavRoutes = setOf(Routes.HOME, Routes.EVENTS, Routes.RANKS, Routes.WALLET, Routes.PROFILE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResrectionTheme {
                ResrectionApp()
            }
        }
    }
}

@Composable
fun ResrectionApp(viewModel: ResrectionViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainChrome = currentRoute in bottomNavRoutes
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        val useNavRail = maxWidth >= 720.dp && showMainChrome

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                ResrectionNavRail(currentRoute = currentRoute, onNavigate = navigateTab)
            }

            Scaffold(
                containerColor = ObsidianVoid,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ObsidianSurfaceHigh,
                            contentColor = TextPrimary,
                            actionColor = GoldBright,
                            dismissActionContentColor = CrimsonCore,
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                },
                bottomBar = {
                    if (showMainChrome && !useNavRail) {
                        ResrectionBottomBar(currentRoute = currentRoute, onNavigate = navigateTab)
                    }
                },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        enterTransition = { fadeIn(tween(240)) },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = { fadeIn(tween(220)) },
                        popExitTransition = { fadeOut(tween(180)) },
                    ) {
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenTournament = { navController.navigate(Routes.tournamentDetail(it)) },
                                onOpenMode = { mode ->
                                    viewModel.selectModeFilter(mode)
                                    navigateTab(Routes.EVENTS)
                                },
                                onOpenEvents = {
                                    viewModel.selectModeFilter(null)
                                    navigateTab(Routes.EVENTS)
                                },
                                onOpenRanks = { navigateTab(Routes.RANKS) },
                                onOpenWallet = { navigateTab(Routes.WALLET) },
                                onOpenProfile = { navigateTab(Routes.PROFILE) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                contentPadding = innerPadding,
                            )
                        }

                        composable(Routes.EVENTS) {
                            EventsScreen(
                                uiState = uiState,
                                onSelectMode = viewModel::selectModeFilter,
                                onOpenTournament = { navController.navigate(Routes.tournamentDetail(it)) },
                                contentPadding = innerPadding,
                            )
                        }

                        composable(
                            route = Routes.TOURNAMENT_DETAIL,
                            arguments = listOf(navArgument("id") { type = NavType.StringType }),
                        ) { entry ->
                            val id = entry.arguments?.getString("id") ?: return@composable
                            TournamentDetailScreen(
                                tournamentId = id,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onRegister = viewModel::registerForTournament,
                                onCreateTeam = viewModel::createTeam,
                                onJoinTeam = viewModel::joinTeamByCode,
                                onCopyFeedback = {
                                    viewModel.showMessage("Copied room credential to clipboard.")
                                },
                            )
                        }

                        composable(Routes.RANKS) {
                            LeaderboardScreen(uiState = uiState, contentPadding = innerPadding)
                        }

                        composable(Routes.WALLET) {
                            WalletScreen(
                                uiState = uiState,
                                onRequestDemoCredits = viewModel::requestDemoCredits,
                                contentPadding = innerPadding,
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                uiState = uiState,
                                onUpdateProfile = viewModel::updateProfileDetails,
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onOpenLogin = { navController.navigate(Routes.LOGIN) },
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                contentPadding = innerPadding,
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = uiState.notifications,
                                onBack = { navController.popBackStack() },
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onOpenTournament = { navController.navigate(Routes.tournamentDetail(it)) },
                            )
                        }

                        composable(Routes.LOGIN) {
                            LoginScreen(
                                authError = uiState.lastAuthError,
                                onBack = { navController.popBackStack() },
                                onSignIn = viewModel::signInWithEmail,
                                onGoogleSignIn = viewModel::signInWithGoogleDemo,
                                onNavigateRegister = {
                                    viewModel.clearAuthError()
                                    navController.navigate(Routes.REGISTER)
                                },
                                onNavigateForgot = {
                                    viewModel.clearAuthError()
                                    navController.navigate(Routes.FORGOT)
                                },
                                onAuthSuccess = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.REGISTER) {
                            RegisterScreen(
                                authError = uiState.lastAuthError,
                                onBack = { navController.popBackStack() },
                                onRegister = viewModel::registerWithEmail,
                                onAuthSuccess = {
                                    navController.popBackStack(Routes.LOGIN, inclusive = true)
                                },
                            )
                        }

                        composable(Routes.FORGOT) {
                            ForgotPasswordScreen(
                                onBack = { navController.popBackStack() },
                                onRequestReset = viewModel::requestPasswordReset,
                            )
                        }

                        composable(Routes.SETTINGS) {
                            AccountSettingsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onUpdateSettings = viewModel::updateAccountSettings,
                                onToggleAdminRole = viewModel::toggleDemoAdminRole,
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                onOpenLogin = { navController.navigate(Routes.LOGIN) },
                                onSignOut = {
                                    viewModel.signOut()
                                    navController.navigate(Routes.LOGIN)
                                },
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleDemoAdminRole = viewModel::toggleDemoAdminRole,
                                onToggleTournamentPublish = viewModel::adminToggleTournamentPublish,
                                onCreateTournament = viewModel::adminCreateTournament,
                                onToggleMode = viewModel::adminToggleGameMode,
                                onUpdateMatchRoom = viewModel::adminUpdateMatchRoom,
                                onTogglePlayerFlag = viewModel::adminTogglePlayerFlag,
                                onAdjustPoints = viewModel::adminAdjustLeaderboardPoints,
                                onPostAnnouncement = viewModel::adminPostAnnouncement,
                            )
                        }
                    }
                }
            }
        }
    }
}
