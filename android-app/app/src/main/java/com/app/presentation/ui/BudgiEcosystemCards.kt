package com.app.presentation.ui

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.app.R
import com.app.presentation.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

data class EcosystemCardItem(
    val id: String,
    val categoryBadge: String,
    val title: String,
    val description: String,
    val ctaText: String,
    val accentColor: Color,
    @param:DrawableRes val imageRes: Int,
    val actionType: CardActionType
)

enum class CardActionType {
    COPILOT,
    WEB_PORTAL,
    SHARED_SPACES,
    SMS_SYNC
}

/**
 * Editorial swappable showcase cards for the BudGi ecosystem.
 * Features custom studio glass hardware photography with smooth pager parallax,
 * tappable animated pill indicators, and crisp high-contrast overlay typography.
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
    val coroutineScope = rememberCoroutineScope()
    val isDark = LocalIsDarkTheme.current
    val reducedMotion = isReducedMotionEnabled()

    var showWebPortalDialog by remember { mutableStateOf(false) }

    val cards = remember {
        listOf(
            EcosystemCardItem(
                id = "copilot",
                categoryBadge = "FINANCIAL COPILOT",
                title = "Ask your ledger anything",
                description = "Check safe daily limits, flag recurring spikes, and get grounded answers from your real data.",
                ctaText = "Open Copilot",
                accentColor = Color(0xFF38BDF8),
                imageRes = R.drawable.eco_copilot,
                actionType = CardActionType.COPILOT
            ),
            EcosystemCardItem(
                id = "sync",
                categoryBadge = "CROSS-DEVICE SYNC",
                title = "Web and mobile, unified",
                description = "Capture spends on phone and inspect deep reports on desktop over real-time sync.",
                ctaText = "Web Dashboard",
                accentColor = Color(0xFF60BCD4),
                imageRes = R.drawable.eco_sync,
                actionType = CardActionType.WEB_PORTAL
            ),
            EcosystemCardItem(
                id = "spaces",
                categoryBadge = "SHARED SPACES",
                title = "Group budgets & splits",
                description = "Track household expenses, trips, and pending settlements in one calm shared ledger.",
                ctaText = "Explore Spaces",
                accentColor = Color(0xFF1DBF81),
                imageRes = R.drawable.eco_spaces,
                actionType = CardActionType.SHARED_SPACES
            ),
            EcosystemCardItem(
                id = "privacy",
                categoryBadge = "LOCAL & PRIVATE",
                title = "On-device SMS tracking",
                description = "Bank alerts are parsed locally on your phone with zero third-party inbox access.",
                ctaText = "Manage Sync",
                accentColor = Color(0xFFE2B774),
                imageRes = R.drawable.eco_privacy,
                actionType = CardActionType.SMS_SYNC
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { cards.size })

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = BudgiSpace.XS),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
    ) {
        // ── Section Header & Tappable Pill Indicator ──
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
                        .size(BudgiSpace.XS)
                        .clip(CircleShape)
                        .background(cards[pagerState.currentPage].accentColor)
                )
                Text(
                    text = "BUDGI ECOSYSTEM",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro),
                verticalAlignment = Alignment.CenterVertically
            ) {
                cards.indices.forEach { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) BudgiSpace.MD else BudgiSpace.XS,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        label = "eco_indicator_w"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) {
                            cards[index].accentColor
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.18f else 0.14f)
                        },
                        animationSpec = tween(220),
                        label = "eco_indicator_c"
                    )

                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                    )
                }
            }
        }

        // ── Full-Bleed Editorial Glass Photography Pager ──
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fill,
            pageSpacing = BudgiSpace.SM,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val card = cards[page]
            val signedOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val absOffset = signedOffset.absoluteValue.coerceIn(0f, 1f)
            val cardScale = if (reducedMotion) 1f else lerp(0.955f, 1f, 1f - absOffset)
            val cardAlpha = if (reducedMotion) 1f else lerp(0.76f, 1f, 1f - absOffset)

            val cardShape = RoundedCornerShape(BudgiRadius.Large)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    .clip(cardShape)
                    .background(Color(0xFF0B0F17))
                    .bouncyClick(scaleDown = 0.975f) {
                        when (card.actionType) {
                            CardActionType.COPILOT -> onNavigateToAIChat()
                            CardActionType.WEB_PORTAL -> showWebPortalDialog = true
                            CardActionType.SHARED_SPACES -> onNavigateToSpaces()
                            CardActionType.SMS_SYNC -> onManageSmsSync()
                        }
                    }
            ) {
                // Studio glass hardware image anchored right with subtle horizontal parallax
                Image(
                    painter = painterResource(id = card.imageRes),
                    contentDescription = card.title,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!reducedMotion) {
                                scaleX = 1.08f
                                scaleY = 1.08f
                                translationX = signedOffset * 36f
                            }
                        }
                )

                // Editorial smoked-obsidian readability scrim (left heavy, right open to showcase artwork)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xF2090D14),
                                    0.46f to Color(0xD90A0E16),
                                    0.72f to Color(0x660A0E16),
                                    1.0f to Color(0x140A0E16)
                                )
                            )
                        )
                )

                // Crisp vertical bottom vignette + accent specular rim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    card.accentColor.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    Color(0x7306080D)
                                )
                            )
                        )
                        .liquidGlass(
                            tier = GlassTier.Base,
                            shape = cardShape,
                            accentTint = card.accentColor,
                            shadowEnabled = false
                        )
                )

                // Foreground Copy & Pill Action
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.72f)
                        .padding(BudgiSpace.SM),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                        Text(
                            text = card.categoryBadge,
                            style = BudgiType.Overline,
                            color = card.accentColor,
                            maxLines = 1
                        )

                        Text(
                            text = card.title,
                            style = BudgiType.TitleBold,
                            color = Color(0xFFF5F7FA),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = card.description,
                            style = BudgiType.Caption,
                            color = Color(0xFFC2CAD6),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(BudgiRadius.Pill))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Text(
                            text = card.ctaText,
                            style = BudgiType.CaptionStrong,
                            color = Color(0xFFF5F7FA)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = card.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    // ── Frosted Web Portal Connectivity Dialog ──
    if (showWebPortalDialog) {
        AlertDialog(
            onDismissRequest = { showWebPortalDialog = false },
            containerColor = glassModalColor(),
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(BudgiRadius.Large),
            icon = {
                ApplyModalWindowBlur()
                IconBadge3D(
                    icon = Icons.Outlined.Devices,
                    primaryColor = DarkColors.Accent,
                    size = 48.dp,
                    iconSize = 24.dp,
                    showShadow = true
                )
            },
            title = {
                Text(
                    text = "BudGi Web Portal",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    Text(
                        text = "Inspect full multi-column cashflow grids, export statements, and sync live with your mobile ledger from any browser.",
                        style = BudgiType.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                shadowEnabled = false
                            )
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                    ) {
                        Text(
                            text = "https://budgi-client.vercel.app/",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWebPortalDialog = false
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://budgi-client.vercel.app/"))
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(BudgiSpace.Micro))
                    Text("Open browser", style = BudgiType.BodyStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWebPortalDialog = false }) {
                    Text("Close", style = BudgiType.BodyMedium)
                }
            }
        )
    }
}
