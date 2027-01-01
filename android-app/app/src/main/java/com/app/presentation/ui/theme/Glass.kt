package com.app.presentation.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.random.Random

/**
 * BudGi 4-Tier Optical Frosted Liquid Glass System.
 *
 * Designed for 60/120fps on Android 8–16 with zero external blur dependency:
 *  1. Grounded directional shadow (outside clip bounds)
 *  2. Translucent diagonal gradient fill letting the root ambient light bleed through
 *  3. Deterministic bead-blasted micro-grain frost texture + subtle static top catchlight
 *  4. Fresnel dual-rim hairline border (bright top-left, receding bottom-right)
 *  5. Crisp clipping to concentric 8-point shape radii
 */
enum class GlassTier {
    Recessed,
    Base,
    Elevated,
    Chrome
}

private const val GRAIN_SIZE = 96

private val cachedFrostGrainBrush: ShaderBrush by lazy {
    val pixels = IntArray(GRAIN_SIZE * GRAIN_SIZE)
    val rng = Random(42_071)
    for (i in pixels.indices) {
        val v = rng.nextInt(128, 255)
        // Neutral monochrome luminance speckles; opacity controlled when drawing
        val alpha = rng.nextInt(0, 255)
        pixels[i] = (alpha shl 24) or (v shl 16) or (v shl 8) or v
    }
    val bmp = Bitmap.createBitmap(pixels, GRAIN_SIZE, GRAIN_SIZE, Bitmap.Config.ARGB_8888)
    val shader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    ShaderBrush(shader)
}

/**
 * Applies a physically grounded frosted layered glass finish.
 *
 * @param tier Surface depth tier determining translucency, rim brightness, and shadow.
 * @param shape Exact clip/border/shadow shape.
 * @param accentTint Optional subtle semantic tint mixed gently (≤ 10%) into the glass fill & top rim.
 * @param shadowEnabled Set false for nested glass layers inside another elevated container.
 * @param borderWidth Optional hairline override; defaults to 0.75.dp (dark) / 0.85.dp (light).
 */
fun Modifier.liquidGlass(
    tier: GlassTier = GlassTier.Base,
    shape: Shape = RoundedCornerShape(BudgiRadius.Medium),
    accentTint: Color? = null,
    shadowEnabled: Boolean = true,
    borderWidth: Dp = Dp.Unspecified
): Modifier = composed {
    val palette = LocalGlassColors.current
    val spec = when (tier) {
        GlassTier.Recessed -> palette.recessed
        GlassTier.Base -> palette.base
        GlassTier.Elevated -> palette.elevated
        GlassTier.Chrome -> palette.chrome
    }

    val effectiveFillTop = if (accentTint != null) {
        lerp(spec.fillTop, accentTint.copy(alpha = spec.fillTop.alpha), if (palette.isDark) 0.14f else 0.08f)
    } else spec.fillTop

    val effectiveFillBottom = if (accentTint != null) {
        lerp(spec.fillBottom, accentTint.copy(alpha = spec.fillBottom.alpha), if (palette.isDark) 0.06f else 0.04f)
    } else spec.fillBottom

    val effectiveRimTL = if (accentTint != null) {
        lerp(spec.borderTopLeft, accentTint.copy(alpha = if (palette.isDark) 0.42f else 0.30f), 0.45f)
    } else spec.borderTopLeft

    val effectiveBorderWidth = when {
        borderWidth != Dp.Unspecified -> borderWidth
        tier == GlassTier.Chrome -> 1.1.dp
        tier == GlassTier.Elevated -> if (palette.isDark) 0.95.dp else 1.05.dp
        palette.isDark -> 0.85.dp
        else -> 0.95.dp
    }

    val shadowMod = if (shadowEnabled && spec.shadowElevationDp > 0f) {
        Modifier.shadow(
            elevation = spec.shadowElevationDp.dp,
            shape = shape,
            spotColor = spec.shadowColor,
            ambientColor = spec.shadowColor.copy(alpha = spec.shadowColor.alpha * 0.65f),
            clip = false
        )
    } else Modifier

    this
        .then(shadowMod)
        .clip(shape)
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val outlinePath = when (outline) {
                is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                is Outline.Generic -> outline.path
            }
            val fillBrush = Brush.linearGradient(
                colors = listOf(effectiveFillTop, effectiveFillBottom),
                start = Offset.Zero,
                end = Offset(size.width * 0.85f, size.height)
            )
            // Outer Fresnel optical edge (sharp luminous top-left, translucent mid, grounded return)
            val rimMid = lerp(effectiveRimTL, spec.borderBottomRight, 0.48f)
            val rimReturn = lerp(
                spec.borderBottomRight,
                if (palette.isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.72f),
                if (tier == GlassTier.Recessed) 0f else 0.35f
            )
            val rimBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to effectiveRimTL,
                    0.26f to lerp(effectiveRimTL, rimMid, 0.55f),
                    0.56f to rimMid,
                    0.82f to spec.borderBottomRight,
                    1.0f to rimReturn
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            // Inner recessed crystal bevel hairline (refracted top catchlight + delicate bottom caustic)
            val drawInnerBevel = tier != GlassTier.Recessed && size.width > 36f && size.height > 28f
            val innerBevelBrush = if (drawInnerBevel) {
                val innerTop = if (accentTint != null) {
                    lerp(
                        Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.78f),
                        accentTint.copy(alpha = if (palette.isDark) 0.26f else 0.22f),
                        0.28f
                    )
                } else {
                    Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.76f)
                }
                val innerBottomCaustic = if (accentTint != null) {
                    accentTint.copy(alpha = if (palette.isDark) 0.14f else 0.10f)
                } else {
                    Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.36f)
                }
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to innerTop,
                        0.22f to innerTop.copy(alpha = innerTop.alpha * 0.22f),
                        0.50f to Color.Transparent,
                        0.84f to innerBottomCaustic.copy(alpha = innerBottomCaustic.alpha * 0.45f),
                        1.0f to innerBottomCaustic
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.65f, size.height)
                )
            } else null

            // Static upper specular catchlight
            val sheenBrush = if (spec.innerSheen.alpha > 0f && tier != GlassTier.Recessed) {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to spec.innerSheen,
                        0.26f to spec.innerSheen.copy(alpha = spec.innerSheen.alpha * 0.30f),
                        0.58f to Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height
                )
            } else null

            // Subtle diagonal optical glass gleam for Elevated & Chrome panels
            val diagonalGleamBrush = if (tier == GlassTier.Elevated || tier == GlassTier.Chrome) {
                val gleamAlpha = if (palette.isDark) 0.055f else 0.24f
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = gleamAlpha),
                        0.18f to Color.White.copy(alpha = gleamAlpha * 0.35f),
                        0.38f to Color.Transparent,
                        1.0f to Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.9f, size.height * 0.7f)
                )
            } else null

            // Layer 4c: Delicate top-edge crystal liquid bead (authentic iOS layered glass refraction)
            val topBeadBrush = if (tier == GlassTier.Elevated || tier == GlassTier.Chrome || tier == GlassTier.Base) {
                val beadAlpha = when (tier) {
                    GlassTier.Chrome -> if (palette.isDark) 0.42f else 0.92f
                    GlassTier.Elevated -> if (palette.isDark) 0.36f else 0.88f
                    else -> if (palette.isDark) 0.22f else 0.72f
                }
                Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.16f to Color.White.copy(alpha = beadAlpha),
                        0.52f to Color.White.copy(alpha = beadAlpha * 0.45f),
                        0.88f to Color.Transparent,
                        1.0f to Color.Transparent
                    ),
                    startX = 0f,
                    endX = size.width
                )
            } else null

            val strokePx = effectiveBorderWidth.toPx()
            val innerStrokePx = (strokePx * 0.65f).coerceAtLeast(0.75f)
            val innerInset = strokePx * 1.18f

            onDrawBehind {
                // Layer 2: Translucent glass fill
                drawPath(path = outlinePath, brush = fillBrush)

                // Layer 3a: Static upper specular catchlight + diagonal optical gleam
                if (sheenBrush != null) {
                    drawPath(path = outlinePath, brush = sheenBrush)
                }
                if (diagonalGleamBrush != null) {
                    drawPath(path = outlinePath, brush = diagonalGleamBrush)
                }

                // Layer 3b: Etched micro-grain frost texture
                if (spec.grainAlpha > 0f) {
                    clipPath(outlinePath) {
                        drawRect(
                            brush = cachedFrostGrainBrush,
                            alpha = spec.grainAlpha
                        )
                    }
                }

                // Layer 4c: Top-edge liquid crystal bead reflection
                if (topBeadBrush != null && size.width > 48f) {
                    clipPath(outlinePath) {
                        drawLine(
                            brush = topBeadBrush,
                            start = Offset(0f, strokePx * 0.75f),
                            end = Offset(size.width, strokePx * 0.75f),
                            strokeWidth = strokePx * 1.1f
                        )
                    }
                }

                // Layer 4a: Outer Fresnel dual-rim border
                if (strokePx > 0f) {
                    val halfStroke = strokePx / 2f
                    when (outline) {
                        is Outline.Rounded -> {
                            val rr = outline.roundRect
                            drawRoundRect(
                                brush = rimBrush,
                                topLeft = Offset(rr.left + halfStroke, rr.top + halfStroke),
                                size = Size(
                                    (rr.width - strokePx).coerceAtLeast(0f),
                                    (rr.height - strokePx).coerceAtLeast(0f)
                                ),
                                cornerRadius = CornerRadius(
                                    (rr.topLeftCornerRadius.x - halfStroke).coerceAtLeast(0f),
                                    (rr.topLeftCornerRadius.y - halfStroke).coerceAtLeast(0f)
                                ),
                                style = Stroke(width = strokePx)
                            )
                            // Layer 4b: Recessed inner refractive bevel hairline
                            if (innerBevelBrush != null) {
                                val innerHalf = innerInset + (innerStrokePx / 2f)
                                val w = (rr.width - innerHalf * 2f).coerceAtLeast(0f)
                                val h = (rr.height - innerHalf * 2f).coerceAtLeast(0f)
                                if (w > 4f && h > 4f) {
                                    drawRoundRect(
                                        brush = innerBevelBrush,
                                        topLeft = Offset(rr.left + innerHalf, rr.top + innerHalf),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(
                                            (rr.topLeftCornerRadius.x - innerHalf).coerceAtLeast(0f),
                                            (rr.topLeftCornerRadius.y - innerHalf).coerceAtLeast(0f)
                                        ),
                                        style = Stroke(width = innerStrokePx)
                                    )
                                }
                            }
                        }
                        else -> {
                            drawPath(
                                path = outlinePath,
                                brush = rimBrush,
                                style = Stroke(width = strokePx)
                            )
                        }
                    }
                }
            }
        }
}

fun Modifier.liquidGlass(
    cornerRadius: Dp,
    tier: GlassTier = GlassTier.Base,
    accentTint: Color? = null,
    shadowEnabled: Boolean = true,
    borderWidth: Dp = Dp.Unspecified
): Modifier = liquidGlass(
    tier = tier,
    shape = RoundedCornerShape(cornerRadius),
    accentTint = accentTint,
    shadowEnabled = shadowEnabled,
    borderWidth = borderWidth
)

/**
 * Convenience composable for frosted glass containers with optional click handling.
 */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    tier: GlassTier = GlassTier.Base,
    shape: Shape = RoundedCornerShape(BudgiRadius.Medium),
    accentTint: Color? = null,
    shadowEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .liquidGlass(
                tier = tier,
                shape = shape,
                accentTint = accentTint,
                shadowEnabled = shadowEnabled
            )
            .then(clickMod),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Standardized 40.dp / 48.dp frosted circular icon button with crisp specular rim.
 */
@Composable
fun GlassCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tier: GlassTier = GlassTier.Base,
    accentTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .liquidGlass(
                tier = tier,
                shape = CircleShape,
                accentTint = accentTint,
                shadowEnabled = tier != GlassTier.Recessed
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Helper to generate a matching BorderStroke when passing borders to Material3 Surface / Card / Dialog.
 */
@Composable
fun glassBorderStroke(
    tier: GlassTier = GlassTier.Base,
    accentTint: Color? = null,
    width: Dp = Dp.Unspecified
): BorderStroke {
    val palette = LocalGlassColors.current
    val spec = when (tier) {
        GlassTier.Recessed -> palette.recessed
        GlassTier.Base -> palette.base
        GlassTier.Elevated -> palette.elevated
        GlassTier.Chrome -> palette.chrome
    }
    val effectiveWidth = if (width != Dp.Unspecified) width else if (palette.isDark) 0.8.dp else 0.9.dp
    val tl = if (accentTint != null) {
        lerp(spec.borderTopLeft, accentTint.copy(alpha = if (palette.isDark) 0.42f else 0.30f), 0.45f)
    } else spec.borderTopLeft

    return BorderStroke(
        width = effectiveWidth,
        brush = Brush.linearGradient(
            colors = listOf(tl, lerp(tl, spec.borderBottomRight, 0.55f), spec.borderBottomRight)
        )
    )
}

/**
 * Provides a frosted base container tint for Material3 Surfaces or AlertDialogs.
 */
@Composable
fun glassFillColor(tier: GlassTier = GlassTier.Base): Color {
    val palette = LocalGlassColors.current
    return when (tier) {
        GlassTier.Recessed -> palette.recessed.fillTop
        GlassTier.Base -> palette.base.fillTop
        GlassTier.Elevated -> palette.elevated.fillTop
        GlassTier.Chrome -> palette.chrome.fillTop
    }
}

/**
 * High-density optical modal surface color that prevents underlying cards/text from
 * cluttering through AlertDialogs and BottomSheets while preserving frosted depth.
 */
@Composable
fun glassModalColor(): Color {
    val isDark = LocalIsDarkTheme.current
    return if (isDark) Color(0xF6131823) else Color(0xFAF8FAFD)
}

/**
 * Applies hardware-accelerated window backdrop blur behind Compose Dialog / AlertDialog windows
 * on Android 12+ (API 31+) and a deep calibrated dim scrim on all API levels so underlying UI
 * never visually competes with modal content.
 */
@Composable
fun ApplyModalWindowBlur(
    blurRadiusPx: Int = 44,
    dimAmount: Float = 0.62f
) {
    val view = LocalView.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window.setDimAmount(dimAmount)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply {
                blurBehindRadius = blurRadiusPx
            }
        }
    }
}

/**
 * Configures a full-screen Compose Dialog window so content never clips behind
 * 3-button or gesture navigation bars across Android 8–16 and OEM ROMs.
 */
@Composable
fun ConfigureFullScreenDialogWindow(edgeToEdge: Boolean = false) {
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val barColor = if (isDark) android.graphics.Color.parseColor("#08090C")
    else android.graphics.Color.parseColor("#ECEFF5")
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, !edgeToEdge)
        @Suppress("DEPRECATION")
        window.statusBarColor = if (edgeToEdge) android.graphics.Color.TRANSPARENT else barColor
        @Suppress("DEPRECATION")
        window.navigationBarColor = if (edgeToEdge) android.graphics.Color.TRANSPARENT else barColor
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }
}

/**
 * Dynamically tracks real bottom system bar clearance inside full-screen Dialog windows
 * (listening live instead of caching stale frame-1 null insets).
 */
@Composable
fun safeDialogBottomPadding(minimum: Dp = 16.dp): Dp {
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val view = LocalView.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    var liveBottomDp by remember { mutableStateOf(minimum) }

    DisposableEffect(view, density) {
        val listener = androidx.core.view.OnApplyWindowInsetsListener { _, insets ->
            val bottomPx = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            ).bottom
            liveBottomDp = with(density) { bottomPx.toDp() }
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(view, listener)
        ViewCompat.getRootWindowInsets(view)?.let { initial ->
            val bottomPx = initial.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            ).bottom
            liveBottomDp = with(density) { bottomPx.toDp() }
        }
        onDispose { ViewCompat.setOnApplyWindowInsetsListener(view, null) }
    }
    return maxOf(navInset, liveBottomDp, minimum)
}
