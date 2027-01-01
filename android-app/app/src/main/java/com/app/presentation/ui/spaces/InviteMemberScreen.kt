package com.app.presentation.ui.spaces

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.presentation.ui.BudgiPrimaryPillButton
import com.app.presentation.ui.SpaceTypeBadge3D
import com.app.presentation.ui.WalletoBackground
import com.app.presentation.ui.resolveSpaceTypeSpec
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.SpacesViewModel

@Composable
fun InviteMemberScreen(
    spaceId: String,
    onBack: () -> Unit,
    viewModel: SpacesViewModel = hiltViewModel()
) {
    val space by viewModel.getSpaceById(spaceId).collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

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
                            onBack()
                        },
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Invite Member",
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
                val currentSpace = space
                if (currentSpace != null) {
                    val spec = resolveSpaceTypeSpec(currentSpace.type)
                    val inviteLink = "budgi://invite?code=${currentSpace.inviteCode}"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Elevated,
                                shape = RoundedCornerShape(BudgiRadius.Large),
                                accentTint = spec.primaryColor
                            )
                            .padding(BudgiSpace.MD),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                    ) {
                        SpaceTypeBadge3D(
                            spaceType = currentSpace.type,
                            size = BudgiSpace.Header,
                            iconSize = 30.dp,
                            animateEntry = true,
                            showShadow = true
                        )

                        Text(
                            text = "Invite to ${currentSpace.name}",
                            style = BudgiType.TitleBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Share this code or invite link so collaborators can split expenses and contribute to shared goals.",
                            style = BudgiType.Body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Medium),
                                    shadowEnabled = false
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    clipboardManager.setText(AnnotatedString(currentSpace.inviteCode))
                                    Toast.makeText(context, "Invite code copied", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "INVITE CODE",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentSpace.inviteCode.uppercase(),
                                    style = BudgiType.TitleNumeric.copy(letterSpacing = 3.sp),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            GlassCircleButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    clipboardManager.setText(AnnotatedString(currentSpace.inviteCode))
                                    Toast.makeText(context, "Invite code copied", Toast.LENGTH_SHORT).show()
                                },
                                tier = GlassTier.Base,
                                modifier = Modifier.size(BudgiSpace.XL)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Code",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Shared ledger only · Personal accounts stay private",
                                style = BudgiType.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        BudgiPrimaryPillButton(
                            text = "Share Invitation",
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Join my '${currentSpace.name}' space on BudGi!\nInvite code: ${currentSpace.inviteCode}\nLink: $inviteLink"
                                    )
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Invite to ${currentSpace.name}"))
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (isDark) DarkColors.BgBase else Color.White
                                )
                            }
                        )
                    }
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}
