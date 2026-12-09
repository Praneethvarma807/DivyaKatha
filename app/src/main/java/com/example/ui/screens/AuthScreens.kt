package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.service.AuthService
import com.example.service.PasswordStrength
import com.example.ui.components.AuthInput
import com.example.ui.components.AuthLayout
import com.example.ui.components.AuthShimmerPrimaryButton
import com.example.ui.components.AuthStatusBannerAnimated
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.DiyaAnimation
import com.example.ui.components.GoogleLoginButton
import com.example.ui.components.SacredStorybookEmblem
import com.example.ui.components.TempleCard
import com.example.ui.theme.AuthGoldOutline
import com.example.ui.theme.AuthMutedInk
import com.example.ui.theme.AuthSaffron
import com.example.ui.theme.AuthTempleGold
import com.example.ui.theme.AuthWarmIvory
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DivineIndigo
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.viewmodel.DivyaKathaluViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: DivyaKathaluViewModel,
    prefilledIdentifier: String = "",
    showBackButton: Boolean = true,
    onBack: () -> Unit
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU

    var identifier by remember(prefilledIdentifier) { mutableStateOf(prefilledIdentifier) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var loginSucceeded by remember { mutableStateOf(false) }

    val googleConfigured = remember(context) {
        AuthService.isGoogleSignInConfigured(context)
    }

    val isBusy = authUiState.isLoading || isGoogleLoading || loginSucceeded

    fun submitLogin() {
        if (isBusy) return
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.loginUser(
            identifier = identifier,
            password = password,
            rememberMe = rememberMe,
            onLoginComplete = {
                loginSucceeded = true
                Toast.makeText(
                    context,
                    if (isTelugu) "లాగిన్ విజయవంతమైంది!" else "Signed in successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    AuthLayout(
        title = if (isTelugu) "దివ్య కథలు" else "Divya Kathalu",
        subtitle = if (isTelugu) "భక్తిని హృదయానికి చేరువ చేసే కథలు." else "Stories that bring devotion closer.",
        isTelugu = isTelugu,
        showBackButton = showBackButton,
        onBack = onBack,
        onToggleLanguage = {
            viewModel.selectLanguage(if (isTelugu) AppLanguage.ENGLISH else AppLanguage.TELUGU)
        },
        screenTestTag = "login_screen",
        heroEmblem = { DiyaAnimation(size = 108.dp) },
        bottomFooter = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isTelugu) "కొత్త భక్తులా?" else "Don't have an account?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuthWarmIvory.copy(alpha = 0.88f)
                )
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        keyboardController?.hide()
                        viewModel.clearAuthMessages()
                        viewModel.navigateTo(AppRoute.Register)
                    },
                    modifier = Modifier.testTag("login_go_register_button")
                ) {
                    Text(
                        text = if (isTelugu) "కొత్త ఖాతా నమోదు" else "Create Account",
                        color = AuthTempleGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) {
        Text(
            text = if (isTelugu) "మళ్ళీ స్వాగతం!" else "Welcome Back!",
            style = MaterialTheme.typography.headlineSmall,
            color = DivineIndigo,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (isTelugu) "మీ ఆధ్యాత్మిక ప్రయాణాన్ని కొనసాగించండి." else "Continue your spiritual journey.",
            style = MaterialTheme.typography.bodySmall,
            color = AuthMutedInk
        )
        Spacer(Modifier.height(14.dp))

        AuthStatusBannerAnimated(
            errorText = if (isTelugu) authUiState.errorTelugu else authUiState.errorEnglish,
            successText = if (isTelugu) authUiState.successTelugu else authUiState.successEnglish
        )

        AuthInput(
            value = identifier,
            onValueChange = {
                identifier = it
                viewModel.clearAuthMessages()
            },
            label = if (isTelugu) "ఇమెయిల్ చిరునామా" else "Email Address",
            placeholder = if (isTelugu) "name@email.com లేదా మొబైల్ నంబర్" else "name@email.com or mobile",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            staggerIndex = 0,
            testTag = "login_identifier_input"
        )

        Spacer(Modifier.height(12.dp))

        AuthInput(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearAuthMessages()
            },
            label = if (isTelugu) "పాస్‌వర్డ్" else "Password",
            placeholder = if (isTelugu) "మీ పాస్‌వర్డ్ నమోదు చేయండి" else "Enter your password",
            leadingIcon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { submitLogin() }),
            enabled = !isBusy,
            isPassword = true,
            passwordVisible = showPassword,
            onTogglePasswordVisibility = { showPassword = !showPassword },
            passwordToggleTestTag = "login_password_toggle",
            staggerIndex = 1,
            testTag = "login_password_input"
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(enabled = !isBusy) { rememberMe = !rememberMe }
                    .testTag("login_remember_me")
            ) {
                Checkbox(
                    checked = rememberMe,
                    enabled = !isBusy,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = DivineIndigo,
                        checkmarkColor = AuthTempleGold
                    )
                )
                Text(
                    text = if (isTelugu) "నన్ను గుర్తుంచుకోండి" else "Remember Me",
                    style = MaterialTheme.typography.bodySmall,
                    color = DivineIndigo
                )
            }

            TextButton(
                enabled = !isBusy,
                onClick = {
                    keyboardController?.hide()
                    viewModel.clearAuthMessages()
                    viewModel.navigateTo(AppRoute.ForgotPassword(identifier.trim()))
                },
                modifier = Modifier.testTag("login_forgot_password_button")
            ) {
                Text(
                    text = if (isTelugu) "పాస్‌వర్డ్ మర్చిపోయారా?" else "Forgot Password?",
                    color = AuthSaffron,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        AuthShimmerPrimaryButton(
            text = when {
                loginSucceeded -> if (isTelugu) "స్వాగతం!" else "Welcome!"
                isTelugu -> "సైన్ ఇన్ చేయండి"
                else -> "Sign In"
            },
            isLoading = authUiState.isLoading,
            isSuccess = loginSucceeded,
            enabled = !isBusy,
            onClick = { submitLogin() },
            testTag = "login_submit_button"
        )

        if (googleConfigured) {
            Spacer(Modifier.height(16.dp))
            AuthOrDivider(isTelugu = isTelugu)
            Spacer(Modifier.height(14.dp))

            GoogleLoginButton(
                text = if (isTelugu) "Google తో కొనసాగండి" else "Continue with Google",
                isLoading = isGoogleLoading,
                enabled = !isBusy,
                onClick = {
                    if (isBusy) return@GoogleLoginButton
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.clearAuthMessages()
                    isGoogleLoading = true
                    scope.launch {
                        val result = AuthService.signInWithGoogleInteractive(
                            context = context,
                            preferredLanguageCode = settings.selectedLanguageCode,
                            darkThemeEnabled = settings.darkThemeEnabled
                        )
                        isGoogleLoading = false
                        result.onSuccess { (uid, name, email) ->
                            loginSucceeded = true
                            delay(180L)
                            viewModel.completeGoogleSignIn(uid, name, email) {
                                Toast.makeText(
                                    context,
                                    if (isTelugu) "Google లాగిన్ విజయవంతమైంది!" else "Signed in with Google!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }.onFailure { err ->
                            loginSucceeded = false
                            if (err !is GetCredentialCancellationException) {
                                viewModel.setAuthError(
                                    telugu = "Google లాగిన్ విఫలమైంది: ${err.localizedMessage ?: "మళ్ళీ ప్రయత్నించండి"}",
                                    english = "Google Sign-In failed: ${err.localizedMessage ?: "Please try again"}"
                                )
                            }
                        }
                    }
                },
                testTag = "login_google_button"
            )
        }

        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = {
                keyboardController?.hide()
                viewModel.clearAuthMessages()
                viewModel.navigateTo(AppRoute.Home)
            },
            enabled = !isBusy,
            border = BorderStroke(1.dp, AuthGoldOutline),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_continue_guest_button")
        ) {
            Text(
                text = if (isTelugu) "అతిథిగా కథలు & పాటలు చూడండి" else "Continue as Guest • Browse Stories",
                color = DivineIndigo,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var registeredSuccess by remember { mutableStateOf(false) }

    val strength = remember(password) { AuthService.evaluatePasswordStrength(password) }
    val googleConfigured = remember(context) {
        AuthService.isGoogleSignInConfigured(context)
    }
    val isBusy = authUiState.isLoading || isGoogleLoading || registeredSuccess

    fun submitRegister() {
        if (isBusy) return
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.registerUser(
            fullName = fullName,
            email = email,
            password = password,
            confirmPassword = confirmPassword,
            acceptedTerms = acceptedTerms,
            onRegistrationComplete = {
                registeredSuccess = true
                Toast.makeText(
                    context,
                    if (isTelugu) "ఖాతా నమోదు పూర్తయింది! దివ్య కథలకు స్వాగతం." else "Account created! Welcome to Divya Kathalu.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    AuthLayout(
        title = if (isTelugu) "మీ ఖాతాను సృష్టించండి" else "Create Your Account",
        subtitle = if (isTelugu) "మీ భక్తి ప్రయాణాన్ని ప్రారంభించండి." else "Begin your devotional journey.",
        isTelugu = isTelugu,
        showBackButton = true,
        onBack = onBack,
        onToggleLanguage = {
            viewModel.selectLanguage(if (isTelugu) AppLanguage.ENGLISH else AppLanguage.TELUGU)
        },
        screenTestTag = "register_screen",
        heroEmblem = { SacredStorybookEmblem(size = 100.dp) },
        bottomFooter = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isTelugu) "ఇప్పటికే ఖాతా ఉందా?" else "Already have an account?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuthWarmIvory.copy(alpha = 0.88f)
                )
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        keyboardController?.hide()
                        viewModel.clearAuthMessages()
                        viewModel.navigateToLoginRoot()
                    },
                    modifier = Modifier.testTag("register_go_login_button")
                ) {
                    Text(
                        text = if (isTelugu) "సైన్ ఇన్ చేయండి" else "Sign In",
                        color = AuthTempleGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) {
        AuthStatusBannerAnimated(
            errorText = if (isTelugu) authUiState.errorTelugu else authUiState.errorEnglish,
            successText = if (isTelugu) authUiState.successTelugu else authUiState.successEnglish
        )

        AuthInput(
            value = fullName,
            onValueChange = { fullName = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "పూర్తి పేరు" else "Full Name",
            placeholder = if (isTelugu) "మీ పూర్తి పేరు" else "Enter your full name",
            leadingIcon = Icons.Default.Person,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            staggerIndex = 0,
            testTag = "register_name_input"
        )
        Spacer(Modifier.height(10.dp))

        AuthInput(
            value = email,
            onValueChange = { email = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "ఇమెయిల్ చిరునామా" else "Email Address",
            placeholder = "name@email.com",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            staggerIndex = 1,
            testTag = "register_email_input"
        )
        Spacer(Modifier.height(10.dp))

        AuthInput(
            value = password,
            onValueChange = { password = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "పాస్‌వర్డ్" else "Password",
            placeholder = if (isTelugu) "కనీసం 8 అక్షరాలు & ఒక అంకె" else "Min 8 chars with letter & number",
            leadingIcon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            isPassword = true,
            passwordVisible = showPassword,
            onTogglePasswordVisibility = { showPassword = !showPassword },
            passwordToggleTestTag = "register_password_toggle",
            staggerIndex = 2,
            testTag = "register_password_input"
        )

        if (password.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            val barColor = when (strength) {
                PasswordStrength.WEAK -> Color(0xFFC62828)
                PasswordStrength.MEDIUM -> AuthSaffron
                PasswordStrength.STRONG -> Color(0xFF2E7D32)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { strength.score },
                    color = barColor,
                    trackColor = AuthGoldOutline.copy(alpha = 0.45f),
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = if (isTelugu) strength.labelTelugu else strength.labelEnglish,
                    style = MaterialTheme.typography.labelSmall,
                    color = barColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        AuthInput(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "పాస్‌వర్డ్ నిర్ధారించండి" else "Confirm Password",
            placeholder = if (isTelugu) "పాస్‌వర్డ్ మళ్ళీ నమోదు చేయండి" else "Re-enter your password",
            leadingIcon = Icons.Default.Key,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { submitRegister() }),
            enabled = !isBusy,
            isPassword = true,
            passwordVisible = showConfirmPassword,
            onTogglePasswordVisibility = { showConfirmPassword = !showConfirmPassword },
            passwordToggleTestTag = "register_confirm_password_toggle",
            staggerIndex = 4,
            testTag = "register_confirm_password_input"
        )

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isBusy) { acceptedTerms = !acceptedTerms }
                .testTag("register_terms_checkbox")
        ) {
            Checkbox(
                checked = acceptedTerms,
                enabled = !isBusy,
                onCheckedChange = { acceptedTerms = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = DivineIndigo,
                    checkmarkColor = AuthTempleGold
                )
            )
            Text(
                text = if (isTelugu) "నేను దివ్య కథలు నిబంధనలు & గోప్యతా విధానాన్ని అంగీకరిస్తున్నాను."
                else "I accept the Divya Kathalu Terms & Privacy Policy.",
                style = MaterialTheme.typography.bodySmall,
                color = AuthMutedInk,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        AuthShimmerPrimaryButton(
            text = when {
                registeredSuccess -> if (isTelugu) "ఖాతా సృష్టించబడింది!" else "Account Created!"
                isTelugu -> "ఖాతా సృష్టించండి"
                else -> "Create Account"
            },
            isLoading = authUiState.isLoading,
            isSuccess = registeredSuccess,
            enabled = !isBusy,
            onClick = { submitRegister() },
            testTag = "register_submit_button"
        )

        if (googleConfigured) {
            Spacer(Modifier.height(14.dp))
            AuthOrDivider(isTelugu = isTelugu)
            Spacer(Modifier.height(12.dp))

            GoogleLoginButton(
                text = if (isTelugu) "Google తో కొనసాగండి" else "Continue with Google",
                isLoading = isGoogleLoading,
                enabled = !isBusy,
                onClick = {
                    if (isBusy) return@GoogleLoginButton
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.clearAuthMessages()
                    isGoogleLoading = true
                    scope.launch {
                        val result = AuthService.signInWithGoogleInteractive(
                            context = context,
                            preferredLanguageCode = settings.selectedLanguageCode,
                            darkThemeEnabled = settings.darkThemeEnabled
                        )
                        isGoogleLoading = false
                        result.onSuccess { (uid, name, gEmail) ->
                            registeredSuccess = true
                            delay(180L)
                            viewModel.completeGoogleSignIn(uid, name, gEmail) {
                                Toast.makeText(
                                    context,
                                    if (isTelugu) "Google ఖాతాతో స్వాగతం!" else "Welcome with Google!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }.onFailure { err ->
                            registeredSuccess = false
                            if (err !is GetCredentialCancellationException) {
                                viewModel.setAuthError(
                                    telugu = "Google నమోదు విఫలమైంది: ${err.localizedMessage ?: "మళ్ళీ ప్రయత్నించండి"}",
                                    english = "Google Sign-In failed: ${err.localizedMessage ?: "Please try again"}"
                                )
                            }
                        }
                    }
                },
                testTag = "register_google_button"
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    viewModel: DivyaKathaluViewModel,
    prefilledIdentifier: String = "",
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU

    var identifier by remember(prefilledIdentifier) { mutableStateOf(prefilledIdentifier) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var resetSucceeded by remember { mutableStateOf(false) }

    val isBusy = authUiState.isLoading || resetSucceeded

    fun submitReset() {
        if (isBusy) return
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.resetPassword(
            identifier = identifier,
            newPassword = newPassword,
            confirmPassword = confirmPassword,
            onSuccessRedirectToLogin = { id ->
                resetSucceeded = true
                Toast.makeText(
                    context,
                    if (isTelugu) "పాస్‌వర్డ్ మార్చబడింది! ఇప్పుడు సైన్ ఇన్ చేయండి." else "Password updated! Please sign in.",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.navigateToLoginRoot(prefilledIdentifier = id)
            }
        )
    }

    AuthLayout(
        title = if (isTelugu) "పాస్‌వర్డ్ పునరుద్ధరణ" else "Reset Password",
        subtitle = if (isTelugu) "కొత్త సురక్షిత పాస్‌వర్డ్ సెట్ చేయండి." else "Set a new secure password for your account.",
        isTelugu = isTelugu,
        showBackButton = true,
        onBack = onBack,
        onToggleLanguage = {
            viewModel.selectLanguage(if (isTelugu) AppLanguage.ENGLISH else AppLanguage.TELUGU)
        },
        screenTestTag = "forgot_password_screen",
        heroEmblem = { DiyaAnimation(size = 94.dp) },
        bottomFooter = {
            TextButton(
                enabled = !isBusy,
                onClick = {
                    keyboardController?.hide()
                    onBack()
                }
            ) {
                Text(
                    text = if (isTelugu) "లాగిన్‌కు తిరిగి వెళ్ళండి" else "Back to Sign In",
                    color = AuthTempleGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        AuthStatusBannerAnimated(
            errorText = if (isTelugu) authUiState.errorTelugu else authUiState.errorEnglish,
            successText = if (isTelugu) authUiState.successTelugu else authUiState.successEnglish
        )

        AuthInput(
            value = identifier,
            onValueChange = { identifier = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "నమోదైన ఇమెయిల్ లేదా మొబైల్" else "Registered Email or Mobile",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            staggerIndex = 0,
            testTag = "forgot_identifier_input"
        )
        Spacer(Modifier.height(10.dp))

        AuthInput(
            value = newPassword,
            onValueChange = { newPassword = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "కొత్త పాస్‌వర్డ్" else "New Password",
            leadingIcon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            enabled = !isBusy,
            isPassword = true,
            passwordVisible = showPassword,
            onTogglePasswordVisibility = { showPassword = !showPassword },
            staggerIndex = 1,
            testTag = "forgot_new_password_input"
        )
        Spacer(Modifier.height(10.dp))

        AuthInput(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; viewModel.clearAuthMessages() },
            label = if (isTelugu) "కొత్త పాస్‌వర్డ్ నిర్ధారించండి" else "Confirm New Password",
            leadingIcon = Icons.Default.Key,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { submitReset() }),
            enabled = !isBusy,
            isPassword = true,
            passwordVisible = showPassword,
            onTogglePasswordVisibility = { showPassword = !showPassword },
            staggerIndex = 2,
            testTag = "forgot_confirm_password_input"
        )
        Spacer(Modifier.height(16.dp))

        AuthShimmerPrimaryButton(
            text = when {
                resetSucceeded -> if (isTelugu) "పాస్‌వర్డ్ మార్చబడింది!" else "Password Updated!"
                isTelugu -> "పాస్‌వర్డ్ మార్చండి"
                else -> "Reset Password"
            },
            isLoading = authUiState.isLoading,
            isSuccess = resetSucceeded,
            enabled = !isBusy,
            onClick = { submitReset() },
            testTag = "forgot_reset_button"
        )
    }
}

@Composable
private fun AuthOrDivider(isTelugu: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = AuthGoldOutline)
        Text(
            text = if (isTelugu) "లేదా" else "OR",
            style = MaterialTheme.typography.labelSmall,
            color = AuthMutedInk,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = AuthGoldOutline)
    }
}

/**
 * Protected User Profile & Account Screen (AppRoute.Profile).
 * Includes Logout Confirmation Dialog and preserves selected language across logout.
 */
@Composable
fun AccountProfileScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val mantraSessions by viewModel.mantraSessions.collectAsStateWithLifecycle()
    val journalEntries by viewModel.prayerJournalEntries.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = {
                Text(
                    text = if (isTelugu) "లాగ్అవుట్ నిర్ధారణ" else "Confirm Logout",
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )
            },
            text = {
                Text(
                    text = if (isTelugu) {
                        "మీరు నిజంగా లాగ్అవుట్ అవ్వాలనుకుంటున్నారా? తదుపరిసారి యాప్ తెరిచినప్పుడు మళ్ళీ లాగిన్ చేయాలి."
                    } else {
                        "Are you sure you want to log out? You will need to sign in again next time you open Divya Kathalu."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logoutUser(context)
                        Toast.makeText(
                            context,
                            if (isTelugu) "విజయవంతంగా లాగ్అవుట్ అయ్యారు" else "Logged out successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828),
                        contentColor = SoftIvory
                    ),
                    modifier = Modifier.testTag("confirm_logout_dialog_button")
                ) {
                    Text(if (isTelugu) "లాగ్అవుట్" else "Log Out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_logout_dialog_button")
                ) {
                    Text(if (isTelugu) "రద్దు" else "Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("account_profile_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = if (isTelugu) "నా భక్తి ఖాతా" else "My Devotional Account",
            subtitleTelugu = currentUser?.fullName ?: if (isTelugu) "లాగిన్ అవసరం" else "Login required",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val user = currentUser
            if (user == null) {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(48.dp))
                        Text(
                            text = if (isTelugu) "రక్షిత ఖాతా విభాగం" else "Protected Account Area",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepMaroon
                        )
                        Text(
                            text = if (isTelugu) "మీ వ్యక్తిగత ప్రొఫైల్ మరియు భక్తి గణాంకాలను చూడటానికి దయచేసి లాగిన్ చేయండి."
                            else "Please sign in to view your devotional profile, account details, and personal progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.navigateTo(AppRoute.Login()) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_guard_login_button")
                        ) {
                            Text(if (isTelugu) "లాగిన్ చేయండి" else "Sign In")
                        }
                        OutlinedButton(
                            onClick = { viewModel.navigateTo(AppRoute.Register) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isTelugu) "కొత్త ఖాతా నమోదు" else "Create Account")
                        }
                    }
                }
            } else {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = DivineIndigo,
                            border = BorderStroke(2.dp, AuthTempleGold),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user.fullName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AuthTempleGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                            }
                            if (user.email.isNotBlank()) {
                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (user.mobileNumber.isNotBlank()) {
                                Text(user.mobileNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrightGold.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = if (user.authProvider == "google") "Google Verified" else if (isTelugu) "సురక్షిత ఖాతా" else "Verified Account",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepMaroon,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isTelugu) "మీ ఆధ్యాత్మిక పురోగతి" else "Your Devotional Journey",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ProfileStatColumn(
                            label = if (isTelugu) "ఇష్టమైనవి" else "Favorites",
                            value = "${favorites.size}",
                            onClick = { viewModel.navigateTo(AppRoute.Favorites) }
                        )
                        ProfileStatColumn(
                            label = if (isTelugu) "జప సెషన్లు" else "Japa",
                            value = "${mantraSessions.size}",
                            onClick = { viewModel.navigateTo(AppRoute.Japamala) }
                        )
                        ProfileStatColumn(
                            label = if (isTelugu) "ప్రార్థనలు" else "Journal",
                            value = "${journalEntries.size}",
                            onClick = { viewModel.navigateTo(AppRoute.PrayerJournal) }
                        )
                        ProfileStatColumn(
                            label = if (isTelugu) "స్ట్రీక్" else "Streak",
                            value = "${settings.readingStreakDays}d"
                        )
                    }
                }

                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isTelugu) "భక్తి & సాధన విభాగాలు" else "Explore Bhakthi & Sadhanai",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.navigateTo(AppRoute.BhakthiAll) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isTelugu) "భక్తి — అన్నీ" else "Bhakthi All")
                        }
                        Button(
                            onClick = { viewModel.navigateTo(AppRoute.SadhanaiAll) },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronOrange, contentColor = SoftIvory),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isTelugu) "సాధన — అన్నీ" else "Sadhanai All")
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showLogoutConfirmDialog = true },
                    border = BorderStroke(1.5.dp, Color(0xFFC62828)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("account_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFC62828))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isTelugu) "లాగ్అవుట్ చేయండి" else "Log Out",
                        color = Color(0xFFC62828),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatColumn(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 4.dp) else Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = SaffronOrange, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
