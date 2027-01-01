package com.app.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.R
import com.app.data.local.entity.GoalEntity
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.GoalViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * BudGi v1.4 Goals Screen — Complete redesign on the 4-tier optical liquid glass
 * system, strict 8pt grid, disciplined 4-size type scale (32/20/15/12sp + tnum),
 * interactive filter rail, concentric goal rings, animated milestone cards,
 * quick-deposit actions, and proper loading feedback on every CTA.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GoalsScreen(
    windowSizeClass: WindowSizeClass,
    onBack: (() -> Unit)? = null,
    viewModel: GoalViewModel = hiltViewModel(),
    currencySymbol: String = "₹"
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAddSavingsDialog by remember { mutableStateOf<GoalEntity?>(null) }
    var prefillGoalTitle by remember { mutableStateOf("") }
    var prefillGoalAmount by remember { mutableStateOf("") }
    var prefillGoalCategory by remember { mutableStateOf("savings") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val reducedMotion = isReducedMotionEnabled()

    var isButtonVisible by remember { mutableStateOf(true) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f && isButtonVisible) isButtonVisible = false
                else if (available.y > 8f && !isButtonVisible) isButtonVisible = true
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(uiState.message, uiState.error) {
        val msg = uiState.message ?: uiState.error
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val activeCount = remember(goals) { goals.count { !it.isCompleted && it.currentAmount < it.targetAmount } }
    val completedCount = remember(goals) { goals.count { it.isCompleted || it.currentAmount >= it.targetAmount } }
    val totalSaved = remember(goals) { goals.sumOf { it.currentAmount } }
    val totalTarget = remember(goals) { goals.sumOf { it.targetAmount } }
    val remainingTotal = (totalTarget - totalSaved).coerceAtLeast(0.0)

    val filteredGoals = remember(goals, selectedFilter) {
        when (selectedFilter) {
            "Active" -> goals.filter { !it.isCompleted && it.currentAmount < it.targetAmount }
            "Completed" -> goals.filter { it.isCompleted || it.currentAmount >= it.targetAmount }
            else -> goals
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ── Top Frosted Header (64dp rhythm) ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BudgiSpace.Header)
                        .padding(horizontal = BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        if (onBack != null) {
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
                        }
                        Text(
                            text = "Goals",
                            style = BudgiType.TitleBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (goals.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        accentTint = AmbientPalette.TealDepth,
                                        shadowEnabled = false
                                    )
                                    .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                            ) {
                                Text(
                                    text = "$activeCount active",
                                    style = BudgiType.CaptionNumeric,
                                    color = AmbientPalette.EmeraldGrowth
                                )
                            }
                        }
                    }

                    GlassCircleButton(
                        onClick = {
                            if (!uiState.isCreating) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                prefillGoalTitle = ""
                                prefillGoalAmount = ""
                                prefillGoalCategory = "savings"
                                showCreateDialog = true
                            }
                        },
                        tier = GlassTier.Elevated,
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        if (uiState.isCreating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Goal",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .rubberBandScroll()
                        .nestedScroll(nestedScrollConnection)
                        .padding(horizontal = BudgiSpace.SM),
                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                    contentPadding = PaddingValues(
                        top = BudgiSpace.XS,
                        bottom = BudgiSpace.DockClearance + BudgiSpace.Header + BudgiSpace.XS
                    )
                ) {
                    // ── Concentric Goals Hero Visualization ──
                    item {
                        BudgiConcentricGoalsChart(
                            goals = goals,
                            currencySymbol = currencySymbol,
                            onAddNewGoal = {
                                prefillGoalTitle = ""
                                prefillGoalAmount = ""
                                prefillGoalCategory = "savings"
                                showCreateDialog = true
                            }
                        )
                    }

                    // ── Compact Portfolio KPI Strip ──
                    if (goals.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                GoalStatTile(
                                    label = "TOTAL SAVED",
                                    value = "$currencySymbol${"%,.0f".format(totalSaved)}",
                                    accent = AmbientPalette.EmeraldGrowth,
                                    modifier = Modifier.weight(1f)
                                )
                                GoalStatTile(
                                    label = "REMAINING",
                                    value = "$currencySymbol${"%,.0f".format(remainingTotal)}",
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                GoalStatTile(
                                    label = "COMPLETED",
                                    value = "$completedCount / ${goals.size}",
                                    accent = if (completedCount > 0) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // ── Filter Rail ──
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    Triple("All", goals.size, true),
                                    Triple("Active", activeCount, false),
                                    Triple("Completed", completedCount, false)
                                ).forEach { (filter, count, _) ->
                                    val isSelected = selectedFilter == filter
                                    val textColor by animateColorAsState(
                                        targetValue = if (isSelected) MaterialTheme.colorScheme.onBackground
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(180),
                                        label = "goal_filter_text"
                                    )
                                    Row(
                                        modifier = Modifier
                                            .liquidGlass(
                                                tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                                accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null,
                                                shadowEnabled = isSelected
                                            )
                                            .bouncyClick(scaleDown = 0.95f) { selectedFilter = filter }
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                                    ) {
                                        Text(
                                            text = filter,
                                            style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
                                            color = textColor
                                        )
                                        Text(
                                            text = "$count",
                                            style = BudgiType.CaptionNumeric,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ── Milestones List ──
                    if (uiState.isLoading && goals.isEmpty()) {
                        item {
                            SkeletonList(count = 3)
                        }
                    } else if (filteredGoals.isNotEmpty()) {
                        items(filteredGoals, key = { it.id }) { goal ->
                            GoalItemCard(
                                goal = goal,
                                currencySymbol = currencySymbol,
                                isDepositing = uiState.isDepositingGoalId == goal.id,
                                isDeleting = uiState.isDeletingGoalId == goal.id,
                                reducedMotion = reducedMotion,
                                modifier = Modifier.animateItemPlacement(
                                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f)
                                ),
                                onQuickDeposit = { amount -> viewModel.addSavings(goal, amount) },
                                onAddSavings = { showAddSavingsDialog = goal },
                                onDelete = { viewModel.deleteGoal(goal) }
                            )
                        }
                    } else if (goals.isEmpty()) {
                        item {
                            EmptyGoalsCard(
                                currencySymbol = currencySymbol,
                                onSelectPreset = { title, amount, category ->
                                    prefillGoalTitle = title
                                    prefillGoalAmount = amount
                                    prefillGoalCategory = category
                                    showCreateDialog = true
                                },
                                onCreateCustom = {
                                    prefillGoalTitle = ""
                                    prefillGoalAmount = ""
                                    prefillGoalCategory = "savings"
                                    showCreateDialog = true
                                }
                            )
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(tier = GlassTier.Base, shape = RoundedCornerShape(BudgiRadius.Large))
                                    .padding(BudgiSpace.MD),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                Text(
                                    text = "No ${selectedFilter.lowercase()} goals",
                                    style = BudgiType.BodyStrong,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Switch filter tabs or create a new savings target.",
                                    style = BudgiType.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // ── Scroll-Aware Bottom Floating CTA ──
            AnimatedVisibility(
                visible = isButtonVisible,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                ) + fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = BudgiSpace.DockClearance + BudgiSpace.XS, start = BudgiSpace.SM, end = BudgiSpace.SM)
            ) {
                val isDark = LocalIsDarkTheme.current
                BudgiPrimaryPillButton(
                    text = if (uiState.isCreating) "Creating Goal..." else "Create New Goal",
                    isLoading = uiState.isCreating,
                    onClick = {
                        prefillGoalTitle = ""
                        prefillGoalAmount = ""
                        prefillGoalCategory = "savings"
                        showCreateDialog = true
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (isDark) DarkColors.BgBase else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateGoalDialog(
            initialTitle = prefillGoalTitle,
            initialAmount = prefillGoalAmount,
            initialCategory = prefillGoalCategory,
            customCategories = customCategories.map { it.name },
            currencySymbol = currencySymbol,
            isSubmitting = uiState.isCreating,
            onAddCustomCategory = viewModel::addCustomCategory,
            onDismiss = { if (!uiState.isCreating) showCreateDialog = false },
            onCreate = { title, amount, deadline, category, color, icon ->
                viewModel.createGoal(title, amount, deadline, category, color, icon)
                showCreateDialog = false
            }
        )
    }

    showAddSavingsDialog?.let { goal ->
        AddSavingsDialog(
            goalTitle = goal.title,
            currentAmount = goal.currentAmount,
            targetAmount = goal.targetAmount,
            currencySymbol = currencySymbol,
            isSubmitting = uiState.isDepositingGoalId == goal.id,
            onDismiss = { showAddSavingsDialog = null },
            onAdd = { amount ->
                viewModel.addSavings(goal, amount)
                showAddSavingsDialog = null
            }
        )
    }
}

@Composable
private fun GoalStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Medium)
            )
            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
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
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun goalCategoryVisual(category: String): Pair<ImageVector, Color> {
    val normalized = category.lowercase().trim()
    return when {
        normalized.contains("emergency") || normalized.contains("shield") -> Icons.Default.Shield to DarkColors.Amber
        normalized.contains("vacation") || normalized.contains("travel") || normalized.contains("trip") || normalized.contains("flight") -> Icons.Default.Flight to CategoryColors.Flight
        normalized.contains("gadget") || normalized.contains("tech") || normalized.contains("laptop") || normalized.contains("device") -> Icons.Default.Devices to DarkColors.Accent
        normalized.contains("vehicle") || normalized.contains("car") || normalized.contains("bike") -> Icons.Default.DirectionsCar to CategoryColors.Transport
        normalized.contains("home") || normalized.contains("house") -> Icons.Default.Home to CategoryColors.Housing
        normalized.contains("education") || normalized.contains("school") || normalized.contains("college") -> Icons.Default.School to CategoryColors.Education
        normalized.contains("investment") || normalized.contains("stock") -> Icons.AutoMirrored.Filled.TrendingUp to AmbientPalette.EmeraldGrowth
        normalized.contains("shopping") -> Icons.Default.ShoppingBag to CategoryColors.Shopping
        else -> Icons.Default.Savings to AmbientPalette.TealDepth
    }
}

@Composable
private fun GoalCategoryBadge(
    category: String,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = BudgiSpace.XXL
) {
    val (icon, baseAccent) = remember(category) { goalCategoryVisual(category) }
    val badgeColor = if (isCompleted) AmbientPalette.EmeraldGrowth else baseAccent

    IconBadge3D(
        icon = if (isCompleted) Icons.Default.CheckCircle else icon,
        primaryColor = badgeColor,
        contentDescription = category,
        modifier = modifier,
        size = size,
        iconSize = size * 0.48f,
        animateEntry = true,
        showShadow = true
    )
}

@Composable
private fun GoalItemCard(
    goal: GoalEntity,
    currencySymbol: String,
    isDepositing: Boolean,
    isDeleting: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    onQuickDeposit: (Double) -> Unit,
    onAddSavings: () -> Unit,
    onDelete: () -> Unit
) {
    val rawProgress = (goal.currentAmount / goal.targetAmount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.80f, stiffness = 260f),
        label = "goal_progress_${goal.id}"
    )
    val percentage = (rawProgress * 100).roundToInt()
    val isCompleted = goal.isCompleted || goal.currentAmount >= goal.targetAmount
    val (_, catAccent) = remember(goal.category) { goalCategoryVisual(goal.category) }
    val cardAccent = if (isCompleted) AmbientPalette.EmeraldGrowth else catAccent
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val pacingText = remember(goal.deadline, goal.currentAmount, goal.targetAmount, isCompleted, currencySymbol) {
        if (isCompleted) {
            "Target reached"
        } else if (!goal.deadline.isNullOrBlank()) {
            try {
                val deadlineDate = LocalDate.parse(goal.deadline)
                val today = LocalDate.now()
                val daysLeft = ChronoUnit.DAYS.between(today, deadlineDate)
                val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
                when {
                    daysLeft > 30 -> "$currencySymbol${"%,.0f".format(remaining / (daysLeft / 30.0))}/mo needed • ${daysLeft}d left"
                    daysLeft > 0 -> "$currencySymbol${"%,.0f".format(remaining / daysLeft)}/day needed • ${daysLeft}d left"
                    daysLeft == 0L -> "Target date is today"
                    else -> "${abs(daysLeft)}d overdue • $currencySymbol${"%,.0f".format(remaining)} left"
                }
            } catch (_: Exception) {
                "$currencySymbol${"%,.0f".format((goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0))} remaining"
            }
        } else {
            "$currencySymbol${"%,.0f".format((goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0))} remaining"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = if (isCompleted) GlassTier.Elevated else GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = cardAccent
            )
            .padding(BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        // Header Row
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
                GoalCategoryBadge(category = goal.category, isCompleted = isCompleted)
                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                    Text(
                        text = goal.title,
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
                            text = goal.category.replaceFirstChar { it.uppercase() },
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCompleted) {
                            Text(
                                text = "REACHED",
                                style = BudgiType.Overline,
                                color = AmbientPalette.EmeraldGrowth,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(BudgiRadius.Small))
                                    .background(AmbientPalette.EmeraldGrowth.copy(alpha = 0.14f))
                                    .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                AnimatedContent(
                    targetState = "$percentage%",
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "goal_pct_${goal.id}"
                ) { pctText ->
                    Text(
                        text = pctText,
                        style = BudgiType.TitleNumeric,
                        color = cardAccent
                    )
                }
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    enabled = !isDeleting,
                    modifier = Modifier.size(36.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.error,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete goal",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Amount Row + Animated Bar
        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$currencySymbol${"%,.0f".format(goal.currentAmount)}",
                    style = BudgiType.BodyNumeric,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Target $currencySymbol${"%,.0f".format(goal.targetAmount)}",
                    style = BudgiType.CaptionNumeric,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(BudgiRadius.Pill)),
                color = cardAccent,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            )
        }

        // Pacing + Quick Deposit Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pacingText,
                style = BudgiType.Caption,
                color = if (isCompleted) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (!isCompleted) {
                Spacer(modifier = Modifier.width(BudgiSpace.XS))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                accentTint = cardAccent,
                                shadowEnabled = false
                            )
                            .bouncyClick(scaleDown = 0.94f) {
                                if (!isDepositing) onQuickDeposit(500.0)
                            }
                            .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro + 2.dp)
                    ) {
                        Text(
                            text = "+${currencySymbol}500",
                            style = BudgiType.CaptionNumeric,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    val isDarkTheme = LocalIsDarkTheme.current
                    Button(
                        onClick = onAddSavings,
                        enabled = !isDepositing,
                        shape = RoundedCornerShape(BudgiRadius.Pill),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkTheme) DarkColors.TextPrimary else LightColors.TextPrimary,
                            contentColor = if (isDarkTheme) DarkColors.BgBase else Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        if (isDepositing) {
                            CircularProgressIndicator(
                                color = if (isDarkTheme) DarkColors.BgBase else Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(BudgiSpace.Micro))
                        Text(
                            text = if (isDepositing) "Saving" else "Deposit",
                            style = BudgiType.CaptionStrong
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteConfirm = false },
            containerColor = glassModalColor(),
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(BudgiRadius.Large),
            title = {
                ApplyModalWindowBlur()
                Text("Delete goal?", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
            },
            text = {
                Text(
                    "Remove \"${goal.title}\" permanently? This cannot be undone.",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    enabled = !isDeleting,
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete", style = BudgiType.BodyStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", style = BudgiType.BodyMedium)
                }
            }
        )
    }
}

private data class GoalCategoryOption(
    val name: String,
    val id: String,
    val icon: ImageVector,
    val fallbackHex: String = "#0284C7"
)

private val GOAL_CATEGORY_OPTIONS = listOf(
    GoalCategoryOption("Savings", "savings", Icons.Default.Savings),
    GoalCategoryOption("Emergency", "emergency", Icons.Default.Shield, "#D97706"),
    GoalCategoryOption("Vacation", "vacation", Icons.Default.Flight, "#3A9AB7"),
    GoalCategoryOption("Gadget", "gadget", Icons.Default.Devices, "#38BDF8"),
    GoalCategoryOption("Vehicle", "vehicle", Icons.Default.DirectionsCar, "#4A90E2"),
    GoalCategoryOption("Home", "home", Icons.Default.Home, "#D97706"),
    GoalCategoryOption("Education", "education", Icons.Default.School, "#2563EB"),
    GoalCategoryOption("Investment", "investment", Icons.AutoMirrored.Filled.TrendingUp, "#1DBF81"),
    GoalCategoryOption("Shopping", "shopping", Icons.Default.ShoppingBag, "#0284C7")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateGoalDialog(
    initialTitle: String = "",
    initialAmount: String = "",
    initialCategory: String = "savings",
    customCategories: List<String> = emptyList(),
    currencySymbol: String = "₹",
    isSubmitting: Boolean = false,
    onAddCustomCategory: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onCreate: (title: String, amount: Double, deadline: String?, category: String, color: String, icon: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var amount by rememberSaveable { mutableStateOf(initialAmount) }
    var deadline by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf(
            GOAL_CATEGORY_OPTIONS.find { it.id.equals(initialCategory, ignoreCase = true) }?.id
                ?: initialCategory.ifBlank { "savings" }
        )
    }
    var showCustomCategoryInput by rememberSaveable { mutableStateOf(false) }
    var customCategoryText by rememberSaveable { mutableStateOf("") }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        deadline = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate().toString()
                    }
                    showDatePicker = false
                }) {
                    Text("OK", style = BudgiType.BodyStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", style = BudgiType.BodyMedium)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val allCategoryOptions = remember(customCategories, selectedCategory) {
        val builtIn = GOAL_CATEGORY_OPTIONS.toMutableList()
        val custom = customCategories
            .filter { name -> name.isNotBlank() && builtIn.none { it.id.equals(name, ignoreCase = true) } }
            .map { name -> GoalCategoryOption(name.trim().replaceFirstChar { it.uppercase() }, name.trim().lowercase(), getCategoryIcon(name)) }
        builtIn + custom
    }

    val currentCategoryOption = remember(selectedCategory, allCategoryOptions) {
        allCategoryOptions.find { it.id.equals(selectedCategory, ignoreCase = true) }
            ?: GoalCategoryOption(selectedCategory.ifBlank { "Savings" }.replaceFirstChar { it.uppercase() }, selectedCategory.ifBlank { "savings" }.lowercase(), getCategoryIcon(selectedCategory))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeInsets = rememberDialogSafeInsets()
        BudgiAmbientCanvas(preset = AmbientPreset.Goals) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = safeInsets.top, bottom = safeInsets.bottom)
                    .rubberBandScroll()
                    .padding(horizontal = BudgiSpace.MD)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.MD)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCircleButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    GoalCategoryBadge(category = currentCategoryOption.id, isCompleted = false)
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                    Text("Create savings goal", style = BudgiType.Display, color = MaterialTheme.colorScheme.onBackground)
                    Text("Set a realistic milestone and track steady progress over time.", style = BudgiType.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    Text("GOAL NAME", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Medium), shadowEnabled = false)
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM)
                    ) {
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            textStyle = BudgiType.BodyStrong.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { inner ->
                                if (title.isEmpty()) {
                                    Text("e.g. Emergency Fund, Trip to Goa", style = BudgiType.Body, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                }
                                inner()
                            }
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    Text("CATEGORY", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        items(allCategoryOptions, key = { it.id }) { opt ->
                            val isSelected = selectedCategory.equals(opt.id, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .liquidGlass(
                                        tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null,
                                        shadowEnabled = false
                                    )
                                    .bouncyClick(scaleDown = 0.95f) {
                                        selectedCategory = opt.id
                                        if (title.isBlank()) title = "${opt.name} Goal"
                                    }
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                            ) {
                                Icon(opt.icon, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                Text(opt.name, style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .liquidGlass(
                                        tier = if (showCustomCategoryInput) GlassTier.Elevated else GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        shadowEnabled = false
                                    )
                                    .bouncyClick(scaleDown = 0.95f) { showCustomCategoryInput = !showCustomCategoryInput }
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text("Custom", style = BudgiType.CaptionStrong, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    AnimatedVisibility(visible = showCustomCategoryInput, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = BudgiSpace.XS)
                                .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Medium), accentTint = MaterialTheme.colorScheme.primary, shadowEnabled = false)
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            BasicTextField(
                                value = customCategoryText,
                                onValueChange = { customCategoryText = it },
                                textStyle = BudgiType.Body.copy(color = MaterialTheme.colorScheme.onBackground),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (customCategoryText.isEmpty()) Text("e.g. Wedding, Laptop", style = BudgiType.Body, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                    inner()
                                }
                            )
                            TextButton(onClick = {
                                val trimmed = customCategoryText.trim()
                                if (trimmed.isNotBlank()) {
                                    selectedCategory = trimmed.lowercase()
                                    onAddCustomCategory(trimmed)
                                    if (title.isBlank()) title = "${trimmed.replaceFirstChar { it.uppercase() }} Goal"
                                    showCustomCategoryInput = false
                                    customCategoryText = ""
                                }
                            }) {
                                Text("Apply", style = BudgiType.CaptionStrong)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    Text("TARGET AMOUNT ($currencySymbol)", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Medium), shadowEnabled = false)
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$currencySymbol ", style = BudgiType.TitleNumeric, color = MaterialTheme.colorScheme.onBackground)
                        BasicTextField(
                            value = amount,
                            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                            textStyle = BudgiType.TitleNumeric.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (amount.isEmpty()) Text("50,000", style = BudgiType.TitleNumeric, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                inner()
                            }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        listOf("10000" to "10K", "25000" to "25K", "50000" to "50K", "100000" to "1L", "250000" to "2.5L").forEach { (value, label) ->
                            val isPicked = amount == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidGlass(
                                        tier = if (isPicked) GlassTier.Elevated else GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        accentTint = if (isPicked) MaterialTheme.colorScheme.primary else null,
                                        shadowEnabled = false
                                    )
                                    .bouncyClick(scaleDown = 0.94f) { amount = value }
                                    .padding(vertical = BudgiSpace.XS),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$currencySymbol$label", style = BudgiType.CaptionNumeric, color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    Text("TARGET DATE (OPTIONAL)", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Medium), shadowEnabled = false)
                            .clickable { showDatePicker = true }
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Text(
                                text = deadline.ifBlank { "Choose deadline" },
                                style = BudgiType.BodyMedium,
                                color = if (deadline.isNotBlank()) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (deadline.isNotBlank()) {
                            IconButton(onClick = { deadline = "" }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                val canSubmit = title.isNotBlank() && parsedAmount > 0.0
                BudgiPrimaryPillButton(
                    text = if (isSubmitting) "Creating Goal..." else "Create Goal",
                    isLoading = isSubmitting,
                    enabled = canSubmit,
                    onClick = {
                        if (canSubmit) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCreate(title.trim(), parsedAmount, deadline.ifBlank { null }, currentCategoryOption.id, currentCategoryOption.fallbackHex, currentCategoryOption.id)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(if (safeInsets.isImeOpen) BudgiSpace.SM else BudgiSpace.MD))
            }
        }
    }
}

@Composable
private fun AddSavingsDialog(
    goalTitle: String,
    currentAmount: Double,
    targetAmount: Double,
    currencySymbol: String = "₹",
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onAdd: (Double) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    val remaining = (targetAmount - currentAmount).coerceAtLeast(0.0)
    val parsedAmt = amount.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = glassModalColor(),
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(BudgiRadius.Large),
        title = {
            ApplyModalWindowBlur()
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)) {
                Text("Deposit to goal", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                Text(goalTitle, style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Small), shadowEnabled = false)
                        .padding(BudgiSpace.SM),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("SAVED", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$currencySymbol${"%,.0f".format(currentAmount)}", style = BudgiType.BodyNumeric, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("REMAINING", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$currencySymbol${"%,.0f".format(remaining)}", style = BudgiType.BodyNumeric, color = MaterialTheme.colorScheme.primary)
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount ($currencySymbol)") },
                    prefix = { Text("$currencySymbol ", style = BudgiType.BodyNumeric) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(BudgiRadius.Small)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                    listOf("500", "1000", "2000", "5000").forEach { preset ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Pill), shadowEnabled = false)
                                .bouncyClick(scaleDown = 0.94f) {
                                    amount = ((amount.toDoubleOrNull() ?: 0.0) + preset.toDouble()).toInt().toString()
                                }
                                .padding(vertical = BudgiSpace.XS),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+$currencySymbol$preset", style = BudgiType.CaptionNumeric, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                if (remaining > 0.0) {
                    TextButton(
                        onClick = { amount = remaining.toInt().toString() },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Fill remaining ($currencySymbol${"%,.0f".format(remaining)})", style = BudgiType.CaptionStrong)
                    }
                }
            }
        },
        confirmButton = {
            val isDarkTheme = LocalIsDarkTheme.current
            Button(
                onClick = { onAdd(parsedAmt) },
                enabled = parsedAmt > 0.0 && !isSubmitting,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDarkTheme) DarkColors.TextPrimary else LightColors.TextPrimary,
                    contentColor = if (isDarkTheme) DarkColors.BgBase else Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = if (isDarkTheme) DarkColors.BgBase else Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(BudgiSpace.XS))
                    Text("Saving...", style = BudgiType.BodyStrong)
                } else {
                    Text("Deposit", style = BudgiType.BodyStrong)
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

private data class GoalPresetItem(
    val title: String,
    val amount: String,
    val category: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun EmptyGoalsCard(
    currencySymbol: String,
    onSelectPreset: (title: String, amount: String, category: String) -> Unit,
    onCreateCustom: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(tier = GlassTier.Base, shape = RoundedCornerShape(BudgiRadius.Large))
            .padding(BudgiSpace.MD),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            Box(
                modifier = Modifier
                    .size(BudgiSpace.Header)
                    .liquidGlass(tier = GlassTier.Recessed, shape = CircleShape, accentTint = AmbientPalette.TealDepth, shadowEnabled = false),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.budgi_logo),
                    contentDescription = "BudGi Logo",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
            }
            Text("Start your first goal", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
            Text(
                "Pick a starter milestone below or build a custom savings plan.",
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        val presets = remember {
            listOf(
                GoalPresetItem("Emergency Fund", "50000", "emergency", "3–6 months buffer", Icons.Default.Shield, DarkColors.Amber),
                GoalPresetItem("Vacation Trip", "75000", "vacation", "Flights and stay", Icons.Default.Flight, CategoryColors.Flight),
                GoalPresetItem("Tech Upgrade", "100000", "gadget", "Laptop or phone", Icons.Default.Devices, DarkColors.Accent),
                GoalPresetItem("Vehicle Fund", "200000", "vehicle", "Downpayment target", Icons.Default.DirectionsCar, CategoryColors.Transport)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
            presets.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(tier = GlassTier.Recessed, shape = RoundedCornerShape(BudgiRadius.Medium), accentTint = item.accent, shadowEnabled = false)
                        .bouncyClick(scaleDown = 0.975f) { onSelectPreset(item.title, item.amount, item.category) }
                        .padding(BudgiSpace.SM),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconBadge3D(
                            icon = item.icon,
                            primaryColor = item.accent,
                            size = BudgiSpace.XL,
                            iconSize = 20.dp,
                            animateEntry = true,
                            showShadow = false
                        )
                        Column {
                            Text(item.title, style = BudgiType.BodyStrong, color = MaterialTheme.colorScheme.onBackground)
                            Text(item.subtitle, style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        "$currencySymbol${"%,.0f".format(item.amount.toDouble())}",
                        style = BudgiType.BodyNumeric,
                        color = item.accent
                    )
                }
            }
        }

        BudgiPrimaryPillButton(
            text = "Create Custom Goal",
            onClick = onCreateCustom
        )
    }
}
