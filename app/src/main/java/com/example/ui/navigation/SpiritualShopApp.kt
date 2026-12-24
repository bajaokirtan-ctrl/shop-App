package com.example.ui.navigation

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.audio.MantraAudioPlayer
import com.example.data.model.AppNotification
import com.example.data.model.MainCategoryType
import com.example.notifications.LocalNotificationHelper
import com.example.notifications.NotificationLaunchPayload
import com.example.ui.components.BookingConfirmationScreen
import com.example.ui.panditapp.PanditJiStandaloneApp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.delay

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val SIGN_IN = "sign_in?role={role}"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"

    // Fixed Bottom Nav Tabs
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val PANDITS = "pandits"
    const val MANTRAS = "mantras"
    const val WISHLIST = "wishlist"
    const val ACCOUNT = "account"

    // Secondary Flows
    const val SEARCH = "search"
    const val PRODUCTS = "products/{category}/{subcategory}"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CART = "cart"
    const val ADDRESSES = "addresses/{checkoutMode}"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "order_success/{orderId}"
    const val ORDER_TRACKING = "order_tracking/{orderId}"

    const val PANDITS_FILTERED = "pandits_filtered/{pujaFilter}"
    const val PANDIT_DETAIL = "pandit_detail/{panditId}"
    const val PANDIT_BOOKING = "pandit_booking/{panditId}"

    const val PUJA_KATHA = "puja_katha"
    const val PUJA_DETAIL = "puja_detail/{serviceId}"
    const val PUJA_BOOKING = "puja_booking/{serviceId}"

    const val CONSULTANCY = "consultancy"
    const val CONSULTANCY_DETAIL = "consultancy_detail/{serviceId}"
    const val CONSULTANCY_BOOKING = "consultancy_booking/{serviceId}"

    const val BOOKING_CONFIRMATION = "booking_confirmation"
    const val EDIT_PROFILE = "edit_profile"
    const val ORDERS_BOOKINGS = "orders_bookings/{tab}?highlightId={highlightId}"
    const val NOTIFICATIONS = "notifications"
    const val INFO_PAGE = "info_page/{type}"
    const val SELLER_ADMIN = "seller_admin"
    const val PANDIT_PORTAL = "pandit_portal?register={register}"

    fun products(category: String = "all", subcategory: String? = null): String =
        "products/${Uri.encode(category)}/${Uri.encode(subcategory ?: "all")}"

    fun productDetail(id: String) = "product_detail/$id"
    fun addresses(checkoutMode: Boolean) = "addresses/$checkoutMode"
    fun orderSuccess(orderId: String) = "order_success/$orderId"
    fun orderTracking(orderId: String) = "order_tracking/$orderId"
    fun panditsFiltered(pujaFilter: String) = "pandits_filtered/${Uri.encode(pujaFilter)}"
    fun panditDetail(id: String) = "pandit_detail/$id"
    fun panditBooking(id: String) = "pandit_booking/$id"
    fun signIn(role: String = "") = "sign_in?role=${Uri.encode(role)}"
    fun panditPortal(register: Boolean = false) = "pandit_portal?register=$register"
    fun pujaDetail(id: String) = "puja_detail/$id"
    fun pujaBooking(id: String) = "puja_booking/$id"
    fun consultancyDetail(id: String) = "consultancy_detail/$id"
    fun consultancyBooking(id: String) = "consultancy_booking/$id"
    fun ordersBookings(tab: Int = 0, highlightId: String? = null): String =
        if (highlightId.isNullOrBlank()) "orders_bookings/$tab"
        else "orders_bookings/$tab?highlightId=${Uri.encode(highlightId)}"
    fun infoPage(type: String) = "info_page/$type"
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomTabItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "bottom_nav_home"),
    BottomTabItem(Routes.CATEGORIES, "Shop", Icons.Filled.GridView, Icons.Outlined.GridView, "bottom_nav_categories"),
    BottomTabItem(Routes.PANDITS, "Pandit", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement, "bottom_nav_pandits"),
    BottomTabItem(Routes.MANTRAS, "Mantra", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "bottom_nav_mantras"),
    BottomTabItem(Routes.WISHLIST, "Wishlist", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "bottom_nav_wishlist"),
    BottomTabItem(Routes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person, "bottom_nav_account")
)

@Composable
fun SpiritualShopApp(
    viewModel: AppViewModel = viewModel(),
    notificationLaunchPayload: NotificationLaunchPayload = NotificationLaunchPayload()
) {
    val context = LocalContext.current
    val mantraAudioPlayer = remember(context) { MantraAudioPlayer(context) }
    val mantraPlaybackState by mantraAudioPlayer.state.collectAsStateWithLifecycle()
    var requestedOpenMantraId by remember { mutableStateOf<String?>(null) }
    DisposableEffect(mantraAudioPlayer) {
        onDispose { mantraAudioPlayer.release() }
    }
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.mantras) {
        mantraAudioPlayer.syncLiveCatalog(uiState.mantras)
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    fun navigateBackOrHome() {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate(Routes.HOME) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    fun openNotificationTarget(notif: AppNotification): Boolean {
        if (notif.id.isNotBlank()) {
            viewModel.markNotificationRead(notif.id)
        }
        viewModel.dismissLiveAlert()

        val combinedText = "${notif.title} ${notif.message}"

        // 1. Exact Order match or Order ID prefix
        val matchedOrder = uiState.orders.firstOrNull { combinedText.contains(it.id, ignoreCase = true) }
        if (matchedOrder != null) {
            navController.navigate(Routes.orderTracking(matchedOrder.id)) {
                launchSingleTop = true
            }
            return true
        }
        val extractedOrderId = Regex("""TSS-ORD-[A-Za-z0-9_-]+""", RegexOption.IGNORE_CASE).find(combinedText)?.value
        if (!extractedOrderId.isNullOrBlank()) {
            navController.navigate(Routes.ordersBookings(0, extractedOrderId)) {
                launchSingleTop = true
            }
            return true
        }

        // 2. Exact Pandit Booking match or prefix
        val matchedPandit = uiState.panditBookings.firstOrNull { combinedText.contains(it.id, ignoreCase = true) }
        val extractedPanditId = matchedPandit?.id
            ?: Regex("""TSS-PND-[A-Za-z0-9_-]+""", RegexOption.IGNORE_CASE).find(combinedText)?.value
        if (!extractedPanditId.isNullOrBlank()) {
            navController.navigate(Routes.ordersBookings(1, extractedPanditId)) {
                launchSingleTop = true
            }
            return true
        }

        // 3. Exact Puja & Katha Booking match or prefix
        val matchedPuja = uiState.pujaBookings.firstOrNull { combinedText.contains(it.id, ignoreCase = true) }
        val extractedPujaId = matchedPuja?.id
            ?: Regex("""TSS-PUJ-[A-Za-z0-9_-]+""", RegexOption.IGNORE_CASE).find(combinedText)?.value
        if (!extractedPujaId.isNullOrBlank()) {
            navController.navigate(Routes.ordersBookings(2, extractedPujaId)) {
                launchSingleTop = true
            }
            return true
        }

        // 4. Exact Consultancy Booking match or prefix
        val matchedConsult = uiState.consultancyBookings.firstOrNull { combinedText.contains(it.id, ignoreCase = true) }
        val extractedConsultId = matchedConsult?.id
            ?: Regex("""TSS-CON-[A-Za-z0-9_-]+""", RegexOption.IGNORE_CASE).find(combinedText)?.value
        if (!extractedConsultId.isNullOrBlank()) {
            navController.navigate(Routes.ordersBookings(3, extractedConsultId)) {
                launchSingleTop = true
            }
            return true
        }

        // 5. Category / keyword fallback routing
        val catLower = notif.category.lowercase()
        val textLower = combinedText.lowercase()
        return when {
            catLower.contains("order") ||
                textLower.contains("order") ||
                textLower.contains("delivered") ||
                textLower.contains("shipped") ||
                textLower.contains("dispatched") ||
                textLower.contains("packed") -> {
                if (uiState.orders.size == 1) {
                    navController.navigate(Routes.orderTracking(uiState.orders.first().id)) {
                        launchSingleTop = true
                    }
                } else {
                    navController.navigate(Routes.ordersBookings(0)) {
                        launchSingleTop = true
                    }
                }
                true
            }
            catLower.contains("pandit portal") || textLower.contains("open pandit portal") -> {
                navController.navigate(Routes.panditPortal(false)) {
                    launchSingleTop = true
                }
                true
            }
            catLower.contains("pandit") || textLower.contains("pandit") -> {
                if (uiState.panditApplication != null && textLower.contains("verify")) {
                    navController.navigate(Routes.panditPortal(false)) {
                        launchSingleTop = true
                    }
                } else {
                    navController.navigate(Routes.ordersBookings(1)) {
                        launchSingleTop = true
                    }
                }
                true
            }
            catLower.contains("puja") || catLower.contains("katha") ||
                textLower.contains("puja") || textLower.contains("katha") -> {
                navController.navigate(Routes.ordersBookings(2)) {
                    launchSingleTop = true
                }
                true
            }
            catLower.contains("consult") ||
                textLower.contains("consult") ||
                textLower.contains("astrology") ||
                textLower.contains("vastu") ||
                textLower.contains("tarot") ||
                textLower.contains("numerology") -> {
                navController.navigate(Routes.ordersBookings(3)) {
                    launchSingleTop = true
                }
                true
            }
            else -> false
        }
    }

    // Request POST_NOTIFICATIONS runtime permission on Android 13+ once signed in and past splash
    var hasPromptedNotificationPermission by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Granted or denied handled gracefully by LocalNotificationHelper */ }

    LaunchedEffect(uiState.userProfile.isSignedIn, currentRoute) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            uiState.userProfile.isSignedIn &&
            !hasPromptedNotificationPermission &&
            currentRoute != null &&
            currentRoute != Routes.SPLASH &&
            currentRoute != Routes.ONBOARDING &&
            !LocalNotificationHelper.hasNotificationPermission(context)
        ) {
            hasPromptedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Fire real Android system status-bar notifications whenever backend pushes an update
    LaunchedEffect(viewModel, context) {
        viewModel.incomingNotifications.collect { notif ->
            LocalNotificationHelper.showStatusNotification(
                context = context,
                notificationId = notif.id,
                title = notif.title,
                message = notif.message,
                category = notif.category
            )
        }
    }

    // Auto-dismiss floating live confirmation banner after 6.5 seconds
    LaunchedEffect(uiState.latestLiveAlert?.id) {
        if (uiState.latestLiveAlert != null) {
            delay(6500)
            viewModel.dismissLiveAlert()
        }
    }

    // Dismiss floating live alert whenever user opens the Notifications screen so it never blocks the top bar
    LaunchedEffect(currentRoute) {
        if (currentRoute == Routes.NOTIFICATIONS && uiState.latestLiveAlert != null) {
            viewModel.dismissLiveAlert()
        }
    }

    // Handle Android status-bar notification tap ONCE per new signal so Back navigation is never hijacked
    var lastHandledNotificationSeq by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(notificationLaunchPayload.sequence, currentRoute) {
        val seq = notificationLaunchPayload.sequence
        if (seq > lastHandledNotificationSeq &&
            currentRoute != null &&
            currentRoute != Routes.SPLASH &&
            currentRoute != Routes.ONBOARDING
        ) {
            lastHandledNotificationSeq = seq
            val matchedExisting = notificationLaunchPayload.notificationId
                .takeIf { it.isNotBlank() }
                ?.let { id -> uiState.notifications.firstOrNull { it.id == id } }
            val payloadNotif = matchedExisting ?: if (
                notificationLaunchPayload.title.isNotBlank() || notificationLaunchPayload.message.isNotBlank()
            ) {
                AppNotification(
                    id = notificationLaunchPayload.notificationId,
                    title = notificationLaunchPayload.title,
                    message = notificationLaunchPayload.message,
                    timeAgo = "Just now",
                    category = notificationLaunchPayload.category
                )
            } else {
                null
            }

            val openedSpecificTarget = payloadNotif?.let { openNotificationTarget(it) } == true
            if (!openedSpecificTarget && currentRoute != Routes.NOTIFICATIONS) {
                navController.navigate(Routes.NOTIFICATIONS) {
                    launchSingleTop = true
                }
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.ensureLiveCatalogSynced()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val showBottomBar = currentRoute in setOf(
        Routes.HOME, Routes.CATEGORIES, Routes.PANDITS, Routes.MANTRAS, Routes.WISHLIST, Routes.ACCOUNT
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateByMainCategory(cat: MainCategoryType) {
        when (cat) {
            MainCategoryType.PUJA_SAMAGRI,
            MainCategoryType.SPIRITUAL_PRODUCTS,
            MainCategoryType.SPIRITUAL_GIFTS,
            MainCategoryType.PARTY_DECORATION,
            MainCategoryType.PARTY_DISPOSABLES -> navController.navigate(Routes.products(cat.id))
            MainCategoryType.PANDIT_BOOKING -> navigateToTab(Routes.PANDITS)
            MainCategoryType.PUJA_KATHA -> navController.navigate(Routes.PUJA_KATHA)
            MainCategoryType.EXPERT_CONSULTANCY -> navController.navigate(Routes.CONSULTANCY)
        }
    }

    fun navigateByCatalog(catalog: com.example.data.model.CategoryCatalog) {
        val isBuiltInService = catalog.id == catalog.type.name && catalog.type in setOf(
            MainCategoryType.PANDIT_BOOKING,
            MainCategoryType.PUJA_KATHA,
            MainCategoryType.EXPERT_CONSULTANCY
        )
        if (isBuiltInService) {
            navigateByMainCategory(catalog.type)
        } else {
            navController.navigate(Routes.products(catalog.id))
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.syncError, uiState.userMessage) {
        val errorMsg = uiState.syncError
        val infoMsg = uiState.userMessage
        when {
            errorMsg != null -> {
                val showSignInAction = !uiState.userProfile.isSignedIn
                val result = snackbarHostState.showSnackbar(
                    message = errorMsg,
                    actionLabel = if (showSignInAction) "Sign In" else null,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearFeedbackMessages()
                if (result == SnackbarResult.ActionPerformed && showSignInAction) {
                    navController.navigate(Routes.signIn("user"))
                }
            }
            infoMsg != null -> {
                snackbarHostState.showSnackbar(
                    message = infoMsg,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearFeedbackMessages()
            }
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val isPreAuthRoute = currentRoute in setOf(
                Routes.SPLASH,
                Routes.ONBOARDING,
                Routes.SIGN_IN,
                Routes.SIGN_UP,
                Routes.FORGOT_PASSWORD
            ) || currentRoute?.startsWith("sign_in") == true
            val showAudioFooter = !isPreAuthRoute && mantraPlaybackState.currentMantraId != null
            val playableMantrasCount = remember(uiState.mantras) {
                uiState.mantras.count { it.audioUrl.isNotBlank() }
            }

            if (showBottomBar || showAudioFooter) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(
                        visible = showAudioFooter,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        val activePlayingMantra = uiState.mantras.firstOrNull {
                            it.id == mantraPlaybackState.currentMantraId
                        }
                        MantraMiniPlayerBar(
                            playbackState = mantraPlaybackState,
                            hasMultipleTracks = playableMantrasCount > 1,
                            onTogglePlay = {
                                if (activePlayingMantra != null) {
                                    mantraAudioPlayer.playOrToggle(activePlayingMantra)
                                }
                            },
                            onNextTrack = { mantraAudioPlayer.playNext(uiState.mantras) },
                            onCycleRepeat = { mantraAudioPlayer.cycleRepeatMode() },
                            onToggleShuffle = { mantraAudioPlayer.toggleShuffle() },
                            onOpenQueue = { navigateToTab(Routes.MANTRAS) },
                            onStop = { mantraAudioPlayer.stop() },
                            onOpenMantra = {
                                requestedOpenMantraId = mantraPlaybackState.currentMantraId
                                navigateToTab(Routes.MANTRAS)
                            },
                            modifier = if (!showBottomBar) Modifier.navigationBarsPadding() else Modifier
                        )
                    }

                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 4.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        if (tab.route == Routes.WISHLIST && uiState.wishlistIds.isNotEmpty()) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = WishlistRed, contentColor = PureWhite) {
                                                        Text(uiState.wishlistIds.size.toString(), fontSize = 9.sp)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DeepMaroon,
                                        selectedTextColor = DeepMaroon,
                                        indicatorColor = SaffronSoft,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                // SPLASH
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinish = {
                            val nextRoute = when {
                                uiState.userProfile.isSignedIn && uiState.panditApplication != null -> Routes.panditPortal(false)
                                uiState.userProfile.isSignedIn -> Routes.HOME
                                uiState.hasCompletedOnboarding -> Routes.signIn()
                                else -> Routes.ONBOARDING
                            }
                            navController.navigate(nextRoute) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                // ONBOARDING
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            viewModel.completeOnboarding()
                            navController.navigate(Routes.signIn()) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                // FIREBASE AUTHENTICATION (WELCOME BACK: USER LOGIN | PANDIT JI LOGIN)
                composable(
                    route = Routes.SIGN_IN,
                    arguments = listOf(navArgument("role") {
                        type = NavType.StringType
                        defaultValue = ""
                    })
                ) { backStack ->
                    val role = backStack.arguments?.getString("role").orEmpty()
                    SignInScreen(
                        isLoading = uiState.isAuthLoading,
                        serverError = uiState.authError,
                        initialRole = role,
                        onClearError = { viewModel.clearAuthError() },
                        onSignIn = { email, password ->
                            viewModel.signIn(email, password) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) },
                        onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                        onContinueGuest = {
                            viewModel.continueAsGuest()
                            navController.navigate(Routes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onOpenPanditLogin = { navController.navigate(Routes.panditPortal(false)) },
                        onOpenPanditRegister = { navController.navigate(Routes.panditPortal(true)) }
                    )
                }

                composable(Routes.SIGN_UP) {
                    SignUpScreen(
                        isLoading = uiState.isAuthLoading,
                        serverError = uiState.authError,
                        onClearError = { viewModel.clearAuthError() },
                        onSignUp = { name, mobile, email, password ->
                            viewModel.signUp(name, mobile, email, password) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onNavigateToSignIn = { navController.popBackStack() }
                    )
                }

                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        isLoading = uiState.isAuthLoading,
                        serverError = uiState.authError,
                        onClearError = { viewModel.clearAuthError() },
                        onSendResetEmail = { email, onSent ->
                            viewModel.sendPasswordReset(email, onSent)
                        },
                        onBack = { navController.popBackStack() },
                        onResetSuccess = { navController.popBackStack() }
                    )
                }

                // TAB 1: HOME
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onSearchClick = { navController.navigate(Routes.SEARCH) },
                        onWishlistClick = { navigateToTab(Routes.WISHLIST) },
                        onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onProfileClick = { navigateToTab(Routes.ACCOUNT) },
                        onCategoryClick = { navigateByMainCategory(it) },
                        onCatalogCategoryClick = { navigateByCatalog(it) },
                        onProductClick = { navController.navigate(Routes.productDetail(it)) },
                        onToggleWishlist = { viewModel.toggleWishlist(it) },
                        onAddToCart = { viewModel.addToCart(it) },
                        onPanditClick = { navController.navigate(Routes.panditDetail(it)) },
                        onBookPanditClick = { navController.navigate(Routes.panditBooking(it)) },
                        onPujaServiceClick = { navController.navigate(Routes.pujaDetail(it)) },
                        onConsultancyClick = { navController.navigate(Routes.consultancyDetail(it)) },
                        onViewAllProducts = { navController.navigate(Routes.products("all")) },
                        onUserLoginClick = { navController.navigate(Routes.signIn("user")) },
                        onPanditLoginClick = { navController.navigate(Routes.panditPortal(false)) }
                    )
                }

                // TAB 2: CATEGORIES
                composable(Routes.CATEGORIES) {
                    CategoriesScreen(
                        categories = uiState.categories,
                        cartCount = uiState.totalCartCount,
                        onCartClick = { navController.navigate(Routes.CART) },
                        onSearchClick = { navController.navigate(Routes.SEARCH) },
                        onOpenProductListing = { catId, sub -> navController.navigate(Routes.products(catId, sub)) },
                        onOpenPandits = { puja ->
                            if (puja == null) navigateToTab(Routes.PANDITS)
                            else navController.navigate(Routes.panditsFiltered(puja))
                        },
                        onOpenPujaKatha = { navController.navigate(Routes.PUJA_KATHA) },
                        onOpenConsultancy = { navController.navigate(Routes.CONSULTANCY) }
                    )
                }

                // TAB 3: PANDIT JI
                composable(Routes.PANDITS) {
                    PanditListingScreen(
                        uiState = uiState,
                        onBack = null,
                        onCartClick = { navController.navigate(Routes.CART) },
                        onViewProfile = { navController.navigate(Routes.panditDetail(it)) },
                        onBookNow = { navController.navigate(Routes.panditBooking(it)) },
                        onOpenPanditPortal = { reg -> navController.navigate(Routes.panditPortal(reg)) }
                    )
                }

                composable(
                    route = Routes.PANDITS_FILTERED,
                    arguments = listOf(navArgument("pujaFilter") { type = NavType.StringType })
                ) { backStack ->
                    val pujaFilter = backStack.arguments?.getString("pujaFilter")
                    PanditListingScreen(
                        uiState = uiState,
                        initialPujaFilter = pujaFilter,
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onViewProfile = { navController.navigate(Routes.panditDetail(it)) },
                        onBookNow = { navController.navigate(Routes.panditBooking(it)) },
                        onOpenPanditPortal = { reg -> navController.navigate(Routes.panditPortal(reg)) }
                    )
                }

                // TAB 4: SACRED MANTRAS & BHAJANS (Live synced from Admin Backend + MP3 Audio Streaming)
                composable(Routes.MANTRAS) {
                    MantraScreen(
                        mantras = uiState.mantras,
                        audioPlayer = mantraAudioPlayer,
                        openMantraId = requestedOpenMantraId,
                        onConsumeOpenMantra = { requestedOpenMantraId = null },
                        onRefreshLive = { viewModel.ensureLiveCatalogSynced() },
                        cartCount = uiState.totalCartCount,
                        onCartClick = { navController.navigate(Routes.CART) }
                    )
                }

                // TAB 5: WISHLIST
                composable(Routes.WISHLIST) {
                    WishlistScreen(
                        uiState = uiState,
                        onProductClick = { navController.navigate(Routes.productDetail(it)) },
                        onRemoveWishlist = { viewModel.toggleWishlist(it) },
                        onMoveToCart = { viewModel.moveWishlistToCart(it) },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onExploreProducts = { navController.navigate(Routes.products("all")) }
                    )
                }

                // TAB 5: MY ACCOUNT
                composable(Routes.ACCOUNT) {
                    AccountScreen(
                        uiState = uiState,
                        onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                        onOpenOrdersTab = { tab -> navController.navigate(Routes.ordersBookings(tab)) },
                        onOpenWishlist = { navigateToTab(Routes.WISHLIST) },
                        onOpenCart = { navController.navigate(Routes.CART) },
                        onOpenAddresses = { navController.navigate(Routes.addresses(checkoutMode = false)) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenInfoPage = { type -> navController.navigate(Routes.infoPage(type)) },
                        onOpenSellerAdmin = { navController.navigate(Routes.SELLER_ADMIN) },
                        onOpenPanditPortal = { reg -> navController.navigate(Routes.panditPortal(reg)) },
                        onSignIn = { navController.navigate(Routes.signIn("user")) },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.signIn()) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                // UNIVERSAL SEARCH
                composable(Routes.SEARCH) {
                    SearchScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onAddRecentSearch = { viewModel.addRecentSearch(it) },
                        onClearRecentSearches = { viewModel.clearRecentSearches() },
                        onProductClick = { navController.navigate(Routes.productDetail(it)) },
                        onPanditClick = { navController.navigate(Routes.panditDetail(it)) },
                        onPujaClick = { navController.navigate(Routes.pujaDetail(it)) },
                        onConsultancyClick = { navController.navigate(Routes.consultancyDetail(it)) }
                    )
                }

                // PRODUCT LISTING
                composable(
                    route = Routes.PRODUCTS,
                    arguments = listOf(
                        navArgument("category") { type = NavType.StringType },
                        navArgument("subcategory") { type = NavType.StringType }
                    )
                ) { backStack ->
                    val cat = backStack.arguments?.getString("category")
                    val sub = backStack.arguments?.getString("subcategory")
                    ProductListingScreen(
                        uiState = uiState,
                        initialCategoryId = cat?.takeIf { it != "all" },
                        initialSubcategory = sub?.takeIf { it != "all" },
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onProductClick = { navController.navigate(Routes.productDetail(it)) },
                        onToggleWishlist = { viewModel.toggleWishlist(it) },
                        onAddToCart = { viewModel.addToCart(it) }
                    )
                }

                // PRODUCT DETAIL
                composable(
                    route = Routes.PRODUCT_DETAIL,
                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                ) { backStack ->
                    val productId = backStack.arguments?.getString("productId")
                    val product = uiState.products.find { it.id == productId }
                    ProductDetailScreen(
                        product = product,
                        isWishlisted = productId in uiState.wishlistIds,
                        cartCount = uiState.totalCartCount,
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onToggleWishlist = { viewModel.toggleWishlist(it) },
                        onAddToCart = { viewModel.addToCart(it) },
                        onBuyNow = { p ->
                            if (viewModel.startBuyNow(p)) {
                                navController.navigate(Routes.addresses(checkoutMode = true))
                            }
                        }
                    )
                }

                // SHOPPING CART
                composable(Routes.CART) {
                    CartScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onProductClick = { navController.navigate(Routes.productDetail(it)) },
                        onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                        onRemoveItem = { viewModel.removeFromCart(it) },
                        onSaveForLater = { viewModel.saveForLater(it) },
                        onMoveSavedToCart = { viewModel.addToCart(it) },
                        onProceedToCheckout = {
                            viewModel.clearBuyNow()
                            navController.navigate(Routes.addresses(checkoutMode = true))
                        },
                        onExploreProducts = { navController.navigate(Routes.products("all")) }
                    )
                }

                // DELIVERY ADDRESSES
                composable(
                    route = Routes.ADDRESSES,
                    arguments = listOf(navArgument("checkoutMode") { type = NavType.BoolType })
                ) { backStack ->
                    val checkoutMode = backStack.arguments?.getBoolean("checkoutMode") ?: false
                    DeliveryAddressScreen(
                        uiState = uiState,
                        isCheckoutMode = checkoutMode,
                        onBack = { navController.popBackStack() },
                        onSelectAddress = { viewModel.selectAddress(it) },
                        onSaveAddress = { viewModel.saveAddress(it) },
                        onDeleteAddress = { viewModel.deleteAddress(it) },
                        onSetDefault = { viewModel.setDefaultAddress(it) },
                        onContinueToCheckout = { navController.navigate(Routes.CHECKOUT) }
                    )
                }

                // CHECKOUT (COD ONLY)
                composable(Routes.CHECKOUT) {
                    CheckoutScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onChangeAddress = { navController.popBackStack() },
                        onPlaceOrder = {
                            viewModel.placeCodOrder { order ->
                                navController.navigate(Routes.orderSuccess(order.id)) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                }
                            }
                        },
                        onApplyCoupon = { viewModel.applyCouponCode(it) },
                        onRemoveCoupon = { viewModel.removeCoupon() }
                    )
                }

                // ORDER SUCCESS
                composable(
                    route = Routes.ORDER_SUCCESS,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStack ->
                    val orderId = backStack.arguments?.getString("orderId")
                    val order = uiState.orders.find { it.id == orderId }
                    OrderSuccessScreen(
                        order = order,
                        onTrackOrder = { id ->
                            navController.navigate(Routes.orderTracking(id)) {
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        onContinueShopping = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                // ORDER TRACKING
                composable(
                    route = Routes.ORDER_TRACKING,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStack ->
                    val orderId = backStack.arguments?.getString("orderId")
                    val order = uiState.orders.find { it.id == orderId }
                    OrderTrackingScreen(
                        order = order,
                        onBack = { navigateBackOrHome() }
                    )
                }

                // PANDIT DETAIL & BOOKING
                composable(
                    route = Routes.PANDIT_DETAIL,
                    arguments = listOf(navArgument("panditId") { type = NavType.StringType })
                ) { backStack ->
                    val pandit = uiState.pandits.find { it.id == backStack.arguments?.getString("panditId") }
                    PanditDetailScreen(
                        pandit = pandit,
                        onBack = { navController.popBackStack() },
                        onBookPandit = { navController.navigate(Routes.panditBooking(it)) }
                    )
                }

                composable(
                    route = Routes.PANDIT_BOOKING,
                    arguments = listOf(navArgument("panditId") { type = NavType.StringType })
                ) { backStack ->
                    val pandit = uiState.pandits.find { it.id == backStack.arguments?.getString("panditId") }
                    PanditBookingFormScreen(
                        pandit = pandit,
                        userProfile = uiState.userProfile,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = { p, name, mobile, email, pujaType, date, time, city, st, pin, addr, part, lang, req, locPref, samagri ->
                            viewModel.submitPanditBooking(p, name, mobile, email, pujaType, date, time, city, st, pin, addr, part, lang, req, locPref, samagri) {
                                navController.navigate(Routes.BOOKING_CONFIRMATION) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                }
                            }
                        }
                    )
                }

                // PANDIT JI PARTNER PORTAL (Login, Registration Form & Post-Login Screenshot Dashboard)
                composable(
                    route = Routes.PANDIT_PORTAL,
                    arguments = listOf(navArgument("register") {
                        type = NavType.BoolType
                        defaultValue = false
                    })
                ) { backStack ->
                    val openReg = backStack.arguments?.getBoolean("register") ?: false
                    PanditJiStandaloneApp(
                        viewModel = viewModel,
                        openRegistrationInitially = openReg,
                        onBack = { navigateBackOrHome() },
                        onAfterSignOut = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // PUJA & KATHA
                composable(Routes.PUJA_KATHA) {
                    PujaKathaListingScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onServiceClick = { navController.navigate(Routes.pujaDetail(it)) }
                    )
                }

                composable(
                    route = Routes.PUJA_DETAIL,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                ) { backStack ->
                    val id = backStack.arguments?.getString("serviceId")
                    val service = uiState.pujaServices.find { it.id == id }
                    val related = uiState.pujaServices.filter { it.id != id }.take(4)
                    PujaKathaDetailScreen(
                        service = service,
                        relatedServices = related,
                        onBack = { navController.popBackStack() },
                        onBookPuja = { navController.navigate(Routes.pujaBooking(it)) },
                        onRelatedClick = { navController.navigate(Routes.pujaDetail(it)) }
                    )
                }

                composable(
                    route = Routes.PUJA_BOOKING,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                ) { backStack ->
                    val service = uiState.pujaServices.find { it.id == backStack.arguments?.getString("serviceId") }
                    PujaBookingFormScreen(
                        service = service,
                        userProfile = uiState.userProfile,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = { s, name, mobile, email, date, time, city, st, pin, addr, part, instr, samagri ->
                            viewModel.submitPujaBooking(s, name, mobile, email, date, time, city, st, pin, addr, part, instr, samagri) {
                                navController.navigate(Routes.BOOKING_CONFIRMATION) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                }
                            }
                        }
                    )
                }

                // EXPERT CONSULTANCY
                composable(Routes.CONSULTANCY) {
                    ConsultancyListingScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onCartClick = { navController.navigate(Routes.CART) },
                        onServiceClick = { navController.navigate(Routes.consultancyDetail(it)) }
                    )
                }

                composable(
                    route = Routes.CONSULTANCY_DETAIL,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                ) { backStack ->
                    val service = uiState.consultancyServices.find { it.id == backStack.arguments?.getString("serviceId") }
                    ConsultancyDetailScreen(
                        service = service,
                        onBack = { navController.popBackStack() },
                        onBookConsultation = { navController.navigate(Routes.consultancyBooking(it)) }
                    )
                }

                composable(
                    route = Routes.CONSULTANCY_BOOKING,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                ) { backStack ->
                    val service = uiState.consultancyServices.find { it.id == backStack.arguments?.getString("serviceId") }
                    ConsultancyBookingFormScreen(
                        service = service,
                        userProfile = uiState.userProfile,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = { s, name, mobile, email, dob, timeBirth, place, mode, date, time, info ->
                            viewModel.submitConsultancyBooking(s, name, mobile, email, dob, timeBirth, place, mode, date, time, info) {
                                navController.navigate(Routes.BOOKING_CONFIRMATION) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                }
                            }
                        }
                    )
                }

                // SHARED BOOKING CONFIRMATION
                composable(Routes.BOOKING_CONFIRMATION) {
                    BookingConfirmationScreen(
                        confirmation = uiState.latestConfirmation,
                        onViewBookings = { tab ->
                            navController.navigate(Routes.ordersBookings(tab)) {
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        onBackHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                // PROFILE & HISTORY
                composable(Routes.EDIT_PROFILE) {
                    EditProfileScreen(
                        userProfile = uiState.userProfile,
                        onBack = { navController.popBackStack() },
                        onSave = { name, mobile, email, avatar ->
                            viewModel.updateProfile(name, mobile, email, avatar) {
                                navController.popBackStack()
                            }
                        }
                    )
                }

                composable(
                    route = Routes.ORDERS_BOOKINGS,
                    arguments = listOf(
                        navArgument("tab") { type = NavType.IntType },
                        navArgument("highlightId") {
                            type = NavType.StringType
                            defaultValue = ""
                            nullable = true
                        }
                    )
                ) { backStack ->
                    val tab = backStack.arguments?.getInt("tab") ?: 0
                    val highlightId = backStack.arguments?.getString("highlightId")?.takeIf { it.isNotBlank() }
                    OrdersAndBookingsScreen(
                        uiState = uiState,
                        initialTab = tab,
                        highlightItemId = highlightId,
                        onBack = { navigateBackOrHome() },
                        onTrackOrder = { navController.navigate(Routes.orderTracking(it)) },
                        onExploreHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = uiState.notifications,
                        onBack = { navigateBackOrHome() },
                        onMarkRead = { viewModel.markNotificationRead(it) },
                        onMarkAllRead = { viewModel.markAllNotificationsRead() },
                        onNotificationClick = { notif -> openNotificationTarget(notif) },
                        onExploreStore = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(
                    route = Routes.INFO_PAGE,
                    arguments = listOf(navArgument("type") { type = NavType.StringType })
                ) { backStack ->
                    val type = backStack.arguments?.getString("type") ?: "about"
                    StaticInfoScreen(
                        pageType = type,
                        onBack = { navController.popBackStack() }
                    )
                }

                // STORE OWNER BUILT-IN LIVE SELLER ADMIN PANEL
                composable(Routes.SELLER_ADMIN) {
                    SellerAdminScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onTestLiveSync = { viewModel.adminTestLiveSync() },
                        onPublishFullCatalog = { viewModel.adminPublishFullCatalog() },
                        onSaveProduct = { product, onDone -> viewModel.adminSaveProduct(product, onDone) },
                        onDeleteProduct = { viewModel.adminDeleteProduct(it) },
                        onSaveCategory = { cat, onDone -> viewModel.adminSaveCategory(cat, onDone) },
                        onDeleteCategory = { viewModel.adminDeleteCategory(it) },
                        onSaveBanner = { banner, onDone -> viewModel.adminSaveBanner(banner, onDone) },
                        onDeleteBanner = { viewModel.adminDeleteBanner(it) },
                        onSaveSettings = { viewModel.adminSaveStoreSettings(it) },
                        onRefreshOrders = { viewModel.adminRefreshOrders() },
                        onUpdateOrderStatus = { uid, oid, step, status ->
                            viewModel.adminUpdateOrderStatus(uid, oid, step, status)
                        },
                        onClearAdminStatus = { viewModel.clearAdminStatus() }
                    )
                }
            }

            // Floating Live Confirmation Banner (Order / Booking updates from Admin Backend)
            AnimatedVisibility(
                visible = uiState.latestLiveAlert != null &&
                    currentRoute != Routes.SPLASH &&
                    currentRoute != Routes.NOTIFICATIONS,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                uiState.latestLiveAlert?.let { alert ->
                    LiveNotificationBanner(
                        notification = alert,
                        onOpen = {
                            val opened = openNotificationTarget(alert)
                            if (!opened && currentRoute != Routes.NOTIFICATIONS) {
                                navController.navigate(Routes.NOTIFICATIONS) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onDismiss = { viewModel.dismissLiveAlert() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveNotificationBanner(
    notification: AppNotification,
    onOpen: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("live_notification_banner"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DeepMaroon),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        border = BorderStroke(1.dp, GoldenAccent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SaffronSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = "New Confirmation Alert",
                    tint = DeepMaroon,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmCream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = onOpen,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("View", color = SaffronSoft, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss notification",
                    tint = WarmCream,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
