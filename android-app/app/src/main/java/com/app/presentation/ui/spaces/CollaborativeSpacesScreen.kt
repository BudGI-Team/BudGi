package com.app.presentation.ui.spaces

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.data.local.SpaceJsonCodec
import com.app.data.local.entity.SharedSpaceEntity
import com.app.presentation.ui.SkeletonList
import com.app.presentation.ui.WalletoBackground
import com.app.presentation.ui.bouncyClick
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.SpacesViewModel
import kotlin.math.roundToInt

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
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    val pullToRefreshState = rememberPullToRefreshState()
    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            viewModel.refreshSpaces()
        }
    }
    LaunchedEffect(uiState.isRefreshing) {
        if (!uiState.isRefreshing && pullToRefreshState.isRefreshing) {
            pullToRefreshState.endRefresh()
        }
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
                        Text(
                            text = "Shared Spaces",
                            style = BudgiType.TitleBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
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
                                tint = if (uiState.isRefreshing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .then(if (uiState.isRefreshing) Modifier.rotate(syncRotation) else Modifier)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (!uiState.isCreating) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showCreateDialog = true
                        }
                    },
                    modifier = Modifier.padding(bottom = BudgiSpace.DockClearance + BudgiSpace.XS),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.Micro),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        if (uiState.isCreating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.Add, contentDescription = "Create Space", modifier = Modifier.size(20.dp))
                        }
                        Text(if (uiState.isCreating) "Creating..." else "New Space", style = BudgiType.BodyStrong)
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
                        EmptySpacesView(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(bottom = BudgiSpace.DockClearance),
                            isCreating = uiState.isCreating,
                            isJoining = uiState.isJoining,
                            onCreateClick = { showCreateDialog = true },
                            onJoinClick = { showJoinDialog = true }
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
                        val overallProgress = if (totalPooledTarget > 0) {
                            (totalPooledSavings / totalPooledTarget).toFloat().coerceIn(0f, 1f)
                        } else 0f

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(horizontal = BudgiSpace.SM),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                            contentPadding = PaddingValues(top = BudgiSpace.XS, bottom = BudgiSpace.DockClearance + BudgiSpace.Header + BudgiSpace.MD)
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
                                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                                            Text(
                                                text = "TOTAL POOLED FUNDS",
                                                style = BudgiType.Overline,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "₹${"%,.0f".format(totalPooledSavings)}",
                                                style = BudgiType.DisplayNumeric,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(BudgiSpace.XXL)
                                                .liquidGlass(
                                                    tier = GlassTier.Recessed,
                                                    shape = RoundedCornerShape(BudgiRadius.Medium),
                                                    accentTint = AmbientPalette.EmeraldGrowth,
                                                    shadowEnabled = false
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Savings,
                                                contentDescription = null,
                                                tint = AmbientPalette.EmeraldGrowth,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    if (totalPooledTarget > 0) {
                                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Target: ₹${"%,.0f".format(totalPooledTarget)}",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${(overallProgress * 100).roundToInt()}% achieved",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = AmbientPalette.EmeraldGrowth
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { overallProgress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(BudgiRadius.Pill)),
                                                color = AmbientPalette.EmeraldGrowth,
                                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = LocalGlassColors.current.divider)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        Button(
                                            onClick = { showCreateDialog = true },
                                            enabled = !uiState.isCreating,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(BudgiSpace.XXL),
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        ) {
                                            if (uiState.isCreating) {
                                                CircularProgressIndicator(
                                                    color = MaterialTheme.colorScheme.onPrimary,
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
                                            border = glassBorderStroke(GlassTier.Base),
                                            colors = ButtonDefaults.outlinedButtonColors(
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

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = BudgiSpace.Micro, start = BudgiSpace.Micro),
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
                                    onClick = { onNavigateToSpace(space.id) }
                                )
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
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateSpaceDialog(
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
                viewModel.joinSpace(code) {
                    showJoinDialog = false
                }
            }
        )
    }
}

@Composable
fun SpaceCard(space: SharedSpaceEntity, onClick: () -> Unit) {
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

    val spaceType = space.type.trim().uppercase()
    val (icon, typeLabel, accent) = when (spaceType) {
        "COUPLE" -> Triple(Icons.Default.Favorite, "Couple", CategoryColors.Entertainment)
        "ROOMMATES" -> Triple(Icons.Default.Home, "Roommates", DarkColors.Accent)
        "FAMILY" -> Triple(Icons.Default.FamilyRestroom, "Family", AmbientPalette.EmeraldGrowth)
        else -> Triple(
            Icons.Default.Groups,
            if (space.type.isBlank()) "Custom" else space.type.lowercase().replaceFirstChar { it.uppercase() },
            DarkColors.Secondary
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = accent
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
                Box(
                    modifier = Modifier
                        .size(BudgiSpace.XXL)
                        .liquidGlass(
                            tier = GlassTier.Recessed,
                            shape = RoundedCornerShape(BudgiRadius.Small),
                            accentTint = accent,
                            shadowEnabled = false
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                    Text(
                        text = space.name,
                        style = BudgiType.BodyStrong,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Text(
                            text = typeLabel,
                            style = BudgiType.CaptionStrong,
                            color = accent
                        )
                        Text(
                            text = "• ${members.size} member${if (members.size == 1) "" else "s"}",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                if (space.syncStatus != "SYNCED") {
                    Text(
                        text = if (space.syncStatus == "PENDING_CREATE") "DRAFT" else "SYNCING",
                        style = BudgiType.Overline,
                        color = DarkColors.Amber,
                        modifier = Modifier
                            .clip(RoundedCornerShape(BudgiRadius.Small))
                            .background(DarkColors.Amber.copy(alpha = 0.14f))
                            .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
                    )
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
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(BudgiRadius.Pill)),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                )
            }
        }

        if (expenses.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Split Ledger",
                    style = BudgiType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "₹${"%,.0f".format(totalExpenseSum)} (${expenses.size})",
                    style = BudgiType.CaptionNumeric,
                    color = DarkColors.Accent
                )
            }
        }
    }
}

@Composable
private fun EmptySpacesView(
    modifier: Modifier = Modifier,
    isCreating: Boolean = false,
    isJoining: Boolean = false,
    onCreateClick: () -> Unit,
    onJoinClick: () -> Unit
) {
    Box(
        modifier = modifier.padding(BudgiSpace.MD),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    tier = GlassTier.Base,
                    shape = RoundedCornerShape(BudgiRadius.Large)
                )
                .padding(BudgiSpace.MD),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
        ) {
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
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = AmbientPalette.EmeraldGrowth,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = "Collaborative Vaults",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Manage joint budgets, shared savings, and split expenses together with instant local sync.",
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                Button(
                    onClick = onCreateClick,
                    enabled = !isCreating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BudgiSpace.Bar),
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isCreating) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                    Text("Create a Space", style = BudgiType.BodyStrong)
                }

                OutlinedButton(
                    onClick = onJoinClick,
                    enabled = !isJoining,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BudgiSpace.Bar),
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    border = glassBorderStroke(GlassTier.Base),
                    colors = ButtonDefaults.outlinedButtonColors(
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
}

@Composable
fun CreateSpaceDialog(
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("COUPLE") }

    val types = listOf(
        Triple("COUPLE", "Couple", Icons.Default.Favorite),
        Triple("ROOMMATES", "Roommates", Icons.Default.Home),
        Triple("FAMILY", "Family", Icons.Default.FamilyRestroom),
        Triple("CUSTOM", "Custom", Icons.Default.Groups)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glassFillColor(GlassTier.Chrome),
        shape = RoundedCornerShape(BudgiRadius.Large),
        title = {
            Text(
                text = "Create Shared Space",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Space name") },
                    placeholder = { Text("e.g. Home, Goa Trip") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(BudgiRadius.Small),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "CATEGORY",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    types.forEach { (typeId, label, icon) ->
                        val isSelected = selectedType == typeId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Small),
                                    accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null,
                                    shadowEnabled = false
                                )
                                .clickable(enabled = !isSubmitting) { selectedType = typeId }
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = if (isSelected) BudgiType.BodyStrong else BudgiType.BodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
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
                Text("Cancel", style = BudgiType.BodyMedium)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glassFillColor(GlassTier.Chrome),
        shape = RoundedCornerShape(BudgiRadius.Large),
        title = {
            Text(
                text = "Join Shared Space",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                Text(
                    text = "Enter the invite code shared by your partner or friend.",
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                    Text("Joining...", style = BudgiType.BodyStrong)
                } else {
                    Text("Join", style = BudgiType.BodyStrong)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancel", style = BudgiType.BodyMedium)
            }
        }
    )
}
