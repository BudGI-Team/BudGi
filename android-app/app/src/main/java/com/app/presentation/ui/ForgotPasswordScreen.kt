package com.app.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { viewModel.resetState() }
    }

    AuthBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BudgiSpace.Header)
                        .padding(horizontal = BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        onClick = onBack,
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = BudgiSpace.MD),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = uiState.isSuccess,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(150))
                    },
                    label = "forgot_pwd_state"
                ) { sent ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .liquidGlass(
                                tier = GlassTier.Elevated,
                                shape = RoundedCornerShape(BudgiRadius.Large)
                            )
                            .padding(BudgiSpace.MD),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                    ) {
                        if (sent) {
                            Box(
                                modifier = Modifier
                                    .size(BudgiSpace.Header)
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        accentTint = AmbientPalette.EmeraldGrowth,
                                        shadowEnabled = false
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.MarkEmailRead,
                                    contentDescription = null,
                                    modifier = Modifier.size(30.dp),
                                    tint = AmbientPalette.EmeraldGrowth
                                )
                            }
                            Text(
                                "Check your email",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                "We sent a password reset link to $email",
                                style = BudgiType.Body,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(BudgiSpace.XS))
                            MinimalistButton(
                                text = "Back to Login",
                                onClick = onBack
                            )
                        } else {
                            Text(
                                "Forgot password?",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                "Enter your registered email and we will send a secure reset link.",
                                style = BudgiType.Body,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(BudgiSpace.XS))
                            MinimalistTextField(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = "Email address",
                                keyboardType = KeyboardType.Email,
                                enabled = !uiState.isLoading
                            )
                            if (uiState.error != null) {
                                Text(
                                    text = uiState.error.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    style = BudgiType.Caption,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            MinimalistButton(
                                text = "Send Reset Link",
                                loadingText = "Sending link...",
                                onClick = { viewModel.forgotPassword(email) },
                                isLoading = uiState.isLoading,
                                enabled = email.isNotBlank() && !uiState.isLoading
                            )
                        }
                    }
                }
            }
        }
    }
}
