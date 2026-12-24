package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.UserRole
import com.example.data.repository.ActionResult
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GoldBadge
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.ResrectionCard
import com.example.ui.components.ResrectionEmblem
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.ResrectionUiState

@Composable
private fun AuthFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonCore,
    unfocusedBorderColor = ObsidianBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = CrimsonBright,
    focusedContainerColor = ObsidianSurfaceHigh,
    unfocusedContainerColor = ObsidianSurfaceHigh,
)

@Composable
private fun AuthScaffoldContainer(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A070C), ObsidianVoid, ObsidianVoid)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("auth_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ResrectionEmblem(size = 54.dp, showGlow = true)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        GoldBadge("FIREBASE AUTH READY")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Spacer(Modifier.height(22.dp))
                content()
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun LoginScreen(
    authError: String?,
    onBack: () -> Unit,
    onSignIn: (String, String) -> ActionResult,
    onGoogleSignIn: () -> ActionResult,
    onNavigateRegister: () -> Unit,
    onNavigateForgot: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    var email by remember { mutableStateOf("aarav.x@resrection.gg") }
    var password by remember { mutableStateOf("resrection26") }
    var passwordVisible by remember { mutableStateOf(false) }

    AuthScaffoldContainer(
        title = "Operator Login",
        subtitle = "Sign in to sync your RESRECTION identity, tournaments, and demo wallet ledger.",
        onBack = onBack,
    ) {
        if (authError != null) {
            ErrorBanner(authError)
            Spacer(Modifier.height(14.dp))
        }

        ResrectionCard(borderColor = ObsidianBorder) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = GoldMetallic) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = GoldMetallic) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password visibility",
                            tint = TextSecondary,
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onNavigateForgot,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("forgot_password_link"),
                ) {
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            PrimaryCrimsonButton(
                text = "Sign In to Arena",
                onClick = {
                    if (onSignIn(email, password) is ActionResult.Success) onAuthSuccess()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "login_submit_button",
            )
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = ObsidianBorder)
                Text(
                    text = "  OR  ",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = ObsidianBorder)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    if (onGoogleSignIn() is ActionResult.Success) onAuthSuccess()
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldDark),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("google_signin_button"),
            ) {
                Icon(Icons.Rounded.GppGood, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "CONTINUE WITH GOOGLE (READY)",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("New to RESRECTION?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            TextButton(
                onClick = onNavigateRegister,
                modifier = Modifier.heightIn(min = 48.dp).testTag("register_link"),
            ) {
                Text("CREATE ACCOUNT", style = MaterialTheme.typography.labelLarge, color = CrimsonBright)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Demo mode active: credentials are verified locally until Firebase Auth is linked.",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )
    }
}

@Composable
fun RegisterScreen(
    authError: String?,
    onBack: () -> Unit,
    onRegister: (String, String, String, String) -> ActionResult,
    onAuthSuccess: () -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var freeFireId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthScaffoldContainer(
        title = "Create Operator",
        subtitle = "Bind your Free Fire Player ID and join official RESRECTION demo lobbies.",
        onBack = onBack,
    ) {
        if (authError != null) {
            ErrorBanner(authError)
            Spacer(Modifier.height(14.dp))
        }
        ResrectionCard {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Gamertag / Username") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = GoldMetallic) },
                singleLine = true,
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_username_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = freeFireId,
                onValueChange = { freeFireId = it.filter(Char::isDigit) },
                label = { Text("Free Fire Player ID (UID)") },
                leadingIcon = { Icon(Icons.Outlined.SportsEsports, contentDescription = null, tint = GoldMetallic) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_ffid_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = GoldMetallic) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (6+ chars)") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = GoldMetallic) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = AuthFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
            )
            Spacer(Modifier.height(18.dp))
            PrimaryCrimsonButton(
                text = "Register Account",
                onClick = {
                    if (onRegister(username, email, freeFireId, password) is ActionResult.Success) {
                        onAuthSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "register_submit_button",
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onRequestReset: (String) -> ActionResult,
) {
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AuthScaffoldContainer(
        title = "Recover Access",
        subtitle = "Enter your registered email to receive a password reset link once Firebase Auth is connected.",
        onBack = onBack,
    ) {
        if (localError != null) {
            ErrorBanner(localError!!)
            Spacer(Modifier.height(12.dp))
        }
        ResrectionCard {
            if (submitted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Reset Request Queued", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "In production, Firebase Auth dispatches the link to $email.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                GoldOutlineButton(text = "Return to Login", onClick = onBack, modifier = Modifier.fillMaxWidth())
            } else {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null },
                    label = { Text("Account Email") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = GoldMetallic) },
                    singleLine = true,
                    colors = AuthFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("forgot_email_input"),
                )
                Spacer(Modifier.height(16.dp))
                PrimaryCrimsonButton(
                    text = "Send Reset Link",
                    onClick = {
                        when (val res = onRequestReset(email)) {
                            is ActionResult.Success -> submitted = true
                            is ActionResult.Error -> localError = res.message
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "forgot_submit_button",
                )
            }
        }
    }
}

@Composable
fun AccountSettingsScreen(
    uiState: ResrectionUiState,
    onBack: () -> Unit,
    onUpdateSettings: ((com.example.data.model.AuthAccountSettings) -> com.example.data.model.AuthAccountSettings) -> Unit,
    onToggleAdminRole: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenLogin: () -> Unit,
    onSignOut: () -> Unit,
) {
    val settings = uiState.accountSettings
    AuthScaffoldContainer(
        title = "Account Settings",
        subtitle = "Security preferences, alert rules, and Firebase-ready session controls.",
        onBack = onBack,
    ) {
        SectionHeader("Notification Preferences")
        Spacer(Modifier.height(10.dp))
        ResrectionCard(contentPadding = PaddingValues(16.dp)) {
            SettingToggleRow(
                title = "Match Reminders",
                subtitle = "Notify 30 minutes before lobby check-in",
                checked = settings.matchRemindersEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(matchRemindersEnabled = v) } },
            )
            HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
            SettingToggleRow(
                title = "Room Credential Alerts",
                subtitle = "Alert when Room ID & Password unlock",
                checked = settings.roomCredentialsAlerts,
                onCheckedChange = { v -> onUpdateSettings { it.copy(roomCredentialsAlerts = v) } },
            )
            HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 8.dp))
            SettingToggleRow(
                title = "Results & Credit Alerts",
                subtitle = "Show match standings and demo credit logs",
                checked = settings.resultAnnouncements,
                onCheckedChange = { v -> onUpdateSettings { it.copy(resultAnnouncements = v) } },
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Backend & Access Control", accentColor = GoldMetallic)
        Spacer(Modifier.height(10.dp))
        ResrectionCard(borderColor = GoldDark.copy(alpha = 0.6f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Firebase Architecture Prepared", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "Auth: ${uiState.currentUser.authProvider.label} • Rules: firestore.rules • Region: ${settings.regionServer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SettingToggleRow(
                title = "Demo Admin Role Preview",
                subtitle = "Current role: ${uiState.currentUser.role.label}. Toggle to preview Admin Console.",
                checked = uiState.currentUser.role == UserRole.ADMIN,
                onCheckedChange = { onToggleAdminRole() },
            )
            if (uiState.isAdmin) {
                Spacer(Modifier.height(12.dp))
                GoldOutlineButton(
                    text = "Open Admin Console",
                    onClick = onOpenAdmin,
                    icon = Icons.Outlined.AdminPanelSettings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_open_admin_button",
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Session Actions")
        Spacer(Modifier.height(10.dp))
        ResrectionCard(borderColor = CrimsonCore.copy(alpha = 0.45f)) {
            Text(
                text = "Signed in as ${uiState.currentUser.email}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldOutlineButton(
                    text = "Switch Account",
                    onClick = onOpenLogin,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_switch_account_button",
                )
                PrimaryCrimsonButton(
                    text = "Sign Out",
                    onClick = onSignOut,
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_signout_button",
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldBright,
                checkedTrackColor = CrimsonContainer,
                checkedBorderColor = CrimsonBright,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianSurfaceHigh,
            ),
        )
    }
}
