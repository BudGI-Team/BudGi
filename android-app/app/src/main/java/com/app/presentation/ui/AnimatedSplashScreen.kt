package com.app.presentation.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.R
import com.app.presentation.ui.theme.*
import kotlinx.coroutines.delay

/**
 * BudGi v1.4 Splash — Refined optical frosted glass entrance.
 * Snappy ~1.95s choreography:
 *   0 -> 1: Frosted emblem & hairline specular ring settle in with damped spring
 *   1 -> 2: Wordmark & tracking-converging caption reveal upward
 *   2 -> 3: Gentle camera push-in dissolve into the active destination
 */
@Composable
fun AnimatedSplashScreen(onSplashComplete: () -> Unit) {
    var stage by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val reducedMotion = isReducedMotionEnabled()
    val isDark = LocalIsDarkTheme.current

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            stage = 2
            delay(500)
            onSplashComplete()
            return@LaunchedEffect
        }
        stage = 1
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        delay(480)

        stage = 2
        delay(980)

        stage = 3
        delay(420)

        stage = 4
        onSplashComplete()
    }

    val logoScale by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0.78f
            1, 2 -> 1.0f
            else -> 1.05f
        },
        animationSpec = if (stage <= 1) {
            spring(dampingRatio = 0.72f, stiffness = 240f)
        } else {
            tween(durationMillis = 420, easing = FastOutSlowInEasing)
        },
        label = "splash_logo_scale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0f
            1, 2 -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (stage >= 3) 380 else 480, easing = FastOutSlowInEasing),
        label = "splash_logo_alpha"
    )

    val ambientAlpha by animateFloatAsState(
        targetValue = if (stage == 1 || stage == 2) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = LinearOutSlowInEasing),
        label = "splash_ambient_alpha"
    )

    val haloScale by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0.70f
            1 -> 1.0f
            2 -> 1.08f
            else -> 1.24f
        },
        animationSpec = tween(durationMillis = 650, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
        label = "splash_halo_scale"
    )

    val ringSweep by animateFloatAsState(
        targetValue = if (stage >= 1) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "splash_ring_sweep"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (stage == 2) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "splash_text_alpha"
    )

    val textOffsetY by animateFloatAsState(
        targetValue = when {
            stage < 2 -> 24f
            stage == 2 -> 0f
            else -> -12f
        },
        animationSpec = tween(durationMillis = 440, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
        label = "splash_text_y"
    )

    val trackingSp by animateFloatAsState(
        targetValue = if (stage >= 2) 1.4f else 3.6f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splash_tracking"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ring_rot")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = -90f,
        targetValue = 270f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "splash_ring_angle"
    )

    val primaryAccent = if (isDark) DarkColors.Accent else LightColors.Accent

    BudgiAmbientCanvas(
        preset = AmbientPreset.Auth,
        extraCenterGlowAlpha = ambientAlpha
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .offset(y = (-BudgiSpace.SM))
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    }
            ) {
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle frosted outer ring + sweeping hairline optical arc
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = haloScale
                                scaleY = haloScale
                            }
                    ) {
                        val ringColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.08f)
                        drawCircle(
                            color = ringColor,
                            radius = size.minDimension / 2f - 4.dp.toPx(),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        if (ringSweep > 0.01f) {
                            rotate(if (reducedMotion) -90f else ringRotation) {
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            primaryAccent.copy(alpha = 0.08f),
                                            primaryAccent.copy(alpha = 0.85f),
                                            Color.Transparent
                                        )
                                    ),
                                    startAngle = 0f,
                                    sweepAngle = 210f * ringSweep,
                                    useCenter = false,
                                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    // Elevated Frosted Glass Emblem Disc
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .liquidGlass(
                                tier = GlassTier.Elevated,
                                shape = CircleShape,
                                accentTint = primaryAccent
                            )
                            .padding(BudgiSpace.Micro),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.budgi_logo),
                            contentDescription = "BudGi Logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(BudgiSpace.MD))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha
                        translationY = textOffsetY
                    }
                ) {
                    Text(
                        text = "BudGi",
                        style = BudgiType.Display.copy(
                            fontFamily = BillabongFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 46.sp,
                            lineHeight = 50.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(BudgiSpace.XS))

                    Text(
                        text = "FINANCIAL INTELLIGENCE",
                        style = BudgiType.Overline.copy(letterSpacing = trackingSp.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
