package com.app.presentation.ui.spaces

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.presentation.ui.BudgiPrimaryPillButton
import com.app.presentation.ui.SpaceTypeBadge3D
import com.app.presentation.ui.WalletoBackground
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.SpacesViewModel

@Composable
fun JoinSpaceScreen(
    inviteCode: String,
    onJoined: () -> Unit,
    onCancel: () -> Unit,
    viewModel: SpacesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    WalletoBackground {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(BudgiSpace.Header)
                        .padding(horizontal = BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    GlassCircleButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCancel()
                        },
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Space Invitation",
                        style = BudgiType.TitleBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = BudgiSpace.MD, vertical = BudgiSpace.SM),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            tier = GlassTier.Elevated,
                            shape = RoundedCornerShape(BudgiRadius.Large),
                            accentTint = AmbientPalette.EmeraldGrowth
                        )
                        .padding(BudgiSpace.MD),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                ) {
                    SpaceTypeBadge3D(
                        spaceType = "CUSTOM",
                        size = BudgiSpace.Header,
                        iconSize = 30.dp,
                        animateEntry = true,
                        showShadow = true
                    )

                    Text(
                        text = "Collaborative Vault Invite",
                        style = BudgiType.TitleBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Join this shared ledger to split bills, track balances, and save towards shared goals together.",
                        style = BudgiType.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                shadowEnabled = false
                            )
                            .padding(vertical = BudgiSpace.SM, horizontal = BudgiSpace.SM),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "INVITE TOKEN",
                            style = BudgiType.Overline,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = inviteCode.uppercase(),
                            style = BudgiType.TitleNumeric.copy(letterSpacing = 3.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = AmbientPalette.EmeraldGrowth,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Encrypted group ledger · Personal data stays private",
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    uiState.error?.let { errText ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Small),
                                    accentTint = AmbientPalette.CoralAlert,
                                    shadowEnabled = false
                                )
                                .padding(BudgiSpace.SM),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errText,
                                style = BudgiType.Caption,
                                color = AmbientPalette.CoralAlert,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    BudgiPrimaryPillButton(
                        text = "Accept & Join Space",
                        onClick = { viewModel.joinSpace(inviteCode, onJoined) },
                        isLoading = uiState.isJoining
                    )

                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCancel()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BudgiSpace.XL)
                    ) {
                        Text(
                            text = "Decline",
                            style = BudgiType.BodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
