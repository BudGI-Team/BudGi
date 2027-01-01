package com.app.presentation.ui.spaces

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.data.local.SpaceJsonCodec
import com.app.presentation.ui.BudgiPrimaryPillButton
import com.app.presentation.ui.CategoryBadge3D
import com.app.presentation.ui.GlassAccentDot
import com.app.presentation.ui.LiquidProgressIndicator
import com.app.presentation.ui.SpaceTypeBadge3D
import com.app.presentation.ui.WalletoBackground
import com.app.presentation.ui.bouncyClick
import com.app.presentation.ui.resolveCategorySpec
import com.app.presentation.ui.resolveSpaceTypeSpec
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.SpacesViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

data class SpaceMember(
    val id: String,
    val name: String,
    val role: String = "MEMBER",
    val email: String = ""
)

data class SpaceExpenseItem(
    val id: String,
    val description: String,
    val amount: Double,
    val paidById: String,
    val paidByName: String,
    val splitWithMemberIds: List<String>,
    val category: String,
    val date: String,
    val timestamp: Long,
    val isSettlement: Boolean
)

private val SPLIT_EXPENSE_CATEGORIES = listOf(
    "Food & Dining",
    "Groceries",
    "Flight & Travel",
    "Rent",
    "Utilities & Bills",
    "Entertainment",
    "Shopping",
    "Others"
)

@Composable
fun SpaceDetailScreen(
    spaceId: String,
    windowSizeClass: WindowSizeClass,
    onBack: () -> Unit,
    onInvite: () -> Unit,
    viewModel: SpacesViewModel = hiltViewModel()
) {
    val space by viewModel.getSpaceById(spaceId).collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current

    val primaryBtnBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryBtnFg = if (isDark) DarkColors.BgBase else Color.White

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showSettleUpDialog by remember { mutableStateOf(false) }
    var deleteExpenseTarget by remember { mutableStateOf<SpaceExpenseItem?>(null) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var contributeGoalTarget by remember { mutableStateOf<Pair<String, Double>?>(null) }
    var deleteGoalTarget by remember { mutableStateOf<String?>(null) }
    var showDeleteSpaceConfirm by remember { mutableStateOf(false) }
    var showCodeCopiedToast by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showCodeCopiedToast) {
        if (showCodeCopiedToast) {
            snackbarHostState.showSnackbar("Invite code copied to clipboard")
            showCodeCopiedToast = false
        }
    }

    val onShareCode: (String, String) -> Unit = { code, spaceName ->
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(
                Intent.EXTRA_TEXT,
                "Join my shared space \"$spaceName\" on BudGi! Invite code: $code"
            )
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Invite Code"))
    }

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
                            modifier = Modifier.size(BudgiSpace.XL)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        space?.let { current ->
                            SpaceTypeBadge3D(
                                spaceType = current.type,
                                size = 36.dp,
                                iconSize = 18.dp,
                                showShadow = false
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = space?.name ?: "Space",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            space?.let { current ->
                                Text(
                                    text = resolveSpaceTypeSpec(current.type).label.uppercase(),
                                    style = BudgiType.Overline,
                                    color = resolveSpaceTypeSpec(current.type).primaryColor
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        space?.let { currentSpace ->
                            GlassCircleButton(
                                onClick = {
                                    if (currentSpace.inviteCode.isNotBlank()) {
                                        onShareCode(currentSpace.inviteCode, currentSpace.name)
                                    } else {
                                        onInvite()
                                    }
                                },
                                modifier = Modifier.size(BudgiSpace.XL)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Invite",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        GlassCircleButton(
                            onClick = { showDeleteSpaceConfirm = true },
                            modifier = Modifier.size(BudgiSpace.XL)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete Space",
                                tint = AmbientPalette.CoralAlert,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (space != null && (selectedTab == 0 || selectedTab == 1)) {
                    FloatingActionButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (selectedTab == 0) showAddExpenseDialog = true else showAddGoalDialog = true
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
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Text(
                                text = if (selectedTab == 0) "Split Expense" else "Add Goal",
                                style = BudgiType.BodyStrong
                            )
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            val currentSpace = space
            if (currentSpace == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onBackground)
                }
                return@Scaffold
            }

            // Reflection-free R8-safe parsing via SpaceJsonCodec
            val parsedMembers: List<SpaceMember> = remember(currentSpace.membersJson) {
                val list = mutableListOf<SpaceMember>()
                try {
                    SpaceJsonCodec.parseList(currentSpace.membersJson).forEach { m ->
                        val role = m["role"] as? String ?: "MEMBER"
                        val userMap = m["userId"] as? Map<*, *>
                        val id = (userMap?.get("id") as? String)
                            ?: (userMap?.get("_id") as? String)
                            ?: (m["id"] as? String)
                            ?: (m["_id"] as? String)
                            ?: ""
                        val fName = userMap?.get("firstName") as? String ?: ""
                        val lName = userMap?.get("lastName") as? String ?: ""
                        val name = when {
                            fName.isNotBlank() || lName.isNotBlank() -> "$fName $lName".trim()
                            userMap?.get("name") is String -> userMap["name"] as String
                            m["name"] is String -> m["name"] as String
                            else -> "Member"
                        }
                        val email = (userMap?.get("email") as? String) ?: (m["email"] as? String) ?: ""
                        if (id.isNotBlank() || name.isNotBlank()) {
                            list.add(SpaceMember(id = id.ifBlank { name }, name = name, role = role, email = email))
                        }
                    }
                } catch (_: Throwable) {}
                list
            }

            val effectiveMembers = remember(parsedMembers, currentUser) {
                if (parsedMembers.isEmpty()) {
                    listOf(
                        SpaceMember(
                            id = currentUser?.uid ?: "user_me",
                            name = currentUser?.name?.ifBlank { "You" } ?: "You",
                            role = "OWNER",
                            email = currentUser?.email ?: ""
                        )
                    )
                } else parsedMembers
            }

            val currentMember = remember(effectiveMembers, currentUser) {
                effectiveMembers.find { m ->
                    (currentUser?.uid != null && m.id == currentUser?.uid) ||
                        (currentUser?.email != null && m.email.isNotBlank() && m.email.equals(currentUser?.email, ignoreCase = true)) ||
                        (currentUser?.name != null && m.name.isNotBlank() && m.name.equals(currentUser?.name, ignoreCase = true))
                } ?: effectiveMembers.first()
            }

            val expenses: List<SpaceExpenseItem> = remember(currentSpace.expensesJson) {
                SpaceJsonCodec.parseList(currentSpace.expensesJson).mapNotNull { exp ->
                    val id = exp["id"] as? String ?: return@mapNotNull null
                    val desc = exp["description"] as? String ?: "Expense"
                    val amt = (exp["amount"] as? Number)?.toDouble() ?: 0.0
                    val pId = exp["paidById"] as? String ?: ""
                    val pName = exp["paidByName"] as? String ?: "Someone"
                    val splitList = (exp["splitWithMemberIds"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                    val cat = exp["category"] as? String ?: "Others"
                    val dt = exp["date"] as? String ?: ""
                    val ts = (exp["timestamp"] as? Number)?.toLong() ?: 0L
                    val isSettle = exp["isSettlement"] as? Boolean ?: false
                    SpaceExpenseItem(id, desc, amt, pId, pName, splitList, cat, dt, ts, isSettle)
                }
            }

            val goals: List<Map<String, Any>> = remember(currentSpace.goalsJson) {
                SpaceJsonCodec.parseList(currentSpace.goalsJson)
            }

            val totalSaved = remember(goals) {
                goals.sumOf { (it["currentAmount"] as? Number)?.toDouble() ?: 0.0 }
            }
            val totalTarget = remember(goals) {
                goals.sumOf { (it["targetAmount"] as? Number)?.toDouble() ?: 0.0 }
            }
            val overallProgress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f
            val totalGroupSpent = remember(expenses) {
                expenses.filterNot { it.isSettlement }.sumOf { it.amount }
            }
            val myNetBalance = remember(expenses, currentMember, effectiveMembers) {
                calculateMemberBalance(currentMember.id, expenses, effectiveMembers)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .rubberBandScroll()
                    .padding(horizontal = BudgiSpace.SM),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                contentPadding = PaddingValues(
                    top = BudgiSpace.XS,
                    bottom = BudgiSpace.DockClearance + BudgiSpace.Header + BudgiSpace.MD
                )
            ) {
                // ── Segmented Liquid Glass Tabs ──
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BudgiSpace.XXL)
                            .liquidGlass(
                                tier = GlassTier.Recessed,
                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                shadowEnabled = false
                            )
                            .padding(BudgiSpace.Micro),
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                    ) {
                        listOf("Splits", "Goals", "Members").forEachIndexed { index, title ->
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

                when (selectedTab) {
                    // ── TAB 0: SPLITS & LEDGER ──
                    0 -> {
                        item {
                            val isOwed = myNetBalance > 0.01
                            val owes = myNetBalance < -0.01
                            val statusColor = when {
                                isOwed -> AmbientPalette.EmeraldGrowth
                                owes -> AmbientPalette.CoralAlert
                                else -> AmbientPalette.CyanBright
                            }
                            val statusTitle = when {
                                isOwed -> "YOU ARE OWED"
                                owes -> "YOU OWE"
                                else -> "ALL SETTLED UP"
                            }
                            val statusSubtitle = when {
                                isOwed -> "Members owe you in this vault"
                                owes -> "Pending splits ready to settle"
                                else -> "Every balance is squared away"
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Elevated,
                                        shape = RoundedCornerShape(BudgiRadius.Large),
                                        accentTint = statusColor
                                    )
                                    .padding(BudgiSpace.MD),
                                verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                        ) {
                                            GlassAccentDot(color = statusColor, size = 8.dp)
                                            Text(
                                                text = statusTitle,
                                                style = BudgiType.Overline,
                                                color = statusColor
                                            )
                                        }
                                        Text(
                                            text = when {
                                                isOwed -> "+₹${"%,.0f".format(myNetBalance)}"
                                                owes -> "-₹${"%,.0f".format(abs(myNetBalance))}"
                                                else -> "₹0"
                                            },
                                            style = BudgiType.DisplayNumeric,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = statusSubtitle,
                                            style = BudgiType.Caption,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showSettleUpDialog = true
                                        },
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        border = glassBorderStroke(GlassTier.Elevated),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = glassFillColor(GlassTier.Recessed),
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                                    ) {
                                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Settle Up", style = BudgiType.CaptionStrong)
                                    }
                                }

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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Total Space Spend",
                                            style = BudgiType.Caption,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "₹${"%,.0f".format(totalGroupSpent)}",
                                        style = BudgiType.BodyNumeric,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = BudgiSpace.Micro),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LEDGER & SPLITS (${expenses.size})",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "+ Split",
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier
                                        .clickable { showAddExpenseDialog = true }
                                        .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                                )
                            }
                        }

                        if (expenses.isEmpty()) {
                            item {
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
                                    CategoryBadge3D(
                                        category = "Bills",
                                        size = BudgiSpace.Header,
                                        iconSize = 26.dp,
                                        animateEntry = true,
                                        showShadow = true
                                    )
                                    Text(
                                        text = "No Shared Expenses Yet",
                                        style = BudgiType.TitleBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Split rent, dinners, groceries, or trip expenses with automatic net-balance tracking.",
                                        style = BudgiType.Body,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    BudgiPrimaryPillButton(
                                        text = "Split First Expense",
                                        onClick = { showAddExpenseDialog = true },
                                        icon = {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = primaryBtnFg
                                            )
                                        }
                                    )
                                }
                            }
                        } else {
                            items(expenses, key = { it.id }) { exp ->
                                val isPayer = exp.paidById == currentMember.id
                                val splitCount = if (exp.splitWithMemberIds.isNotEmpty()) exp.splitWithMemberIds.size else effectiveMembers.size
                                val share = if (splitCount > 0) exp.amount / splitCount else 0.0
                                val isIncluded = exp.splitWithMemberIds.isEmpty() || exp.splitWithMemberIds.contains(currentMember.id)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Base,
                                            shape = RoundedCornerShape(BudgiRadius.Large),
                                            accentTint = if (exp.isSettlement) AmbientPalette.EmeraldGrowth else null
                                        )
                                        .padding(BudgiSpace.SM),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                                    ) {
                                        CategoryBadge3D(
                                            category = if (exp.isSettlement) "Settlement" else exp.category,
                                            size = BudgiSpace.XXL,
                                            iconSize = 22.dp,
                                            showShadow = false
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                            ) {
                                                Text(
                                                    text = exp.description,
                                                    style = BudgiType.BodyStrong,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (exp.isSettlement) {
                                                    Text(
                                                        text = "SETTLED",
                                                        style = BudgiType.Overline,
                                                        color = AmbientPalette.EmeraldGrowth,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(BudgiRadius.Small))
                                                            .background(AmbientPalette.EmeraldGrowth.copy(alpha = 0.14f))
                                                            .padding(horizontal = BudgiSpace.Micro + 2.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Paid by ${if (isPayer) "You" else exp.paidByName} · ${exp.date}",
                                                style = BudgiType.Caption,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "₹${"%,.0f".format(exp.amount)}",
                                                style = BudgiType.BodyNumeric,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            when {
                                                exp.isSettlement -> Text(
                                                    text = if (isPayer) "You paid" else "Received",
                                                    style = BudgiType.CaptionStrong,
                                                    color = AmbientPalette.EmeraldGrowth
                                                )
                                                isPayer -> {
                                                    val lent = if (isIncluded) (exp.amount - share) else exp.amount
                                                    Text(
                                                        text = if (lent > 0) "+₹${"%,.0f".format(lent)}" else "Paid all",
                                                        style = BudgiType.CaptionNumeric,
                                                        color = AmbientPalette.EmeraldGrowth
                                                    )
                                                }
                                                isIncluded -> Text(
                                                    text = "-₹${"%,.0f".format(share)}",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = AmbientPalette.CoralAlert
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete entry",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { deleteExpenseTarget = exp }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ── TAB 1: SHARED GOALS ──
                    1 -> {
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
                                            text = "TOTAL SHARED SAVINGS",
                                            style = BudgiType.Overline,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "₹${"%,.0f".format(totalSaved)}",
                                            style = BudgiType.DisplayNumeric,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }

                                    Button(
                                        onClick = { showAddGoalDialog = true },
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        elevation = ButtonDefaults.buttonElevation(0.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = primaryBtnBg,
                                            contentColor = primaryBtnFg
                                        ),
                                        contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("New Goal", style = BudgiType.CaptionStrong)
                                    }
                                }

                                if (totalTarget > 0) {
                                    Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Target ₹${"%,.0f".format(totalTarget)}",
                                                style = BudgiType.CaptionNumeric,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${(overallProgress * 100).roundToInt()}% achieved",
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
                            }
                        }

                        if (goals.isEmpty()) {
                            item {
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
                                    Icon(
                                        imageVector = Icons.Default.Savings,
                                        contentDescription = null,
                                        tint = AmbientPalette.EmeraldGrowth,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "No Shared Goals Yet",
                                        style = BudgiType.TitleBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Pool funds together for vacations, deposits, emergencies, or home upgrades.",
                                        style = BudgiType.Body,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    BudgiPrimaryPillButton(
                                        text = "Add First Goal",
                                        onClick = { showAddGoalDialog = true }
                                    )
                                }
                            }
                        } else {
                            items(goals) { goal ->
                                val title = goal["title"] as? String ?: "Goal"
                                val current = (goal["currentAmount"] as? Number)?.toDouble() ?: 0.0
                                val target = (goal["targetAmount"] as? Number)?.toDouble() ?: 0.0
                                val isPending = goal["isPending"] as? Boolean ?: false
                                val progress = if (target > 0) (current / target).toFloat().coerceIn(0f, 1f) else 0f
                                val isCompleted = current >= target && target > 0

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Base,
                                            shape = RoundedCornerShape(BudgiRadius.Large),
                                            accentTint = if (isCompleted) AmbientPalette.EmeraldGrowth else null
                                        )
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
                                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            CategoryBadge3D(
                                                category = "Refund & Cashback",
                                                size = 38.dp,
                                                iconSize = 19.dp,
                                                showShadow = false
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                                ) {
                                                    Text(
                                                        text = title,
                                                        style = BudgiType.BodyStrong,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (isPending) {
                                                        Text(
                                                            text = "SYNCING",
                                                            style = BudgiType.Overline,
                                                            color = DarkColors.Amber,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(BudgiRadius.Small))
                                                                .background(DarkColors.Amber.copy(alpha = 0.14f))
                                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                    if (isCompleted) {
                                                        Text(
                                                            text = "REACHED",
                                                            style = BudgiType.Overline,
                                                            color = AmbientPalette.EmeraldGrowth,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(BudgiRadius.Small))
                                                                .background(AmbientPalette.EmeraldGrowth.copy(alpha = 0.14f))
                                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "₹${"%,.0f".format(current)} / ₹${"%,.0f".format(target)} (${(progress * 100).roundToInt()}%)",
                                                    style = BudgiType.CaptionNumeric,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { deleteGoalTarget = title },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete Goal",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    LiquidProgressIndicator(
                                        progress = progress,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp),
                                        color = if (isCompleted) AmbientPalette.EmeraldGrowth else resolveSpaceTypeSpec(currentSpace.type).primaryColor,
                                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = { contributeGoalTarget = title to target },
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            elevation = ButtonDefaults.buttonElevation(0.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = primaryBtnBg,
                                                contentColor = primaryBtnFg
                                            ),
                                            contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = 0.dp),
                                            modifier = Modifier.height(BudgiSpace.LG)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Deposit", style = BudgiType.CaptionStrong)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ── TAB 2: MEMBERS & CODE ──
                    2 -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Elevated,
                                        shape = RoundedCornerShape(BudgiRadius.Large),
                                        accentTint = resolveSpaceTypeSpec(currentSpace.type).primaryColor
                                    )
                                    .padding(BudgiSpace.MD),
                                verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                            ) {
                                Text(
                                    text = "SPACE INVITE CODE",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentSpace.inviteCode.ifBlank { "BUDGI-SPACE" },
                                    style = BudgiType.DisplayNumeric.copy(letterSpacing = 3.sp),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Share this code with roommates, family, or travel partners for live synced splits.",
                                    style = BudgiType.Body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            clipboardManager.setText(AnnotatedString(currentSpace.inviteCode))
                                            showCodeCopiedToast = true
                                        },
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        elevation = ButtonDefaults.buttonElevation(0.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = primaryBtnBg,
                                            contentColor = primaryBtnFg
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(BudgiSpace.XXL)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy", style = BudgiType.BodyStrong, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }

                                    OutlinedButton(
                                        onClick = { onShareCode(currentSpace.inviteCode, currentSpace.name) },
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        border = glassBorderStroke(GlassTier.Elevated),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = glassFillColor(GlassTier.Recessed),
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(BudgiSpace.XXL)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share", style = BudgiType.BodyStrong, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "MEMBERS & BALANCES (${effectiveMembers.size})",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = BudgiSpace.Micro)
                            )
                        }

                        items(effectiveMembers) { member ->
                            val memberBal = calculateMemberBalance(member.id, expenses, effectiveMembers)
                            val isMe = member.id == currentMember.id

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Base,
                                        shape = RoundedCornerShape(BudgiRadius.Large)
                                    )
                                    .padding(BudgiSpace.SM),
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
                                            .size(BudgiSpace.XL)
                                            .liquidGlass(
                                                tier = GlassTier.Recessed,
                                                shape = CircleShape,
                                                accentTint = if (isMe) resolveSpaceTypeSpec(currentSpace.type).primaryColor else null,
                                                shadowEnabled = false
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.name.take(1).uppercase(),
                                            style = BudgiType.BodyStrong,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                        ) {
                                            Text(
                                                text = if (isMe) "${member.name} (You)" else member.name,
                                                style = BudgiType.BodyStrong,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (member.role == "OWNER") "OWNER" else "MEMBER",
                                                style = BudgiType.Overline,
                                                color = if (member.role == "OWNER") AmbientPalette.CyanBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(BudgiRadius.Small))
                                                    .background(
                                                        if (member.role == "OWNER") AmbientPalette.CyanBright.copy(alpha = 0.14f)
                                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                        if (member.email.isNotBlank()) {
                                            Text(
                                                text = member.email,
                                                style = BudgiType.Caption,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    when {
                                        memberBal > 0.01 -> {
                                            Text(
                                                text = "+₹${"%,.0f".format(memberBal)}",
                                                style = BudgiType.BodyNumeric,
                                                color = AmbientPalette.EmeraldGrowth
                                            )
                                            Text(
                                                text = "gets back",
                                                style = BudgiType.Caption,
                                                color = AmbientPalette.EmeraldGrowth
                                            )
                                        }
                                        memberBal < -0.01 -> {
                                            Text(
                                                text = "-₹${"%,.0f".format(abs(memberBal))}",
                                                style = BudgiType.BodyNumeric,
                                                color = AmbientPalette.CoralAlert
                                            )
                                            Text(
                                                text = "owes",
                                                style = BudgiType.Caption,
                                                color = AmbientPalette.CoralAlert
                                            )
                                        }
                                        else -> Text(
                                            text = "Settled",
                                            style = BudgiType.CaptionStrong,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── DIALOGS (Frosted Glass Chrome + Consistent Monochrome Buttons) ──

            if (showAddExpenseDialog) {
                var description by remember { mutableStateOf("") }
                var amountText by remember { mutableStateOf("") }
                var selectedCategory by remember { mutableStateOf("Food & Dining") }
                var paidByMemberId by remember { mutableStateOf(currentMember.id) }
                var selectedSplitMemberIds by remember { mutableStateOf(effectiveMembers.map { it.id }.toSet()) }

                val amountNum = amountText.toDoubleOrNull() ?: 0.0
                val splitMembersCount = selectedSplitMemberIds.size
                val perPersonAmt = if (splitMembersCount > 0 && amountNum > 0.0) amountNum / splitMembersCount else 0.0

                AlertDialog(
                    onDismissRequest = { showAddExpenseDialog = false },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            CategoryBadge3D(
                                category = selectedCategory,
                                size = 34.dp,
                                iconSize = 17.dp,
                                animateChanges = true,
                                showShadow = false
                            )
                            Text(
                                text = "Split New Expense",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("What was this for?") },
                                placeholder = { Text("e.g. Dinner, Uber, Groceries") },
                                singleLine = true,
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Total Amount (₹)") },
                                placeholder = { Text("1200") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("CATEGORY", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                items(SPLIT_EXPENSE_CATEGORIES) { cat ->
                                    val isSelected = selectedCategory == cat
                                    val spec = resolveCategorySpec(cat)
                                    Row(
                                        modifier = Modifier
                                            .liquidGlass(
                                                tier = if (isSelected) GlassTier.Elevated else GlassTier.Recessed,
                                                shape = RoundedCornerShape(BudgiRadius.Pill),
                                                accentTint = if (isSelected) spec.primaryColor else null,
                                                shadowEnabled = false
                                            )
                                            .clickable { selectedCategory = cat }
                                            .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CategoryBadge3D(
                                            category = cat,
                                            size = 20.dp,
                                            iconSize = 11.dp,
                                            shape = CircleShape,
                                            showShadow = false
                                        )
                                        Text(
                                            text = cat.substringBefore(" &"),
                                            style = if (isSelected) BudgiType.CaptionStrong else BudgiType.Caption,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                            Text("PAID BY", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                items(effectiveMembers) { m ->
                                    val isSelected = paidByMemberId == m.id
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isSelected) Modifier
                                                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                                                    .background(primaryBtnBg)
                                                else Modifier.liquidGlass(
                                                    tier = GlassTier.Recessed,
                                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                                    shadowEnabled = false
                                                )
                                            )
                                            .clickable { paidByMemberId = m.id }
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.Micro + 2.dp)
                                    ) {
                                        Text(
                                            text = if (m.id == currentMember.id) "You" else m.name,
                                            style = BudgiType.CaptionStrong,
                                            color = if (isSelected) primaryBtnFg else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "SPLIT BETWEEN (${selectedSplitMemberIds.size})",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                effectiveMembers.forEach { m ->
                                    val isChecked = selectedSplitMemberIds.contains(m.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedSplitMemberIds = if (isChecked) {
                                                    if (selectedSplitMemberIds.size > 1) selectedSplitMemberIds - m.id else selectedSplitMemberIds
                                                } else selectedSplitMemberIds + m.id
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                selectedSplitMemberIds = if (checked) selectedSplitMemberIds + m.id
                                                else if (selectedSplitMemberIds.size > 1) selectedSplitMemberIds - m.id else selectedSplitMemberIds
                                            },
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = if (m.id == currentMember.id) "${m.name} (You)" else m.name,
                                            style = BudgiType.Body,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                            if (amountNum > 0.0 && splitMembersCount > 0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlass(
                                            tier = GlassTier.Recessed,
                                            shape = RoundedCornerShape(BudgiRadius.Small),
                                            accentTint = AmbientPalette.EmeraldGrowth,
                                            shadowEnabled = false
                                        )
                                        .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "₹${"%,.0f".format(perPersonAmt)} / person",
                                        style = BudgiType.CaptionNumeric,
                                        color = AmbientPalette.EmeraldGrowth
                                    )
                                    Text(
                                        text = "$splitMembersCount people",
                                        style = BudgiType.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        val canSave = description.isNotBlank() && amountNum > 0.0 && selectedSplitMemberIds.isNotEmpty()
                        Button(
                            onClick = {
                                if (canSave) {
                                    val payer = effectiveMembers.find { it.id == paidByMemberId } ?: currentMember
                                    viewModel.addExpense(
                                        spaceId = spaceId,
                                        description = description.trim(),
                                        amount = amountNum,
                                        paidById = payer.id,
                                        paidByName = payer.name,
                                        splitWithMemberIds = selectedSplitMemberIds.toList(),
                                        category = selectedCategory
                                    )
                                    showAddExpenseDialog = false
                                }
                            },
                            enabled = canSave,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryBtnBg,
                                contentColor = primaryBtnFg
                            )
                        ) {
                            Text("Add Expense", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddExpenseDialog = false }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            if (showSettleUpDialog) {
                var fromMemberId by remember { mutableStateOf(currentMember.id) }
                var toMemberId by remember {
                    mutableStateOf(effectiveMembers.firstOrNull { it.id != currentMember.id }?.id ?: currentMember.id)
                }
                var settleAmountText by remember {
                    mutableStateOf(if (myNetBalance < -0.01) abs(myNetBalance).toString() else "")
                }
                val settleAmountNum = settleAmountText.toDoubleOrNull() ?: 0.0

                AlertDialog(
                    onDismissRequest = { showSettleUpDialog = false },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            CategoryBadge3D(category = "Settlement", size = 34.dp, iconSize = 17.dp, showShadow = false)
                            Text("Record Settlement", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            Text(
                                text = "Log a direct payment between members to balance the ledger.",
                                style = BudgiType.Body,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("WHO PAID", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                items(effectiveMembers) { m ->
                                    val isSelected = fromMemberId == m.id
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isSelected) Modifier
                                                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                                                    .background(primaryBtnBg)
                                                else Modifier.liquidGlass(
                                                    tier = GlassTier.Recessed,
                                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                                    shadowEnabled = false
                                                )
                                            )
                                            .clickable { fromMemberId = m.id }
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.Micro + 2.dp)
                                    ) {
                                        Text(
                                            text = if (m.id == currentMember.id) "You" else m.name,
                                            style = BudgiType.CaptionStrong,
                                            color = if (isSelected) primaryBtnFg else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text("TO WHOM", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                                items(effectiveMembers.filter { it.id != fromMemberId }) { m ->
                                    val isSelected = toMemberId == m.id
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isSelected) Modifier
                                                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                                                    .background(AmbientPalette.EmeraldGrowth)
                                                else Modifier.liquidGlass(
                                                    tier = GlassTier.Recessed,
                                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                                    shadowEnabled = false
                                                )
                                            )
                                            .clickable { toMemberId = m.id }
                                            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.Micro + 2.dp)
                                    ) {
                                        Text(
                                            text = if (m.id == currentMember.id) "You" else m.name,
                                            style = BudgiType.CaptionStrong,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = settleAmountText,
                                onValueChange = { settleAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Settlement Amount (₹)") },
                                placeholder = { Text("500") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        val canSettle = settleAmountNum > 0.0 && fromMemberId != toMemberId
                        Button(
                            onClick = {
                                if (canSettle) {
                                    val fromMem = effectiveMembers.find { it.id == fromMemberId } ?: currentMember
                                    val toMem = effectiveMembers.find { it.id == toMemberId } ?: effectiveMembers.first()
                                    viewModel.settleUp(spaceId, fromMem.id, fromMem.name, toMem.id, toMem.name, settleAmountNum)
                                    showSettleUpDialog = false
                                }
                            },
                            enabled = canSettle,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBtnBg, contentColor = primaryBtnFg)
                        ) {
                            Text("Record Settlement", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSettleUpDialog = false }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            deleteExpenseTarget?.let { targetExp ->
                AlertDialog(
                    onDismissRequest = { deleteExpenseTarget = null },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Text("Delete Entry?", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                    },
                    text = {
                        Text(
                            text = "Remove \"${targetExp.description}\" (₹${"%,.0f".format(targetExp.amount)}) from this space? Balances recalculate immediately.",
                            style = BudgiType.Body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteExpense(spaceId, targetExp.id)
                                deleteExpenseTarget = null
                            },
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            colors = ButtonDefaults.buttonColors(containerColor = AmbientPalette.CoralAlert, contentColor = Color.White)
                        ) {
                            Text("Delete", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deleteExpenseTarget = null }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            if (showAddGoalDialog) {
                var goalTitle by remember { mutableStateOf("") }
                var goalTarget by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showAddGoalDialog = false },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Text("Add Shared Goal", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            OutlinedTextField(
                                value = goalTitle,
                                onValueChange = { goalTitle = it },
                                label = { Text("Goal Title") },
                                placeholder = { Text("e.g. Goa Trip, Home Deposit") },
                                singleLine = true,
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = goalTarget,
                                onValueChange = { goalTarget = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Target Amount (₹)") },
                                placeholder = { Text("50000") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        val amt = goalTarget.toDoubleOrNull() ?: 0.0
                        Button(
                            onClick = {
                                if (goalTitle.isNotBlank() && amt > 0.0) {
                                    viewModel.addGoal(spaceId, goalTitle.trim(), amt, "Savings")
                                    showAddGoalDialog = false
                                }
                            },
                            enabled = goalTitle.isNotBlank() && amt > 0.0,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBtnBg, contentColor = primaryBtnFg)
                        ) {
                            Text("Add Goal", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddGoalDialog = false }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            contributeGoalTarget?.let { (goalTitle, _) ->
                var depositAmount by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { contributeGoalTarget = null },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Text("Deposit to $goalTitle", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            Text(
                                text = "Enter the contribution towards this shared goal.",
                                style = BudgiType.Body,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = depositAmount,
                                onValueChange = { depositAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Contribution (₹)") },
                                placeholder = { Text("2000") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(BudgiRadius.Small),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        val amt = depositAmount.toDoubleOrNull() ?: 0.0
                        Button(
                            onClick = {
                                if (amt > 0.0) {
                                    viewModel.contributeToGoal(spaceId, goalTitle, amt)
                                    contributeGoalTarget = null
                                }
                            },
                            enabled = amt > 0.0,
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBtnBg, contentColor = primaryBtnFg)
                        ) {
                            Text("Deposit", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { contributeGoalTarget = null }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            deleteGoalTarget?.let { goalTitle ->
                AlertDialog(
                    onDismissRequest = { deleteGoalTarget = null },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Text("Delete Goal?", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                    },
                    text = {
                        Text(
                            text = "Remove \"$goalTitle\" from this space? This cannot be undone.",
                            style = BudgiType.Body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteGoal(spaceId, goalTitle)
                                deleteGoalTarget = null
                            },
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            colors = ButtonDefaults.buttonColors(containerColor = AmbientPalette.CoralAlert, contentColor = Color.White)
                        ) {
                            Text("Delete", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deleteGoalTarget = null }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }

            if (showDeleteSpaceConfirm) {
                AlertDialog(
                    onDismissRequest = { showDeleteSpaceConfirm = false },
                    containerColor = glassModalColor(),
                    tonalElevation = 0.dp,
                    shape = RoundedCornerShape(BudgiRadius.Large),
                    title = {
                        ApplyModalWindowBlur()
                        Text("Delete Shared Space?", style = BudgiType.TitleBold, color = MaterialTheme.colorScheme.onBackground)
                    },
                    text = {
                        Text(
                            text = "All splits, goals, and ledger history in this space will be permanently deleted.",
                            style = BudgiType.Body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteSpaceConfirm = false
                                viewModel.deleteSpace(spaceId) { onBack() }
                            },
                            shape = RoundedCornerShape(BudgiRadius.Pill),
                            colors = ButtonDefaults.buttonColors(containerColor = AmbientPalette.CoralAlert, contentColor = Color.White)
                        ) {
                            Text("Delete Space", style = BudgiType.BodyStrong)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteSpaceConfirm = false }) {
                            Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }
        }
    }
}

fun calculateMemberBalance(
    memberId: String,
    expenses: List<SpaceExpenseItem>,
    effectiveMembers: List<SpaceMember>
): Double {
    var balance = 0.0
    expenses.forEach { exp ->
        val splitCount = if (exp.splitWithMemberIds.isNotEmpty()) exp.splitWithMemberIds.size else effectiveMembers.size
        val share = if (splitCount > 0) exp.amount / splitCount else 0.0
        val isIncluded = exp.splitWithMemberIds.isEmpty() || exp.splitWithMemberIds.contains(memberId)
        val isPayer = exp.paidById == memberId

        if (exp.isSettlement) {
            if (isPayer) balance += exp.amount
            else if (exp.splitWithMemberIds.contains(memberId)) balance -= exp.amount
        } else {
            if (isPayer) {
                balance += if (isIncluded) (exp.amount - share) else exp.amount
            } else if (isIncluded) {
                balance -= share
            }
        }
    }
    return balance
}
