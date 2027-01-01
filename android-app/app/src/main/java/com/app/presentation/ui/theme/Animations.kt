package com.app.presentation.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically

/**
 * BudGi Living Flow Pipeline — Single authoritative motion physics vocabulary.
 *
 * Restraint first: crisp architectural launch, calm damped settle, zero cartoonish wobble.
 * Shared across Splash, Navigation, Bottom Dock, Modals, Cards, and Controls so every
 * surface in BudGi moves like one crafted physical object.
 */
object BudGiAnimations {
    val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
    val EaseCrisp = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val EaseQuiet = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
}

object BudgiMotion {
    const val FastMs = 160
    const val BaseMs = 240
    const val EnterMs = 300
    const val EmphasizedMs = 420

    val EaseCrisp = BudGiAnimations.EaseCrisp
    val EaseQuiet = BudGiAnimations.EaseQuiet

    val SettleSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 380f
    )
    val PressSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 780f
    )
    val DetentSpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 460f
    )

    /** Calm micro-lift crossfade for sibling bottom-nav tabs. */
    fun tabEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) fadeIn(tween(100))
        else fadeIn(tween(BaseMs, easing = EaseQuiet)) +
            slideInVertically(tween(EnterMs, easing = EaseCrisp)) { (it * 0.025f).toInt() } +
            scaleIn(initialScale = 0.99f, animationSpec = tween(EnterMs, easing = EaseCrisp))

    fun tabExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) fadeOut(tween(80))
        else fadeOut(tween(FastMs, easing = FastOutLinearInEasing))

    /** Shared-axis horizontal glide for pushing detail/settings/Spaces screens. */
    fun pushEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) fadeIn(tween(100))
        else fadeIn(tween(240, easing = EaseQuiet)) +
            slideInHorizontally(tween(EnterMs, easing = EaseCrisp)) { (it * 0.09f).toInt() }

    fun pushExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) fadeOut(tween(80))
        else fadeOut(tween(190, easing = FastOutLinearInEasing)) +
            slideOutHorizontally(tween(240, easing = EaseCrisp)) { -(it * 0.04f).toInt() }

    fun popEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) fadeIn(tween(100))
        else fadeIn(tween(220, easing = EaseQuiet)) +
            slideInHorizontally(tween(280, easing = EaseCrisp)) { -(it * 0.04f).toInt() }

    fun popExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) fadeOut(tween(80))
        else fadeOut(tween(180, easing = FastOutLinearInEasing)) +
            slideOutHorizontally(tween(240, easing = EaseCrisp)) { (it * 0.09f).toInt() }

    /** Calm spatial dissolve for Splash → active app handoff. */
    fun launchExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) fadeOut(tween(100))
        else fadeOut(tween(260, easing = EaseQuiet)) +
            scaleOut(targetScale = 1.02f, animationSpec = tween(260, easing = EaseCrisp))
}
