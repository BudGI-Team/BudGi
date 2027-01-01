package com.app.presentation.ui

import android.content.Context
import android.os.Build

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.app.domain.repository.AuthRepository
import com.app.presentation.viewmodel.DashboardViewModel
import com.app.presentation.viewmodel.NotificationsViewModel

import com.app.R
import com.app.presentation.ui.theme.*

private data class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val destinations = listOf(
    AppDestination("dashboard", R.string.dashboard_title, Icons.Filled.Home, Icons.Outlined.Home),
    AppDestination("transactions", R.string.transactions_title, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    AppDestination("goals", R.string.goals_title, Icons.Filled.Flag, Icons.Outlined.Flag),
    AppDestination("budget", R.string.budget_title, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    AppDestination("ai_chat", R.string.copilot_title, Icons.Filled.Terminal, Icons.Outlined.Terminal)
)

private val primaryTabRoutes = destinations.map { it.route }.toSet()

/**
 * Precision Copilot Dock Emblem
 * Calm obsidian node with subtle emerald telemetry rim when active.
 */
@Composable
fun BudGiCopilotCoinIcon(
    selected: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val emerald = Color(0xFF10B981)
    val cyan = Color(0xFF06B6D4)

    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (isDark) Color(0xFF0F172A) else Color.White,
            border = androidx.compose.foundation.BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                brush = if (selected) {
                    Brush.sweepGradient(listOf(emerald, cyan, emerald))
                } else {
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                        )
                    )
                }
            ),
            shadowElevation = if (selected) 4.dp else 0.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp),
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
        }
    }
}

// Increment this to force all users to see the onboarding again
private const val ONBOARDING_VERSION = 2

@Composable
fun FinanceAppRoot(
    windowSizeClass: WindowSizeClass,
    smsPermissionGranted: Boolean,
    onRequestPermission: () -> Unit,
    authRepository: AuthRepository,
    onCheckForUpdates: () -> Unit = {}
) {
    val navController = rememberNavController()
    val viewModel: DashboardViewModel = hiltViewModel()
    val notificationsViewModel: NotificationsViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val unreviewedTransactions by viewModel.unreviewedTransactions.collectAsStateWithLifecycle()
    val unreadCount by notificationsViewModel.unreadCount.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val haptic = LocalHapticFeedback.current
    var showProfileDrawer by remember { mutableStateOf(false) }
    var returnToSidebarOnBack by remember { mutableStateOf(false) }
    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()

    DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
            if (destination.route == "dashboard" && returnToSidebarOnBack) {
                showProfileDrawer = true
                returnToSidebarOnBack = false
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    val isMedium = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium
    val showNavigationRail = isMedium || isExpanded

    // Auto-hide bottom dock on scroll down, show on scroll up
    var isDockScrollVisible by remember { mutableStateOf(true) }
    LaunchedEffect(currentDestination?.route) {
        isDockScrollVisible = true
    }

    val dockNestedScrollConnection = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): Offset {
                val delta = available.y
                if (delta < -8f) { // Scrolling down -> dock disappears
                    if (isDockScrollVisible) {
                        isDockScrollVisible = false
                    }
                } else if (delta > 8f) { // Scrolling up -> dock reappears
                    if (!isDockScrollVisible) {
                        isDockScrollVisible = true
                    }
                }
                return Offset.Zero
            }
        }
    }

    val isLoggedIn = remember { authRepository.isLoggedIn }
    val hasSeenOnboarding = remember {
        val prefs = navController.context.getSharedPreferences("budgi_prefs", Context.MODE_PRIVATE)
        prefs.getInt("onboarding_version", 0) >= ONBOARDING_VERSION
    }
    val startDestination = "splash"

    // If logged in but hasn't seen new onboarding, navigate there
    // Redirect logic moved to AnimatedSplashScreen onSplashComplete callback

    // Determine if we're on a main-graph screen (show bottom nav)
    val isMainScreen = currentDestination?.route !in listOf("login", "signup", "onboarding", "forgot_password", "splash")

    // Drive single root ambient lighting engine from active route & live budget utilization
    val ambientState = LocalAmbientState.current
    val budgetRatio = if (state.analyticsSummary.totalBudget > 0) {
        (state.analyticsSummary.monthlySpending / state.analyticsSummary.totalBudget).toFloat().coerceIn(0f, 1.5f)
    } else 0f
    LaunchedEffect(currentDestination?.route, budgetRatio) {
        ambientState.value = AmbientLightState(
            preset = ambientPresetForRoute(currentDestination?.route),
            budgetUtilization = budgetRatio
        )
    }

    BudgiAmbientCanvas(
        preset = ambientState.value.preset,
        budgetUtilization = ambientState.value.budgetUtilization
    ) {
        val isDark = LocalIsDarkTheme.current
        val glassPalette = LocalGlassColors.current
        Row(modifier = Modifier.fillMaxSize()) {
            if (showNavigationRail && isMainScreen) {
                NavigationRail(
                    containerColor = glassPalette.chrome.fillTop.copy(alpha = if (isDark) 0.72f else 0.80f),
                    modifier = Modifier
                        .fillMaxHeight()
                        .drawBehind {
                            drawLine(
                                color = glassPalette.divider,
                                start = Offset(size.width, 0f),
                                end = Offset(size.width, size.height),
                                strokeWidth = 0.8.dp.toPx()
                            )
                        },
                    header = {
                        Spacer(modifier = Modifier.height(BudgiSpace.MD))
                        BudGiLogo(iconSize = BudgiSpace.LG, showText = false)
                        Spacer(modifier = Modifier.height(BudgiSpace.MD))
                    }
                ) {
                    destinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route ||
                            (destination.route == "profile_graph" && it.route?.startsWith("profile") == true) ||
                            (destination.route == "spaces_graph" && it.route?.startsWith("spaces") == true)
                        } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (!selected) {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (destination.route == "ai_chat") {
                                    BudGiCopilotCoinIcon(selected = selected, isDark = isDark)
                                } else {
                                    Icon(
                                        if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = androidx.compose.ui.res.stringResource(destination.labelRes)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = androidx.compose.ui.res.stringResource(destination.labelRes),
                                    style = if (selected) BudgiType.CaptionStrong else BudgiType.Caption
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onBackground,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDark) 0.12f else 0.08f)
                            )
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                val drawerTransition = updateTransition(
                    targetState = showProfileDrawer,
                    label = "profileDrawerTransition"
                )

                // 3D Canvas dynamic depth for main screen content behind drawer
                val bgScale by drawerTransition.animateFloat(
                    transitionSpec = {
                        if (targetState) {
                            spring(dampingRatio = 0.82f, stiffness = 420f)
                        } else {
                            tween(durationMillis = 240, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "bgScale"
                ) { if (it) 0.94f else 1.0f }

                val bgCorner by drawerTransition.animateDp(
                    transitionSpec = {
                        if (targetState) {
                            spring(dampingRatio = 0.82f, stiffness = 420f)
                        } else {
                            tween(durationMillis = 240, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "bgCorner"
                ) { if (it) BudgiRadius.Large else BudgiSpace.None }

                val bgShift by drawerTransition.animateDp(
                    transitionSpec = {
                        if (targetState) {
                            spring(dampingRatio = 0.82f, stiffness = 420f)
                        } else {
                            tween(durationMillis = 240, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "bgShift"
                ) { if (it) 24.dp else 0.dp }

                val reducedMotion = isReducedMotionEnabled()

                val bgBlur by drawerTransition.animateDp(
                    transitionSpec = {
                        if (targetState) {
                            tween(durationMillis = 260, easing = LinearOutSlowInEasing)
                        } else {
                            tween(durationMillis = 200, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "bgBlur"
                ) { if (it && !reducedMotion) 24.dp else 0.dp }

                val scrimAlpha by drawerTransition.animateFloat(
                    transitionSpec = {
                        if (targetState) {
                            tween(durationMillis = 260, easing = LinearOutSlowInEasing)
                        } else {
                            tween(durationMillis = 220, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "scrimAlpha"
                ) {
                    val targetScrim = if (isDark) 0.74f else 0.48f
                    if (it) targetScrim else 0.0f
                }

                val drawerSlideFraction by drawerTransition.animateFloat(
                    transitionSpec = {
                        if (targetState) {
                            spring(dampingRatio = 0.84f, stiffness = 460f)
                        } else {
                            tween(durationMillis = 220, easing = FastOutLinearInEasing)
                        }
                    },
                    label = "drawerSlideFraction"
                ) { if (it) 0.0f else -1.0f }

                // Content Canvas (NavHost + Floating Dock with Hard GPU Blur & Depth)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && bgBlur > 0.5.dp) {
                                Modifier.blur(radius = bgBlur, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                            } else Modifier
                        )
                        .graphicsLayer {
                            if (!reducedMotion) {
                                scaleX = bgScale
                                scaleY = bgScale
                                translationX = bgShift.toPx()
                            }
                            clip = bgCorner > 0.dp
                            shape = RoundedCornerShape(bgCorner)
                        }
                        .nestedScroll(dockNestedScrollConnection)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            val from = initialState.destination.route
                            val to = targetState.destination.route
                            val isTabSwitch = from in primaryTabRoutes && to in primaryTabRoutes
                            if (isTabSwitch) BudgiMotion.tabEnter(reducedMotion)
                            else BudgiMotion.pushEnter(reducedMotion)
                        },
                        exitTransition = {
                            val from = initialState.destination.route
                            val to = targetState.destination.route
                            val isTabSwitch = from in primaryTabRoutes && to in primaryTabRoutes
                            if (isTabSwitch) BudgiMotion.tabExit(reducedMotion)
                            else BudgiMotion.pushExit(reducedMotion)
                        },
                        popEnterTransition = {
                            val from = initialState.destination.route
                            val to = targetState.destination.route
                            val isTabSwitch = from in primaryTabRoutes && to in primaryTabRoutes
                            if (isTabSwitch) BudgiMotion.tabEnter(reducedMotion)
                            else BudgiMotion.popEnter(reducedMotion)
                        },
                        popExitTransition = {
                            val from = initialState.destination.route
                            val to = targetState.destination.route
                            val isTabSwitch = from in primaryTabRoutes && to in primaryTabRoutes
                            if (isTabSwitch) BudgiMotion.tabExit(reducedMotion)
                            else BudgiMotion.popExit(reducedMotion)
                        }
                ) {
                    composable(
                        route = "splash",
                        exitTransition = { BudgiMotion.launchExit(reducedMotion) }
                    ) {
                        AnimatedSplashScreen(
                            onSplashComplete = {
                                val nextDest = if (isLoggedIn) {
                                    if (hasSeenOnboarding) "main_graph" else "onboarding"
                                } else {
                                    "auth_graph"
                                }
                                navController.navigate(nextDest) {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    navigation(startDestination = "login", route = "auth_graph") {
                        composable("login") {
                            LoginScreen(
                                onNavigateToSignUp = { navController.navigate("signup") },
                                onNavigateToForgotPassword = { navController.navigate("forgot_password") },
                                onLoginSuccess = {
                                    navController.navigate("onboarding") {
                                        popUpTo("auth_graph") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("signup") {
                            SignUpScreen(
                                onNavigateToLogin = { navController.popBackStack() },
                                onSignUpSuccess = {
                                    navController.navigate("onboarding") {
                                        popUpTo("auth_graph") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    // Onboarding — smooth directional arrival from auth & release into main dashboard
                    composable(
                        route = "onboarding",
                        enterTransition = {
                            if (reducedMotion) fadeIn(tween(120))
                            else slideInHorizontally(
                                animationSpec = tween(360, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
                            ) { it / 3 } + fadeIn(tween(260))
                        },
                        exitTransition = {
                            if (reducedMotion) fadeOut(tween(100))
                            else fadeOut(tween(220)) + scaleOut(targetScale = 1.03f, animationSpec = tween(220))
                        }
                    ) {
                        OnboardingScreen(
                            onComplete = {
                                // Mark onboarding as seen
                                navController.context.getSharedPreferences("budgi_prefs", Context.MODE_PRIVATE)
                                    .edit().putInt("onboarding_version", ONBOARDING_VERSION).apply()
                                navController.navigate("main_graph") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        )
                    }

                    navigation(startDestination = "dashboard", route = "main_graph") {
                        composable(
                            route = "dashboard",
                            deepLinks = listOf(
                                navDeepLink { uriPattern = "budgi://sync" }
                            )
                        ) {
                            DashboardScreen(
                                windowSizeClass = windowSizeClass,
                                state = state,
                                unreviewedTransactions = unreviewedTransactions,
                                unreadCount = unreadCount,
                                smsPermissionGranted = smsPermissionGranted,
                                onRequestPermission = onRequestPermission,
                                onReadSmsClicked = viewModel::readAndProcessSms,
                                onSeeAllTransactions = { navController.navigate("transactions") },
                                onNavigateToTransactions = { navController.navigate("transactions") },
                                onNavigateToBudget = { navController.navigate("budget") },
                                onNavigateToInsights = { navController.navigate("insights") },
                                onNavigateToAIChat = { navController.navigate("ai_chat") },
                                onNavigateToSpaces = { navController.navigate("spaces") },
                                onNavigateToNotifications = { navController.navigate("profile_notifications") },
                                onReviewTransaction = viewModel::quickReviewTransaction,
                                onApplyCategoryRule = viewModel::applyCategoryToMerchant,
                                onDismissReview = viewModel::dismissReview,
                                onApplyProposal = viewModel::executeProposal,
                                onDismissProposal = viewModel::dismissProposal,
                                onDateFilterChanged = viewModel::setDateFilter,
                                onNavigateToProfileRoute = { route -> navController.navigate(route) },
                                onLogout = {
                                    navController.navigate("auth_graph") {
                                        popUpTo("main_graph") { inclusive = true }
                                    }
                                },
                                onOpenDrawer = { showProfileDrawer = true }
                            )
                        }
                        composable(
                            route = "transactions",
                            deepLinks = listOf(
                                navDeepLink { uriPattern = "budgi://add_transaction" },
                                navDeepLink { uriPattern = "budgi://transactions" }
                            )
                        ) {
                            TransactionsScreen(
                                windowSizeClass = windowSizeClass,
                                transactions = state.transactions,
                                isLoading = state.loading,
                                onClearActivity = viewModel::clearActivity,
                                onAddTransaction = viewModel::addTransaction,
                                onEditCategory = viewModel::applyCategoryToMerchant,
                                onScanReceipt = viewModel::scanReceipt,
                                onImportCsv = viewModel::importCsv
                            )
                        }
                        composable(
                            route = "insights",
                            deepLinks = listOf(navDeepLink { uriPattern = "budgi://insights" })
                        ) {
                            val navCurrencySymbol = remember(state.user?.currency) {
                                when (state.user?.currency?.uppercase()) {
                                    "USD" -> "$"
                                    "EUR" -> "€"
                                    "GBP" -> "£"
                                    "AED" -> "د.إ "
                                    else -> "₹"
                                }
                            }
                            ReportsScreen(
                                windowSizeClass = windowSizeClass,
                                summary = state.analyticsSummary,
                                currencySymbol = navCurrencySymbol,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "budget",
                            deepLinks = listOf(navDeepLink { uriPattern = "budgi://budget" })
                        ) {
                            BudgetScreen(windowSizeClass = windowSizeClass)
                        }
                        composable(
                            route = "goals",
                            deepLinks = listOf(navDeepLink { uriPattern = "budgi://goals" })
                        ) {
                            val goalsCurrencySymbol = remember(state.user?.currency) {
                                when (state.user?.currency?.uppercase()) {
                                    "USD" -> "$"
                                    "EUR" -> "€"
                                    "GBP" -> "£"
                                    "AED" -> "د.إ "
                                    else -> "₹"
                                }
                            }
                            GoalsScreen(
                                windowSizeClass = windowSizeClass,
                                currencySymbol = goalsCurrencySymbol
                            )
                        }
                        composable(
                            route = "ai_chat",
                            deepLinks = listOf(
                                navDeepLink { uriPattern = "budgi://ai_chat" },
                                navDeepLink { uriPattern = "budgi://chat" }
                            )
                        ) {
                            AIChatScreen(
                                windowSizeClass = windowSizeClass,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        
                        composable(
                            route = "spaces",
                            deepLinks = listOf(navDeepLink { uriPattern = "budgi://spaces" })
                        ) {
                            com.app.presentation.ui.spaces.CollaborativeSpacesScreen(
                                windowSizeClass = windowSizeClass,
                                onNavigateToSpace = { id ->
                                    if (id.isNotBlank()) {
                                        navController.navigate("space_detail/${android.net.Uri.encode(id)}") {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(route = "spaces_graph") {
                            com.app.presentation.ui.spaces.CollaborativeSpacesScreen(
                                windowSizeClass = windowSizeClass,
                                onNavigateToSpace = { id ->
                                    if (id.isNotBlank()) {
                                        navController.navigate("space_detail/${android.net.Uri.encode(id)}") {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("space_detail/{spaceId}") { backStackEntry ->
                            val rawSpaceId = backStackEntry.arguments?.getString("spaceId") ?: return@composable
                            val spaceId = android.net.Uri.decode(rawSpaceId)
                            com.app.presentation.ui.spaces.SpaceDetailScreen(
                                spaceId = spaceId,
                                windowSizeClass = windowSizeClass,
                                onBack = { navController.popBackStack() },
                                onInvite = { navController.navigate("space_invite/${android.net.Uri.encode(spaceId)}") }
                            )
                        }
                        composable("space_invite/{spaceId}") { backStackEntry ->
                            val rawSpaceId = backStackEntry.arguments?.getString("spaceId") ?: return@composable
                            val spaceId = android.net.Uri.decode(rawSpaceId)
                            com.app.presentation.ui.spaces.InviteMemberScreen(
                                spaceId = spaceId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "join_space?code={code}",
                            deepLinks = listOf(navDeepLink { uriPattern = "budgi://invite?code={code}" })
                        ) { backStackEntry ->
                            val code = backStackEntry.arguments?.getString("code") ?: ""
                            com.app.presentation.ui.spaces.JoinSpaceScreen(
                                inviteCode = code,
                                onJoined = {
                                    navController.navigate("spaces")
                                },
                                onCancel = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }

                        navigation(startDestination = "profile", route = "profile_graph") {
                            composable(
                                route = "profile",
                                deepLinks = listOf(navDeepLink { uriPattern = "budgi://profile" })
                            ) {
                                ProfileScreen(
                                    windowSizeClass = windowSizeClass,
                                    onNavigate = { route -> navController.navigate(route) },
                                    onLogout = {
                                        navController.navigate("auth_graph") {
                                            popUpTo("main_graph") { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = "profile_security",
                                deepLinks = listOf(navDeepLink { uriPattern = "budgi://profile_security" })
                            ) {
                                SecurityScreen(
                                    onBack = { navController.popBackStack() },
                                    onAccountDeleted = {
                                        navController.navigate("auth_graph") {
                                            popUpTo("main_graph") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("profile_password") { PasswordScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_help") { HelpCenterScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_about") { AboutScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_notifications") {
                                NotificationsScreen(
                                    onBack = { navController.popBackStack() },
                                    onNavigate = { route ->
                                        navController.navigate(route) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                            composable("profile_account") { AccountScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_device") { DeviceScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_banks") { BanksScreen(onBack = { navController.popBackStack() }) }
                            composable("profile_settings") { SettingsScreen(onBack = { navController.popBackStack() }) }
                        }
                    }
                }

                // ─── Elevated Modern Floating Dock ───
                val primaryTabs = remember { setOf("dashboard", "transactions", "goals", "budget", "profile_graph", "profile", "spaces", "ai_chat") }
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val isDockVisible = !showNavigationRail && (currentDestination?.route in primaryTabs) && !showProfileDrawer && !isImeVisible && isDockScrollVisible
                androidx.compose.animation.AnimatedVisibility(
                    visible = isDockVisible,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(220, easing = LinearOutSlowInEasing)) + fadeIn(tween(180)),
                    exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(180, easing = FastOutLinearInEasing)) + fadeOut(tween(140)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    val dockHaptic = LocalHapticFeedback.current
                    var lastClickTime by remember { mutableLongStateOf(0L) }
                    val isDark = LocalIsDarkTheme.current
                    val scrimColor = MaterialTheme.colorScheme.background

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // Subtle edge-dissolve veil so scrolled glass cards soften behind dock
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(128.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.35f to scrimColor.copy(alpha = if (isDark) 0.40f else 0.45f),
                                            0.72f to scrimColor.copy(alpha = if (isDark) 0.80f else 0.84f),
                                            1.0f to scrimColor.copy(alpha = if (isDark) 0.94f else 0.96f)
                                        )
                                    )
                                )
                        )

                        // Frosted Layered Liquid Glass Floating Dock (strict 8pt: 64dp height, 32dp radius, 16dp inset)
                        Box(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(
                                    start = BudgiSpace.SM,
                                    end = BudgiSpace.SM,
                                    bottom = BudgiSpace.SM
                                )
                                .widthIn(max = 520.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(BudgiSpace.Header)
                                    .liquidGlass(
                                        tier = GlassTier.Chrome,
                                        shape = RoundedCornerShape(BudgiRadius.Dock)
                                    )
                                    .padding(horizontal = BudgiSpace.XS),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            destinations.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == destination.route ||
                                    (destination.route == "profile_graph" && it.route?.startsWith("profile") == true) ||
                                    (destination.route == "spaces_graph" && it.route?.startsWith("spaces") == true)
                                } == true

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(vertical = BudgiSpace.XS),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val pillScale by animateFloatAsState(
                                        targetValue = if (selected) 1f else 0.94f,
                                        animationSpec = if (reducedMotion) tween(0) else BudgiMotion.SettleSpring,
                                        label = "dock_pill_scale"
                                    )
                                    val iconLiftDp by animateDpAsState(
                                        targetValue = if (selected && !reducedMotion) (-1.5).dp else 0.dp,
                                        animationSpec = if (reducedMotion) tween(0) else tween(200, easing = BudgiMotion.EaseCrisp),
                                        label = "dock_icon_lift"
                                    )
                                    val tabTint by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(180, easing = BudgiMotion.EaseQuiet),
                                        label = "dock_tab_tint"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.94f)
                                            .fillMaxHeight()
                                            .graphicsLayer {
                                                scaleX = pillScale
                                                scaleY = pillScale
                                            }
                                            .then(
                                                if (selected) {
                                                    Modifier.liquidGlass(
                                                        tier = GlassTier.Elevated,
                                                        shape = RoundedCornerShape(BudgiRadius.Large),
                                                        shadowEnabled = false
                                                    )
                                                } else {
                                                    Modifier.clip(RoundedCornerShape(BudgiRadius.Large))
                                                }
                                            )
                                            .bouncyClick(scaleDown = 0.92f) {
                                                val now = System.currentTimeMillis()
                                                if (now - lastClickTime > 260) {
                                                    lastClickTime = now
                                                    if (!selected) {
                                                        returnToSidebarOnBack = false
                                                        navController.navigate(destination.route) {
                                                            popUpTo(navController.graph.findStartDestination().id) {
                                                                saveState = true
                                                            }
                                                            launchSingleTop = true
                                                            restoreState = true
                                                        }
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.offset(y = iconLiftDp)
                                        ) {
                                            if (destination.route == "ai_chat") {
                                                BudGiCopilotCoinIcon(selected = selected, isDark = isDark)
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                                    contentDescription = androidx.compose.ui.res.stringResource(destination.labelRes),
                                                    tint = tabTint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = androidx.compose.ui.res.stringResource(destination.labelRes),
                                                style = if (selected) BudgiType.CaptionStrong else BudgiType.Caption,
                                                color = tabTint,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

                }

                // ── BackHandler to close drawer smoothly with system back ──
                BackHandler(enabled = showProfileDrawer) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showProfileDrawer = false
                }

                // ── High-Performance GPU-Accelerated Profile Sidebar Drawer Overlay ──
                if (drawerTransition.currentState || drawerTransition.targetState) {
                    // Scrim with smooth fade & touch dismiss
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = scrimAlpha
                            }
                            .background(Color.Black)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showProfileDrawer = false
                            }
                    )

                    // Drawer sliding panel
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = drawerSlideFraction * size.width
                            }
                    ) {
                        ProfileSidebarDrawer(
                            state = state,
                            onClose = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showProfileDrawer = false
                            },
                            onNavigate = { route ->
                                returnToSidebarOnBack = true
                                showProfileDrawer = false
                                navController.navigate(route)
                            },
                            onLogout = {
                                showProfileDrawer = false
                                viewModel.logout {
                                    navController.navigate("auth_graph") {
                                        popUpTo("main_graph") { inclusive = true }
                                    }
                                }
                            },
                            onDeleteAccount = {
                                showProfileDrawer = false
                                viewModel.deleteAccount {
                                    navController.navigate("auth_graph") {
                                        popUpTo("main_graph") { inclusive = true }
                                    }
                                }
                            },
                            isDarkModePreference = themePreference,
                            onToggleDarkMode = { enabled ->
                                viewModel.setDarkMode(enabled)
                            },
                            onThemePreferenceChange = { pref ->
                                viewModel.setThemePreference(pref)
                            },
                            onCheckUpdates = {
                                showProfileDrawer = false
                                onCheckForUpdates()
                            }
                        )
                    }
                }
            }
        }
    }
}
