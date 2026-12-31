package com.app.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.app.R

/**
 * BudGi Disciplined 4-Size Type Scale.
 *
 * Every piece of UI text sits strictly on 4 optical sizes:
 *   - Display : 32.sp / 40.sp — Hero balance & primary KPI figures
 *   - Title   : 20.sp / 28.sp — Screen headers, modal titles, card anchors
 *   - Body    : 15.sp / 22.sp — Rows, amounts, prose, inputs, primary buttons
 *   - Caption : 12.sp / 16.sp — Metadata, timestamps, chips, axis ticks, nav labels
 *
 * Hierarchy is driven by weight, tracking, opacity, and tabular numerals ("tnum")
 * rather than arbitrary font-size scatter. [BillabongFont] is strictly reserved
 * for the BudGi graphic wordmark logo.
 */

// Billabong font strictly for Brand wordmarks & logo lockups
val BillabongFont = FontFamily(
    Font(R.font.billabong, FontWeight.Normal),
    Font(R.font.billabong, FontWeight.Medium),
    Font(R.font.billabong, FontWeight.SemiBold),
    Font(R.font.billabong, FontWeight.Bold),
    Font(R.font.billabong, FontWeight.ExtraBold)
)

private val SansFont = FontFamily.Default

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

object BudgiType {
    val Display = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    )
    val DisplayNumeric = Display.copy(fontFeatureSettings = "tnum")

    val Title = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    )
    val TitleBold = Title.copy(fontWeight = FontWeight.Bold)
    val TitleNumeric = TitleBold.copy(fontFeatureSettings = "tnum")

    val Body = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    )
    val BodyMedium = Body.copy(fontWeight = FontWeight.Medium)
    val BodyStrong = Body.copy(fontWeight = FontWeight.SemiBold)
    val BodyNumeric = BodyStrong.copy(fontFeatureSettings = "tnum")

    val Caption = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    )
    val CaptionStrong = Caption.copy(fontWeight = FontWeight.SemiBold)
    val CaptionNumeric = CaptionStrong.copy(fontFeatureSettings = "tnum")
    val Overline = CaptionStrong.copy(letterSpacing = 0.8.sp)
}

/**
 * All 15 Material 3 Typography slots mapped cleanly onto {32, 20, 15, 12}sp.
 */
val BudgiTypography = Typography(
    // Tier 1: Display (32.sp / 40.sp)
    displayLarge = BudgiType.DisplayNumeric,
    displayMedium = BudgiType.Display,
    displaySmall = BudgiType.Display.copy(fontWeight = FontWeight.SemiBold),

    // Tier 2: Title (20.sp / 28.sp)
    headlineLarge = BudgiType.TitleBold,
    headlineMedium = BudgiType.Title,
    headlineSmall = BudgiType.Title,
    titleLarge = BudgiType.TitleBold,

    // Tier 3: Body (15.sp / 22.sp)
    titleMedium = BudgiType.BodyStrong,
    titleSmall = BudgiType.BodyMedium,
    bodyLarge = BudgiType.Body,
    bodyMedium = BudgiType.Body,
    labelLarge = BudgiType.BodyStrong,

    // Tier 4: Caption (12.sp / 16.sp)
    bodySmall = BudgiType.Caption.copy(fontWeight = FontWeight.Normal),
    labelMedium = BudgiType.CaptionStrong,
    labelSmall = BudgiType.Caption,
)
