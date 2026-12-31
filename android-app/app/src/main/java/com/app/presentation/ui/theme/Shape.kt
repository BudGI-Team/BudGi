package com.app.presentation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * BudGi Shapes — Concentric 8-Point Radius System.
 *
 * Nested surfaces obey: outerRadius = innerRadius + padding.
 * Example: a 24.dp Hero container with 8.dp padding houses a 16.dp inner plate.
 */
object BudgiRadius {
    val Small = 8.dp       // Badges, tooltips, inner metric chips, progress bars
    val Medium = 16.dp     // Standard cards, inputs, inner glass plates, list rows
    val Large = 24.dp      // Hero cards, dialogs, drawers, bottom sheets
    val ExtraLarge = 24.dp // Alias aligned to 8pt concentric scale
    val Dock = 32.dp       // Floating bottom dock (exact half of 64.dp height)
    val Pill = 9999.dp     // Primary pill CTAs, chips, segmented controls, avatars
}

val BudgiShapes = Shapes(
    extraSmall = RoundedCornerShape(BudgiRadius.Small),   // 8.dp
    small = RoundedCornerShape(BudgiRadius.Medium),       // 16.dp
    medium = RoundedCornerShape(BudgiRadius.Medium),      // 16.dp
    large = RoundedCornerShape(BudgiRadius.Large),        // 24.dp
    extraLarge = RoundedCornerShape(BudgiRadius.Large),   // 24.dp
)
