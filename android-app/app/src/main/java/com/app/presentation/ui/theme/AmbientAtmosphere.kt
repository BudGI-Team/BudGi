package com.app.presentation.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import kotlin.random.Random

/**
 * BudGi Unified Context-Aware Ambient Lighting Engine.
 *
 * Extends BudGi's signature dual-temperature lighting (Sky Cyan key + Warm Amber counter)
 * across the entire app from a single root layer, shifting subtly with destination context
 * (and live budget utilization on the Budgets screen).
 *
 * Calibration rules:
 *  - Dark mode peaks strictly at 0.08–0.18f so glass refracts depth while text stays > 7:1 WCAG AA.
 *  - Light mode peaks at 0.03–0.07f so pearl canvas feels daylight-lit without muddy tinting.
 *  - Multi-stop cubic falloff + micro-dither noise prevent OLED gradient banding.
 *  - Physically anchored (no distracting looping blob animations).
 */
enum class AmbientPreset {
    Auth,          // Splash, Login, SignUp, Onboarding, LockedScreen (signature bottom corners)
    Dashboard,     // Top-left cyan behind Hero card + quiet bottom-right amber
    Transactions,  // Neutral crisp steel-cyan focus for high-density ledger lists
    Budget,        // Semantic health-reactive key light (<70% emerald, 70-90% amber, >90% coral)
    Goals,         // Emerald-teal top-right + cyan bottom-left framing concentric rings
    Reports,       // Sky cyan top-left + deep teal mid-right behind radial clock chart
    Copilot,       // Centered top cyan-teal calm focus halo
    Utility        // Low-distraction profile / settings / spaces ambient anchor
}

data class AmbientLightState(
    val preset: AmbientPreset = AmbientPreset.Utility,
    val budgetUtilization: Float = 0f
)

val LocalAmbientState = staticCompositionLocalOf<MutableState<AmbientLightState>> {
    mutableStateOf(AmbientLightState())
}

fun ambientPresetForRoute(route: String?): AmbientPreset = when {
    route == null -> AmbientPreset.Utility
    route in listOf("splash", "login", "signup", "forgot_password", "onboarding") -> AmbientPreset.Auth
    route == "dashboard" -> AmbientPreset.Dashboard
    route == "transactions" -> AmbientPreset.Transactions
    route == "budget" -> AmbientPreset.Budget
    route == "goals" -> AmbientPreset.Goals
    route == "insights" -> AmbientPreset.Reports
    route == "ai_chat" -> AmbientPreset.Copilot
    else -> AmbientPreset.Utility
}

private data class LightRig(
    val keyColor: Color,
    val keyAlphaDark: Float,
    val keyAlphaLight: Float,
    val keyX: Float,
    val keyY: Float,
    val keyRadiusFactor: Float,
    val counterColor: Color,
    val counterAlphaDark: Float,
    val counterAlphaLight: Float,
    val counterX: Float,
    val counterY: Float,
    val counterRadiusFactor: Float
)

private fun resolveRig(preset: AmbientPreset, budgetUtilization: Float): LightRig = when (preset) {
    AmbientPreset.Auth -> LightRig(
        keyColor = AmbientPalette.CyanKey,
        keyAlphaDark = 0.19f,
        keyAlphaLight = 0.075f,
        keyX = 0.0f,
        keyY = 1.0f,
        keyRadiusFactor = 1.05f,
        counterColor = AmbientPalette.AmberCounter,
        counterAlphaDark = 0.15f,
        counterAlphaLight = 0.055f,
        counterX = 1.0f,
        counterY = 1.0f,
        counterRadiusFactor = 1.05f
    )
    AmbientPreset.Dashboard -> LightRig(
        keyColor = AmbientPalette.CyanKey,
        keyAlphaDark = 0.16f,
        keyAlphaLight = 0.065f,
        keyX = 0.12f,
        keyY = 0.08f,
        keyRadiusFactor = 1.15f,
        counterColor = AmbientPalette.AmberCounter,
        counterAlphaDark = 0.09f,
        counterAlphaLight = 0.038f,
        counterX = 0.96f,
        counterY = 0.88f,
        counterRadiusFactor = 1.05f
    )
    AmbientPreset.Transactions -> LightRig(
        keyColor = AmbientPalette.CyanBright,
        keyAlphaDark = 0.10f,
        keyAlphaLight = 0.048f,
        keyX = 0.88f,
        keyY = 0.06f,
        keyRadiusFactor = 1.05f,
        counterColor = AmbientPalette.SlateQuiet,
        counterAlphaDark = 0.11f,
        counterAlphaLight = 0.032f,
        counterX = 0.08f,
        counterY = 0.85f,
        counterRadiusFactor = 1.0f
    )
    AmbientPreset.Budget -> {
        val semanticColor = when {
            budgetUtilization >= 0.90f -> AmbientPalette.CoralAlert
            budgetUtilization >= 0.70f -> AmbientPalette.AmberWarn
            else -> AmbientPalette.EmeraldGrowth
        }
        LightRig(
            keyColor = semanticColor,
            keyAlphaDark = 0.13f,
            keyAlphaLight = 0.055f,
            keyX = 0.15f,
            keyY = 0.08f,
            keyRadiusFactor = 1.1f,
            counterColor = AmbientPalette.CyanKey,
            counterAlphaDark = 0.07f,
            counterAlphaLight = 0.030f,
            counterX = 0.92f,
            counterY = 0.88f,
            counterRadiusFactor = 0.95f
        )
    }
    AmbientPreset.Goals -> LightRig(
        keyColor = AmbientPalette.TealDepth,
        keyAlphaDark = 0.15f,
        keyAlphaLight = 0.055f,
        keyX = 0.85f,
        keyY = 0.10f,
        keyRadiusFactor = 1.10f,
        counterColor = AmbientPalette.CyanKey,
        counterAlphaDark = 0.10f,
        counterAlphaLight = 0.042f,
        counterX = 0.12f,
        counterY = 0.86f,
        counterRadiusFactor = 1.05f
    )
    AmbientPreset.Reports -> LightRig(
        keyColor = AmbientPalette.CyanKey,
        keyAlphaDark = 0.14f,
        keyAlphaLight = 0.055f,
        keyX = 0.14f,
        keyY = 0.12f,
        keyRadiusFactor = 1.15f,
        counterColor = AmbientPalette.TealDepth,
        counterAlphaDark = 0.10f,
        counterAlphaLight = 0.040f,
        counterX = 0.92f,
        counterY = 0.60f,
        counterRadiusFactor = 1.00f
    )
    AmbientPreset.Copilot -> LightRig(
        keyColor = AmbientPalette.CyanTeal,
        keyAlphaDark = 0.12f,
        keyAlphaLight = 0.048f,
        keyX = 0.50f,
        keyY = 0.04f,
        keyRadiusFactor = 1.10f,
        counterColor = AmbientPalette.CyanKey,
        counterAlphaDark = 0.06f,
        counterAlphaLight = 0.025f,
        counterX = 0.50f,
        counterY = 0.96f,
        counterRadiusFactor = 0.85f
    )
    AmbientPreset.Utility -> LightRig(
        keyColor = AmbientPalette.CyanKey,
        keyAlphaDark = 0.10f,
        keyAlphaLight = 0.042f,
        keyX = 0.10f,
        keyY = 0.06f,
        keyRadiusFactor = 1.05f,
        counterColor = AmbientPalette.AmberCounter,
        counterAlphaDark = 0.06f,
        counterAlphaLight = 0.025f,
        counterX = 0.92f,
        counterY = 0.92f,
        counterRadiusFactor = 0.95f
    )
}

private const val DITHER_SIZE = 128

private val cachedDitherBrush: ShaderBrush by lazy {
    val pixels = IntArray(DITHER_SIZE * DITHER_SIZE)
    val rng = Random(99_313)
    for (i in pixels.indices) {
        val v = rng.nextInt(100, 220)
        val a = rng.nextInt(0, 255)
        pixels[i] = (a shl 24) or (v shl 16) or (v shl 8) or v
    }
    val bmp = Bitmap.createBitmap(pixels, DITHER_SIZE, DITHER_SIZE, Bitmap.Config.ARGB_8888)
    ShaderBrush(BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT))
}

/**
 * Single root ambient canvas that renders behind all screens so translucent
 * frosted liquid glass cards genuinely absorb and shift across light pools.
 */
@Composable
fun BudgiAmbientCanvas(
    preset: AmbientPreset,
    modifier: Modifier = Modifier,
    budgetUtilization: Float = 0f,
    extraCenterGlowAlpha: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val baseBg = MaterialTheme.colorScheme.background
    val targetRig = resolveRig(preset, budgetUtilization)
    val transitionSpec = tween<Float>(durationMillis = 600, easing = BudGiAnimations.EaseInOutSine)
    val colorSpec = tween<Color>(durationMillis = 600, easing = BudGiAnimations.EaseInOutSine)

    val keyColor by animateColorAsState(targetRig.keyColor, colorSpec, label = "amb_key_c")
    val counterColor by animateColorAsState(targetRig.counterColor, colorSpec, label = "amb_cnt_c")
    val keyAlpha by animateFloatAsState(
        if (isDark) targetRig.keyAlphaDark else targetRig.keyAlphaLight,
        transitionSpec, label = "amb_key_a"
    )
    val counterAlpha by animateFloatAsState(
        if (isDark) targetRig.counterAlphaDark else targetRig.counterAlphaLight,
        transitionSpec, label = "amb_cnt_a"
    )
    val keyX by animateFloatAsState(targetRig.keyX, transitionSpec, label = "amb_key_x")
    val keyY by animateFloatAsState(targetRig.keyY, transitionSpec, label = "amb_key_y")
    val counterX by animateFloatAsState(targetRig.counterX, transitionSpec, label = "amb_cnt_x")
    val counterY by animateFloatAsState(targetRig.counterY, transitionSpec, label = "amb_cnt_y")
    val keyRadius by animateFloatAsState(targetRig.keyRadiusFactor, transitionSpec, label = "amb_key_r")
    val counterRadius by animateFloatAsState(targetRig.counterRadiusFactor, transitionSpec, label = "amb_cnt_r")

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(baseBg)
                .drawBehind {
                    val w = size.width
                    val h = size.height

                    // Primary Key Light — 4-stop cubic falloff prevents OLED banding
                    val kCenter = Offset(w * keyX, h * keyY)
                    val kR = w * keyRadius
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.00f to keyColor.copy(alpha = keyAlpha),
                                0.35f to keyColor.copy(alpha = keyAlpha * 0.45f),
                                0.68f to keyColor.copy(alpha = keyAlpha * 0.12f),
                                1.00f to Color.Transparent
                            ),
                            center = kCenter,
                            radius = kR
                        ),
                        radius = kR,
                        center = kCenter
                    )

                    // Secondary Counter Light — warm/cool chromatic balance
                    val cCenter = Offset(w * counterX, h * counterY)
                    val cR = w * counterRadius
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.00f to counterColor.copy(alpha = counterAlpha),
                                0.35f to counterColor.copy(alpha = counterAlpha * 0.45f),
                                0.68f to counterColor.copy(alpha = counterAlpha * 0.12f),
                                1.00f to Color.Transparent
                            ),
                            center = cCenter,
                            radius = cR
                        ),
                        radius = cR,
                        center = cCenter
                    )

                    // Optional subtle brand bloom (e.g. Splash screen emblem lighting)
                    if (extraCenterGlowAlpha > 0.001f) {
                        val bCenter = Offset(w * 0.5f, h * 0.46f)
                        val bR = w * 0.85f
                        val bAlpha = (if (isDark) 0.16f else 0.07f) * extraCenterGlowAlpha
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.00f to AmbientPalette.CyanBright.copy(alpha = bAlpha),
                                    0.40f to AmbientPalette.CyanKey.copy(alpha = bAlpha * 0.35f),
                                    1.00f to Color.Transparent
                                ),
                                center = bCenter,
                                radius = bR
                            ),
                            radius = bR,
                            center = bCenter
                        )
                    }

                    // Faint anti-banding OLED dither noise
                    drawRect(
                        brush = cachedDitherBrush,
                        alpha = if (isDark) 0.014f else 0.007f
                    )
                },
            content = content
        )
    }
}
