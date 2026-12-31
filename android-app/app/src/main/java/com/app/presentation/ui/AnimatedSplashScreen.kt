package com.app.presentation.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.R
import com.app.presentation.ui.theme.AmbientPreset
import com.app.presentation.ui.theme.BillabongFont
import com.app.presentation.ui.theme.BudgiAmbientCanvas
import com.app.presentation.ui.theme.BudgiSpace
import com.app.presentation.ui.theme.BudgiType
import com.app.presentation.ui.theme.GlassTier
import com.app.presentation.ui.theme.LocalIsDarkTheme
import com.app.presentation.ui.theme.liquidGlass
import kotlinx.coroutines.delay

/**
 * ─────────────────────────────────────────────────────────────
 *  BudGi Splash — Cinematic Brand Signature
 * ─────────────────────────────────────────────────────────────
 *  Design Language: BudGi signature cinematic entrance.
 *  - Organic, filmic pacing (~2.35s total duration) with confident hold.
 *  - Zero "AI Design" artifacts (no fake neon shockwaves, no awkward card borders).
 *  - Uses genuine BudGi branding logo with deep atmospheric radial light bloom.
 *  - Decisive filmic easing curves: smooth scale-in, elegant upward typographic reveal,
 *    and a subtle camera push-in dissolve.
 * ─────────────────────────────────────────────────────────────
 */

@Composable
fun AnimatedSplashScreen(onSplashComplete: () -> Unit) {
    // 0 = Initial, 1 = Emblem & Ambient Bloom, 2 = Typographic Reveal & Hold, 3 = Cinematic Dissolve, 4 = Done
    var stage by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    // ── Film-Paced Cinematic Motion Choreography ─────────────
    LaunchedEffect(Unit) {
        stage = 1 // Emblem & ambient bloom emerges smoothly
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(700)

        stage = 2 // Typographic reveal with subtle tracking and confident hold
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        delay(1100)

        stage = 3 // Cinematic push-in dissolve
        delay(550)

        stage = 4 // Completed
        onSplashComplete()
    }

    // ── Smooth Cinematic Transitions ─────────────────────────
    val logoScale by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0.80f
            1, 2 -> 1.0f
            3, 4 -> 1.06f
            else -> 1.0f
        },
        animationSpec = if (stage <= 1) {
            tween(durationMillis = 700, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
        } else if (stage == 3) {
            tween(durationMillis = 550, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 300, easing = FastOutSlowInEasing)
        },
        label = "logo_scale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0f
            1, 2 -> 1f
            3, 4 -> 0f
            else -> 1f
        },
        animationSpec = tween(
            durationMillis = if (stage >= 3) 500 else 600,
            easing = if (stage >= 3) FastOutSlowInEasing else LinearOutSlowInEasing
        ),
        label = "logo_alpha"
    )

    // Cinematic ambient radial illumination alpha
    val ambientAlpha by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0f
            1, 2 -> 1f
            3, 4 -> 0f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
        label = "ambient_alpha"
    )

    // Dynamic Typography Tracking (Letter-Spacing)
    val trackingSp by animateFloatAsState(
        targetValue = if (stage >= 2) 2.4f else 4.0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "tracking_sp"
    )

    // Text alpha and translation
    val textAlpha by animateFloatAsState(
        targetValue = if (stage == 2) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (stage >= 3) 450 else 550,
            easing = FastOutSlowInEasing
        ),
        label = "text_alpha"
    )

    val textTranslationY by animateFloatAsState(
        targetValue = if (stage >= 2) 0f else 16f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "text_y"
    )

    BudgiAmbientCanvas(
        preset = AmbientPreset.Auth,
        extraCenterGlowAlpha = ambientAlpha
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // ── Hero Emblem & Brand Typography ─────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .offset(y = (-16).dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    }
            ) {
                // Standalone Frosted Glass Emblem Disc
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .liquidGlass(
                            tier = GlassTier.Elevated,
                            shape = CircleShape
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

                Spacer(modifier = Modifier.height(BudgiSpace.MD))

                // Typographic Hierarchy (Billabong brand wordmark + Caption tagline)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha
                        translationY = textTranslationY
                    }
                ) {
                    Text(
                        text = "BudGi",
                        style = BudgiType.Display.copy(
                            fontFamily = BillabongFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 44.sp,
                            lineHeight = 48.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(BudgiSpace.XS))

                    Text(
                        text = "Financial Intelligence",
                        style = BudgiType.Overline,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
