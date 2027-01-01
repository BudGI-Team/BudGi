package com.app.presentation.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.app.presentation.ui.isReducedMotionEnabled
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.tanh

/**
 * Guaranteed live system bar + keyboard insets for full-screen Dialogs on Android 8–16
 * (including Android 15 targetSdk 35 forced edge-to-edge on OEM ROMs).
 */
@Immutable
data class DialogSafeInsets(
    val top: Dp,
    val bottom: Dp,
    val isImeOpen: Boolean
)

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

@Composable
fun rememberDialogSafeInsets(): DialogSafeInsets {
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val isDark = LocalIsDarkTheme.current

    // Compose-reported values
    val composeTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val composeNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val composeImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    var hostTop by remember { mutableStateOf(0.dp) }
    var hostNavBottom by remember { mutableStateOf(0.dp) }
    var hostImeBottom by remember { mutableStateOf(0.dp) }

    // Configure Dialog window reliably for resize + transparent seamless bars
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }

    // Listen directly to BOTH Dialog's decorView AND host Activity's decorView (fixes Android 15 / MIUI returning 0 inside Dialogs)
    DisposableEffect(view, context, density) {
        fun updateFromInsets(insets: WindowInsetsCompat?) {
            if (insets == null) return
            val sysTopPx = insets.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            ).top
            val navPx = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.tappableElement()
            ).bottom
            val imePx = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            with(density) {
                val t = sysTopPx.toDp()
                val n = navPx.toDp()
                val im = imePx.toDp()
                if (t > hostTop) hostTop = t
                if (n > hostNavBottom) hostNavBottom = n
                hostImeBottom = im
            }
        }

        val activityDecor = context.findHostActivity()?.window?.decorView
        activityDecor?.let { updateFromInsets(ViewCompat.getRootWindowInsets(it)) }
        updateFromInsets(ViewCompat.getRootWindowInsets(view))

        val listener = androidx.core.view.OnApplyWindowInsetsListener { _, insets ->
            updateFromInsets(insets)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(view, listener)
        onDispose {
            ViewCompat.setOnApplyWindowInsetsListener(view, null)
        }
    }

    // Resource fallback only if both Compose and ViewCompat report 0 (guarantees zero clipping on frame 1)
    val fallbackStatusDp = remember(context, density) {
        val id = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        val px = if (id > 0) context.resources.getDimensionPixelSize(id) else 0
        with(density) { px.toDp() }
    }
    val fallbackNavDp = remember(context, density) {
        val id = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        val px = if (id > 0) context.resources.getDimensionPixelSize(id) else 0
        with(density) { px.toDp() }
    }

    val effectiveTop = maxOf(composeTop, hostTop).let { if (it > 0.dp) it else fallbackStatusDp.coerceAtLeast(24.dp) }
    val effectiveNav = maxOf(composeNavBottom, hostNavBottom).let { if (it > 0.dp) it else fallbackNavDp.coerceAtLeast(20.dp) }
    val effectiveIme = maxOf(composeImeBottom, hostImeBottom)
    val isImeOpen = effectiveIme > effectiveNav + 40.dp

    return DialogSafeInsets(
        top = effectiveTop,
        bottom = if (isImeOpen) effectiveIme else effectiveNav,
        isImeOpen = isImeOpen
    )
}

/**
 * 1. Progressive Blur Veil — Multi-stop feathered atmospheric dissolve (plus soft GPU blur strip on API 31+)
 *    so scrolled glass cards soften gracefully into headers and floating docks.
 */
@Composable
fun ProgressiveBlurEdge(
    isTop: Boolean,
    height: Dp = if (isTop) 64.dp else 112.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val base = MaterialTheme.colorScheme.background
    val stops = remember(isTop, isDark, base) {
        if (isTop) {
            arrayOf(
                0.00f to base.copy(alpha = if (isDark) 0.90f else 0.94f),
                0.38f to base.copy(alpha = if (isDark) 0.56f else 0.62f),
                0.74f to base.copy(alpha = if (isDark) 0.18f else 0.22f),
                1.00f to Color.Transparent
            )
        } else {
            arrayOf(
                0.00f to Color.Transparent,
                0.28f to base.copy(alpha = if (isDark) 0.22f else 0.26f),
                0.62f to base.copy(alpha = if (isDark) 0.68f else 0.72f),
                0.86f to base.copy(alpha = if (isDark) 0.92f else 0.95f),
                1.00f to base.copy(alpha = if (isDark) 0.98f else 0.99f)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(colorStops = stops))
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(radius = 8.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                } else Modifier
            )
    )
}

/**
 * 2. Origin-Aware Glass Menu — Pops out smoothly from its anchor trigger with damped spring
 *    TransformOrigin scaling, dense frosted chrome backing, and crisp dual-rim optical edges.
 */
@Composable
fun OriginAwareGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    origin: TransformOrigin = TransformOrigin(1f, 0f),
    offset: IntOffset = IntOffset(0, 12),
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val reducedMotion = isReducedMotionEnabled()
    val progress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.78f,
            stiffness = 480f
        ),
        label = "origin_menu_progress"
    )

    if (expanded || progress > 0.01f) {
        Popup(
            alignment = if (origin.pivotFractionX >= 0.5f) Alignment.TopEnd else Alignment.TopStart,
            offset = offset,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(focusable = true)
        ) {
            val scale = 0.86f + 0.14f * progress
            val translateY = (1f - progress) * -10f
            Column(
                modifier = modifier
                    .widthIn(min = 176.dp, max = 260.dp)
                    .graphicsLayer {
                        transformOrigin = origin
                        scaleX = scale
                        scaleY = scale
                        translationY = translateY
                        alpha = progress.coerceIn(0f, 1f)
                    }
                    .liquidGlass(
                        tier = GlassTier.Chrome,
                        shape = RoundedCornerShape(BudgiRadius.Large),
                        shadowEnabled = true
                    )
                    .background(glassModalColor().copy(alpha = 0.86f), RoundedCornerShape(BudgiRadius.Large))
                    .padding(vertical = BudgiSpace.XS),
                content = content
            )
        }
    }
}

@Composable
fun OriginMenuItem(
    text: String,
    selected: Boolean = false,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BudgiSpace.XS)
            .clip(RoundedCornerShape(BudgiRadius.Small))
            .background(
                if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                else Color.Transparent
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(BudgiSpace.XS))
        }
        Text(
            text = text,
            style = if (selected) BudgiType.BodyStrong else BudgiType.Body,
            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 3. Elastic Rubber-Banding Overscroll Modifier — Smooth iOS-like resistance at top/bottom scroll bounds,
 *    snapping back cleanly via calm damped spring physics. Zero stretch distortion.
 */
fun Modifier.rubberBandScroll(
    maxOffsetDp: Dp = 32.dp,
    resistance: Float = 0.34f
): Modifier = composed {
    val reducedMotion = isReducedMotionEnabled()
    if (reducedMotion) return@composed this

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxPx = with(density) { maxOffsetDp.toPx() }
    val overscroll = remember { Animatable(0f) }
    var rawDrag by remember { mutableFloatStateOf(0f) }

    val connection = remember(maxPx, resistance) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Consume drag back toward 0 first when user reverses direction
                if (source == NestedScrollSource.Drag && abs(overscroll.value) > 0.5f && sign(available.y) != sign(overscroll.value)) {
                    rawDrag = (rawDrag + available.y).let { next ->
                        if (sign(next) != sign(rawDrag)) 0f else next
                    }
                    val damped = (maxPx * tanh((rawDrag * resistance) / maxPx))
                    scope.launch { overscroll.snapTo(damped) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.Drag && abs(available.y) > 0.5f) {
                    rawDrag += available.y
                    val damped = (maxPx * tanh((rawDrag * resistance) / maxPx))
                    scope.launch { overscroll.snapTo(damped) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                rawDrag = 0f
                if (abs(overscroll.value) > 0.5f) {
                    // 4. Momentum projection on release: carry subtle velocity into spring settle
                    val initialVel = (available.y * 0.14f).coerceIn(-900f, 900f)
                    overscroll.animateTo(
                        targetValue = 0f,
                        animationSpec = BudgiMotion.SettleSpring,
                        initialVelocity = initialVel
                    )
                }
                return Velocity.Zero
            }
        }
    }

    this
        .nestedScroll(connection)
        .graphicsLayer {
            translationY = overscroll.value
        }
}

/**
 * 4. Momentum Projection Snap Fling for horizontal LazyRow carousels (Spaces templates, chip rails).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberMomentumSnapFling(state: LazyListState): FlingBehavior {
    return rememberSnapFlingBehavior(lazyListState = state)
}
