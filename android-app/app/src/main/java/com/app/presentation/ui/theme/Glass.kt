package com.app.presentation.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
        tier == GlassTier.Chrome -> 1.dp
        palette.isDark -> 0.8.dp
        else -> 0.9.dp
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
            val rimBrush = Brush.linearGradient(
                colors = listOf(
                    effectiveRimTL,
                    lerp(effectiveRimTL, spec.borderBottomRight, 0.55f),
                    spec.borderBottomRight
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            val sheenBrush = if (spec.innerSheen.alpha > 0f && tier != GlassTier.Recessed) {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to spec.innerSheen,
                        0.32f to spec.innerSheen.copy(alpha = spec.innerSheen.alpha * 0.25f),
                        0.60f to Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height
                )
            } else null

            val strokePx = effectiveBorderWidth.toPx()

            onDrawBehind {
                // Layer 2: Translucent glass fill
                drawPath(path = outlinePath, brush = fillBrush)

                // Layer 3a: Static upper specular catchlight
                if (sheenBrush != null) {
                    drawPath(path = outlinePath, brush = sheenBrush)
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

                // Layer 4: Fresnel dual-rim hairline border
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
