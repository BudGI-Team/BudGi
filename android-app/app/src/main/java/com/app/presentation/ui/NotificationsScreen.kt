package com.app.presentation.ui

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.data.local.entity.NotificationEntity
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.NotificationsViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private data class NotificationVisualSpec(
    val accent: Color,
    val label: String,
    val icon: ImageVector,
    val destinationRoute: String
)

private fun notificationVisualSpec(type: String): NotificationVisualSpec = when {
    type == "smishing_alert" || type.contains("security", true) ->
        NotificationVisualSpec(DarkColors.Red, "SECURITY", Icons.Outlined.Shield, "profile_security")
    type == "budget_exceeded" ->
        NotificationVisualSpec(DarkColors.Red, "BUDGET ALERT", Icons.Outlined.WarningAmber, "budget")
    type == "price_hike" ->
        NotificationVisualSpec(DarkColors.Amber, "SUBSCRIPTION", Icons.Outlined.Autorenew, "budget")
    type == "mandate_alert" ->
        NotificationVisualSpec(DarkColors.Amber, "AUTOPAY", Icons.Outlined.EventRepeat, "transactions")
    type.contains("budget", true) ->
        NotificationVisualSpec(DarkColors.Amber, "BUDGET", Icons.Outlined.PieChart, "budget")
    type == "refund_reconciled" ->
        NotificationVisualSpec(DarkColors.Green, "REFUND", Icons.AutoMirrored.Outlined.Undo, "transactions")
    type == "split_reconciliation" ->
        NotificationVisualSpec(DarkColors.Green, "SHARED SPACE", Icons.Outlined.Groups, "spaces")
    type == "payday_blueprint" ->
        NotificationVisualSpec(DarkColors.Accent, "PAYDAY PLAN", Icons.Outlined.AccountBalanceWallet, "ai_chat")
    type == "weekend_radar" ->
        NotificationVisualSpec(DarkColors.Green, "SAFE TO SPEND", Icons.Outlined.CalendarToday, "budget")
    type.contains("goal", true) ->
        NotificationVisualSpec(DarkColors.Green, "SAVINGS GOAL", Icons.Outlined.Flag, "goals")
    type == "transaction" ->
        NotificationVisualSpec(DarkColors.Accent, "TRANSACTION", Icons.AutoMirrored.Outlined.ReceiptLong, "transactions")
    type == "sync" ->
        NotificationVisualSpec(CategoryColors.Bills, "SYNC", Icons.Outlined.Sync, "transactions")
    type.contains("insight", true) || type.contains("summary", true) ->
        NotificationVisualSpec(DarkColors.Secondary, "INSIGHT", Icons.Outlined.Insights, "insights")
    else ->
        NotificationVisualSpec(DarkColors.Accent, "UPDATE", Icons.Outlined.Notifications, "dashboard")
}

private fun matchesFilter(type: String, filter: String): Boolean = when (filter) {
    "Transactions" -> type == "transaction" || type == "sync" || type == "refund_reconciled" || type == "split_reconciliation"
    "Budgets" -> type.contains("budget", true) || type == "price_hike" || type == "mandate_alert"
    "Security" -> type.contains("smishing", true) || type.contains("security", true)
    "Insights" -> type.contains("insight", true) || type.contains("summary", true) || type == "payday_blueprint" || type == "weekend_radar"
    "Goals" -> type.contains("goal", true)
    else -> true
}

private fun dateBucketLabel(timestamp: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    return when (date) {
        today -> "TODAY"
        today.minusDays(1) -> "YESTERDAY"
        else -> "EARLIER"
    }
}

/**
 * BudGi v1.4 Activity Center — 4-tier optical liquid glass, strict 8pt grid,
 * disciplined 4-size type scale (32/20/15/12sp), date grouping, directional
 * swipe actions (right = mark read, left = delete), and contextual deep navigation.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = isReducedMotionEnabled()

    val filterOptions = remember { listOf("All", "Transactions", "Budgets", "Security", "Insights", "Goals") }

    val filteredNotifications = remember(notifications, selectedFilter) {
        notifications.filter { matchesFilter(it.type, selectedFilter) }
    }

    val groupedNotifications = remember(filteredNotifications) {
        val order = listOf("TODAY", "YESTERDAY", "EARLIER")
        filteredNotifications
            .groupBy { dateBucketLabel(it.timestamp) }
            .entries
            .sortedBy { order.indexOf(it.key).takeIf { i -> i >= 0 } ?: 99 }
    }

    val filterCounts = remember(notifications) {
        filterOptions.associateWith { filter ->
            notifications.count { matchesFilter(it.type, filter) }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // ── Frosted Top Header (strict 8pt, 64dp rhythm) ──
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
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassCircleButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        tier = GlassTier.Base,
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
                        text = "Notifications",
                        style = BudgiType.TitleBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    AnimatedVisibility(
                        visible = unreadCount > 0,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    tier = GlassTier.Recessed,
                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                    accentTint = MaterialTheme.colorScheme.primary,
                                    shadowEnabled = false
                                )
                                .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                        ) {
                            Text(
                                text = "$unreadCount",
                                style = BudgiType.CaptionNumeric,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    AnimatedVisibility(
                        visible = unreadCount > 0,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    tier = GlassTier.Base,
                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                    shadowEnabled = false
                                )
                                .bouncyClick(scaleDown = 0.94f) {
                                    viewModel.markAllAsRead()
                                }
                                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                        ) {
                            Text(
                                text = "Mark read",
                                style = BudgiType.CaptionStrong,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    if (notifications.isNotEmpty()) {
                        GlassCircleButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showClearDialog = true
                            },
                            tier = GlassTier.Base,
                            modifier = Modifier.size(BudgiSpace.XL)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = "Clear all notifications",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // ── Frosted Segmented Filter Rail ──
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                items(filterOptions) { filter ->
                    val isSelected = selectedFilter == filter
                    val count = filterCounts[filter] ?: 0
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "notif_chip_text"
                    )

                    Row(
                        modifier = Modifier
                            .liquidGlass(
                                tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null,
                                shadowEnabled = isSelected
                            )
                            .bouncyClick(scaleDown = 0.95f) {
                                selectedFilter = filter
                            }
                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                    ) {
                        Text(
                            text = filter,
                            style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
                            color = textColor,
                            maxLines = 1
                        )
                        if (count > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.08f else 0.06f)
                                    )
                                    .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
                            ) {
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

            // ── Feed Content with Smooth Filter Crossfade ──
            AnimatedContent(
                targetState = Pair(selectedFilter, groupedNotifications.isEmpty()),
                transitionSpec = {
                    if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    else fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                },
                label = "notif_feed_state",
                modifier = Modifier.weight(1f)
            ) { (activeFilter, isEmpty) ->
                if (isEmpty) {
                    NotificationsEmptyState(
                        filter = activeFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = BudgiSpace.SM),
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                        contentPadding = PaddingValues(top = BudgiSpace.XS, bottom = BudgiSpace.XXL)
                    ) {
                        groupedNotifications.forEach { (bucket, itemsInBucket) ->
                            item(key = "header_$bucket") {
                                Text(
                                    text = bucket,
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(top = BudgiSpace.SM, bottom = BudgiSpace.Micro, start = BudgiSpace.Micro)
                                )
                            }

                            items(
                                items = itemsInBucket,
                                key = { it.id }
                            ) { notification ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    positionalThreshold = { totalDistance -> totalDistance * 0.34f },
                                    confirmValueChange = { target ->
                                        when (target) {
                                            SwipeToDismissBoxValue.EndToStart -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                viewModel.deleteNotification(notification.id)
                                                true
                                            }
                                            SwipeToDismissBoxValue.StartToEnd -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (!notification.isRead) {
                                                    viewModel.markAsRead(notification.id)
                                                    false // Snap smoothly back once marked read
                                                } else {
                                                    viewModel.deleteNotification(notification.id)
                                                    true
                                                }
                                            }
                                            SwipeToDismissBoxValue.Settled -> false
                                        }
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    modifier = Modifier.animateItemPlacement(
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f)
                                    ),
                                    backgroundContent = {
                                        NotificationSwipeBackground(
                                            dismissDirection = dismissState.dismissDirection,
                                            isUnread = !notification.isRead,
                                            progress = dismissState.progress
                                        )
                                    }
                                ) {
                                    FrostedNotificationCard(
                                        item = notification,
                                        isDark = isDark,
                                        onClick = {
                                            if (!notification.isRead) {
                                                viewModel.markAsRead(notification.id)
                                            }
                                            val spec = notificationVisualSpec(notification.type)
                                            onNavigate(spec.destinationRoute)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = glassFillColor(GlassTier.Chrome),
            shape = RoundedCornerShape(BudgiRadius.Large),
            title = {
                Text(
                    text = "Clear all notifications?",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Text(
                    text = "This removes your entire activity history from this device. It cannot be undone.",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.clearAll()
                    }
                ) {
                    Text(
                        text = "Clear all",
                        style = BudgiType.BodyStrong,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = "Cancel",
                        style = BudgiType.BodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationSwipeBackground(
    dismissDirection: SwipeToDismissBoxValue,
    isUnread: Boolean,
    progress: Float
) {
    val isMarkReadSwipe = dismissDirection == SwipeToDismissBoxValue.StartToEnd && isUnread
    val targetColor = when {
        dismissDirection == SwipeToDismissBoxValue.Settled -> Color.Transparent
        isMarkReadSwipe -> DarkColors.Green.copy(alpha = 0.22f)
        else -> DarkColors.Red.copy(alpha = 0.22f)
    }
    val bgColor by animateColorAsState(targetColor, tween(160), label = "swipe_bg")
    val iconScale by animateFloatAsState(
        targetValue = if (progress > 0.2f) 1.08f else 0.85f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "swipe_icon_scale"
    )
    val alignment = if (dismissDirection == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(BudgiRadius.Large))
            .background(bgColor)
            .padding(horizontal = BudgiSpace.MD),
        contentAlignment = alignment
    ) {
        if (dismissDirection != SwipeToDismissBoxValue.Settled) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                modifier = Modifier.graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
            ) {
                Icon(
                    imageVector = if (isMarkReadSwipe) Icons.Outlined.DoneAll else Icons.Outlined.DeleteOutline,
                    contentDescription = if (isMarkReadSwipe) "Mark read" else "Delete",
                    tint = if (isMarkReadSwipe) DarkColors.Green else DarkColors.Red,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isMarkReadSwipe) "Read" else "Delete",
                    style = BudgiType.CaptionStrong,
                    color = if (isMarkReadSwipe) DarkColors.Green else DarkColors.Red
                )
            }
        }
    }
}

@Composable
private fun FrostedNotificationCard(
    item: NotificationEntity,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val spec = remember(item.type) { notificationVisualSpec(item.type) }
    val timeAgo = remember(item.timestamp) {
        DateUtils.getRelativeTimeSpanString(
            item.timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
    }

    val tier = if (!item.isRead) GlassTier.Elevated else GlassTier.Base

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = tier,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = if (!item.isRead) spec.accent else null,
                shadowEnabled = !item.isRead
            )
            .bouncyClick(scaleDown = 0.975f, onClick = onClick)
            .padding(BudgiSpace.SM),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        // Recessed Glass Vector Badge
        Box(
            modifier = Modifier
                .size(BudgiSpace.XL)
                .liquidGlass(
                    tier = GlassTier.Recessed,
                    shape = RoundedCornerShape(BudgiRadius.Small),
                    accentTint = spec.accent,
                    shadowEnabled = false
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spec.label,
                    style = BudgiType.Overline,
                    color = spec.accent
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    Text(
                        text = timeAgo,
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(BudgiSpace.XS)
                                .clip(CircleShape)
                                .background(spec.accent)
                        )
                    }
                }
            }

            Text(
                text = item.title,
                style = if (!item.isRead) BudgiType.BodyStrong else BudgiType.BodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.body,
                style = BudgiType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NotificationsEmptyState(
    filter: String,
    modifier: Modifier = Modifier
) {
    val (emptyIcon, emptyTitle, emptyDesc) = remember(filter) {
        when (filter) {
            "Transactions" -> Triple(
                Icons.AutoMirrored.Outlined.ReceiptLong,
                "No transactions logged",
                "Detected SMS expenses, credits, and reconciled refunds will appear here."
            )
            "Budgets" -> Triple(
                Icons.Outlined.PieChart,
                "No budget alerts",
                "Everything is within your pacing limits right now."
            )
            "Security" -> Triple(
                Icons.Outlined.Shield,
                "All clear",
                "No suspicious messages or fraud attempts detected."
            )
            "Insights" -> Triple(
                Icons.Outlined.Insights,
                "No insights yet",
                "Keep tracking spending to receive weekly summaries and payday plans."
            )
            "Goals" -> Triple(
                Icons.Outlined.Flag,
                "No goal updates",
                "Milestones and progress alerts appear here as you save."
            )
            else -> Triple(
                Icons.Outlined.NotificationsNone,
                "You are caught up",
                "New alerts, transactions, and insights will appear here quietly."
            )
        }
    }

    Box(
        modifier = modifier.padding(horizontal = BudgiSpace.MD),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    tier = GlassTier.Base,
                    shape = RoundedCornerShape(BudgiRadius.Large)
                )
                .padding(BudgiSpace.LG),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
        ) {
            Box(
                modifier = Modifier
                    .size(BudgiSpace.Header)
                    .liquidGlass(
                        tier = GlassTier.Recessed,
                        shape = RoundedCornerShape(BudgiRadius.Medium),
                        shadowEnabled = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = emptyIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = emptyTitle,
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = emptyDesc,
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
