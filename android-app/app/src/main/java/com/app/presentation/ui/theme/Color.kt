package com.app.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════
// BUDGI DESIGN SYSTEM — Layered Liquid Glass Palette
// Calm obsidian dark & cool pearl light canvases with
// Sky Cyan primary, Emerald income, Coral expense,
// Amber warning — calibrated for optical frosted glass.
// ═══════════════════════════════════════════════════

// ── Dark Theme Colors (Primary — Smoked Obsidian Glass) ────────

object DarkColors {
    val BgBase = Color(0xFF08090C)           // True deep obsidian pitch dark canvas
    val BgSurface = Color(0xFF0E1015)        // Subdued surface elevation
    val BgElevated = Color(0xFF131720)       // Base smoked slate-obsidian surface
    val BgOverlay = Color(0xFF181D28)        // Overlay / dialogs / chrome base
    val BgCard = Color(0xFF141822)           // Card interior fallback
    val DialogBg = Color(0xFF161B26)         // Dialog background fallback

    // Surface container hierarchy (Material3 elevation levels)
    val SurfaceContainer = Color(0xFF0E1015)
    val SurfaceContainerHigh = Color(0xFF161B26)     // Dialogs, sheets
    val SurfaceContainerHighest = Color(0xFF1F2634)  // Active pills, selected states

    val Accent = Color(0xFF38BDF8)           // BudGi Sky/Cyan primary
    val AccentBright = Color(0xFF7DD3FC)     // Light sky
    val AccentDim = Color(0x2E38BDF8)        // Sky (18% opacity)

    val Saffron = Color(0xFF38BDF8)          // Cyan/Sky alias
    val SaffronDim = Color(0x2E38BDF8)

    val Secondary = Color(0xFF60BCD4)        // Teal / Cyan secondary
    val SecondaryDim = Color(0x2E60BCD4)

    val Green = Color(0xFF1DBF81)            // Income / positive
    val GreenDim = Color(0x221DBF81)
    val Red = Color(0xFFFF453A)              // Expense / error
    val RedDim = Color(0x22FF453A)
    val Amber = Color(0xFFFF9F0A)            // Warning / spike
    val AmberDim = Color(0x22FF9F0A)
    val Blue = Color(0xFF38BDF8)             // Info
    val BlueDim = Color(0x2238BDF8)

    val TextPrimary = Color(0xFFF5F7FA)      // Crisp near-white
    val TextSecondary = Color(0xFFA0A9B8)    // Balanced neutral-cool gray (high legibility on glass)
    val TextMuted = Color(0xFF6F7A8C)        // Muted secondary label (WCAG readable)

    val Border = Color(0x1EFFFFFF)           // Subtle translucent specular hairline
    val BorderStrong = Color(0x33FFFFFF)     // Elevated specular rim
    val BorderAccent = Color(0x3D38BDF8)     // Sky accent rim

    // Translucent liquid glass surface tokens
    val GlassBg = Color(0x8F1A202D)
    val GlassBgStrong = Color(0xD6161B26)
    val GlassBorder = Color(0x24FFFFFF)
    val GlassBorderStrong = Color(0x3DFFFFFF)
    val GlassCard = Color(0x8F1A202D)
}

// ── Light Theme Colors (Cool Pearl — Frosted Mineral Glass) ────

object LightColors {
    val BgBase = Color(0xFFECEFF5)           // Cool pearl canvas — lets white frosted glass pop cleanly
    val BgSurface = Color(0xFFFFFFFF)        // Pure White
    val BgElevated = Color(0xFFFFFFFF)       // Pure White
    val BgOverlay = Color(0xFFE4E9F2)        // Recessed neutral cool surface
    val BgCard = Color(0xFFFFFFFF)           // Card interior fallback
    val DialogBg = Color(0xFFFFFFFF)         // Dialog background fallback

    // Surface container hierarchy
    val SurfaceContainer = Color(0xFFE2E7F0)
    val SurfaceContainerHigh = Color(0xFFF7F9FC)
    val SurfaceContainerHighest = Color(0xFFFFFFFF)

    val Accent = Color(0xFF0284C7)           // BudGi Deep Sky/Cyan
    val AccentBright = Color(0xFF38BDF8)     // Light sky
    val AccentDim = Color(0x1A0284C7)        // Sky (10%)

    val Saffron = Color(0xFF0284C7)
    val Green = Color(0xFF159B69)            // Slightly deeper emerald for light-surface contrast
    val Red = Color(0xFFD93025)              // Crisp accessible red
    val Amber = Color(0xFFC26D00)            // Readable amber on light glass
    val Blue = Color(0xFF0284C7)

    val TextPrimary = Color(0xFF0F172A)      // Deep slate ink
    val TextSecondary = Color(0xFF475569)    // Neutral slate (high legibility on frosted white)
    val TextMuted = Color(0xFF64748B)        // Accessible muted slate

    val Border = Color(0x170F172A)           // Whisper-soft slate hairline
    val BorderStrong = Color(0x260F172A)     // Stronger edge definition
    val GlassBg = Color(0xBDFFFFFF)          // Translucent frosted white

    val GlassSurface = Color(0xCCF4F7FB)
    val GlassSurfaceStrong = Color(0xE0FFFFFF)
    val GlassBorder = Color(0xEBFFFFFF)      // Bright white top-catching edge
    val GlassBorderStrong = Color(0x240F172A)
}

// ── Layered Optical Glass Token Spec ─────────────────────────────────

@Immutable
data class GlassTierSpec(
    val fillTop: Color,
    val fillBottom: Color,
    val borderTopLeft: Color,
    val borderBottomRight: Color,
    val innerSheen: Color,
    val shadowColor: Color,
    val shadowElevationDp: Float,
    val grainAlpha: Float
)

@Immutable
data class BudgiGlassPalette(
    val isDark: Boolean,
    val recessed: GlassTierSpec,
    val base: GlassTierSpec,
    val elevated: GlassTierSpec,
    val chrome: GlassTierSpec,
    val divider: Color,
    val cardHeroTop: Color,
    val cardHeroBottom: Color
)

val DarkGlassPalette = BudgiGlassPalette(
    isDark = true,
    recessed = GlassTierSpec(
        fillTop = Color(0xA60A0D13),         // ~65% obsidian inset
        fillBottom = Color(0x800F131B),      // ~50%
        borderTopLeft = Color(0x14FFFFFF),   // 8% subtle inset lip
        borderBottomRight = Color(0x5C000000), // 36% recessed shadow edge
        innerSheen = Color.Transparent,
        shadowColor = Color.Transparent,
        shadowElevationDp = 0f,
        grainAlpha = 0.015f
    ),
    base = GlassTierSpec(
        fillTop = Color(0x941C2331),         // ~58% smoked glass
        fillBottom = Color(0x7510141E),      // ~46%
        borderTopLeft = Color(0x36FFFFFF),   // 21% crisp Fresnel top-left rim
        borderBottomRight = Color(0x12FFFFFF), // 7% receding bottom-right edge
        innerSheen = Color(0x12FFFFFF),      // Subtle upper caustic sheen
        shadowColor = Color(0x5C000000),     // Soft grounded contact shadow
        shadowElevationDp = 7f,
        grainAlpha = 0.024f
    ),
    elevated = GlassTierSpec(
        fillTop = Color(0xB3242D3F),         // ~70% luminous smoked crystal
        fillBottom = Color(0x94141A25),      // ~58%
        borderTopLeft = Color(0x52FFFFFF),   // 32% sharp specular glass lip
        borderBottomRight = Color(0x1AFFFFFF), // 10% bottom caustic return
        innerSheen = Color(0x1CFFFFFF),      // Clean upper-lip catchlight
        shadowColor = Color(0x80000000),
        shadowElevationDp = 14f,
        grainAlpha = 0.028f
    ),
    chrome = GlassTierSpec(
        fillTop = Color(0xEB151B27),         // ~92% dense frosted dock/drawer/modal (prevents bleed clutter)
        fillBottom = Color(0xE30C1018),      // ~89%
        borderTopLeft = Color(0x61FFFFFF),   // 38% crisp optical lip
        borderBottomRight = Color(0x21FFFFFF), // 13% grounded rim
        innerSheen = Color(0x21FFFFFF),
        shadowColor = Color(0xB3000000),
        shadowElevationDp = 24f,
        grainAlpha = 0.032f
    ),
    divider = Color(0x17FFFFFF),
    cardHeroTop = Color(0xEB1B2436),
    cardHeroBottom = Color(0xEB0E121C)
)

val LightGlassPalette = BudgiGlassPalette(
    isDark = false,
    recessed = GlassTierSpec(
        fillTop = Color(0x8CDCE4EF),         // ~55% cool frosted groove
        fillBottom = Color(0x6EE6ECF5),      // ~43%
        borderTopLeft = Color(0x1A0F172A),   // 10% crisp recessed inset
        borderBottomRight = Color(0xA6FFFFFF), // 65% lower white lip
        innerSheen = Color.Transparent,
        shadowColor = Color.Transparent,
        shadowElevationDp = 0f,
        grainAlpha = 0.012f
    ),
    base = GlassTierSpec(
        fillTop = Color(0xC7FFFFFF),         // ~78% frosted mineral white
        fillBottom = Color(0x9CFFFFFF),      // ~61%
        borderTopLeft = Color(0xF7FFFFFF),   // 97% bright crystal top edge
        borderBottomRight = Color(0x220F172A), // 13% grounded cool-slate edge
        innerSheen = Color(0x66FFFFFF),
        shadowColor = Color(0x1A0F172A),     // Soft slate ambient shadow
        shadowElevationDp = 6f,
        grainAlpha = 0.018f
    ),
    elevated = GlassTierSpec(
        fillTop = Color(0xE3FFFFFF),         // ~89% crisp elevated glass
        fillBottom = Color(0xC4F7FAFE),      // ~77%
        borderTopLeft = Color(0xFFFFFFFF),   // 100% pure crystal edge
        borderBottomRight = Color(0x290F172A), // 16% crisp thickness edge
        innerSheen = Color(0x80FFFFFF),
        shadowColor = Color(0x210F172A),
        shadowElevationDp = 10f,
        grainAlpha = 0.020f
    ),
    chrome = GlassTierSpec(
        fillTop = Color(0xF5FFFFFF),         // ~96% dense frosted mineral chrome
        fillBottom = Color(0xEBF2F6FC),      // ~92%
        borderTopLeft = Color(0xFFFFFFFF),   // 100% pure rim
        borderBottomRight = Color(0x300F172A), // 19% grounded edge
        innerSheen = Color(0x99FFFFFF),
        shadowColor = Color(0x300F172A),
        shadowElevationDp = 20f,
        grainAlpha = 0.022f
    ),
    divider = Color(0x140F172A),
    cardHeroTop = Color(0xF51B2436),         // Rich physical smoked-slate bank card (light mode contrast anchor)
    cardHeroBottom = Color(0xF7111827)
)

val LocalGlassColors = staticCompositionLocalOf { DarkGlassPalette }

// ── Ambient Lighting Palette ─────────────────────────────────────────

object AmbientPalette {
    val CyanKey = Color(0xFF0284C7)          // Primary BudGi sky key light
    val CyanBright = Color(0xFF38BDF8)       // Crisp analytical highlight
    val CyanTeal = Color(0xFF06B6D4)         // Copilot focus tint
    val AmberCounter = Color(0xFFEA580C)     // Signature warm counter-light
    val AmberWarn = Color(0xFFD97706)        // Budget caution tint
    val EmeraldGrowth = Color(0xFF1DBF81)    // Goals / healthy budget tint
    val TealDepth = Color(0xFF0D9488)        // Secondary analytics depth
    val CoralAlert = Color(0xFFDC2626)       // Budget overrun tint
    val SlateQuiet = Color(0xFF475569)       // Low-distraction ledger anchor
}

// ── Gradient Helpers ─────────────────────────────────────────────────

val AccentGradient = listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF60BCD4))
val AccentGradientLight = listOf(Color(0xFFF0F2F7), Color(0xFFE8EAF0), Color(0xFFD8DBE5))
val SaffronGradient = listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF7DD3FC))
val GreenGradient = listOf(Color(0xFF1DBF81), Color(0xFF2DD4A0), Color(0xFF0EA672))
val GlassGradient = listOf(Color(0x28FFFFFF), Color(0x12FFFFFF), Color(0x04FFFFFF))
val PurpleTealGradient = listOf(Color(0xFF0284C7), Color(0xFF60BCD4))

// ── BudGi Core Semantic Tokens ─────────────────────────────────────────
val BudgiWhite = DarkColors.TextPrimary
val BudgiBlack = DarkColors.BgBase
val BudgiSecondaryText = DarkColors.TextSecondary
val BudgiDivider = DarkColors.Border
val BudgiCard = DarkColors.GlassBg

// Legacy compatibility aliases
val UberWhite = BudgiWhite
val UberBlack = BudgiBlack
val UberSecondaryText = BudgiSecondaryText
val UberDivider = BudgiDivider
val UberCard = BudgiCard
@Deprecated("Use MaterialTheme.colorScheme.tertiary", ReplaceWith("MaterialTheme.colorScheme.tertiary"))
val SuccessGreen = DarkColors.Green
@Deprecated("Use MaterialTheme.colorScheme.error", ReplaceWith("MaterialTheme.colorScheme.error"))
val ErrorRed = DarkColors.Red
@Deprecated("Use MaterialTheme.colorScheme.errorContainer or similar", ReplaceWith("MaterialTheme.colorScheme.error"))
val WarningAmber = DarkColors.Amber
val Neutral600 = DarkColors.TextMuted

// ── Category Colors (BudGi Signature Calm Palette) ───────────────────

object CategoryColors {
    val Food = Color(0xFFE07A5F)         // Calm Terracotta
    val Groceries = Color(0xFF38A169)    // Calm Sage Green
    val Transport = Color(0xFF4A90E2)    // Slate Sky Blue
    val Flight = Color(0xFF3A9AB7)       // Tranquil Cyan
    val Shopping = Color(0xFF0284C7)     // BudGi Calm Sky
    val Bills = Color(0xFF5C768D)        // Subtle Steel Slate
    val Housing = Color(0xFFD97706)      // Warm Ochre Amber
    val Entertainment = Color(0xFFD95D74)// Soft Dusty Rose
    val Gaming = Color(0xFF0D9488)       // Tranquil Deep Teal
    val Health = Color(0xFF2A9D8F)       // Calming Seafoam Teal
    val Fitness = Color(0xFF38A169)      // Fresh Sage
    val Education = Color(0xFF2563EB)    // Crisp Slate Cobalt
    val Investments = Color(0xFF2E7D5E)  // Forest Green
    val Salary = Color(0xFF34A853)       // BudGi Emerald Mint
    val Transfer = Color(0xFF5A78A5)     // Slate Blue
    val PersonalCare = Color(0xFFD95D74) // Dusty Rose
    val Vegetables = Color(0xFF48BB78)   // Fresh Garden Green (Mandi / Sabzi)
    val Dairy = Color(0xFF2B9E9B)        // Fresh Milk / Dairy Teal
    val DomesticStaff = Color(0xFF8B6CB0)// Muted Slate Violet (Maid / Cook / Staff)
    val Devotion = Color(0xFFD97736)     // Warm Saffron Ochre (Pooja / Temple)
    val Pets = Color(0xFFD97706)         // Warm Ochre
    val Subscriptions = Color(0xFF475569)// Refined Neutral Slate
    val Others = Color(0xFF7E8B9B)       // Soft Pewter
}
