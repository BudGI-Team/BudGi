package com.app.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.R
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    // Inherits the single root BudgiAmbientCanvas(AmbientPreset.Auth) from AppNavigation
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        content = content
    )
}

@Composable
fun MinimalistTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val glass = LocalGlassColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        placeholder = {
            Text(
                placeholder,
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
            )
        },
        textStyle = BudgiType.Body,
        leadingIcon = leadingIcon,
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = onPasswordToggle) {
                    Icon(
                        if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Password",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(BudgiSpace.Bar),
        shape = RoundedCornerShape(BudgiRadius.Medium),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = glass.elevated.fillTop,
            unfocusedContainerColor = glass.recessed.fillTop,
            disabledContainerColor = glass.recessed.fillTop.copy(alpha = 0.5f),
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.55f else 0.65f),
            unfocusedBorderColor = glass.base.borderTopLeft,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
        ),
        singleLine = true
    )
}

@Composable
fun MinimalistButton(
    text: String,
    onClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") isDark: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    isLoading: Boolean = false,
    loadingText: String? = null,
    enabled: Boolean = true
) {
    val darkTheme = LocalIsDarkTheme.current
    val contentCol = if (darkTheme) DarkColors.BgBase else Color.White

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(BudgiSpace.Bar),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (darkTheme) DarkColors.TextPrimary else LightColors.TextPrimary,
            contentColor = contentCol,
            disabledContainerColor = if (darkTheme) Color.White.copy(alpha = 0.22f) else LightColors.TextPrimary.copy(alpha = 0.18f),
            disabledContentColor = if (darkTheme) Color.White.copy(alpha = 0.45f) else LightColors.TextPrimary.copy(alpha = 0.45f)
        ),
        shape = RoundedCornerShape(BudgiRadius.Pill),
        elevation = ButtonDefaults.buttonElevation(0.dp),
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = if (darkTheme) Color.White else LightColors.TextPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            if (!loadingText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(BudgiSpace.XS))
                Text(
                    text = loadingText,
                    style = BudgiType.BodyStrong,
                    color = if (darkTheme) Color.White.copy(alpha = 0.85f) else LightColors.TextPrimary.copy(alpha = 0.85f)
                )
            }
        } else {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(BudgiSpace.XS))
            }
            Text(
                text = text,
                style = BudgiType.BodyStrong,
                color = if (enabled) contentCol else (if (darkTheme) Color.White.copy(alpha = 0.45f) else LightColors.TextPrimary.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun AuthGoogleButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val glass = LocalGlassColors.current

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(BudgiSpace.Bar),
        shape = RoundedCornerShape(BudgiRadius.Pill),
        border = glassBorderStroke(GlassTier.Elevated),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isDark) glass.base.fillTop else Color.White.copy(alpha = 0.88f),
            disabledContainerColor = if (isDark) glass.recessed.fillTop else Color.White.copy(alpha = 0.55f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onBackground,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(BudgiSpace.XS))
            Text(
                "Connecting...",
                style = BudgiType.BodyStrong,
                color = MaterialTheme.colorScheme.onBackground
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_google),
                contentDescription = "Google",
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(BudgiSpace.SM))
            Text(
                text,
                style = BudgiType.BodyStrong,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun AuthHeaderMedallion(
    title: String,
    subtitle: String
) {
    val reducedMotion = isReducedMotionEnabled()
    val entrance = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            entrance.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 280f))
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            alpha = entrance.value
            translationY = (1f - entrance.value) * 28f
            val s = 0.94f + 0.06f * entrance.value
            scaleX = s
            scaleY = s
        }
    ) {
        Box(
            modifier = Modifier
                .size(BudgiSpace.Header)
                .liquidGlass(
                    tier = GlassTier.Elevated,
                    shape = CircleShape,
                    accentTint = MaterialTheme.colorScheme.primary
                )
                .padding(BudgiSpace.Micro),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.budgi_logo),
                contentDescription = "BudGi Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(BudgiSpace.MD))

        Text(
            text = title,
            style = BudgiType.Display,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(BudgiSpace.XS))
        Text(
            text = subtitle,
            style = BudgiType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SocialCircularButton(iconResId: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(BudgiSpace.XXL)
            .liquidGlass(tier = GlassTier.Base, shape = CircleShape)
            .bouncyClick(scaleDown = 0.93f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun AuthErrorBanner(error: String?) {
    AnimatedVisibility(visible = !error.isNullOrBlank()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BudgiSpace.XS)
                .liquidGlass(
                    tier = GlassTier.Recessed,
                    shape = RoundedCornerShape(BudgiRadius.Small),
                    accentTint = MaterialTheme.colorScheme.error,
                    shadowEnabled = false
                )
                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = error.orEmpty(),
                style = BudgiType.Caption,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun LoginScreen(
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var phone by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(60) }
    var canResend by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val glass = LocalGlassColors.current
    val reducedMotion = isReducedMotionEnabled()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            isGoogleLoading = false
            onLoginSuccess()
            viewModel.resetState()
        }
    }
    LaunchedEffect(uiState.error, uiState.isLoading) {
        if (!uiState.isLoading) isGoogleLoading = false
    }

    LaunchedEffect(uiState.isOtpSent) {
        if (uiState.isOtpSent) {
            countdown = 60
            canResend = false
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
            canResend = true
        }
    }

    val isBusy = uiState.isLoading || isGoogleLoading

    AuthBackground {
        if (uiState.requiresPhoneVerification) {
            PhoneVerificationSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.resetState() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = BudgiSpace.MD)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(BudgiSpace.XXL))

            AuthHeaderMedallion(
                title = if (!uiState.isOtpSent) "Welcome Back" else "Verify Mobile",
                subtitle = if (!uiState.isOtpSent) "Sign in with Google or your mobile number"
                else "Enter the 6-digit code sent to +91 $phone"
            )

            Spacer(modifier = Modifier.height(BudgiSpace.LG))

            // Frosted Glass Auth Card Surface
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        tier = GlassTier.Elevated,
                        shape = RoundedCornerShape(BudgiRadius.Large)
                    )
                    .padding(BudgiSpace.MD)
            ) {
                AnimatedContent(
                    targetState = uiState.isOtpSent,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else if (targetState) {
                            (slideInHorizontally { it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut(tween(150)))
                        } else {
                            (slideInHorizontally { -it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally { it / 3 } + fadeOut(tween(150)))
                        }
                    },
                    label = "login_step_anim"
                ) { otpSent ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (!otpSent) {
                            AuthGoogleButton(
                                text = "Continue with Google",
                                isLoading = isGoogleLoading,
                                enabled = !isBusy
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isGoogleLoading = true
                                val credentialManager = CredentialManager.create(context)
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.google_server_client_id))
                                    .build()
                                val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
                                coroutineScope.launch {
                                    try {
                                        val result = credentialManager.getCredential(context, request)
                                        val credential = result.credential
                                        if (credential is GoogleIdTokenCredential) {
                                            viewModel.handleGoogleSignIn(credential.idToken)
                                        } else {
                                            isGoogleLoading = false
                                        }
                                    } catch (e: Exception) {
                                        isGoogleLoading = false
                                        viewModel.setAuthError("Google Sign-In failed: ${e.localizedMessage ?: "Cancelled"}")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.MD))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = glass.divider)
                                Text(
                                    "OR WITH PHONE",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = BudgiSpace.SM)
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f), color = glass.divider)
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.MD))

                            MinimalistTextField(
                                value = phone,
                                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phone = it },
                                placeholder = "10-digit mobile number",
                                keyboardType = KeyboardType.Phone,
                                enabled = !isBusy,
                                leadingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = BudgiSpace.SM, end = BudgiSpace.XS)
                                    ) {
                                        Text(
                                            "+91",
                                            style = BudgiType.BodyNumeric,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(Modifier.width(BudgiSpace.XS))
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(20.dp)
                                                .background(glass.divider)
                                        )
                                    }
                                }
                            )

                            AuthErrorBanner(uiState.error)

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistButton(
                                text = "Send Verification Code",
                                loadingText = "Sending code...",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.phoneLoginRequest(phone)
                                },
                                isLoading = uiState.isLoading && !isGoogleLoading,
                                enabled = phone.length == 10 && !isBusy
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        shadowEnabled = false
                                    )
                                    .padding(BudgiSpace.SM),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Sent to",
                                        style = BudgiType.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "+91 $phone",
                                        style = BudgiType.BodyNumeric,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Text(
                                    "Change",
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable(enabled = !isBusy) {
                                        viewModel.resetOtpState()
                                        otp = ""
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistTextField(
                                value = otp,
                                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otp = it },
                                placeholder = "6-digit OTP",
                                keyboardType = KeyboardType.NumberPassword,
                                enabled = !isBusy
                            )

                            AuthErrorBanner(uiState.error)

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (canResend) {
                                    Text(
                                        "Resend Code",
                                        style = BudgiType.CaptionStrong,
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier.clickable(enabled = !isBusy) {
                                            viewModel.phoneLoginRequest(phone)
                                        }
                                    )
                                } else {
                                    Text(
                                        "Resend in ${countdown}s",
                                        style = BudgiType.CaptionNumeric,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistButton(
                                text = "Verify & Sign In",
                                loadingText = "Verifying...",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.phoneLoginVerify(phone, otp)
                                },
                                isLoading = uiState.isLoading,
                                enabled = otp.length == 6 && !isBusy
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.padding(top = BudgiSpace.MD, bottom = BudgiSpace.LG),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "New to BudGi? ",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Create account",
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        viewModel.resetOtpState()
                        onNavigateToSignUp()
                    }
                )
            }
        }
    }
}

@Composable
fun SignUpScreen(
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(60) }
    var canResend by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val glass = LocalGlassColors.current
    val reducedMotion = isReducedMotionEnabled()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            isGoogleLoading = false
            onSignUpSuccess()
            viewModel.resetState()
        }
    }
    LaunchedEffect(uiState.error, uiState.isLoading) {
        if (!uiState.isLoading) isGoogleLoading = false
    }

    LaunchedEffect(uiState.isOtpSent) {
        if (uiState.isOtpSent) {
            countdown = 60
            canResend = false
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
            canResend = true
        }
    }

    val isBusy = uiState.isLoading || isGoogleLoading

    AuthBackground {
        if (uiState.requiresPhoneVerification) {
            PhoneVerificationSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.resetState() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = BudgiSpace.MD)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(BudgiSpace.XL))

            AuthHeaderMedallion(
                title = if (!uiState.isOtpSent) "Create Account" else "Confirm Phone",
                subtitle = if (!uiState.isOtpSent) "Join BudGi with Google or your mobile number"
                else "Enter the 6-digit code sent to +91 $phone"
            )

            Spacer(modifier = Modifier.height(BudgiSpace.LG))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        tier = GlassTier.Elevated,
                        shape = RoundedCornerShape(BudgiRadius.Large)
                    )
                    .padding(BudgiSpace.MD)
            ) {
                AnimatedContent(
                    targetState = uiState.isOtpSent,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else if (targetState) {
                            (slideInHorizontally { it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut(tween(150)))
                        } else {
                            (slideInHorizontally { -it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally { it / 3 } + fadeOut(tween(150)))
                        }
                    },
                    label = "signup_step_anim"
                ) { otpSent ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (!otpSent) {
                            AuthGoogleButton(
                                text = "Sign up with Google",
                                isLoading = isGoogleLoading,
                                enabled = !isBusy
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isGoogleLoading = true
                                val credentialManager = CredentialManager.create(context)
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.google_server_client_id))
                                    .build()
                                val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
                                coroutineScope.launch {
                                    try {
                                        val result = credentialManager.getCredential(context, request)
                                        val credential = result.credential
                                        if (credential is GoogleIdTokenCredential) {
                                            viewModel.handleGoogleSignIn(credential.idToken)
                                        } else {
                                            isGoogleLoading = false
                                        }
                                    } catch (e: Exception) {
                                        isGoogleLoading = false
                                        viewModel.setAuthError("Google Sign-In failed: ${e.localizedMessage ?: "Cancelled"}")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.MD))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = glass.divider)
                                Text(
                                    "OR REGISTER",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = BudgiSpace.SM)
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f), color = glass.divider)
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.MD))

                            MinimalistTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = "Full name",
                                enabled = !isBusy
                            )

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistTextField(
                                value = phone,
                                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phone = it },
                                placeholder = "10-digit mobile number",
                                keyboardType = KeyboardType.Phone,
                                enabled = !isBusy,
                                leadingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = BudgiSpace.SM, end = BudgiSpace.XS)
                                    ) {
                                        Text("+91", style = BudgiType.BodyNumeric, color = MaterialTheme.colorScheme.onBackground)
                                        Spacer(Modifier.width(BudgiSpace.XS))
                                        Box(modifier = Modifier.width(1.dp).height(20.dp).background(glass.divider))
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistTextField(
                                value = username,
                                onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
                                placeholder = "Username (optional)",
                                enabled = !isBusy
                            )

                            AuthErrorBanner(uiState.error)

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistButton(
                                text = "Continue with Phone",
                                loadingText = "Sending code...",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.phoneRegisterRequest(phone, name, username.ifBlank { null })
                                },
                                isLoading = uiState.isLoading && !isGoogleLoading,
                                enabled = name.trim().length >= 2 && phone.length == 10 && !isBusy
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        shadowEnabled = false
                                    )
                                    .padding(BudgiSpace.SM),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Sent to", style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("+91 $phone", style = BudgiType.BodyNumeric, color = MaterialTheme.colorScheme.onBackground)
                                }
                                Text(
                                    "Change",
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable(enabled = !isBusy) {
                                        viewModel.resetOtpState()
                                        otp = ""
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistTextField(
                                value = otp,
                                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otp = it },
                                placeholder = "6-digit OTP",
                                keyboardType = KeyboardType.NumberPassword,
                                enabled = !isBusy
                            )

                            AuthErrorBanner(uiState.error)

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (canResend) {
                                    Text(
                                        "Resend Code",
                                        style = BudgiType.CaptionStrong,
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier.clickable(enabled = !isBusy) {
                                            viewModel.phoneRegisterRequest(phone, name, username.ifBlank { null })
                                        }
                                    )
                                } else {
                                    Text(
                                        "Resend in ${countdown}s",
                                        style = BudgiType.CaptionNumeric,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(BudgiSpace.SM))

                            MinimalistButton(
                                text = "Complete Registration",
                                loadingText = "Creating account...",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.phoneRegisterVerify(phone, otp, name, username.ifBlank { null })
                                },
                                isLoading = uiState.isLoading,
                                enabled = otp.length == 6 && !isBusy
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.padding(top = BudgiSpace.MD, bottom = BudgiSpace.LG),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Already have an account? ",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Log In",
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        viewModel.resetOtpState()
                        onNavigateToLogin()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneVerificationSheet(
    viewModel: AuthViewModel,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var phone by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(60) }
    var canResend by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isOtpSent) {
        if (uiState.isOtpSent) {
            countdown = 60
            canResend = false
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
            canResend = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = glassFillColor(GlassTier.Chrome),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        shape = RoundedCornerShape(topStart = BudgiRadius.Large, topEnd = BudgiRadius.Large)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BudgiSpace.MD, vertical = BudgiSpace.SM)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                if (!uiState.isOtpSent) "Phone Verification" else "Enter Verification Code",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(BudgiSpace.Micro))

            Text(
                if (!uiState.isOtpSent) "Link your mobile number to secure your BudGi account."
                else "Enter the 6-digit code sent to +91 $phone",
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AuthErrorBanner(uiState.error)

            Spacer(modifier = Modifier.height(BudgiSpace.MD))

            if (!uiState.isOtpSent) {
                MinimalistTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) phone = it },
                    placeholder = "10-digit mobile number",
                    keyboardType = KeyboardType.Phone,
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(BudgiSpace.SM))

                MinimalistButton(
                    text = "Send 6-Digit OTP",
                    loadingText = "Sending...",
                    onClick = {
                        val clean = phone.filter { it.isDigit() }
                        viewModel.sendPhoneOtp("+91$clean")
                    },
                    isLoading = uiState.isLoading,
                    enabled = phone.length == 10 && !uiState.isLoading
                )
            } else {
                MinimalistTextField(
                    value = otp,
                    onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) otp = it },
                    placeholder = "6-digit OTP",
                    keyboardType = KeyboardType.NumberPassword,
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(BudgiSpace.SM))

                MinimalistButton(
                    text = "Verify & Continue",
                    loadingText = "Verifying...",
                    onClick = {
                        val clean = phone.filter { it.isDigit() }
                        viewModel.verifyPhoneOtp("+91$clean", otp)
                    },
                    isLoading = uiState.isLoading,
                    enabled = otp.length == 6 && !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(BudgiSpace.SM))

                if (canResend) {
                    Text(
                        "Resend Code",
                        style = BudgiType.CaptionStrong,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(enabled = !uiState.isLoading) {
                            val clean = phone.filter { it.isDigit() }
                            viewModel.sendPhoneOtp("+91$clean")
                        }
                    )
                } else {
                    Text(
                        "Resend in ${countdown}s",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(BudgiSpace.SM))
        }
    }
}
