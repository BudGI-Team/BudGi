package com.app.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.domain.model.Budget
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val PLANNER_CORE_CATEGORIES = listOf(
    "Food & Dining",
    "Groceries",
    "Transport",
    "Shopping",
    "Rent",
    "Utilities & Bills",
    "Entertainment",
    "Health & Wellness",
    "Subscriptions",
    "Education",
    "Investment",
    "Others"
)

private val QUICK_BUDGET_AMOUNTS = listOf(2000, 5000, 10000, 20000, 50000)

/**
 * Redesigned Planner / Budgets Screen.
 * - Hero Monthly Plan Cockpit with animated radial pacing ring, days left, and safe daily pace
 * - Frosted segmented tabs: Categories | Pacing & Risk
 * - Living 3D glass-ceramic category medallions with semantic health progress bars
 * - Tap to edit existing budgets directly; dedicated trash button for frosted delete confirmation
 * - Full-screen liquid glass Add/Edit Budget composer with quick amount chips & daily allowance preview
 */
@Composable
fun BudgetScreen(
    windowSizeClass: WindowSizeClass,
    onBack: (() -> Unit)? = null,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<Budget?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Categories, 1 = Pacing & Risk
    var isButtonVisible by remember { mutableStateOf(true) }

    val today = remember { LocalDate.now() }
    val currentMonth = remember { YearMonth.now() }
    val daysRemaining = remember(today, currentMonth) {
        (currentMonth.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(1)
    }
    val monthTitle = remember(currentMonth) {
        "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()} PLAN"
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f && isButtonVisible) isButtonVisible = false
                else if (available.y > 8f && !isButtonVisible) isButtonVisible = true
                return Offset.Zero
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                    Column {
                        Text(
                            text = "Planner",
                            style = BudgiType.TitleBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$monthTitle · $daysRemaining DAYS LEFT",
                            style = BudgiType.Overline,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GlassCircleButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        editingBudget = null
                        showBudgetDialog = true
                    },
                    modifier = Modifier.size(BudgiSpace.XL)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Budget",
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
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .rubberBandScroll()
                    .nestedScroll(nestedScrollConnection),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                contentPadding = PaddingValues(
                    top = BudgiSpace.XS,
                    bottom = BudgiSpace.DockClearance + BudgiSpace.Header + BudgiSpace.SM
                )
            ) {
                // ── Partially Full-Bleed Hero Monthly Plan Cockpit (8dp inset vs 16dp body cards) ──
                item {
                    Box(modifier = Modifier.padding(horizontal = BudgiSpace.XS)) {
                        MonthlyPlanCockpitCard(
                            totalBudget = state.totalBudget,
                            totalSpent = state.totalSpent,
                            daysRemaining = daysRemaining,
                            totalDaysInMonth = currentMonth.lengthOfMonth()
                        )
                    }
                }

                // ── Segmented Tab Switcher ──
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = BudgiSpace.SM)
                            .height(BudgiSpace.XXL)
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                shadowEnabled = false
                            )
                            .padding(BudgiSpace.Micro),
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                    ) {
                        listOf("Categories", "Pacing & Risk").forEachIndexed { index, title ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .then(
                                        if (isSelected) {
                                            Modifier.liquidGlass(
                                                tier = GlassTier.Elevated,
                                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                                shadowEnabled = false
                                            )
                                        } else Modifier.clip(RoundedCornerShape(BudgiRadius.Pill))
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedTab = index
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = if (isSelected) BudgiType.BodyStrong else BudgiType.BodyMedium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // ── Autonomous Self-Healing Calibration Proposal ──
                state.calibrationProposal?.let { proposal ->
                    item {
                        Box(modifier = Modifier.padding(horizontal = BudgiSpace.SM)) {
                            SelfHealingBudgetCalibrationBanner(
                                proposal = proposal,
                                onApply = {
                                    viewModel.rebalanceBudgets(
                                        proposal.fromCategory,
                                        proposal.toCategory,
                                        proposal.amount
                                    )
                                },
                                onDismiss = {
                                    viewModel.dismissCalibration(proposal)
                                }
                            )
                        }
                    }
                }

                // ── Section Header ──
                if (state.budgets.isNotEmpty()) {
                    item {
                        val overCount = state.budgets.count { it.spentAmount > it.effectiveLimit && it.effectiveLimit > 0 }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = BudgiSpace.SM + BudgiSpace.Micro),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedTab == 0) "ACTIVE LIMITS" else "HIGHEST UTILIZATION",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (overCount > 0) "$overCount over limit" else "${state.budgets.size} tracked",
                                style = BudgiType.CaptionNumeric,
                                color = if (overCount > 0) AmbientPalette.CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // ── Category Budgets List ──
                if (state.isLoading && state.budgets.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = BudgiSpace.SM)) {
                            SkeletonList(count = 4)
                        }
                    }
                } else if (state.budgets.isNotEmpty()) {
                    val displayBudgets = if (selectedTab == 1) {
                        state.budgets.sortedByDescending { it.spentAmount / it.effectiveLimit.coerceAtLeast(1.0) }
                    } else {
                        state.budgets.sortedBy { it.category.lowercase() }
                    }
                    items(displayBudgets, key = { it.id }) { budget ->
                        Box(modifier = Modifier.padding(horizontal = BudgiSpace.SM)) {
                            CategoryBudgetCard(
                                budget = budget,
                                daysRemaining = daysRemaining,
                                onEdit = {
                                    editingBudget = budget
                                    showBudgetDialog = true
                                },
                                onDelete = { viewModel.deleteBudget(budget.id) }
                            )
                        }
                    }
                } else {
                    item {
                        Box(modifier = Modifier.padding(horizontal = BudgiSpace.SM)) {
                            EmptyBudgetsCard(
                                onAddClick = {
                                    editingBudget = null
                                    showBudgetDialog = true
                                },
                                onAutoCalibrateClick = { viewModel.autoCalibrateBudgets() }
                            )
                        }
                    }
                }
            }

            // ── Scroll-aware Floating Bottom Action ──
            AnimatedVisibility(
                visible = isButtonVisible && state.budgets.isNotEmpty(),
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f)
                ) + fadeIn(),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f)
                ) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                    .padding(bottom = BudgiSpace.DockClearance)
            ) {
                BudgiPrimaryPillButton(
                    text = "Add Budget Limit",
                    onClick = {
                        editingBudget = null
                        showBudgetDialog = true
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (isDark) DarkColors.BgBase else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }

    if (showBudgetDialog) {
        AddBudgetDialog(
            customCategories = customCategories.map { it.name },
            initialCategory = editingBudget?.category,
            initialAmount = editingBudget?.effectiveLimit,
            onAddCustomCategory = viewModel::addCustomCategory,
            onDismiss = {
                showBudgetDialog = false
                editingBudget = null
            },
            onConfirm = { category, limit ->
                viewModel.addOrUpdateBudget(category, limit)
                showBudgetDialog = false
                editingBudget = null
            }
        )
    }
}

// ── Health-reactive semantic helper ──────────────────────────────────

private fun budgetHealthColor(ratio: Float): Color = when {
    ratio > 1.0f -> AmbientPalette.CoralAlert
    ratio >= 0.8f -> AmbientPalette.AmberWarn
    else -> AmbientPalette.EmeraldGrowth
}

private fun budgetHealthLabel(ratio: Float): String = when {
    ratio > 1.0f -> "Over"
    ratio >= 0.8f -> "Watch"
    else -> "On Track"
}

// ── Hero Monthly Plan Cockpit Card ───────────────────────────────────

@Composable
private fun MonthlyPlanCockpitCard(
    totalBudget: Double,
    totalSpent: Double,
    daysRemaining: Int,
    totalDaysInMonth: Int
) {
    val hasBudget = totalBudget > 0.0
    val rawRatio = if (hasBudget) (totalSpent / totalBudget).toFloat() else 0f
    val clampedProgress = rawRatio.coerceIn(0f, 1f)
    val percentage = (rawRatio * 100).roundToInt()
    val remaining = totalBudget - totalSpent
    val isOver = hasBudget && remaining < 0.0
    val dailySafe = if (hasBudget && remaining > 0.0) remaining / daysRemaining else 0.0

    val reducedMotion = isReducedMotionEnabled()
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = if (reducedMotion) tween(0) else tween(700, easing = FastOutSlowInEasing),
        label = "planner_ring_progress"
    )

    val healthColor = if (hasBudget) budgetHealthColor(rawRatio) else MaterialTheme.colorScheme.primary
    val expectedRatio = ((totalDaysInMonth - daysRemaining + 1).toFloat() / totalDaysInMonth.coerceAtLeast(1))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = healthColor
            )
            .padding(BudgiSpace.MD),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    GlassAccentDot(color = healthColor, size = 8.dp)
                    Text(
                        text = if (hasBudget) budgetHealthLabel(rawRatio).uppercase() else "MONTHLY PACE",
                        style = BudgiType.Overline,
                        color = healthColor
                    )
                }

                Text(
                    text = "₹${"%,.0f".format(totalSpent)}",
                    style = BudgiType.DisplayNumeric,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = if (hasBudget) {
                        "of ₹${"%,.0f".format(totalBudget)} planned"
                    } else {
                        "Set limits to unlock daily pacing"
                    },
                    style = BudgiType.CaptionNumeric,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Animated Radial Pacing Ring
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                val markerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 9.dp.toPx()
                    val pad = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    if (animatedProgress > 0.005f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                0f to healthColor,
                                0.5f to healthColor.copy(alpha = 0.85f),
                                1f to healthColor
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                    // Subtle elapsed-month pace tick on the ring
                    if (hasBudget) {
                        val angleRad = Math.toRadians((-90f + 360f * expectedRatio).toDouble())
                        val r = (size.minDimension - strokeW) / 2f
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val tickX = cx + (r * Math.cos(angleRad)).toFloat()
                        val tickY = cy + (r * Math.sin(angleRad)).toFloat()
                        drawCircle(color = markerColor, radius = 3.dp.toPx(), center = Offset(tickX, tickY))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (hasBudget) "$percentage%" else "—",
                        style = BudgiType.TitleNumeric,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "used",
                        style = BudgiType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlanKpiCell(
                label = "PLANNED",
                value = if (hasBudget) "₹${"%,.0f".format(totalBudget)}" else "₹0",
                valueColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(BudgiSpace.LG)
                    .background(LocalGlassColors.current.divider)
            )
            PlanKpiCell(
                label = if (isOver) "OVER BY" else "LEFT",
                value = if (hasBudget) "₹${"%,.0f".format(abs(remaining))}" else "—",
                valueColor = when {
                    !hasBudget -> MaterialTheme.colorScheme.onSurfaceVariant
                    isOver -> AmbientPalette.CoralAlert
                    else -> AmbientPalette.EmeraldGrowth
                },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(BudgiSpace.LG)
                    .background(LocalGlassColors.current.divider)
            )
            PlanKpiCell(
                label = "SAFE / DAY",
                value = if (hasBudget && !isOver) "₹${"%,.0f".format(dailySafe)}" else if (isOver) "₹0" else "—",
                valueColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlanKpiCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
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
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ── Category Budget Card ─────────────────────────────────────────────

@Composable
private fun CategoryBudgetCard(
    budget: Budget,
    daysRemaining: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val limit = budget.effectiveLimit.coerceAtLeast(1.0)
    val rawRatio = (budget.spentAmount / limit).toFloat()
    val clampedProgress = rawRatio.coerceIn(0f, 1f)
    val percentage = (rawRatio * 100).roundToInt()
    val remaining = budget.effectiveLimit - budget.spentAmount
    val isOver = remaining < 0.0
    val healthColor = budgetHealthColor(rawRatio)
    val statusText = budgetHealthLabel(rawRatio)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = if (isOver) AmbientPalette.CoralAlert else null
            )
            .bouncyClick(scaleDown = 0.98f, onClick = onEdit)
            .padding(BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS + BudgiSpace.Micro)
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
                CategoryBadge3D(
                    category = budget.category,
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
                            text = budget.category,
                            style = BudgiType.BodyStrong,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusText,
                            style = BudgiType.CaptionStrong,
                            color = healthColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(BudgiRadius.Pill))
                                .background(healthColor.copy(alpha = 0.14f))
                                .padding(horizontal = BudgiSpace.XS, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "₹${"%,.0f".format(budget.spentAmount)} / ₹${"%,.0f".format(budget.effectiveLimit)}",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$percentage%",
                    style = BudgiType.BodyNumeric,
                    color = if (isOver) AmbientPalette.CoralAlert else MaterialTheme.colorScheme.onBackground
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit limit",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Edit",
                        style = BudgiType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LiquidProgressIndicator(
            progress = clampedProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = healthColor,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isOver) {
                    "Over by ₹${"%,.0f".format(abs(remaining))} this month"
                } else {
                    "₹${"%,.0f".format(remaining / daysRemaining)}/day safe · ₹${"%,.0f".format(remaining)} left"
                },
                style = BudgiType.CaptionNumeric,
                color = if (isOver) AmbientPalette.CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .size(BudgiSpace.LG)
                    .clip(CircleShape)
                    .clickable { showDeleteConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete ${budget.category} budget",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = glassModalColor(),
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(BudgiRadius.Large),
            title = {
                ApplyModalWindowBlur()
                Text(
                    text = "Remove Budget?",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Text(
                    text = "Delete the monthly spending limit for ${budget.category}? Your transaction history remains safe.",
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
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmbientPalette.CoralAlert,
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete", style = BudgiType.BodyStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

// ── Empty State Card ─────────────────────────────────────────────────

@Composable
private fun EmptyBudgetsCard(
    onAddClick: () -> Unit,
    onAutoCalibrateClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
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
                imageVector = Icons.Outlined.PieChart,
                contentDescription = null,
                tint = AmbientPalette.EmeraldGrowth,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = "Build Your Monthly Plan",
            style = BudgiType.TitleBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Let BudGi derive smart limits from your recent spending with a 15% buffer, or configure each category manually.",
            style = BudgiType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            BudgiPrimaryPillButton(
                text = "Auto-Calibrate Limits",
                onClick = onAutoCalibrateClick,
                icon = {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (isDark) DarkColors.BgBase else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            OutlinedButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                border = glassBorderStroke(GlassTier.Elevated),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BudgiSpace.Bar)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(BudgiSpace.XS))
                Text("Add Limit Manually", style = BudgiType.BodyStrong)
            }
        }
    }
}

// ── Redesigned Liquid Glass Add / Edit Budget Composer ───────────────

@Composable
fun AddBudgetDialog(
    customCategories: List<String> = emptyList(),
    initialCategory: String? = null,
    initialAmount: Double? = null,
    onAddCustomCategory: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    val isEditing = initialCategory != null
    var selectedCategory by rememberSaveable(initialCategory) {
        mutableStateOf(initialCategory ?: "Food & Dining")
    }
    var amount by rememberSaveable(initialAmount) {
        mutableStateOf(
            if (initialAmount != null && initialAmount > 0.0) initialAmount.roundToInt().toString()
            else ""
        )
    }
    var selectedPeriod by rememberSaveable { mutableStateOf("This Month") }
    var periodExpanded by remember { mutableStateOf(false) }
    var showCustomInput by rememberSaveable { mutableStateOf(false) }
    var customCategoryText by rememberSaveable { mutableStateOf("") }
    var showAllCategories by rememberSaveable { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

    val today = remember { LocalDate.now() }
    val month = remember { YearMonth.now() }
    val daysRemaining = remember(today, month) {
        (month.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(1)
    }

    val allCategories = remember(customCategories, selectedCategory) {
        val merged = LinkedHashMap<String, String>()
        (PLANNER_CORE_CATEGORIES + customCategories + DEFAULT_ADVANCED_CATEGORIES).forEach { cat ->
            val trimmed = cat.trim()
            if (trimmed.isNotBlank()) merged.putIfAbsent(trimmed.lowercase(), trimmed)
        }
        if (selectedCategory.isNotBlank()) {
            merged.putIfAbsent(selectedCategory.trim().lowercase(), selectedCategory.trim())
        }
        merged.values.toList()
    }

    val visibleCategories = remember(allCategories, showAllCategories, selectedCategory) {
        if (showAllCategories) allCategories
        else {
            val base = allCategories.take(9).toMutableList()
            if (base.none { it.equals(selectedCategory, ignoreCase = true) }) {
                base[base.lastIndex] = selectedCategory
            }
            base
        }
    }

    val periods = listOf("This Month", "Next Month", "Quarterly", "Annual")
    val selectedSpec = remember(selectedCategory) { resolveCategorySpec(selectedCategory) }
    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
    val canSubmit = selectedCategory.isNotBlank() && parsedAmount > 0.0
    val dailyAllowance = if (parsedAmount > 0.0) parsedAmount / daysRemaining else 0.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val safeInsets = rememberDialogSafeInsets()
        BudgiAmbientCanvas(preset = AmbientPreset.Budget) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = safeInsets.top)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // ── Fixed Top Chrome ──
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassCircleButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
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

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isEditing) "Edit Budget" else "New Budget",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = selectedCategory.uppercase(),
                                style = BudgiType.Overline,
                                color = selectedSpec.primaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        CategoryBadge3D(
                            category = selectedCategory,
                            size = BudgiSpace.XXL,
                            iconSize = 24.dp,
                            animateEntry = true,
                            animateChanges = true,
                            showShadow = true
                        )
                    }

                    // ── Scrollable Body ──
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = BudgiSpace.SM),
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.MD)
                    ) {
                        // ── Amount Hero Card with Live Daily Pace ──
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = GlassTier.Elevated,
                                    shape = RoundedCornerShape(BudgiRadius.Large),
                                    accentTint = selectedSpec.primaryColor
                                )
                                .padding(BudgiSpace.MD),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                        ) {
                            Text(
                                text = "MONTHLY LIMIT",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        shadowEnabled = false
                                    )
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro)
                            ) {
                                Text(
                                    text = "₹",
                                    style = BudgiType.DisplayNumeric,
                                    color = selectedSpec.primaryColor
                                )
                                BasicTextField(
                                    value = amount,
                                    onValueChange = { input -> amount = input.filter { it.isDigit() } },
                                    textStyle = BudgiType.DisplayNumeric.copy(
                                        color = MaterialTheme.colorScheme.onBackground
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    cursorBrush = SolidColor(selectedSpec.primaryColor),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        if (amount.isEmpty()) {
                                            Text(
                                                text = "0",
                                                style = BudgiType.DisplayNumeric,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                            )
                                        }
                                        inner()
                                    }
                                )
                            }

                            // Quick Amount Chips
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                items(QUICK_BUDGET_AMOUNTS) { preset ->
                                    val isPresetActive = parsedAmount.roundToInt() == preset
                                    val label = if (preset >= 1000) "₹${preset / 1000}K" else "₹$preset"
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isPresetActive) {
                                                    Modifier
                                                        .clip(RoundedCornerShape(BudgiRadius.Pill))
                                                        .background(if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary)
                                                } else {
                                                    Modifier.liquidGlass(
                                                        tier = GlassTier.Recessed,
                                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                                        shadowEnabled = false
                                                    )
                                                }
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                amount = preset.toString()
                                            }
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                                    ) {
                                        Text(
                                            text = label,
                                            style = BudgiType.CaptionNumeric,
                                            color = if (isPresetActive) {
                                                if (isDark) DarkColors.BgBase else Color.White
                                            } else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = parsedAmount > 0.0,
                                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                                label = "daily_pace_preview"
                            ) { hasValue ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    GlassAccentDot(
                                        color = if (hasValue) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = 7.dp
                                    )
                                    Text(
                                        text = if (hasValue) {
                                            "≈ ₹${"%,.0f".format(dailyAllowance)}/day across $daysRemaining days left this month"
                                        } else {
                                            "Choose a limit to preview daily safe spending"
                                        },
                                        style = BudgiType.CaptionNumeric,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // ── Category Selector Section ──
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CATEGORY",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    Text(
                                        text = if (showCustomInput) "Close" else "+ Custom",
                                        style = BudgiType.CaptionStrong,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier
                                            .liquidGlass(
                                                tier = GlassTier.Recessed,
                                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                                shadowEnabled = false
                                            )
                                            .clickable { showCustomInput = !showCustomInput }
                                            .padding(horizontal = BudgiSpace.XS + BudgiSpace.Micro, vertical = BudgiSpace.Micro)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = showCustomInput,
                                enter = expandVertically(tween(200)) + fadeIn(tween(160)),
                                exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                            ) {
                                val preview = customCategoryText.trim().ifBlank { "Custom" }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Elevated,
                                            shape = RoundedCornerShape(BudgiRadius.Medium),
                                            accentTint = resolveCategorySpec(preview).primaryColor,
                                            shadowEnabled = false
                                        )
                                        .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    CategoryBadge3D(
                                        category = preview,
                                        size = 34.dp,
                                        iconSize = 17.dp,
                                        animateChanges = true,
                                        showShadow = false
                                    )
                                    BasicTextField(
                                        value = customCategoryText,
                                        onValueChange = { customCategoryText = it },
                                        textStyle = BudgiType.BodyStrong.copy(
                                            color = MaterialTheme.colorScheme.onBackground
                                        ),
                                        singleLine = true,
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { inner ->
                                            if (customCategoryText.isEmpty()) {
                                                Text(
                                                    text = "e.g. Pets, Tuition, Coffee...",
                                                    style = BudgiType.Body,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                )
                                            }
                                            inner()
                                        }
                                    )
                                    Button(
                                        onClick = {
                                            val trimmed = customCategoryText.trim()
                                                .replaceFirstChar { it.uppercase() }
                                            if (trimmed.isNotBlank()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedCategory = trimmed
                                                onAddCustomCategory(trimmed)
                                                showCustomInput = false
                                                customCategoryText = ""
                                            }
                                        },
                                        enabled = customCategoryText.isNotBlank(),
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = 0.dp),
                                        modifier = Modifier.height(BudgiSpace.LG),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary,
                                            contentColor = if (isDark) DarkColors.BgBase else Color.White
                                        )
                                    ) {
                                        Text("Add", style = BudgiType.CaptionStrong)
                                    }
                                }
                            }

                            // 3-Column Living 3D Icon Grid
                            val chunked = visibleCategories.chunked(3)
                            Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                chunked.forEach { rowCategories ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        rowCategories.forEach { catName ->
                                            val isSelected = selectedCategory.equals(catName, ignoreCase = true)
                                            val spec = remember(catName) { resolveCategorySpec(catName) }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(98.dp)
                                                    .liquidGlass(
                                                        tier = if (isSelected) GlassTier.Elevated else GlassTier.Base,
                                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                                        accentTint = if (isSelected) spec.primaryColor else null,
                                                        shadowEnabled = isSelected
                                                    )
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selectedCategory = catName
                                                    }
                                                    .padding(BudgiSpace.XS),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(18.dp)
                                                            .clip(CircleShape)
                                                            .background(spec.primaryColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    CategoryBadge3D(
                                                        category = catName,
                                                        size = BudgiSpace.XL,
                                                        iconSize = 20.dp,
                                                        isSelected = isSelected,
                                                        animateEntry = true,
                                                        showShadow = isSelected
                                                    )
                                                    Spacer(modifier = Modifier.height(BudgiSpace.XS))
                                                    Text(
                                                        text = catName,
                                                        style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        repeat(3 - rowCategories.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            if (allCategories.size > 9) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Recessed,
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            shadowEnabled = false
                                        )
                                        .clickable { showAllCategories = !showAllCategories }
                                        .padding(vertical = BudgiSpace.XS),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (showAllCategories) "Show Fewer Categories" else "Browse All ${allCategories.size} Categories",
                                        style = BudgiType.CaptionStrong,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // ── Budget Period Selector ──
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Text(
                                text = "PLAN CYCLE",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Base,
                                            shape = RoundedCornerShape(BudgiRadius.Medium),
                                            shadowEnabled = false
                                        )
                                        .clickable { periodExpanded = !periodExpanded }
                                        .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.SM),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = selectedPeriod,
                                        style = BudgiType.BodyStrong,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Select Period",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                OriginAwareGlassMenu(
                                    expanded = periodExpanded,
                                    onDismissRequest = { periodExpanded = false },
                                    origin = androidx.compose.ui.graphics.TransformOrigin(1f, 0f)
                                ) {
                                    periods.forEach { period ->
                                        OriginMenuItem(
                                            text = period,
                                            selected = period == selectedPeriod,
                                            onClick = {
                                                selectedPeriod = period
                                                periodExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(BudgiSpace.MD))
                    }

                    // ── Grounded Bottom CTA Dock (always visible above nav bar AND keyboard) ──
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Chrome,
                                shape = RoundedCornerShape(topStart = BudgiRadius.Large, topEnd = BudgiRadius.Large),
                                shadowEnabled = true
                            )
                            .padding(
                                start = BudgiSpace.SM,
                                end = BudgiSpace.SM,
                                top = BudgiSpace.SM,
                                bottom = safeInsets.bottom + if (safeInsets.isImeOpen) BudgiSpace.XS else BudgiSpace.SM
                            )
                    ) {
                        BudgiPrimaryPillButton(
                            text = if (isEditing) "Update $selectedCategory" else "Save Budget Limit",
                            enabled = canSubmit,
                            onClick = {
                                if (canSubmit) onConfirm(selectedCategory, parsedAmount)
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isEditing) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = if (canSubmit) {
                                        if (isDark) DarkColors.BgBase else Color.White
                                    } else {
                                        if (isDark) Color.White.copy(alpha = 0.40f) else LightColors.TextPrimary.copy(alpha = 0.40f)
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
