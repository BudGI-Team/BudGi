package com.app.presentation.ui.theme

import androidx.compose.ui.unit.dp

/**
 * BudGi Strict 8-Point Grid Spacing System.
 *
 * All layout gutters, card paddings, gaps, headers, and touch targets align
 * to multiples of 8.dp. [BudgiSpace.Micro] (4.dp) is the single half-grid
 * exception strictly reserved for optical spacing inside tight inline pills,
 * progress tracks, and icon-to-label pairs.
 */
object BudgiSpace {
    val None = 0.dp
    val Micro = 4.dp          // Half-grid optical exception only
    val XS = 8.dp             // 1u — list item gaps, compact inline spacing
    val SM = 16.dp            // 2u — standard screen gutter & card padding
    val MD = 24.dp            // 3u — section gap, hero/modal padding
    val LG = 32.dp            // 4u — expanded screen gutter, major breaks
    val XL = 40.dp            // 5u — compact icon container visual size
    val XXL = 48.dp           // 6u — minimum touch target, primary avatar
    val Bar = 56.dp           // 7u — primary pill CTA & text field height
    val Header = 64.dp        // 8u — top app bar & floating dock height
    val DockClearance = 112.dp // 14u — 64dp dock + 16dp margin + 32dp breathing room
}

/**
 * Legacy-compatible aliases mapped directly onto the strict 8-point grid.
 */
object Dimens {
    val space1 = BudgiSpace.Micro        // 4.dp  (micro exception)
    val space2 = BudgiSpace.XS           // 8.dp
    val space3 = 12.dp                   // Retained only for legacy callers; prefer SM/XS
    val space4 = BudgiSpace.SM           // 16.dp
    val space5 = BudgiSpace.MD           // 24.dp (snapped from 20dp -> 8pt grid)
    val space6 = BudgiSpace.MD           // 24.dp
    val space8 = BudgiSpace.LG           // 32.dp
    val space10 = BudgiSpace.XL          // 40.dp
    val space12 = BudgiSpace.XXL         // 48.dp
    val space16 = BudgiSpace.Header      // 64.dp
    val space20 = 80.dp                  // 10u

    // Semantic aliases (strict 8pt)
    val paddingSmall = BudgiSpace.XS        // 8.dp
    val paddingMedium = BudgiSpace.SM       // 16.dp
    val paddingLarge = BudgiSpace.MD        // 24.dp
    val paddingExtraLarge = BudgiSpace.LG   // 32.dp

    val spacingSmall = BudgiSpace.Micro     // 4.dp
    val spacingMedium = BudgiSpace.XS       // 8.dp
    val spacingLarge = BudgiSpace.SM        // 16.dp
    val spacingExtraLarge = BudgiSpace.MD   // 24.dp

    val cardCornerRadius = BudgiRadius.Medium  // 16.dp
    val heroCornerRadius = BudgiRadius.Large   // 24.dp
    val buttonCornerRadius = BudgiRadius.Pill

    val iconSizeSmall = 16.dp
    val iconSizeMedium = 24.dp
    val iconSizeLarge = 32.dp

    val topAppBarHeight = BudgiSpace.Header     // 64.dp
    val dockBarHeight = BudgiSpace.Header       // 64.dp
    val dockBottomMargin = BudgiSpace.SM        // 16.dp
    val bottomDockHeight = BudgiSpace.DockClearance // 112.dp
}
