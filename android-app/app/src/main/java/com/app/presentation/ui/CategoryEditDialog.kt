package com.app.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.domain.model.Transaction
import com.app.presentation.ui.theme.*
import com.app.utils.DateUtils

private val CATEGORY_FILTER_GROUPS = listOf(
    "All",
    "Food & Daily",
    "Mobility",
    "Lifestyle",
    "Home & Bills",
    "Health & Growth",
    "Wealth"
)

/**
 * Redesigned Liquid Glass Category Modal featuring:
 * - Living 3D glass-ceramic hero medallion with spring swap transitions
 * - Group filter strip & instant search over 38+ smart Indian & global categories
 * - Inline custom category creator with live 3D icon preview
 * - Merchant alias editing & Before → After classification transition pill
 * - Smart merchant learning rules card
 */
@Composable
fun CategoryEditDialog(
    transaction: Transaction,
    availableCategories: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (newCategory: String, newAlias: String?, applyToPast: Boolean, applyToFuture: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

    var selectedCategory by rememberSaveable { mutableStateOf(transaction.category) }
    var selectedGroup by rememberSaveable { mutableStateOf("All") }
    var applyToPast by rememberSaveable { mutableStateOf(true) }
    var applyToFuture by rememberSaveable { mutableStateOf(true) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showCustomInput by rememberSaveable { mutableStateOf(false) }
    var customCategoryName by rememberSaveable { mutableStateOf("") }
    var showAllCategories by rememberSaveable { mutableStateOf(false) }

    val merchantDisplay = transaction.merchant
        ?: transaction.upiId
        ?: transaction.description.removePrefix("SMS: ").ifBlank { "Transaction" }

    var merchantAliasInput by rememberSaveable {
        mutableStateOf(transaction.alias?.ifBlank { null } ?: merchantDisplay)
    }

    val dynamicCategoryList = remember(availableCategories, selectedCategory) {
        val userDerived = availableCategories
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("All", ignoreCase = true) }
        val merged = LinkedHashMap<String, String>()
        (userDerived + DEFAULT_ADVANCED_CATEGORIES).forEach { cat ->
            val key = cat.lowercase()
            if (!merged.containsKey(key)) merged[key] = cat
        }
        if (selectedCategory.isNotBlank()) {
            merged.putIfAbsent(selectedCategory.trim().lowercase(), selectedCategory.trim())
        }
        merged.values.toList()
    }

    val filteredCategories = remember(dynamicCategoryList, searchQuery, selectedGroup) {
        dynamicCategoryList.filter { name ->
            val matchesQuery = searchQuery.isBlank() || name.contains(searchQuery, ignoreCase = true)
            val matchesGroup = selectedGroup == "All" ||
                resolveCategorySpec(name).group.equals(selectedGroup, ignoreCase = true)
            matchesQuery && matchesGroup
        }
    }

    val shouldCapCategories = searchQuery.isBlank() && selectedGroup == "All" && !showAllCategories && filteredCategories.size > 12
    val displayedCategories = remember(filteredCategories, shouldCapCategories, selectedCategory) {
        if (!shouldCapCategories) filteredCategories
        else {
            val base = filteredCategories.take(12).toMutableList()
            if (selectedCategory.isNotBlank() && base.none { it.equals(selectedCategory, ignoreCase = true) }) {
                val matched = filteredCategories.find { it.equals(selectedCategory, ignoreCase = true) }
                if (matched != null) base[base.lastIndex] = matched
            }
            base
        }
    }

    val selectedSpec = remember(selectedCategory) { resolveCategorySpec(selectedCategory) }
    val hasChanged = selectedCategory.isNotBlank() &&
        !selectedCategory.equals(transaction.category, ignoreCase = true)
    val isIncome = transaction.type.equals("income", ignoreCase = true)
    val formattedAmount = "${if (isIncome) "+" else ""}₹${"%,.2f".format(transaction.amount)}"
    val formattedDate = DateUtils.formatDisplayTime(transaction.date, transaction.timestamp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val safeInsets = rememberDialogSafeInsets()
        BudgiAmbientCanvas(preset = AmbientPreset.Transactions) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = safeInsets.top)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // ── Fixed Header Chrome ──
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
                                text = "Edit Category",
                                style = BudgiType.TitleBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = selectedSpec.group.uppercase(),
                                style = BudgiType.Overline,
                                color = selectedSpec.primaryColor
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

                    // ── Scrollable Content Body ──
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .rubberBandScroll()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = BudgiSpace.SM),
                        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                    ) {
                        Spacer(modifier = Modifier.height(BudgiSpace.Micro))

                        // ── Hero Transaction & Classification Card ──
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = BudgiSpace.SM),
                                    verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                                    ) {
                                        Text(
                                            text = "MERCHANT LABEL",
                                            style = BudgiType.Overline,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .liquidGlass(
                                                tier = GlassTier.Recessed,
                                                shape = RoundedCornerShape(BudgiRadius.Small),
                                                shadowEnabled = false
                                            )
                                            .padding(horizontal = BudgiSpace.XS + BudgiSpace.Micro, vertical = BudgiSpace.XS),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BasicTextField(
                                            value = merchantAliasInput,
                                            onValueChange = { merchantAliasInput = it },
                                            textStyle = BudgiType.BodyStrong.copy(
                                                color = MaterialTheme.colorScheme.onBackground
                                            ),
                                            singleLine = true,
                                            cursorBrush = SolidColor(selectedSpec.primaryColor),
                                            modifier = Modifier.weight(1f),
                                            decorationBox = { inner ->
                                                if (merchantAliasInput.isBlank()) {
                                                    Text(
                                                        text = "Add merchant alias...",
                                                        style = BudgiType.Body,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                    )
                                                }
                                                inner()
                                            }
                                        )
                                        if (merchantAliasInput.isNotBlank()) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear alias",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { merchantAliasInput = "" }
                                            )
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isIncome) "INCOME" else "DEBIT",
                                        style = BudgiType.Overline,
                                        color = if (isIncome) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(BudgiSpace.Micro))
                                    Text(
                                        text = formattedAmount,
                                        style = BudgiType.TitleNumeric,
                                        color = if (isIncome) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            HorizontalDivider(color = LocalGlassColors.current.divider)

                            // Live Before → After transition bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = formattedDate,
                                        style = BudgiType.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro),
                                    modifier = Modifier
                                        .liquidGlass(
                                            tier = GlassTier.Recessed,
                                            shape = RoundedCornerShape(BudgiRadius.Pill),
                                            accentTint = if (hasChanged) selectedSpec.primaryColor else null,
                                            shadowEnabled = false
                                        )
                                        .padding(horizontal = BudgiSpace.XS, vertical = BudgiSpace.Micro)
                                ) {
                                    CategoryBadge3D(
                                        category = transaction.category,
                                        size = 20.dp,
                                        iconSize = 11.dp,
                                        shape = CircleShape,
                                        showShadow = false
                                    )
                                    if (hasChanged) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        CategoryBadge3D(
                                            category = selectedCategory,
                                            size = 20.dp,
                                            iconSize = 11.dp,
                                            shape = CircleShape,
                                            animateChanges = true,
                                            showShadow = false
                                        )
                                    }
                                    Text(
                                        text = selectedCategory,
                                        style = BudgiType.CaptionStrong,
                                        color = if (hasChanged) selectedSpec.primaryColor else MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 120.dp)
                                    )
                                }
                            }
                        }

                        // ── Search & Custom Trigger ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BudgiSpace.XXL)
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        shadowEnabled = false
                                    )
                                    .padding(horizontal = BudgiSpace.SM),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search categories",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    textStyle = BudgiType.Body.copy(
                                        color = MaterialTheme.colorScheme.onBackground
                                    ),
                                    singleLine = true,
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Search ${dynamicCategoryList.size} categories...",
                                                style = BudgiType.Body,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                            )
                                        }
                                        inner()
                                    }
                                )
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { searchQuery = "" }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(BudgiSpace.XXL)
                                    .liquidGlass(
                                        tier = if (showCustomInput) GlassTier.Elevated else GlassTier.Base,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        accentTint = if (showCustomInput) MaterialTheme.colorScheme.primary else null,
                                        shadowEnabled = false
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showCustomInput = !showCustomInput
                                    }
                                    .padding(horizontal = BudgiSpace.SM),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                            ) {
                                Icon(
                                    imageVector = if (showCustomInput) Icons.Default.Close else Icons.Default.Add,
                                    contentDescription = "Custom category",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Custom",
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        // ── Expandable Custom Category Creator with Live 3D Icon Preview ──
                        AnimatedVisibility(
                            visible = showCustomInput,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                        ) {
                            val previewName = customCategoryName.trim().ifBlank { "Custom" }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Elevated,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        accentTint = resolveCategorySpec(previewName).primaryColor,
                                        shadowEnabled = false
                                    )
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                CategoryBadge3D(
                                    category = previewName,
                                    size = 36.dp,
                                    iconSize = 18.dp,
                                    animateChanges = true,
                                    showShadow = false
                                )
                                BasicTextField(
                                    value = customCategoryName,
                                    onValueChange = { customCategoryName = it },
                                    textStyle = BudgiType.BodyStrong.copy(
                                        color = MaterialTheme.colorScheme.onBackground
                                    ),
                                    singleLine = true,
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        if (customCategoryName.isBlank()) {
                                            Text(
                                                text = "e.g. Organic Store, Cycling...",
                                                style = BudgiType.Body,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                            )
                                        }
                                        inner()
                                    }
                                )
                                Button(
                                    onClick = {
                                        val formatted = customCategoryName.trim()
                                            .replaceFirstChar { it.uppercase() }
                                        if (formatted.isNotBlank()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedCategory = formatted
                                            selectedGroup = "All"
                                            showCustomInput = false
                                            customCategoryName = ""
                                        }
                                    },
                                    enabled = customCategoryName.isNotBlank(),
                                    shape = RoundedCornerShape(BudgiRadius.Pill),
                                    contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = 0.dp),
                                    modifier = Modifier.height(BudgiSpace.LG),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary,
                                        contentColor = if (isDark) DarkColors.BgBase else Color.White
                                    )
                                ) {
                                    Text("Use", style = BudgiType.CaptionStrong)
                                }
                            }
                        }

                        // ── Quick-Use Pill when Search Has No Exact Match ──
                        if (searchQuery.isNotBlank() &&
                            dynamicCategoryList.none { it.equals(searchQuery.trim(), ignoreCase = true) }
                        ) {
                            val candidate = searchQuery.trim().replaceFirstChar { it.titlecase() }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Elevated,
                                        shape = RoundedCornerShape(BudgiRadius.Medium),
                                        accentTint = resolveCategorySpec(candidate).primaryColor,
                                        shadowEnabled = false
                                    )
                                    .clickable {
                                        selectedCategory = candidate
                                        searchQuery = ""
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                            ) {
                                CategoryBadge3D(
                                    category = candidate,
                                    size = 32.dp,
                                    iconSize = 16.dp,
                                    showShadow = false
                                )
                                Text(
                                    text = "Create \"$candidate\"",
                                    style = BudgiType.BodyStrong,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // ── Group Filter Rail ──
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(CATEGORY_FILTER_GROUPS) { group ->
                                val isGroupSelected = selectedGroup == group
                                val chipBg by animateColorAsState(
                                    targetValue = if (isGroupSelected) {
                                        if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
                                    } else Color.Transparent,
                                    animationSpec = tween(160),
                                    label = "cat_group_chip"
                                )
                                Box(
                                    modifier = Modifier
                                        .then(
                                            if (isGroupSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                                                    .background(chipBg)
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
                                            selectedGroup = group
                                        }
                                        .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS)
                                ) {
                                    Text(
                                        text = group,
                                        style = BudgiType.CaptionStrong,
                                        color = if (isGroupSelected) {
                                            if (isDark) DarkColors.BgBase else Color.White
                                        } else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // ── Category Section Label ──
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = BudgiSpace.Micro),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CATEGORIES",
                                style = BudgiType.Overline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (shouldCapCategories) "12 of ${filteredCategories.size}" else "${filteredCategories.size} shown",
                                style = BudgiType.CaptionNumeric,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // ── 3-Column Living 3D Icon Grid ──
                        val rows = displayedCategories.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                                ) {
                                    rowItems.forEach { catName ->
                                        val isSelected = selectedCategory.equals(catName, ignoreCase = true)
                                        val spec = remember(catName) { resolveCategorySpec(catName) }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(104.dp)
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
                                                .padding(BudgiSpace.XS)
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
                                                modifier = Modifier.fillMaxSize(),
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
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        if (searchQuery.isBlank() && selectedGroup == "All" && filteredCategories.size > 12) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlass(
                                        tier = GlassTier.Recessed,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        shadowEnabled = false
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showAllCategories = !showAllCategories
                                    }
                                    .padding(vertical = BudgiSpace.XS + 2.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (showAllCategories) "Show Fewer Categories" else "Show More (${filteredCategories.size - 12} more)",
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (showAllCategories) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(BudgiSpace.XS))

                        // ── Smart Merchant Rules Card ──
                        Text(
                            text = "SMART LEARNING RULES",
                            style = BudgiType.Overline,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = BudgiSpace.Micro)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    tier = GlassTier.Base,
                                    shape = RoundedCornerShape(BudgiRadius.Large)
                                )
                                .padding(BudgiSpace.SM),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
                        ) {
                            SmartRuleRow(
                                icon = Icons.Default.History,
                                accentColor = AmbientPalette.CyanBright,
                                title = "Update past transactions",
                                subtitle = "Re-categorize earlier $merchantDisplay entries",
                                checked = applyToPast,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    applyToPast = it
                                }
                            )

                            HorizontalDivider(color = LocalGlassColors.current.divider)

                            SmartRuleRow(
                                icon = Icons.Default.AutoAwesome,
                                accentColor = AmbientPalette.EmeraldGrowth,
                                title = "Auto-categorize future",
                                subtitle = "Remember for incoming alerts from this merchant",
                                checked = applyToFuture,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    applyToFuture = it
                                }
                            )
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
                        val canSubmit = selectedCategory.isNotBlank()
                        BudgiPrimaryPillButton(
                            text = if (hasChanged) "Apply to $selectedCategory" else "Save Category Rule",
                            enabled = canSubmit,
                            onClick = {
                                onConfirm(
                                    selectedCategory,
                                    merchantAliasInput.trim().ifBlank { null },
                                    applyToPast,
                                    applyToFuture
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (canSubmit) {
                                        if (isDark) DarkColors.BgBase else Color.White
                                    } else {
                                        if (isDark) Color.White.copy(alpha = 0.40f) else LightColors.TextPrimary.copy(alpha = 0.40f)
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartRuleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = BudgiSpace.SM),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
        ) {
            Box(
                modifier = Modifier
                    .size(BudgiSpace.XL)
                    .liquidGlass(
                        tier = GlassTier.Recessed,
                        shape = RoundedCornerShape(BudgiRadius.Small),
                        accentTint = accentColor,
                        shadowEnabled = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = BudgiType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (isDark) DarkColors.BgBase else Color.White,
                checkedTrackColor = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
