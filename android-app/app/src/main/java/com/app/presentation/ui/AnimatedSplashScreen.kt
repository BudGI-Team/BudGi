package com.app.presentation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.R
import com.app.presentation.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * BudGi Architectural Splash Screen — inspired by District & Uber launch restraint.
 * Crisp monochrome stage, single precision aperture frame lock around the brand mark,
 * baseline-masked geometric wordmark reveal, razor hairline rule, and seamless spatial dissolve.
 * Zero neon halos, zero spinning rings, zero AI-generic glow orbs.
 */
@Composable
fun AnimatedSplashScreen(onSplashComplete: () -> Unit) {
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current

    val stageBg = if (isDark) Color(0xFF07080A) else Color(0xFFF6F7F9)
    val ink = if (isDark) Color(0xFFF5F7FA) else Color(0xFF0B0D11)
    val mutedInk = if (isDark) Color(0xFF8B93A1) else Color(0xFF5D6675)
    val hairline = if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.14f)

    // Choreographed architectural motion drivers
    val frameProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val markScale = remember { Animatable(if (reducedMotion) 1f else 0.86f) }
    val markAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val wordmarkOffset = remember { Animatable(if (reducedMotion) 0f else 1f) }
    val ruleWidthFraction = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val taglineAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val sheenProgress = remember { Animatable(if (reducedMotion) 1.5f else -0.4f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    val crispOut = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            delay(480)
            onSplashComplete()
            return@LaunchedEffect
        }

        // Phase 1: Aperture frame & mark settle in with precision spring lock
        launch { frameProgress.animateTo(1f, tween(520, easing = crispOut)) }
        launch { markAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        launch {
            markScale.animateTo(
                1f,
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            )
        }

        // Subtle satin diagonal sweep passes once across the dark stage
        delay(120)
        launch { sheenProgress.animateTo(1.4f, tween(900, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f))) }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        // Phase 2: Baseline-masked wordmark slides cleanly upward into focus
        delay(240)
        launch { wordmarkOffset.animateTo(0f, tween(460, easing = crispOut)) }

        // Phase 3: Hairline rule draws outward & quiet subtitle fades in
        delay(220)
        launch { ruleWidthFraction.animateTo(1f, tween(420, easing = crispOut)) }
        launch { taglineAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }

        // Hold briefly so the brand lands confidently
        delay(620)

        // Phase 4: Spatial push-in dissolve into the active app surface
        launch { exitScale.animateTo(1.035f, tween(320, easing = FastOutSlowInEasing)) }
        exitAlpha.animateTo(0f, tween(300, easing = FastOutSlowInEasing))

        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBg)
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // Single subtle architectural satin light sweep across the stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = sheenProgress.value
            if (s in -0.35f..1.35f) {
                val cx = size.width * s
                val band = size.width * 0.42f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            (if (isDark) Color.White else Color.Black).copy(alpha = if (isDark) 0.045f else 0.025f),
                            Color.Transparent
                        ),
                        start = Offset(cx - band, 0f),
                        end = Offset(cx + band, size.height)
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Precision aperture mark lock-in
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            alpha = markAlpha.value
                            scaleX = markScale.value
                            scaleY = markScale.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = frameProgress.value
                        val strokeW = 1.2.dp.toPx()
                        val corner = 18.dp.toPx()
                        val pad = strokeW / 2f
                        val inset = (1f - p) * 10.dp.toPx()
                        drawRoundRect(
                            color = hairline.copy(alpha = hairline.alpha * p),
                            topLeft = Offset(pad + inset, pad + inset),
                            size = Size(
                                (size.width - strokeW - inset * 2).coerceAtLeast(0f),
                                (size.height - strokeW - inset * 2).coerceAtLeast(0f)
                            ),
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = strokeW)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF12151C) else Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.budgi_logo),
                            contentDescription = "BudGi",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Baseline-masked architectural wordmark reveal (clean geometric sans, tight tracking)
            Box(
                modifier = Modifier
                    .clipToBounds()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BudGi",
                    color = ink,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1.1).sp,
                    modifier = Modifier.graphicsLayer {
                        translationY = wordmarkOffset.value * 56f
                        alpha = (1f - wordmarkOffset.value * 0.85f).coerceIn(0f, 1f)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Expanding razor hairline divider
            Box(
                modifier = Modifier
                    .width((48f * ruleWidthFraction.value).dp)
                    .height(1.dp)
                    .background(ink.copy(alpha = 0.28f))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quiet human brand line
            Text(
                text = "Your money, in clarity.",
                color = mutedInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.3.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = taglineAlpha.value
                    translationY = (1f - taglineAlpha.value) * 10f
                }
            )
        }

        // Subtle anchored footer signature
        Text(
            text = "PRIVATE · REAL-TIME",
            color = mutedInk.copy(alpha = 0.55f * taglineAlpha.value),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.6.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
        )
    }
}
