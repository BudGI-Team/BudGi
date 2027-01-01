package com.app.presentation.ui.spaces

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.data.local.SpaceJsonCodec
import com.app.data.local.entity.SharedSpaceEntity
import com.app.presentation.ui.BudgiPrimaryPillButton
import com.app.presentation.ui.GlassAccentDot
import com.app.presentation.ui.LiquidProgressIndicator
import com.app.presentation.ui.SkeletonList
import com.app.presentation.ui.SpaceTypeBadge3D
import com.app.presentation.ui.WalletoBackground
import com.app.presentation.ui.bouncyClick
import com.app.presentation.ui.resolveSpaceTypeSpec
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.SpacesViewModel
import kotlin.math.roundToInt

private data class SpaceTemplate(
    val title: String,
    val subtitle: String,
    val suggestedName: String,
    val typeId: String
)

private val SPACE_TEMPLATES = listOf(
    SpaceTemplate(
        title = "Roommates",
        subtitle = "Rent, Wi-Fi & bills",
        suggestedName = "Flat & Utilities",
        typeId = "ROOMMATES"
    ),
    SpaceTemplate(
        title = "Couple Goals",
        subtitle = "Savings & dates",
        suggestedName = "Together Fund",
        typeId = "COUPLE"
    ),
    SpaceTemplate(
        title = "Group Trip",
        subtitle = "Equal travel splits",
        suggestedName = "Weekend Getaway",
        typeId = "TRIP"
    ),
    SpaceTemplate(
        title = "Family Budget",
        subtitle = "Household ledger",
        suggestedName = "Home Ledger",
        typeId = "FAMILY"
    )
)

private val AVATAR_RING_COLORS = listOf(
    Color(0xFF0284C7),
    Color(0xFF1DBF81),
    Color(0xFFD97706),
    Color(0xFFD65178),
    Color(0xFF0D9488)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollaborativeSpacesScreen(
    windowSizeClass: WindowSizeClass,
    onNavigateToSpace: (String) -> Unit,
    onBack: () -> Unit = {},
    viewModel: SpacesViewModel = hiltViewModel()
) {
    val spaces by viewModel.spaces.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    var presetType by remember { mutableStateOf("ROOMMATES") }
    var showJoinDialog by remember { mutableStateOf(false) }

    val openCreateWithTemplate: (String, String) -> Unit = { name, type ->
        presetName = name
        presetType = type
        showCreateDialog = true
    }

    val onShareInvite: (SharedSpaceEntity) -> Unit = { space ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(
                Intent.EXTRA_TEXT,
                "Join my shared space \"${space.name}\" on BudGi!\nInvite code: ${space.inviteCode}\nbudgi://invite?code=${space.inviteCode}"
            )
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Invite to ${space.name}"))
    }

    val pullToRefreshState = rememberPullToRefreshState()
    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) viewModel.refreshSpaces()
    }
    LaunchedEffect(uiState.isRefreshing) {
        if (!uiState.isRefreshing && pullToRefreshState.isRefreshing) pullToRefreshState.endRefresh()
    }
    LaunchedEffect(uiState.error, uiState.message) {
        val text = uiState.error ?: uiState.message
        if (!text.isNullOrBlank()) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearFeedback()
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "spaces_sync_spin")
    val syncRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "spaces_sync_angle"
    )

    val primaryBtnBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryBtnFg = if (isDark) DarkColors.BgBase else Color.White

    WalletoBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(BudgiSpace.Header)
                        .padding(horizontal = BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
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
                        Column {
                            Text(
                                text = "Spaces",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "SHARED LEDGERS & GOALS",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        GlassCircleButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showJoinDialog = true
                            },
                            modifier = Modifier.size(BudgiSpace.XL)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GroupAdd,
                                contentDescription = "Join with code",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        GlassCircleButton(
                            onClick = {
                                if (!uiState.isRefreshing) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.refreshSpaces()
                                }
                            },
                            modifier = Modifier.size(BudgiSpace.XL)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync spaces",
                                tint = if (uiState.isRefreshing) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .then(if (uiState.isRefreshing) Modifier.rotate(syncRotation) else Modifier)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (spaces.isNotEmpty()) {
                    FloatingActionButton(
                        onClick = {
                            if (!uiState.isCreating) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                openCreateWithTemplate("", "ROOMMATES")
                            }
                        },
                        modifier = Modifier.padding(bottom = BudgiSpace.DockClearance + BudgiSpace.XS),
                        containerColor = primaryBtnBg,
                        contentColor = primaryBtnFg,
                        shape = RoundedCornerShape(BudgiRadius.Pill),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.Micro),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            if (uiState.isCreating) {
                                CircularProgressIndicator(
                                    color = primaryBtnFg,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(Icons.Default.Add, contentDescription = "Create Space", modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = if (uiState.isCreating) "Creating..." else "New Space",
                                style = BudgiType.BodyStrong
                            )
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(pullToRefreshState.nestedScrollConnection)
            ) {
                AnimatedContent(
                    targetState = Triple(spaces.isEmpty(), uiState.isLoading, spaces.size),
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "spaces_content_state"
                ) { (isEmpty, isLoading, _) ->
                    if (isEmpty && isLoading) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                        ) {
                            SkeletonList(count = 4)
                        }
                    } else if (isEmpty) {
                        SpacesEmptyShowcase(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding),
                            isCreating = uiState.isCreating,
                            isJoining = uiState.isJoining,
                            onCreateClick = { openCreateWithTemplate("", "ROOMMATES") },
                            onJoinClick = { showJoinDialog = true },
                            onTemplateClick = { template ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                openCreateWithTemplate(template.suggestedName, template.typeId)
                            }
                        )
                    } else {
                        val totalPooledSavings = remember(spaces) {
                            spaces.sumOf { space ->
                                SpaceJsonCodec.parseList(space.goalsJson)
                                    .sumOf { (it["currentAmount"] as? Number)?.toDouble() ?: 0.0 }
                            }
                        }
                        val totalPooledTarget = remember(spaces) {
                            spaces.sumOf { space ->
                                SpaceJsonCodec.parseList(space.goalsJson)
                                    .sumOf { (it["targetAmount"] as? Number)?.toDouble() ?: 0.0 }
                            }
                        }
                        val totalMembers = remember(spaces) {
                            spaces.sumOf { SpaceJsonCodec.parseList(it.membersJson).size.coerceAtLeast(1) }
                        }
                        val totalSplitVolume = remember(spaces) {
                            spaces.sumOf { space ->
                                SpaceJsonCodec.parseList(space.expensesJson)
                                    .filterNot { it["isSettlement"] == true }
                                    .sumOf { (it["amount"] as? Number)?.toDouble() ?: 0.0 }
                            }
                        }
                        val overallProgress = if (totalPooledTarget > 0) {
                            (totalPooledSavings / totalPooledTarget).toFloat().coerceIn(0f, 1f)
                        } else 0f

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(horizontal = BudgiSpace.SM),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                            contentPadding = PaddingValues(
                                top = BudgiSpace.XS,
                                bottom = BudgiSpace.DockClearance + BudgiSpace.Header + BudgiSpace.MD
                            )
                        ) {
                            // ── Hero Portfolio Cockpit ──
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Elevated,
                                            shape = RoundedCornerShape(BudgiRadius.Large),
                                            accentTint = AmbientPalette.EmeraldGrowth
                                        )
                                        .padding(BudgiSpace.MD),
                                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                            ) {
                                                GlassAccentDot(color = AmbientPalette.EmeraldGrowth, size = 8.dp)
                                                Text(
                                                    text = "TOTAL POOLED FUNDS",
                                                    style = BudgiType.Overline,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "₹${"%,.0f".format(totalPooledSavings)}",
                                                style = BudgiType.DisplayNumeric,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }

                                        SpaceTypeBadge3D(
                                            spaceType = "CUSTOM",
                                            size = 52.dp,
                                            iconSize = 24.dp,
                                            animateEntry = true,
                                            showShadow = true
                                        )
                                    }

                                    // 3-KPI Recessed Strip
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .liquidGlass(
                                                tier = GlassTier.Recessed,
                                                shape = RoundedCornerShape(BudgiRadius.Medium),
                                                shadowEnabled = false
                                            )
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SpaceKpiCell("VAULTS", "${spaces.size}", Modifier.weight(1f))
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(BudgiSpace.LG)
                                                .background(LocalGlassColors.current.divider)
                                        )
                                        SpaceKpiCell("MEMBERS", "$totalMembers", Modifier.weight(1f))
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(BudgiSpace.LG)
                                                .background(LocalGlassColors.current.divider)
                                        )
                                        SpaceKpiCell("SPLIT VOL", "₹${compactRupee(totalSplitVolume)}", Modifier.weight(1f))
                                    }

                                    if (totalPooledTarget > 0) {
                                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Combined goal target ₹${"%,.0f".format(totalPooledTarget)}",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${(overallProgress * 100).roundToInt()}%",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = AmbientPalette.EmeraldGrowth
                                                )
                                            }
                                            LiquidProgressIndicator(
                                                progress = overallProgress,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp),
                                                color = AmbientPalette.EmeraldGrowth,
                                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                            )
                                        }
                                    }

                                    // Capability story strip
                                    SpacesCapabilityRow()

                                    // Consistent Monochrome + Frosted Action Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        Button(
                                            onClick = { openCreateWithTemplate("", "ROOMMATES") },
                                            enabled = !uiState.isCreating,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(BudgiSpace.XXL),
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            elevation = ButtonDefaults.buttonElevation(0.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = primaryBtnBg,
                                                contentColor = primaryBtnFg
                                            )
                                        ) {
                                            if (uiState.isCreating) {
                                                CircularProgressIndicator(
                                                    color = primaryBtnFg,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(BudgiSpace.Micro))
                                            Text("New Space", style = BudgiType.BodyStrong)
                                        }

                                        OutlinedButton(
                                            onClick = { showJoinDialog = true },
                                            enabled = !uiState.isJoining,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(BudgiSpace.XXL),
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            border = glassBorderStroke(GlassTier.Elevated),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = glassFillColor(GlassTier.Recessed),
                                                contentColor = MaterialTheme.colorScheme.onBackground
                                            )
                                        ) {
                                            if (uiState.isJoining) {
                                                CircularProgressIndicator(
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(BudgiSpace.Micro))
                                            Text("Join Code", style = BudgiType.BodyStrong)
                                        }
                                    }
                                }
                            }

                            // ── Active Vaults Section Header ──
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = BudgiSpace.Micro, start = BudgiSpace.Micro, end = BudgiSpace.Micro),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ACTIVE VAULTS",
                                        style = BudgiType.Overline,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${spaces.size} Active",
                                        style = BudgiType.CaptionNumeric,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(spaces, key = { it.id }) { space ->
                                SpaceCard(
                                    space = space,
                                    onClick = { onNavigateToSpace(space.id) },
                                    onInviteClick = { onShareInvite(space) }
                                )
                            }

                            // ── Quick-Start Use-Case Templates ──
                            item {
                                Column(
                                    modifier = Modifier.padding(top = BudgiSpace.XS),
                                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = BudgiSpace.Micro),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "QUICK TEMPLATES",
                                            style = BudgiType.Overline,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Tap to launch",
                                            style = BudgiType.Caption,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TemplateCarousel(
                                        onTemplateClick = { template ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            openCreateWithTemplate(template.suggestedName, template.typeId)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                PullToRefreshContainer(
                    state = pullToRefreshState,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .scale(0.85f),
                    containerColor = glassFillColor(GlassTier.Chrome),
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateSpaceDialog(
            initialName = presetName,
            initialType = presetType,
            isSubmitting = uiState.isCreating,
            onDismiss = { if (!uiState.isCreating) showCreateDialog = false },
            onCreate = { name, type ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.createSpace(name, type) { createdId ->
                    showCreateDialog = false
                    onNavigateToSpace(createdId)
                }
            }
        )
    }

    if (showJoinDialog) {
        JoinSpaceDialog(
            isSubmitting = uiState.isJoining,
            onDismiss = { if (!uiState.isJoining) showJoinDialog = false },
            onJoin = { code ->
                viewModel.joinSpace(code) { showJoinDialog = false }
            }
        )
    }
}

@Composable
private fun SpaceKpiCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = BudgiType.Overline,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = BudgiType.BodyNumeric,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun SpacesCapabilityRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
    ) {
        CapabilityChip(Icons.Default.Timeline, "Live Splits", Modifier.weight(1f))
        CapabilityChip(Icons.Default.Savings, "Shared Goals", Modifier.weight(1f))
        CapabilityChip(Icons.Default.VerifiedUser, "Private Sync", Modifier.weight(1f))
    }
}

@Composable
private fun CapabilityChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .liquidGlass(
                tier = GlassTier.Recessed,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                shadowEnabled = false
            )
            .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro + 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = BudgiType.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TemplateCarousel(onTemplateClick: (SpaceTemplate) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
    ) {
        items(SPACE_TEMPLATES) { template ->
            val spec = remember(template.typeId) { resolveSpaceTypeSpec(template.typeId) }
            Column(
                modifier = Modifier
                    .width(148.dp)
                    .liquidGlass(
                        tier = GlassTier.Base,
                        shape = RoundedCornerShape(BudgiRadius.Large),
                        accentTint = spec.primaryColor
                    )
                    .bouncyClick(scaleDown = 0.96f) { onTemplateClick(template) }
                    .padding(BudgiSpace.SM),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                SpaceTypeBadge3D(
                    spaceType = template.typeId,
                    size = 40.dp,
                    iconSize = 20.dp,
                    animateEntry = true,
                    showShadow = false
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = template.title,
                        style = BudgiType.BodyStrong,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    Text(
                        text = template.subtitle,
                        style = BudgiType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SpaceCard(
    space: SharedSpaceEntity,
    onClick: () -> Unit,
    onInviteClick: (() -> Unit)? = null
) {
    val members = remember(space.membersJson) { SpaceJsonCodec.parseList(space.membersJson) }
    val goals = remember(space.goalsJson) { SpaceJsonCodec.parseList(space.goalsJson) }
    val expenses = remember(space.expensesJson) { SpaceJsonCodec.parseList(space.expensesJson) }

    val totalSaved = remember(goals) {
        goals.sumOf { (it["currentAmount"] as? Number)?.toDouble() ?: 0.0 }
    }
    val totalTarget = remember(goals) {
        goals.sumOf { (it["targetAmount"] as? Number)?.toDouble() ?: 0.0 }
    }
    val progress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f
    val totalExpenseSum = remember(expenses) {
        expenses.filterNot { it["isSettlement"] == true }
            .sumOf { (it["amount"] as? Number)?.toDouble() ?: 0.0 }
    }

    val spec = remember(space.type) { resolveSpaceTypeSpec(space.type) }
    val memberInitials = remember(members) {
        members.take(4).map { m ->
            val userMap = m["userId"] as? Map<*, *>
            val fName = (userMap?.get("firstName") as? String)
                ?: (userMap?.get("name") as? String)
                ?: (m["name"] as? String)
                ?: "M"
            fName.trim().take(1).uppercase().ifBlank { "M" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = spec.primaryColor
            )
            .bouncyClick(scaleDown = 0.975f, onClick = onClick)
            .padding(BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                modifier = Modifier.weight(1f)
            ) {
                SpaceTypeBadge3D(
                    spaceType = space.type,
                    size = BudgiSpace.XXL,
                    iconSize = 22.dp,
                    animateEntry = true,
                    showShadow = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Text(
                            text = space.name,
                            style = BudgiType.BodyStrong,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (space.syncStatus != "SYNCED") {
                            Text(
                                text = if (space.syncStatus == "PENDING_CREATE") "DRAFT" else "SYNCING",
                                style = BudgiType.Overline,
                                color = DarkColors.Amber,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(BudgiRadius.Small))
                                    .background(DarkColors.Amber.copy(alpha = 0.14f))
                                    .padding(horizontal = BudgiSpace.Micro + 2.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Text(
                            text = spec.label,
                            style = BudgiType.CaptionStrong,
                            color = spec.primaryColor
                        )
                        Text(
                            text = "· ${members.size.coerceAtLeast(1)} member${if (members.size <= 1) "" else "s"}",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Stacked member avatars + chevron
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                if (memberInitials.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                        memberInitials.forEachIndexed { idx, initial ->
                            val ringColor = AVATAR_RING_COLORS[idx % AVATAR_RING_COLORS.size]
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(ringColor.copy(alpha = 0.88f))
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initial,
                                    style = BudgiType.CaptionStrong,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Space",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (goals.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${goals.size} shared goal${if (goals.size == 1) "" else "s"}",
                        style = BudgiType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "₹${"%,.0f".format(totalSaved)} / ₹${"%,.0f".format(totalTarget)}",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                LiquidProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = spec.primaryColor,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                )
            }
        }

        // Bottom contextual action & ledger footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (expenses.isNotEmpty()) {
                    "Split ledger · ₹${"%,.0f".format(totalExpenseSum)} (${expenses.size})"
                } else {
                    "Tap to add splits or shared goals"
                },
                style = BudgiType.CaptionNumeric,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (onInviteClick != null && space.inviteCode.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            shadowEnabled = false
                        )
                        .clickable { onInviteClick() }
                        .padding(horizontal = BudgiSpace.XS + BudgiSpace.Micro, vertical = BudgiSpace.Micro),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Invite to ${space.name}",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Invite",
                        style = BudgiType.CaptionStrong,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun SpacesEmptyShowcase(
    modifier: Modifier = Modifier,
    isCreating: Boolean,
    isJoining: Boolean,
    onCreateClick: () -> Unit,
    onJoinClick: () -> Unit,
    onTemplateClick: (SpaceTemplate) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    LazyColumn(
        modifier = modifier.padding(horizontal = BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
        contentPadding = PaddingValues(top = BudgiSpace.SM, bottom = BudgiSpace.DockClearance + BudgiSpace.MD)
    ) {
        item {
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
                    text = "Shared Money, Simplified",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Create collaborative vaults to split bills in real time, pool savings goals together, and settle up cleanly — while your personal accounts remain 100% private.",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                SpacesCapabilityRow()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    BudgiPrimaryPillButton(
                        text = if (isCreating) "Creating Space..." else "Create Your First Space",
                        isLoading = isCreating,
                        onClick = onCreateClick,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isDark) DarkColors.BgBase else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    OutlinedButton(
                        onClick = onJoinClick,
                        enabled = !isJoining,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BudgiSpace.Bar),
                        shape = RoundedCornerShape(BudgiRadius.Pill),
                        border = glassBorderStroke(GlassTier.Elevated),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = glassFillColor(GlassTier.Recessed),
                            contentColor = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        if (isJoining) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onBackground,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(BudgiSpace.XS))
                        Text("Join with Invite Code", style = BudgiType.BodyStrong)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                Text(
                    text = "START FROM A TEMPLATE",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = BudgiSpace.Micro)
                )
                TemplateCarousel(onTemplateClick = onTemplateClick)
            }
        }
    }
}

@Composable
fun CreateSpaceDialog(
    initialName: String = "",
    initialType: String = "COUPLE",
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    val isDark = LocalIsDarkTheme.current
    val primaryBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryFg = if (isDark) DarkColors.BgBase else Color.White

    val types = listOf(
        "COUPLE" to "Couple",
        "ROOMMATES" to "Roommates",
        "FAMILY" to "Family",
        "TRIP" to "Trip",
        "CUSTOM" to "Custom"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glassFillColor(GlassTier.Chrome),
        shape = RoundedCornerShape(BudgiRadius.Large),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
            ) {
                SpaceTypeBadge3D(
                    spaceType = selectedType,
                    size = 40.dp,
                    iconSize = 20.dp,
                    showShadow = false
                )
                Text(
                    text = "Create Shared Space",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Space name") },
                    placeholder = { Text("e.g. Flat 302, Goa Trip") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(BudgiRadius.Small),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "SPACE TYPE",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    types.forEach { (typeId, label) ->
                        val isSelected = selectedType == typeId
                        val spec = remember(typeId) { resolveSpaceTypeSpec(typeId) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Medium),
                                    accentTint = if (isSelected) spec.primaryColor else null,
                                    shadowEnabled = false
                                )
                                .clickable(enabled = !isSubmitting) { selectedType = typeId }
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            SpaceTypeBadge3D(
                                spaceType = typeId,
                                size = 30.dp,
                                iconSize = 15.dp,
                                isSelected = isSelected,
                                showShadow = false
                            )
                            Text(
                                text = label,
                                style = if (isSelected) BudgiType.BodyStrong else BudgiType.BodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), selectedType) },
                enabled = name.isNotBlank() && !isSubmitting,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBg,
                    contentColor = primaryFg
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = primaryFg,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                    Text("Creating...", style = BudgiType.BodyStrong)
                } else {
                    Text("Create Space", style = BudgiType.BodyStrong)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun JoinSpaceDialog(
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    val isDark = LocalIsDarkTheme.current
    val primaryBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryFg = if (isDark) DarkColors.BgBase else Color.White

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glassFillColor(GlassTier.Chrome),
        shape = RoundedCornerShape(BudgiRadius.Large),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Small),
                            accentTint = AmbientPalette.EmeraldGrowth,
                            shadowEnabled = false
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAddAlt1,
                        contentDescription = null,
                        tint = AmbientPalette.EmeraldGrowth,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "Join Shared Space",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                Text(
                    text = "Enter the 6-character invite code shared by your partner, roommate, or friend.",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.trim().uppercase() },
                    label = { Text("Invite code") },
                    placeholder = { Text("e.g. 7K9P2X") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(BudgiRadius.Small),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (code.isNotBlank()) onJoin(code) },
                enabled = code.isNotBlank() && !isSubmitting,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBg,
                    contentColor = primaryFg
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = primaryFg,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                    Text("Joining...", style = BudgiType.BodyStrong)
                } else {
                    Text("Join Space", style = BudgiType.BodyStrong)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun compactRupee(value: Double): String = when {
    value >= 100_000 -> "${"%.1f".format(value / 100_000)}L"
    value >= 1_000 -> "${"%.1f".format(value / 1_000)}K"
    else -> "%,.0f".format(value)
}
