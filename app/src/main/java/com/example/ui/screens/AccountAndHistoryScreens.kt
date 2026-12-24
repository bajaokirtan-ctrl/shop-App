package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

private val avatarPalette = listOf(
    DeepMaroon to PureWhite,
    PremiumSaffron to PureWhite,
    GoldenAccent to PureWhite,
    SuccessGreen to PureWhite
)

@Composable
fun AccountScreen(
    uiState: SpiritualShopUiState,
    onEditProfile: () -> Unit,
    onOpenOrdersTab: (Int) -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenInfoPage: (String) -> Unit,
    onOpenSellerAdmin: () -> Unit = {},
    onOpenPanditPortal: (register: Boolean) -> Unit = {},
    onSignIn: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = uiState.userProfile
    val initials = profile.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "TS" }
    val (bgColor, fgColor) = avatarPalette[profile.avatarIndex % avatarPalette.size]

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "My Account",
                subtitle = "The Spiritual Shop Profile",
                cartCount = uiState.totalCartCount,
                onCartClick = onOpenCart
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .border(2.dp, GoldenAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, style = MaterialTheme.typography.headlineSmall, color = fgColor, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.isSignedIn) profile.fullName else "Guest Devotee",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepMaroon
                            )
                            if (profile.isSignedIn) {
                                if (profile.mobile.isNotBlank()) {
                                    Text("+91 ${profile.mobile}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                                }
                                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else {
                                Text("Sign in to sync your orders, wishlist & bookings", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                        }
                        OutlinedButton(
                            onClick = if (profile.isSignedIn) onEditProfile else onSignIn,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DeepMaroon),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (profile.isSignedIn) "Edit" else "Sign In", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Show Pandit Dashboard shortcut ONLY if this signed-in account is already a registered Pandit Ji
            val panditApp = uiState.panditApplication
            if (profile.isSignedIn && panditApp != null) {
                item {
                    val isApprovedPandit = panditApp.verificationStatus == PanditVerificationStatus.APPROVED
                    Card(
                        onClick = { onOpenPanditPortal(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_pandit_portal_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.3.dp, if (isApprovedPandit && panditApp.isLiveOnline) SuccessGreen else PremiumSaffron)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SaffronSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(24.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "My Pandit Ji Dashboard",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isApprovedPandit) {
                                        "${if (panditApp.isLiveOnline) "● LIVE" else "Offline"} • ${uiState.pendingPanditRequestsCount} new Puja request(s)"
                                    } else {
                                        "Status: ${panditApp.verificationStatus.label}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isApprovedPandit && panditApp.isLiveOnline) SuccessGreen else MutedText
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Open Pandit Dashboard", tint = DeepMaroon)
                        }
                    }
                }
            }

            // Store Owner Live Seller Admin Card (Visible ONLY to verified store owner email)
            if (uiState.isStoreOwner) {
                item {
                    Card(
                        onClick = onOpenSellerAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_seller_admin_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepMaroon),
                        border = BorderStroke(1.5.dp, GoldenAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldenAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Storefront,
                                    contentDescription = "Seller Admin Panel",
                                    tint = DeepMaroon,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Seller Admin Panel (Live Sync)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Update prices, photos, categories, banners & orders live — pre-connected to Firebase",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmCream
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Seller Admin Panel",
                                tint = GoldenAccent
                            )
                        }
                    }
                }
            }

            // Group 1: Shopping & Profile
            item {
                AccountOptionGroup(title = "Shopping & Personal") {
                    AccountMenuItem(Icons.Outlined.Person, "My Profile", "Edit name, phone, email & avatar", onClick = onEditProfile)
                    AccountMenuItem(Icons.Outlined.LocalShipping, "My Orders", "${uiState.orders.size} order(s) • Track COD orders", onClick = { onOpenOrdersTab(0) })
                    AccountMenuItem(Icons.Outlined.FavoriteBorder, "My Wishlist", "${uiState.wishlistIds.size} saved spiritual items", onClick = onOpenWishlist)
                    AccountMenuItem(Icons.Outlined.ShoppingBag, "My Cart", "${uiState.totalCartCount} item(s) in bag", onClick = onOpenCart)
                    AccountMenuItem(Icons.Outlined.LocationOn, "My Saved Addresses", "${uiState.addresses.size} saved address(es)", onClick = onOpenAddresses, showDivider = false)
                }
            }

            // Group 2: Spiritual Services Bookings
            item {
                AccountOptionGroup(title = "My Service Bookings") {
                    AccountMenuItem(Icons.Outlined.SelfImprovement, "My Pandit Bookings", "${uiState.panditBookings.size} booking(s)", onClick = { onOpenOrdersTab(1) })
                    AccountMenuItem(Icons.Outlined.LocalFireDepartment, "My Puja & Katha Bookings", "${uiState.pujaBookings.size} booking(s)", onClick = { onOpenOrdersTab(2) })
                    AccountMenuItem(Icons.Outlined.AutoAwesome, "My Consultancy Bookings", "${uiState.consultancyBookings.size} consultation(s)", onClick = { onOpenOrdersTab(3) }, showDivider = false)
                }
            }

            // Group 3: Updates & Support
            item {
                AccountOptionGroup(title = "Updates, Support & Legal") {
                    AccountMenuItem(
                        icon = Icons.Outlined.Notifications,
                        title = "Notifications",
                        subtitle = if (uiState.unreadNotificationCount > 0) "${uiState.unreadNotificationCount} unread alerts" else "All caught up",
                        badgeCount = uiState.unreadNotificationCount,
                        onClick = onOpenNotifications
                    )
                    AccountMenuItem(Icons.AutoMirrored.Outlined.HelpOutline, "Help & Support", "FAQs & Pan India customer assistance", onClick = { onOpenInfoPage("help") })
                    AccountMenuItem(Icons.Outlined.Info, "About The Spiritual Shop", "Our heritage, mission & brand identity", onClick = { onOpenInfoPage("about") })
                    AccountMenuItem(Icons.Outlined.PrivacyTip, "Privacy Policy", "How we protect your privacy & cloud data", onClick = { onOpenInfoPage("privacy") })
                    AccountMenuItem(Icons.Outlined.Description, "Terms & Conditions", "Usage & service terms", onClick = { onOpenInfoPage("terms") }, showDivider = false)
                }
            }

            // Logout / Sign In
            item {
                OutlinedButton(
                    onClick = if (profile.isSignedIn) onLogout else onSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("account_logout_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, if (profile.isSignedIn) WishlistRed else DeepMaroon)
                ) {
                    Icon(
                        imageVector = if (profile.isSignedIn) Icons.AutoMirrored.Outlined.Logout else Icons.Outlined.Login,
                        contentDescription = null,
                        tint = if (profile.isSignedIn) WishlistRed else DeepMaroon
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (profile.isSignedIn) "Sign Out" else "Sign In / Create Account",
                        color = if (profile.isSignedIn) WishlistRed else DeepMaroon,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            item {
                DemoNoticeBanner(
                    if (profile.isSignedIn) "Synced with Firebase Cloud • The Spiritual Shop (Pan India)"
                    else "Browse mode • Sign in to save your cart, orders & bookings"
                )
            }
        }
    }
}

@Composable
private fun AccountOptionGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MutedText, modifier = Modifier.padding(start = 4.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, DividerWarm)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeCount: Int = 0,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WarmCream),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = DarkText, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (badgeCount > 0) {
                Badge(containerColor = DeepMaroon, contentColor = PureWhite) {
                    Text(badgeCount.toString())
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GoldenAccent)
        }
        if (showDivider) {
            HorizontalDivider(color = DividerWarm, modifier = Modifier.padding(horizontal = 14.dp))
        }
    }
}

@Composable
fun EditProfileScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {
    var fullName by remember { mutableStateOf(userProfile.fullName) }
    var mobile by remember { mutableStateOf(userProfile.mobile) }
    var email by remember { mutableStateOf(userProfile.email) }
    var avatarIdx by remember { mutableIntStateOf(userProfile.avatarIndex) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val initials = fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "TS" }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "Edit Profile", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar Placeholder Selector (UI only)
            val (bg, fg) = avatarPalette[avatarIdx % avatarPalette.size]
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(2.5.dp, GoldenAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(initials, style = MaterialTheme.typography.headlineLarge, color = fg)
            }

            Text("Choose Profile Avatar Colour (UI Only)", style = MaterialTheme.typography.labelMedium, color = MutedText)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                avatarPalette.forEachIndexed { idx, (color, _) ->
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (avatarIdx == idx) 3.dp else 1.dp, if (avatarIdx == idx) DarkText else GoldenBorder, CircleShape)
                            .clickable { avatarIdx = idx }
                    )
                }
            }

            OutlinedTextField(
                value = fullName, onValueChange = { fullName = it; errorMsg = null },
                label = { Text("Full Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = mobile, onValueChange = { if (it.length <= 10 && it.all(Char::isDigit)) mobile = it; errorMsg = null },
                label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email, onValueChange = { email = it; errorMsg = null },
                label = { Text("Email Address *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
            }

            Button(
                onClick = {
                    when {
                        fullName.isBlank() -> errorMsg = "Name cannot be empty."
                        mobile.length != 10 -> errorMsg = "Enter a valid 10-digit mobile number."
                        !email.contains("@") -> errorMsg = "Enter a valid email address."
                        else -> onSave(fullName, mobile, email, avatarIdx)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("edit_profile_save_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text("Save Profile Changes", color = PureWhite, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersAndBookingsScreen(
    uiState: SpiritualShopUiState,
    initialTab: Int,
    highlightItemId: String? = null,
    onBack: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onExploreHome: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf("Orders", "Pandit Ji", "Puja & Katha", "Consultancy")

    var orderFilter by remember { mutableStateOf(OrderCategoryStatus.ACTIVE) }
    var panditFilter by remember { mutableStateOf(BookingStatus.UPCOMING) }
    var pujaFilterIndex by remember { mutableIntStateOf(0) } // 0: Upcoming, 1: Completed, 2: History
    var consultFilterIndex by remember { mutableIntStateOf(0) }

    var detailSheetTitle by remember { mutableStateOf<String?>(null) }
    var detailSheetLines by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var handledHighlightId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(
        highlightItemId,
        uiState.orders,
        uiState.panditBookings,
        uiState.pujaBookings,
        uiState.consultancyBookings
    ) {
        val targetId = highlightItemId?.trim().orEmpty()
        if (targetId.isBlank() || targetId == handledHighlightId) return@LaunchedEffect

        uiState.orders.firstOrNull { it.id.equals(targetId, ignoreCase = true) }?.let { order ->
            selectedTab = 0
            orderFilter = order.status
            handledHighlightId = targetId
            return@LaunchedEffect
        }

        uiState.panditBookings.firstOrNull { it.id.equals(targetId, ignoreCase = true) }?.let { b ->
            selectedTab = 1
            panditFilter = b.status
            detailSheetTitle = "Pandit Booking #${b.id}"
            detailSheetLines = listOf(
                "Status" to b.status.label,
                "Pandit Ji" to b.panditName,
                "Ceremony" to b.pujaType,
                "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                "Venue" to "${b.locationPreference.label} — ${b.address}, ${b.city}, ${b.state} - ${b.pinCode}",
                "Package" to b.samagriOption.label,
                "Language" to b.languagePreference,
                "Participants" to b.participants,
                "Estimated Total" to formatInr(b.totalAmount)
            )
            handledHighlightId = targetId
            return@LaunchedEffect
        }

        uiState.pujaBookings.firstOrNull { it.id.equals(targetId, ignoreCase = true) }?.let { b ->
            selectedTab = 2
            pujaFilterIndex = when (b.status) {
                BookingStatus.UPCOMING, BookingStatus.CONFIRMED -> 0
                BookingStatus.COMPLETED -> 1
                BookingStatus.CANCELLED -> 2
            }
            detailSheetTitle = "Puja & Katha #${b.id}"
            detailSheetLines = listOf(
                "Status" to b.status.label,
                "Service" to b.serviceName,
                "Package" to b.samagriOption.label,
                "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                "Address" to "${b.address}, ${b.city}, ${b.state} - ${b.pinCode}",
                "Participants" to b.participants,
                "Estimated Amount" to formatInr(b.totalEstimatedAmount)
            )
            handledHighlightId = targetId
            return@LaunchedEffect
        }

        uiState.consultancyBookings.firstOrNull { it.id.equals(targetId, ignoreCase = true) }?.let { b ->
            selectedTab = 3
            consultFilterIndex = when (b.status) {
                BookingStatus.UPCOMING, BookingStatus.CONFIRMED -> 0
                BookingStatus.COMPLETED -> 1
                BookingStatus.CANCELLED -> 2
            }
            detailSheetTitle = "Consultancy #${b.id}"
            detailSheetLines = listOf(
                "Status" to b.status.label,
                "Service" to b.serviceName,
                "Expert" to b.expertName,
                "Mode" to b.consultationMode.label,
                "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                "Birth Details" to "${b.dateOfBirth.ifBlank { "N/A" }} • ${b.birthTime.ifBlank { "" }} ${b.birthPlace}",
                "Fee" to formatInr(b.fee)
            )
            handledHighlightId = targetId
            return@LaunchedEffect
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "My Orders & Bookings", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = IvoryWhite,
                contentColor = DeepMaroon,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) DeepMaroon else MutedText
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                // TAB 0: SHOPPING ORDERS
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OrderCategoryStatus.entries.forEach { st ->
                            FilterChip(
                                selected = orderFilter == st,
                                onClick = { orderFilter = st },
                                label = { Text("${st.label} Orders") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                            )
                        }
                    }
                    val filteredOrders = uiState.orders.filter { it.status == orderFilter }
                    if (filteredOrders.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.LocalShipping,
                            title = "No ${orderFilter.label} Orders",
                            subtitle = "Your ${orderFilter.label.lowercase()} spiritual shopping orders will appear here.",
                            ctaText = "Shop Sacred Products",
                            onCtaClick = onExploreHome,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredOrders, key = { it.id }) { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, GoldenBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(order.id, style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                            StatusChip(order.currentStep.label, if (order.status == OrderCategoryStatus.CANCELLED) WishlistRed else SuccessGreen)
                                        }
                                        Text("${order.items.sumOf { it.quantity }} item(s) • Ordered on ${order.orderDate}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text(
                                            order.items.joinToString(", ") { it.product.name },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DarkText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        HorizontalDivider(color = DividerWarm)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(order.paymentMethod, style = MaterialTheme.typography.labelSmall, color = MutedText)
                                                Text(formatInr(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = { onTrackOrder(order.id) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                                            ) {
                                                Text("Track Order", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: PANDIT BOOKINGS
                1 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BookingStatus.entries.forEach { st ->
                            FilterChip(
                                selected = panditFilter == st,
                                onClick = { panditFilter = st },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                            )
                        }
                    }
                    val filtered = uiState.panditBookings.filter { it.status == panditFilter }
                    if (filtered.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.SelfImprovement,
                            title = "No ${panditFilter.label} Pandit Bookings",
                            subtitle = "Book experienced Vedic Pandits for home or temple ceremonies across India.",
                            ctaText = "Explore Pandits",
                            onCtaClick = onExploreHome,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { b ->
                                BookingSummaryCard(
                                    bookingId = b.id,
                                    statusText = b.status.label,
                                    statusColor = when (b.status) {
                                        BookingStatus.CANCELLED -> WishlistRed
                                        BookingStatus.UPCOMING -> PremiumSaffron
                                        BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> SuccessGreen
                                    },
                                    imageRes = b.panditImageRes,
                                    title = b.panditName,
                                    subtitle = "${b.pujaType} • ${b.preferredDate}, ${b.preferredTime}",
                                    locationOrMode = "${b.locationPreference.label} • ${b.city}",
                                    amount = b.totalAmount,
                                    onCancel = null,
                                    onViewDetails = {
                                        detailSheetTitle = "Pandit Booking #${b.id}"
                                        detailSheetLines = listOf(
                                            "Pandit Ji" to b.panditName,
                                            "Ceremony" to b.pujaType,
                                            "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                                            "Venue" to "${b.locationPreference.label} — ${b.address}, ${b.city}, ${b.state} - ${b.pinCode}",
                                            "Package" to b.samagriOption.label,
                                            "Language" to b.languagePreference,
                                            "Participants" to b.participants,
                                            "Estimated Total" to formatInr(b.totalAmount)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // TAB 2: PUJA & KATHA BOOKINGS
                2 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Upcoming", "Completed", "All History").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = pujaFilterIndex == idx,
                                onClick = { pujaFilterIndex = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                            )
                        }
                    }
                    val filtered = when (pujaFilterIndex) {
                        0 -> uiState.pujaBookings.filter { it.status == BookingStatus.UPCOMING || it.status == BookingStatus.CONFIRMED }
                        1 -> uiState.pujaBookings.filter { it.status == BookingStatus.COMPLETED }
                        else -> uiState.pujaBookings
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.LocalFireDepartment,
                            title = "No Puja & Katha Bookings",
                            subtitle = "Arrange Bhagwat Katha, Sundarkand Path, Griha Pravesh & more.",
                            ctaText = "Explore Puja Services",
                            onCtaClick = onExploreHome,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { b ->
                                BookingSummaryCard(
                                    bookingId = b.id,
                                    statusText = b.status.label,
                                    statusColor = when (b.status) {
                                        BookingStatus.CANCELLED -> WishlistRed
                                        BookingStatus.UPCOMING -> PremiumSaffron
                                        BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> SuccessGreen
                                    },
                                    imageRes = b.serviceImageRes,
                                    title = b.serviceName,
                                    subtitle = "${b.preferredDate} • ${b.preferredTime}",
                                    locationOrMode = "${b.samagriOption.label} • ${b.city}",
                                    amount = b.totalEstimatedAmount,
                                    onCancel = null,
                                    onViewDetails = {
                                        detailSheetTitle = "Puja & Katha #${b.id}"
                                        detailSheetLines = listOf(
                                            "Service" to b.serviceName,
                                            "Package" to b.samagriOption.label,
                                            "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                                            "Address" to "${b.address}, ${b.city}, ${b.state} - ${b.pinCode}",
                                            "Participants" to b.participants,
                                            "Estimated Amount" to formatInr(b.totalEstimatedAmount)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // TAB 3: CONSULTANCY BOOKINGS
                3 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Upcoming", "Completed", "All History").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = consultFilterIndex == idx,
                                onClick = { consultFilterIndex = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                            )
                        }
                    }
                    val filtered = when (consultFilterIndex) {
                        0 -> uiState.consultancyBookings.filter { it.status == BookingStatus.UPCOMING || it.status == BookingStatus.CONFIRMED }
                        1 -> uiState.consultancyBookings.filter { it.status == BookingStatus.COMPLETED }
                        else -> uiState.consultancyBookings
                    }
                    if (filtered.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.AutoAwesome,
                            title = "No Consultancy Bookings",
                            subtitle = "Schedule a Vedic Astrology, Numerology, Tarot or Vastu consultation.",
                            ctaText = "Explore Consultancy",
                            onCtaClick = onExploreHome,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { b ->
                                BookingSummaryCard(
                                    bookingId = b.id,
                                    statusText = b.status.label,
                                    statusColor = when (b.status) {
                                        BookingStatus.CANCELLED -> WishlistRed
                                        BookingStatus.UPCOMING -> PremiumSaffron
                                        BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> SuccessGreen
                                    },
                                    imageRes = b.serviceImageRes,
                                    title = b.serviceName,
                                    subtitle = "${b.preferredDate} at ${b.preferredTime}",
                                    locationOrMode = "${b.consultationMode.label} • ${b.expertName}",
                                    amount = b.fee,
                                    onCancel = null,
                                    onViewDetails = {
                                        detailSheetTitle = "Consultancy #${b.id}"
                                        detailSheetLines = listOf(
                                            "Service" to b.serviceName,
                                            "Expert" to b.expertName,
                                            "Mode" to b.consultationMode.label,
                                            "Schedule" to "${b.preferredDate} at ${b.preferredTime}",
                                            "Birth Details" to "${b.dateOfBirth.ifBlank { "N/A" }} • ${b.birthTime.ifBlank { "" }} ${b.birthPlace}",
                                            "Fee" to formatInr(b.fee)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (detailSheetTitle != null) {
        ModalBottomSheet(
            onDismissRequest = { detailSheetTitle = null },
            containerColor = IvoryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(detailSheetTitle!!, style = MaterialTheme.typography.headlineSmall, color = DeepMaroon)
                HorizontalDivider(color = DividerWarm)
                detailSheetLines.forEach { (k, v) ->
                    SummaryLine(k, v)
                }
                Spacer(modifier = Modifier.height(6.dp))
                DemoNoticeBanner("Booking record synced securely with Firebase Cloud")
                Button(
                    onClick = { detailSheetTitle = null },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text("Close", color = PureWhite)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.14f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun BookingSummaryCard(
    bookingId: String,
    statusText: String,
    statusColor: Color,
    imageRes: Int,
    title: String,
    subtitle: String,
    locationOrMode: String,
    amount: Int,
    onCancel: (() -> Unit)? = null,
    onViewDetails: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GoldenBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(bookingId, style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                StatusChip(statusText, statusColor)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = DarkText, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Text(locationOrMode, style = MaterialTheme.typography.labelSmall, color = GoldenAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider(color = DividerWarm)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(formatInr(amount), style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (onCancel != null) {
                        TextButton(onClick = onCancel) { Text("Cancel", color = WishlistRed) }
                    }
                    Button(
                        onClick = onViewDetails,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("View Details", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Boolean,
    onExploreStore: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedNotification by remember { mutableStateOf<AppNotification?>(null) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Notifications",
                subtitle = "Order & booking updates",
                onBack = onBack,
                actions = {
                    if (notifications.any { !it.isRead }) {
                        TextButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("mark_all_notifications_read")
                        ) {
                            Text("Mark all read", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No notifications yet.", color = MutedText)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    DemoNoticeBanner("Live Notifications • Tap any alert to open your order or booking")
                }
                items(notifications, key = { it.id }) { notif ->
                    val actionHint = remember(notif.category, notif.title, notif.message) {
                        val combined = "${notif.category} ${notif.title} ${notif.message}".lowercase()
                        when {
                            combined.contains("tss-ord-") || combined.contains("order") || combined.contains("delivered") || combined.contains("shipped") -> "Tap to track order"
                            combined.contains("tss-pnd-") || combined.contains("pandit") -> "Tap to view Pandit booking"
                            combined.contains("tss-puj-") || combined.contains("puja") || combined.contains("katha") -> "Tap to view Puja booking"
                            combined.contains("tss-con-") || combined.contains("consult") || combined.contains("astrology") || combined.contains("vastu") -> "Tap to view Consultancy"
                            else -> "Tap to read details"
                        }
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notification_card_${notif.id}")
                            .clickable {
                                onMarkRead(notif.id)
                                val navigated = onNotificationClick(notif)
                                if (!navigated) {
                                    selectedNotification = notif
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (notif.isRead) PureWhite else SaffronSoft.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, if (notif.isRead) DividerWarm else GoldenBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (notif.isRead) WarmCream else DeepMaroon),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (notif.isRead) DeepMaroon else PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(notif.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = PremiumSaffron, fontWeight = FontWeight.Bold)
                                    Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = DarkText, fontWeight = FontWeight.Bold)
                                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Text(
                                    text = actionHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open notification",
                                tint = DeepMaroon,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    selectedNotification?.let { notif ->
        ModalBottomSheet(
            onDismissRequest = { selectedNotification = null },
            containerColor = IvoryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(notif.category.ifBlank { "Update" }.uppercase(), PremiumSaffron)
                    Text(notif.timeAgo, style = MaterialTheme.typography.labelMedium, color = MutedText)
                }
                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepMaroon,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(color = DividerWarm)
                Text(
                    text = notif.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { selectedNotification = null },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("notification_detail_close_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldenBorder)
                    ) {
                        Text("Close", color = DeepMaroon)
                    }
                    Button(
                        onClick = {
                            selectedNotification = null
                            onExploreStore()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("notification_detail_explore_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Explore Store", color = PureWhite)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun StaticInfoScreen(
    pageType: String,
    onBack: () -> Unit
) {
    val title = when (pageType) {
        "help" -> "Help & Support"
        "about" -> "About The Spiritual Shop"
        "privacy" -> "Privacy Policy"
        else -> "Terms & Conditions"
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = title, onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (pageType) {
                "about" -> {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandLogoImage(height = 126.dp, showCardFrame = true)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("The Spiritual Shop", style = MaterialTheme.typography.headlineMedium, color = DeepMaroon)
                        Text(
                            text = stringResource(R.string.app_tagline),
                            fontFamily = DevanagariFontFamily,
                            fontSize = 14.sp,
                            color = PremiumSaffron,
                            textAlign = TextAlign.Center
                        )
                    }
                    InfoSectionCard("Our Sacred Mission") {
                        Text(
                            "The Spiritual Shop brings together authentic Indian puja samagri, sacred spiritual gifts, Pan India Pandit Ji bookings, complete Puja & Katha arrangements, and Vedic spiritual consultancy inside one serene, trustworthy marketplace.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText
                        )
                    }
                    InfoSectionCard("What We Offer Across India") {
                        Text(
                            "• Authentic Puja Thalis, Copper Kalash, Pure Bhimseni Camphor & Havan Samagri\n• Certified Rudraksha, Natural Crystal Bracelets, Yantras & Handcrafted Idols\n• Luxury Festive & Housewarming Spiritual Gift Hampers\n• Experienced Vedic Pandits for Griha Pravesh, Satyanarayan Katha & Sanskars\n• Personalised Vedic Astrology, Numerology, Tarot & Vastu Shastra Consultations",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }

                "help" -> {
                    InfoSectionCard("Customer Care") {
                        Text(
                            "Pan India Devotee Support Hours:\nMonday – Sunday, 8:00 AM to 9:00 PM IST\n\nSupport Email: bajaokirtan@gmail.com\nFor order confirmation, cancellation or booking changes, please reach out to our team.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText
                        )
                    }
                    InfoSectionCard("Frequently Asked Questions") {
                        Text(
                            "1. How do I pay for orders?\nCash on Delivery (COD) is available so you can pay comfortably in cash upon delivery.\n\n2. Can I book a Pandit Ji with complete Puja Samagri?\nYes! Choose 'Pandit + Puja Samagri' or 'Complete Puja Arrangement' while filling the Pandit or Puja booking form.\n\n3. How will I know when my order or booking is confirmed?\nYou will receive an instant notification on your mobile as soon as our team confirms or updates your order or booking.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }

                "privacy" -> {
                    InfoSectionCard("Privacy Policy") {
                        Text(
                            "The Spiritual Shop respects your personal and spiritual privacy. Your profile details, delivery addresses, wishlist items, cart contents, orders, and booking requests are stored securely in Firebase Cloud with strict account-based access controls.\n\nYour contact details, addresses, and consultation information are used solely to fulfill your orders, arrange Pandit Ji services, and send live status notifications.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText
                        )
                    }
                }

                else -> {
                    InfoSectionCard("Terms & Conditions") {
                        Text(
                            "1. Orders & Fulfillment: All orders and service bookings placed through The Spiritual Shop are verified and confirmed by our store team. Live status updates and notifications are sent directly as your order progresses.\n\n2. Cash on Delivery (COD): Please ensure someone is available at the delivery address with the exact payable amount upon delivery.\n\n3. Spiritual Guidance Disclaimer: Vedic astrology, numerology, Vastu, and tarot consultations are intended for traditional cultural and spiritual guidance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText
                        )
                    }
                }
            }
        }
    }
}
