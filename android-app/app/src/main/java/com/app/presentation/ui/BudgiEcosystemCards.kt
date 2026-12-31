package com.app.presentation.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.app.presentation.ui.theme.*
import kotlin.math.absoluteValue

/**
 * Ecosystem Card Definition.
 * Simple, grounded, developer-ready copy without AI marketing exaggeration.
 */
data class EcosystemCardItem(
    val id: String,
    val categoryBadge: String,
    val title: String,
    val description: String,
    val ctaText: String,
    val accentColor: Color,
    val iconVector: ImageVector,
    val technicalTag: String,
    val actionType: CardActionType
)

enum class CardActionType {
    COPILOT,
    WEB_PORTAL,
    SHARED_SPACES,
    SMS_SYNC
}

/**
 * High-quality swappable cards showcasing the BudGi ecosystem.
 * - Non-AI generated look: uses custom vector typography and developer-grade telemetry badges
 * - Smooth swipe physics with scale/alpha interpolation and haptic feedback
 * - Adaptive light/dark palette with tactile feedback and deep-link actions
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BudgiEcosystemCardsSection(
    onNavigateToAIChat: () -> Unit,
    onNavigateToSpaces: () -> Unit,
    onManageSmsSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var showWebPortalDialog by remember { mutableStateOf(false) }

    val cards = remember {
        listOf(
            EcosystemCardItem(
                id = "copilot",
                categoryBadge = "AI FINANCIAL COPILOT",
                title = "Ask your ledger anything",
                description = "Check daily safe limits, spot recurring charge spikes, and ask financial questions in plain text.",
                ctaText = "Chat with Copilot",
                accentColor = Color(0xFF38BDF8), // BudGi Signature Sky Cyan
                iconVector = Icons.Outlined.Terminal,
                technicalTag = "ASSISTANT",
                actionType = CardActionType.COPILOT
            ),
            EcosystemCardItem(
                id = "sync",
                categoryBadge = "Cross-device sync",
                title = "One ledger across web & mobile",
                description = "Log transactions on mobile; analyze deep reports on desktop. Real-time updates over WebSocket.",
                ctaText = "Web Dashboard",
                accentColor = Color(0xFF60BCD4), // BudGi Steel Cyan
                iconVector = Icons.Outlined.Devices,
                technicalTag = "REALTIME",
                actionType = CardActionType.WEB_PORTAL
            ),
            EcosystemCardItem(
                id = "spaces",
                categoryBadge = "Shared spaces",
                title = "Group budgets & split tabs",
                description = "Manage shared household bills, trip funds, and settle group balances without manual spreadsheets.",
                ctaText = "Explore Spaces",
                accentColor = Color(0xFF1DBF81), // BudGi Muted Green
                iconVector = Icons.Outlined.Groups,
                technicalTag = "SHARED",
                actionType = CardActionType.SHARED_SPACES
            ),
            EcosystemCardItem(
                id = "privacy",
                categoryBadge = "Local & private",
                title = "Zero-touch SMS transaction sync",
                description = "Bank SMS alerts are parsed locally on your device. Your financial logs never leave your phone.",
                ctaText = "Manage Sync",
                accentColor = Color(0xFFE2B774), // Warm Muted Gold
                iconVector = Icons.Outlined.Security,
                technicalTag = "ON-DEVICE",
                actionType = CardActionType.SMS_SYNC
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { cards.size })

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // ── Section Header & Animated Page Indicator ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = BudgiSpace.Micro),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(cards[pagerState.currentPage].accentColor)
                )
                Text(
                    text = "BUDGI ECOSYSTEM",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Smooth Pill Pager Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                cards.indices.forEach { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 18.dp else 5.dp,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
                        label = "indicator_w"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) {
                            cards[index].accentColor
                        } else {
                            if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f)
                        },
                        animationSpec = tween(220),
                        label = "indicator_c"
                    )

                    Box(
                        modifier = Modifier
                            .height(4.5.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // ── Swappable Cards Pager ──
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fill,
            contentPadding = PaddingValues(horizontal = BudgiSpace.None),
            pageSpacing = BudgiSpace.SM,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val card = cards[page]

            // Calculate swipe offset for smooth scaling and opacity
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerp(0.95f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
            val alpha = lerp(0.75f, 1f, 1f - pageOffset.coerceIn(0f, 1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .liquidGlass(
                        tier = GlassTier.Base,
                        shape = RoundedCornerShape(BudgiRadius.Large),
                        accentTint = card.accentColor
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: Category badge, title, concise description, action button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = BudgiSpace.XS)
                    ) {
                        Text(
                            text = card.categoryBadge,
                            style = BudgiType.CaptionStrong,
                            color = card.accentColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(BudgiRadius.Small))
                                .background(card.accentColor.copy(alpha = 0.12f))
                                .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                        )

                        Spacer(modifier = Modifier.height(BudgiSpace.XS))

                        Text(
                            text = card.title,
                            style = BudgiType.BodyStrong,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(BudgiSpace.Micro))

                        Text(
                            text = card.description,
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(BudgiSpace.SM))

                        Row(
                            modifier = Modifier
                                .liquidGlass(
                                    tier = GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                    accentTint = card.accentColor,
                                    shadowEnabled = false
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    when (card.actionType) {
                                        CardActionType.COPILOT -> onNavigateToAIChat()
                                        CardActionType.WEB_PORTAL -> showWebPortalDialog = true
                                        CardActionType.SHARED_SPACES -> onNavigateToSpaces()
                                        CardActionType.SMS_SYNC -> onManageSmsSync()
                                    }
                                }
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                        ) {
                            Text(
                                text = card.ctaText,
                                style = BudgiType.CaptionStrong,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = card.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Right Column: Recessed Glass Feature Tile
                    Box(
                        modifier = Modifier
                            .size(width = 88.dp, height = 104.dp)
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                accentTint = card.accentColor,
                                shadowEnabled = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                            modifier = Modifier.padding(BudgiSpace.XS)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(BudgiSpace.XL)
                                    .clip(CircleShape)
                                    .background(card.accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = card.iconVector,
                                    contentDescription = null,
                                    tint = card.accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = card.technicalTag,
                                style = BudgiType.CaptionStrong,
                                color = card.accentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Web Portal Connectivity Dialog ──
    if (showWebPortalDialog) {
        AlertDialog(
            onDismissRequest = { showWebPortalDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Devices,
                    contentDescription = null,
                    tint = Color(0xFF06B6D4),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "BudGi Web Portal",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Access your full financial cockpit on any computer browser. Enjoy multi-column data grids, interactive 3D wealth visualizations, and instant synchronization with your mobile ledger.",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Local Web Client: http://localhost:5173",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWebPortalDialog = false
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://localhost:5173"))
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Launch Browser", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWebPortalDialog = false }) {
                    Text("Close")
                }
            },
            shape = RoundedCornerShape(18.dp),
            containerColor = if (isDark) Color(0xFF161922) else MaterialTheme.colorScheme.surface
        )
    }
}
