package com.app.presentation.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.R
import com.app.domain.model.CashflowProjection
import com.app.domain.model.CopilotActionIntent
import com.app.domain.util.CopilotMessageParser
import com.app.presentation.ui.theme.*
import com.app.presentation.viewmodel.AIChatMessage
import com.app.presentation.viewmodel.AIChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class CopilotPromptCard(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val icon: ImageVector,
    val accent: Color
)

private val COPILOT_PROMPT_CARDS = listOf(
    CopilotPromptCard(
        title = "Can I afford ₹4,500?",
        subtitle = "Simulate impact on your daily safe pace",
        prompt = "Can I afford ₹4,500 for weekend dining?",
        icon = Icons.Default.Shield,
        accent = Color(0xFF1DBF81)
    ),
    CopilotPromptCard(
        title = "Auto-calibrate limits",
        subtitle = "Build smart budgets from real spending",
        prompt = "Auto-calibrate limits based on spending",
        icon = Icons.Default.PieChart,
        accent = Color(0xFF0284C7)
    ),
    CopilotPromptCard(
        title = "Rebalance my plan",
        subtitle = "Shift surplus to strained categories",
        prompt = "Rebalance strained budgets from surplus",
        icon = Icons.Default.SwapHoriz,
        accent = Color(0xFFD97706)
    ),
    CopilotPromptCard(
        title = "30-day cashflow",
        subtitle = "Forecast runway & upcoming bills",
        prompt = "Forecast my 30-day cashflow",
        icon = Icons.AutoMirrored.Outlined.TrendingUp,
        accent = Color(0xFF0D9488)
    )
)

private val QUICK_FOLLOW_UPS = listOf(
    "30-day cashflow" to "Forecast my 30-day cashflow",
    "Auto-calibrate" to "Auto-calibrate limits based on spending",
    "Test ₹2,000 spend" to "Can I afford ₹2,000?",
    "Rebalance budgets" to "Rebalance strained budgets from surplus"
)

/**
 * Redesigned BudGi Copilot — Calm, agentic, contextual financial intelligence.
 * - Editorial assistant responses separated cleanly from compact monochrome user bubbles
 * - Living 3D category medallions inside structured action proposals & chart legends
 * - Animated agentic thinking trace + contextual health pulse pill
 * - Guided follow-up rail & frosted Chrome composer with safe keyboard/nav clearance
 */
@Composable
fun AIChatScreen(
    windowSizeClass: WindowSizeClass,
    onBack: () -> Unit = {},
    viewModel: AIChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var inputText by rememberSaveable { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    val primaryBtnBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryBtnFg = if (isDark) DarkColors.BgBase else Color.White

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(uiState.messages.size - 1)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(BudgiSpace.Header)
                    .padding(horizontal = BudgiSpace.SM),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassCircleButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    CopilotAvatarBadge(size = 38.dp, showLiveDot = true)

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "BudGi Copilot",
                            style = BudgiType.TitleBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                        ) {
                            val score = uiState.healthScore
                            if (score != null) {
                                val scoreColor = when {
                                    score >= 75 -> AmbientPalette.EmeraldGrowth
                                    score >= 50 -> AmbientPalette.AmberWarn
                                    else -> AmbientPalette.CoralAlert
                                }
                                GlassAccentDot(color = scoreColor, size = 6.dp)
                                Text(
                                    text = "HEALTH $score · ${(uiState.healthLabel ?: "ACTIVE").uppercase()}",
                                    style = BudgiType.Overline,
                                    color = scoreColor
                                )
                            } else {
                                GlassAccentDot(color = AmbientPalette.EmeraldGrowth, size = 6.dp)
                                Text(
                                    text = "AGENTIC · READY",
                                    style = BudgiType.Overline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (uiState.messages.isNotEmpty()) {
                    GlassCircleButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showClearDialog = true
                        },
                        modifier = Modifier.size(BudgiSpace.XL)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Conversation Feed ──
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .rubberBandScroll(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM),
                contentPadding = PaddingValues(
                    horizontal = BudgiSpace.SM,
                    vertical = BudgiSpace.XS
                )
            ) {
                if (uiState.messages.isEmpty()) {
                    item {
                        CopilotWelcomeCanvas(
                            healthScore = uiState.healthScore,
                            healthLabel = uiState.healthLabel,
                            onSuggestionClick = { prompt -> viewModel.sendSuggestion(prompt) }
                        )
                    }
                }

                items(uiState.messages, key = { it.id }) { message ->
                    var isVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(message.id) { isVisible = true }
                    val reducedMotion = isReducedMotionEnabled()

                    AnimatedVisibility(
                        visible = isVisible,
                        enter = if (reducedMotion) {
                            fadeIn(tween(0))
                        } else {
                            fadeIn(tween(240)) +
                                slideInVertically(
                                    initialOffsetY = { it / 6 },
                                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                                ) +
                                scaleIn(
                                    initialScale = 0.96f,
                                    transformOrigin = TransformOrigin(
                                        if (message.role == "user") 1f else 0f,
                                        1f
                                    )
                                )
                        }
                    ) {
                        CopilotMessageItem(
                            message = message,
                            windowSizeClass = windowSizeClass,
                            onExecuteAction = { intent -> viewModel.executeActionIntent(message.id, intent) },
                            onDismissAction = { viewModel.dismissActionIntent(message.id) }
                        )
                    }
                }
            }

            // ── Bottom Agentic Rail + Frosted Composer ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(
                        start = BudgiSpace.SM,
                        end = BudgiSpace.SM,
                        top = BudgiSpace.Micro,
                        bottom = if (isImeOpen) BudgiSpace.XS else BudgiSpace.DockClearance - BudgiSpace.SM
                    ),
                verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                if (uiState.messages.isNotEmpty() && !isImeOpen) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
                        items(QUICK_FOLLOW_UPS) { (label, prompt) ->
                            Row(
                                modifier = Modifier
                                    .liquidGlass(
                                        tier = GlassTier.Base,
                                        shape = RoundedCornerShape(BudgiRadius.Pill),
                                        shadowEnabled = false
                                    )
                                    .clickable(enabled = !uiState.isLoading) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.sendSuggestion(prompt)
                                    }
                                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = label,
                                    style = BudgiType.CaptionStrong,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                // Composer Shell
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            tier = GlassTier.Chrome,
                            shape = RoundedCornerShape(BudgiRadius.Pill)
                        )
                        .padding(start = BudgiSpace.SM, end = BudgiSpace.Micro + 2.dp, top = BudgiSpace.Micro + 2.dp, bottom = BudgiSpace.Micro + 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = BudgiType.Body.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        maxLines = 4,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = BudgiSpace.XS),
                        decorationBox = { inner ->
                            if (inputText.isEmpty()) {
                                Text(
                                    text = "Ask, forecast, or set a budget...",
                                    style = BudgiType.Body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            inner()
                        }
                    )

                    if (inputText.isNotEmpty() && !uiState.isLoading) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { inputText = "" }
                        )
                    }

                    val canSend = inputText.isNotBlank() && !uiState.isLoading
                    Box(
                        modifier = Modifier
                            .size(BudgiSpace.XL)
                            .clip(CircleShape)
                            .background(
                                if (canSend || uiState.isLoading) primaryBtnBg
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                            .clickable(enabled = canSend) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = primaryBtnFg,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (canSend) primaryBtnFg else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = glassModalColor(),
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(BudgiRadius.Large),
            title = {
                ApplyModalWindowBlur()
                Text(
                    text = "Clear Copilot Session?",
                    style = BudgiType.TitleBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Text(
                    text = "This removes your conversation history from this device and server. Your financial data stays safe.",
                    style = BudgiType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        viewModel.clearHistory()
                    },
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmbientPalette.CoralAlert,
                        contentColor = Color.White
                    )
                ) {
                    Text("Clear", style = BudgiType.BodyStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", style = BudgiType.BodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun CopilotAvatarBadge(
    size: androidx.compose.ui.unit.Dp,
    showLiveDot: Boolean = false
) {
    val reducedMotion = isReducedMotionEnabled()
    val pulseTransition = rememberInfiniteTransition(label = "copilot_live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "copilot_pulse_scale"
    )

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlass(
                    tier = GlassTier.Elevated,
                    shape = CircleShape,
                    accentTint = AmbientPalette.CyanTeal,
                    shadowEnabled = false
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.budgi_logo),
                contentDescription = "BudGi Copilot",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
        if (showLiveDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .scale(if (reducedMotion) 1f else pulseScale)
                    .clip(CircleShape)
                    .background(AmbientPalette.EmeraldGrowth)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
            )
        }
    }
}

@Composable
private fun CopilotWelcomeCanvas(
    healthScore: Int?,
    healthLabel: String?,
    onSuggestionClick: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val reducedMotion = isReducedMotionEnabled()
    val haloTransition = rememberInfiniteTransition(label = "copilot_halo")
    val haloScale by haloTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "copilot_halo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = BudgiSpace.MD, bottom = BudgiSpace.LG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.MD)
    ) {
        // Soft breathing optical halo emblem
        Box(
            modifier = Modifier.size(92.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(if (reducedMotion) 1f else haloScale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AmbientPalette.CyanTeal.copy(alpha = 0.24f),
                                AmbientPalette.CyanKey.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
            CopilotAvatarBadge(size = 64.dp)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
        ) {
            Text(
                text = "Ask your financial copilot",
                style = BudgiType.TitleBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Test purchases, auto-calibrate budgets, rebalance categories, or forecast cashflow in plain language.",
                style = BudgiType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = BudgiSpace.SM)
            )
        }

        // Real contextual capability / health strip
        Row(
            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (healthScore != null) {
                ContextStatusPill(
                    icon = Icons.AutoMirrored.Outlined.TrendingUp,
                    label = "Score $healthScore · ${healthLabel ?: "Active"}",
                    tint = AmbientPalette.EmeraldGrowth
                )
            }
            ContextStatusPill(
                icon = Icons.Outlined.OfflineBolt,
                label = "Instant local actions",
                tint = AmbientPalette.CyanBright
            )
            ContextStatusPill(
                icon = Icons.Outlined.Lock,
                label = "Private",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Agentic starter cards (2x2 clean grid)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            Text(
                text = "TRY ASKING",
                style = BudgiType.Overline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = BudgiSpace.Micro)
            )

            COPILOT_PROMPT_CARDS.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                ) {
                    pair.forEach { card ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .liquidGlass(
                                    tier = GlassTier.Base,
                                    shape = RoundedCornerShape(BudgiRadius.Large),
                                    accentTint = card.accent
                                )
                                .bouncyClick(scaleDown = 0.96f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSuggestionClick(card.prompt)
                                }
                                .padding(BudgiSpace.SM),
                            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBadge3D(
                                    icon = card.icon,
                                    primaryColor = card.accent,
                                    size = 38.dp,
                                    iconSize = 19.dp,
                                    animateEntry = true,
                                    showShadow = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = card.title,
                                    style = BudgiType.BodyStrong,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = card.subtitle,
                                    style = BudgiType.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextStatusPill(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .liquidGlass(
                tier = GlassTier.Recessed,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                shadowEnabled = false
            )
            .padding(horizontal = BudgiSpace.XS + 2.dp, vertical = BudgiSpace.Micro + 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Text(text = label, style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun CopilotMessageItem(
    message: AIChatMessage,
    windowSizeClass: WindowSizeClass,
    onExecuteAction: (CopilotActionIntent) -> Unit,
    onDismissAction: () -> Unit
) {
    val isUser = message.role == "user"
    val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    val isDark = LocalIsDarkTheme.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    if (isUser) {
        // Sleek minimal monochrome user pill bubble
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = if (isExpanded) 520.dp else 300.dp)
                    .pointerInput(message.content) {
                        detectTapGestures(
                            onLongPress = {
                                clipboardManager.setText(AnnotatedString(message.content))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    .clip(
                        RoundedCornerShape(
                            topStart = BudgiRadius.Large,
                            topEnd = BudgiRadius.Large,
                            bottomStart = BudgiRadius.Large,
                            bottomEnd = BudgiSpace.Micro
                        )
                    )
                    .background(if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary)
                    .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + BudgiSpace.Micro)
            ) {
                Text(
                    text = message.content,
                    style = BudgiType.BodyMedium,
                    color = if (isDark) DarkColors.BgBase else Color.White
                )
            }
        }
    } else {
        // Calm editorial agentic assistant block
        Column(
            modifier = Modifier
                .fillMaxWidth(if (isExpanded) 0.78f else 0.96f)
                .pointerInput(message.content) {
                    detectTapGestures(
                        onLongPress = {
                            if (message.content.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(message.content))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                },
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            // Minimal Copilot Identity Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
            ) {
                CopilotAvatarBadge(size = 24.dp)
                Text(
                    text = "COPILOT",
                    style = BudgiType.Overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (message.isActionExecuted) {
                    Text(
                        text = "EXECUTED",
                        style = BudgiType.Overline,
                        color = AmbientPalette.EmeraldGrowth,
                        modifier = Modifier
                            .clip(RoundedCornerShape(BudgiRadius.Pill))
                            .background(AmbientPalette.EmeraldGrowth.copy(alpha = 0.14f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            if (message.isLoading) {
                AgentThinkingCard()
            } else {
                val parsed = remember(message.content) { CopilotMessageParser.parse(message.content) }
                val effectiveIntent = message.actionIntent ?: parsed.intent

                if (parsed.cleanText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Base,
                                shape = RoundedCornerShape(
                                    topStart = BudgiSpace.Micro,
                                    topEnd = BudgiRadius.Large,
                                    bottomStart = BudgiRadius.Large,
                                    bottomEnd = BudgiRadius.Large
                                ),
                                shadowEnabled = false
                            )
                            .padding(BudgiSpace.SM)
                    ) {
                        MarkdownText(
                            text = parsed.cleanText,
                            textColor = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                if (parsed.chartJson != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Elevated,
                                shape = RoundedCornerShape(BudgiRadius.Large)
                            )
                            .padding(BudgiSpace.SM)
                    ) {
                        AIChatChart(parsed.chartJson)
                    }
                }

                if (message.cashflowProjection != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                tier = GlassTier.Elevated,
                                shape = RoundedCornerShape(BudgiRadius.Large),
                                accentTint = AmbientPalette.CyanTeal
                            )
                            .padding(BudgiSpace.SM)
                    ) {
                        CashflowProjectionChart(message.cashflowProjection)
                    }
                }

                if (effectiveIntent != null) {
                    CopilotActionCard(
                        intent = effectiveIntent,
                        isExecuted = message.isActionExecuted,
                        onExecute = { onExecuteAction(effectiveIntent) },
                        onDismiss = onDismissAction
                    )
                }
            }
        }
    }
}

@Composable
private fun AgentThinkingCard() {
    val reducedMotion = isReducedMotionEnabled()
    val steps = remember {
        listOf(
            "Reading your ledger context...",
            "Checking recurring bills...",
            "Computing safe financial plan..."
        )
    }
    var stepIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            while (true) {
                delay(1500)
                stepIndex = (stepIndex + 1) % steps.size
            }
        }
    }

    val pulse = rememberInfiniteTransition(label = "agent_think_pulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = EaseInOutCubic), RepeatMode.Reverse),
        label = "agent_think_alpha"
    )

    Row(
        modifier = Modifier
            .liquidGlass(
                tier = GlassTier.Base,
                shape = RoundedCornerShape(BudgiRadius.Pill),
                accentTint = AmbientPalette.CyanTeal,
                shadowEnabled = false
            )
            .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(AmbientPalette.CyanTeal.copy(alpha = if (reducedMotion) 1f else alpha))
        )
        AnimatedContent(
            targetState = steps[stepIndex],
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "agent_step_text"
        ) { label ->
            Text(
                text = label,
                style = BudgiType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val EaseInOutCubic = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

@Composable
fun CopilotActionCard(
    intent: CopilotActionIntent,
    isExecuted: Boolean,
    onExecute: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val primaryBtnBg = if (isDark) DarkColors.TextPrimary else LightColors.TextPrimary
    val primaryBtnFg = if (isDark) DarkColors.BgBase else Color.White

    val accent = when (intent) {
        is CopilotActionIntent.AffordabilityVerdict -> when (intent.verdict.uppercase()) {
            "SAFE" -> AmbientPalette.EmeraldGrowth
            "CAUTION" -> AmbientPalette.AmberWarn
            else -> AmbientPalette.CoralAlert
        }
        is CopilotActionIntent.CreateGoal -> AmbientPalette.EmeraldGrowth
        is CopilotActionIntent.RebalanceBudget -> AmbientPalette.AmberWarn
        is CopilotActionIntent.AdjustBudget -> resolveCategorySpec(intent.category).primaryColor
        is CopilotActionIntent.BulkCategorize -> resolveCategorySpec(intent.targetCategory).primaryColor
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                tier = GlassTier.Elevated,
                shape = RoundedCornerShape(BudgiRadius.Large),
                accentTint = if (isExecuted) AmbientPalette.EmeraldGrowth else accent
            )
            .padding(BudgiSpace.SM),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS + BudgiSpace.Micro)
    ) {
        // Header with living 3D medallion + crisp status pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS)
        ) {
            when (intent) {
                is CopilotActionIntent.AdjustBudget -> CategoryBadge3D(
                    category = intent.category,
                    size = 38.dp,
                    iconSize = 19.dp,
                    showShadow = false
                )
                is CopilotActionIntent.BulkCategorize -> CategoryBadge3D(
                    category = intent.targetCategory,
                    size = 38.dp,
                    iconSize = 19.dp,
                    showShadow = false
                )
                is CopilotActionIntent.CreateGoal -> IconBadge3D(
                    icon = Icons.Default.Savings,
                    primaryColor = AmbientPalette.EmeraldGrowth,
                    size = 38.dp,
                    iconSize = 19.dp,
                    showShadow = false
                )
                is CopilotActionIntent.RebalanceBudget -> IconBadge3D(
                    icon = Icons.Default.SwapHoriz,
                    primaryColor = AmbientPalette.AmberWarn,
                    size = 38.dp,
                    iconSize = 19.dp,
                    showShadow = false
                )
                is CopilotActionIntent.AffordabilityVerdict -> IconBadge3D(
                    icon = Icons.Default.Shield,
                    primaryColor = accent,
                    size = 38.dp,
                    iconSize = 19.dp,
                    showShadow = false
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = intent.title,
                    style = BudgiType.BodyStrong,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isExecuted) "Applied & synced" else "Proposed agent action",
                    style = BudgiType.Caption,
                    color = if (isExecuted) AmbientPalette.EmeraldGrowth else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val badgeText = when {
                isExecuted -> "DONE"
                intent is CopilotActionIntent.AffordabilityVerdict -> intent.verdict.uppercase()
                else -> "READY"
            }
            Text(
                text = badgeText,
                style = BudgiType.Overline,
                color = if (isExecuted) AmbientPalette.EmeraldGrowth else accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                    .background((if (isExecuted) AmbientPalette.EmeraldGrowth else accent).copy(alpha = 0.14f))
                    .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
            )
        }

        Text(
            text = intent.reason,
            style = BudgiType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Recessed telemetry diff block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    tier = GlassTier.Recessed,
                    shape = RoundedCornerShape(BudgiRadius.Medium),
                    shadowEnabled = false
                )
                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS + 2.dp),
            verticalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
        ) {
            when (intent) {
                is CopilotActionIntent.AdjustBudget -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(intent.category, style = BudgiType.BodyStrong, color = MaterialTheme.colorScheme.onBackground)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (intent.currentLimit != null && intent.currentLimit > 0) {
                                Text(
                                    text = "₹${"%,.0f".format(intent.currentLimit)}",
                                    style = BudgiType.CaptionNumeric,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "₹${"%,.0f".format(intent.proposedLimit)}/mo",
                                style = BudgiType.BodyNumeric,
                                color = accent
                            )
                        }
                    }
                }
                is CopilotActionIntent.RebalanceBudget -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(intent.fromCategory, style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("-₹${"%,.0f".format(intent.amount)}", style = BudgiType.CaptionNumeric, color = AmbientPalette.CoralAlert)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(intent.toCategory, style = BudgiType.BodyStrong, color = MaterialTheme.colorScheme.onBackground)
                        Text("+₹${"%,.0f".format(intent.amount)}", style = BudgiType.BodyNumeric, color = AmbientPalette.EmeraldGrowth)
                    }
                }
                is CopilotActionIntent.CreateGoal -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(intent.goalTitle, style = BudgiType.BodyStrong, color = MaterialTheme.colorScheme.onBackground)
                        Text("₹${"%,.0f".format(intent.targetAmount)}", style = BudgiType.BodyNumeric, color = AmbientPalette.EmeraldGrowth)
                    }
                }
                is CopilotActionIntent.AffordabilityVerdict -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(intent.itemName, style = BudgiType.BodyStrong, color = MaterialTheme.colorScheme.onBackground)
                        Text("₹${"%,.0f".format(intent.itemAmount)}", style = BudgiType.BodyNumeric, color = accent)
                    }
                    Text(
                        text = "Safe pace after spend: ₹${"%,.0f".format(intent.safeDailySpendAfter)}/day · ${intent.daysUntilPayday} days left",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is CopilotActionIntent.BulkCategorize -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("\"${intent.merchantKeyword}\" (${intent.count} tx)", style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(intent.targetCategory, style = BudgiType.CaptionStrong, color = accent)
                    }
                }
            }
        }

        // Action row
        if (isExecuted) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BudgiSpace.Micro)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = AmbientPalette.EmeraldGrowth, modifier = Modifier.size(16.dp))
                Text("Synced across Planner, Goals & Ledger", style = BudgiType.CaptionStrong, color = AmbientPalette.EmeraldGrowth)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    }
                ) {
                    Text("Dismiss", style = BudgiType.CaptionStrong, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(BudgiSpace.XS))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onExecute()
                    },
                    shape = RoundedCornerShape(BudgiRadius.Pill),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    contentPadding = PaddingValues(horizontal = BudgiSpace.SM, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBtnBg, contentColor = primaryBtnFg)
                ) {
                    Text(
                        text = if (intent is CopilotActionIntent.AffordabilityVerdict) "Got it" else "Confirm & Apply",
                        style = BudgiType.CaptionStrong
                    )
                }
            }
        }
    }
}

@Composable
fun MarkdownText(text: String, textColor: Color) {
    // Collapse excess blank lines & trim leading/trailing clutter for crisp 7 C's readability
    val cleanedLines = remember(text) {
        text.replace(Regex("\n{3,}"), "\n\n")
            .trim()
            .split("\n")
            .map { it.trimEnd() }
    }
    val annotatedString = buildAnnotatedString {
        for (i in cleanedLines.indices) {
            val line = cleanedLines[i].trimStart()
            when {
                line.startsWith("# ") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = textColor)) {
                        append(line.substring(2))
                    }
                }
                line.startsWith("## ") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = textColor)) {
                        append(line.substring(3))
                    }
                }
                line.startsWith("### ") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = textColor)) {
                        append(line.substring(4))
                    }
                }
                line.startsWith("- ") || line.startsWith("• ") -> {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = textColor)) {
                        append("• ")
                    }
                    appendMarkdownLine(line.substring(2), textColor)
                }
                line.isBlank() -> Unit
                else -> appendMarkdownLine(line, textColor)
            }
            if (i < cleanedLines.lastIndex) append("\n")
        }
    }
    Text(
        text = annotatedString,
        color = textColor,
        style = BudgiType.Body.copy(lineHeight = 20.sp)
    )
}

fun AnnotatedString.Builder.appendMarkdownLine(line: String, defaultColor: Color) {
    val boldRegex = Regex("\\*\\*(.*?)\\*\\*")
    val linkRegex = Regex("\\[(.*?)\\]\\(.*?\\)")
    val strippedLine = line.replace(linkRegex, "$1")

    var lastIndex = 0
    for (match in boldRegex.findAll(strippedLine)) {
        append(strippedLine.substring(lastIndex, match.range.first))
        withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold, color = defaultColor)) {
            append(match.groupValues[1])
        }
        lastIndex = match.range.last + 1
    }
    append(strippedLine.substring(lastIndex))
}

@Composable
fun AIChatChart(jsonObject: JSONObject) {
    val chartType = jsonObject.optString("chartType", "pie")
    val dataArray = jsonObject.optJSONArray("data") ?: return
    if (dataArray.length() == 0) return

    val items = linkedMapOf<String, Double>()
    for (i in 0 until dataArray.length()) {
        val item = dataArray.optJSONObject(i) ?: continue
        items[item.optString("name", "Others")] = item.optDouble("value", 0.0)
    }

    if (chartType != "pie" || items.isEmpty()) return
    val total = items.values.sum().coerceAtLeast(1.0)
    val chartDescription = remember(items) {
        "Spending breakdown: " + items.entries.joinToString(", ") { "${it.key}: ₹${"%.0f".format(it.value)}" }
    }
    val reducedMotion = isReducedMotionEnabled()
    val sweepScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(650, easing = FastOutSlowInEasing),
        label = "copilot_chart_sweep"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SPENDING BREAKDOWN", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("₹${"%,.0f".format(total)}", style = BudgiType.BodyNumeric, color = MaterialTheme.colorScheme.onBackground)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics { contentDescription = chartDescription },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(144.dp)) {
                var startAngle = -90f
                val strokeW = 14.dp.toPx()
                items.entries.forEach { entry ->
                    val sweep = (entry.value / total * 360f).toFloat() * sweepScale
                    drawArc(
                        color = resolveCategorySpec(entry.key).primaryColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    startAngle += (entry.value / total * 360f).toFloat()
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${items.size}", style = BudgiType.TitleNumeric, color = MaterialTheme.colorScheme.onBackground)
                Text("categories", style = BudgiType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(BudgiSpace.XS)) {
            items.entries.forEach { (name, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BudgiSpace.XS),
                        modifier = Modifier.weight(1f)
                    ) {
                        CategoryBadge3D(
                            category = name,
                            size = 24.dp,
                            iconSize = 13.dp,
                            shape = CircleShape,
                            showShadow = false
                        )
                        Text(
                            text = name,
                            style = BudgiType.Caption,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "₹${"%,.0f".format(value)}",
                        style = BudgiType.CaptionNumeric,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
fun CashflowProjectionChart(projection: CashflowProjection) {
    val balances = projection.projectedBalances.map { it.projectedBalance }
    val endBalance = balances.lastOrNull() ?: projection.currentBalance
    val maxBalance = (listOf(projection.currentBalance) + balances).maxOrNull() ?: 1.0
    val minBalance = (listOf(projection.currentBalance) + balances).minOrNull()?.coerceAtMost(0.0) ?: 0.0
    val range = (maxBalance - minBalance).coerceAtLeast(1.0)
    val lineColor = if (endBalance < 0) AmbientPalette.CoralAlert else AmbientPalette.EmeraldGrowth

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BudgiSpace.SM)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("30-DAY FORECAST", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${"%,.0f".format(endBalance)}", style = BudgiType.TitleNumeric, color = lineColor)
            }
            Text(
                text = if (endBalance >= 0) "HEALTHY RUNWAY" else "DEFICIT RISK",
                style = BudgiType.Overline,
                color = lineColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(BudgiRadius.Pill))
                    .background(lineColor.copy(alpha = 0.14f))
                    .padding(horizontal = BudgiSpace.XS, vertical = 2.dp)
            )
        }

        // KPI micro strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    tier = GlassTier.Recessed,
                    shape = RoundedCornerShape(BudgiRadius.Medium),
                    shadowEnabled = false
                )
                .padding(horizontal = BudgiSpace.SM, vertical = BudgiSpace.XS),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("TODAY", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${"%,.0f".format(projection.currentBalance)}", style = BudgiType.CaptionNumeric, color = MaterialTheme.colorScheme.onBackground)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("DAILY BURN", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${"%,.0f".format(projection.averageDailyBurnRate)}", style = BudgiType.CaptionNumeric, color = MaterialTheme.colorScheme.onBackground)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("RECURRING", style = BudgiType.Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("₹${"%,.0f".format(projection.identifiedRecurringExpenses)}", style = BudgiType.CaptionNumeric, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
        ) {
            val width = size.width
            val height = size.height

            if (minBalance < 0) {
                val zeroY = height - ((0 - minBalance) / range * height).toFloat()
                drawLine(
                    color = Color.Gray.copy(alpha = 0.45f),
                    start = Offset(0f, zeroY),
                    end = Offset(width, zeroY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            }

            val linePath = Path()
            val fillPath = Path()
            val stepX = width / projection.projectedBalances.size.coerceAtLeast(1).toFloat()
            val startY = height - ((projection.currentBalance - minBalance) / range * height).toFloat()

            linePath.moveTo(0f, startY)
            fillPath.moveTo(0f, height)
            fillPath.lineTo(0f, startY)

            projection.projectedBalances.forEachIndexed { index, daily ->
                val x = (index + 1) * stepX
                val y = height - ((daily.projectedBalance - minBalance) / range * height).toFloat()
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            fillPath.lineTo(width, height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.24f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
