package com.app.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.app.presentation.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(onBack: () -> Unit) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    WalletoBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            CenterAlignedTopAppBar(
                title = { Text("Change Password", style = BudgiType.TitleBold) },
                navigationIcon = {
                    GlassCircleButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = BudgiSpace.SM)
                            .size(BudgiSpace.XL)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = BudgiSpace.MD)
            ) {
                Spacer(modifier = Modifier.height(BudgiSpace.MD))

                Text(
                    "SECURE YOUR ACCOUNT",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = BudgiSpace.XS)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            tier = GlassTier.Base,
                            shape = RoundedCornerShape(BudgiRadius.Large)
                        )
                        .padding(BudgiSpace.SM),
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                ) {
                    MinimalistTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        placeholder = "Current Password",
                        isPassword = true,
                        passwordVisible = currentPasswordVisible,
                        onPasswordToggle = { currentPasswordVisible = !currentPasswordVisible }
                    )
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    
                    MinimalistTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        placeholder = "New Password",
                        isPassword = true,
                        passwordVisible = newPasswordVisible,
                        onPasswordToggle = { newPasswordVisible = !newPasswordVisible }
                    )
                    
                    MinimalistTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "Confirm New Password",
                        isPassword = true,
                        passwordVisible = confirmPasswordVisible,
                        onPasswordToggle = { confirmPasswordVisible = !confirmPasswordVisible }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                val isEnabled = currentPassword.isNotBlank() && newPassword.length >= 8 && newPassword == confirmPassword

                MinimalistButton(
                    text = "Update Password",
                    onClick = { onBack() },
                    isLoading = false,
                    enabled = isEnabled
                )
            }
        }
    }
}
