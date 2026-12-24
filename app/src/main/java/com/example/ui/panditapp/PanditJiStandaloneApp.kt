package com.example.ui.panditapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.*
import com.example.ui.components.formatInr
import com.example.ui.screens.PanditRegistrationFormCard
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.SpiritualShopUiState

/**
 * Root UI for the dedicated companion Android app: "The Spiritual Shop, Pandit Ji".
 * Connected live to both Devotee Users (The Spiritual Shop) and the Backend Admin Panel via Firestore.
 */
@Composable
fun PanditJiStandaloneApp(
    viewModel: AppViewModel,
    openRegistrationInitially: Boolean = false,
    onBack: (() -> Unit)? = null,
    onAfterSignOut: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSignedIn = uiState.userProfile.isSignedIn
    val realApp = uiState.panditApplication
    val hasRegisteredApplication = realApp != null

    // Graceful display profile so logging in ALWAYS opens the screenshot window immediately
    val app = remember(realApp, uiState.userProfile) {
        realApp ?: PanditApplication(
            firstName = uiState.userProfile.fullName.substringBefore(" ").ifBlank { "Pandit" },
            lastName = uiState.userProfile.fullName.substringAfter(" ", "").trim(),
            mobile = uiState.userProfile.mobile,
            email = uiState.userProfile.email,
            experienceYears = 7,
            acceptChats = true,
            acceptCalls = false,
            acceptVideoCalls = false,
            chatRate = 25,
            callRate = 0,
            videoCallRate = 15,
            verificationStatus = PanditVerificationStatus.PENDING,
            isLiveOnline = false
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Home, 1 = History, 2 = Profile
    var isHindi by remember { mutableStateOf(false) }

    // Modal sheet / dialog states
    var showGoLiveDialog by remember { mutableStateOf(false) }
    var showAvailabilityDialog by remember { mutableStateOf(false) }
    var showChatDiscountDialog by remember { mutableStateOf(false) }
    var showCallDiscountDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showQuickActionsDialog by remember { mutableStateOf(false) }
    var editingPendingRegistration by remember(openRegistrationInitially, isSignedIn, hasRegisteredApplication) {
        mutableStateOf(openRegistrationInitially && !hasRegisteredApplication && isSignedIn)
    }

    // Computed wallet earnings from confirmed/completed devotee bookings
    val walletBalance = remember(uiState.panditIncomingBookings) {
        uiState.panditIncomingBookings
            .filter { it.panditVerificationStatus == "CONFIRMED" || it.status == BookingStatus.CONFIRMED || it.status == BookingStatus.COMPLETED }
            .sumOf { it.panditCharges.takeIf { c -> c > 0 } ?: it.totalAmount }
    }

    val performSignOut: () -> Unit = {
        editingPendingRegistration = false
        if (onAfterSignOut != null) {
            viewModel.logout(onComplete = onAfterSignOut)
        } else {
            viewModel.logout()
        }
    }

    // Show Login / Registration screen ONLY when signed out OR when explicitly editing/completing registration
    if (!isSignedIn || editingPendingRegistration) {
        PanditJiAuthAndRegistrationScreen(
            uiState = uiState,
            existingApp = realApp,
            initialShowRegistration = openRegistrationInitially || editingPendingRegistration,
            isHindi = isHindi,
            isEditingExisting = editingPendingRegistration,
            onBack = onBack,
            onToggleLanguage = { isHindi = !isHindi },
            onCancelEdit = { editingPendingRegistration = false },
            onSignIn = { email, password -> viewModel.signIn(email, password) {} },
            onForgotPassword = { email, onSent -> viewModel.sendPasswordReset(email, onSent) },
            onSubmitRegistration = { panditApp, pwd ->
                viewModel.registerOrSubmitPanditApplication(panditApp, pwd) {
                    editingPendingRegistration = false
                    selectedTab = 0
                }
            },
            onSignOut = performSignOut,
            onClearMessages = { viewModel.clearPanditPortalFeedback() }
        )
        return
    }

    Scaffold(
        containerColor = PanditCreamBg,
        topBar = {
            // Exact screenshot top bar: Official Logo + "The Spiritual Shop, Pandit Ji" + Translate + Bell + Wallet Pill + Settings
            Surface(
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_brand_logo),
                        contentDescription = "The Spiritual Shop, Pandit Ji Logo",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "The Spiritual Shop, Pandit Ji",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PanditInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Language Toggle (Translate icon matching screenshot)
                    IconButton(
                        onClick = { isHindi = !isHindi },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("pandit_top_language_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = "Switch Language English / Hindi",
                            tint = if (isHindi) PanditBurntOrange else PanditInkDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Notification Bell with live badge
                    IconButton(
                        onClick = { showNotificationsDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("pandit_top_notifications")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationCount > 0) {
                                    Badge(containerColor = PanditBurntOrange, contentColor = Color.White) {
                                        Text(
                                            text = if (uiState.unreadNotificationCount > 9) "9+" else "${uiState.unreadNotificationCount}",
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = PanditInkDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Wallet Pill (₹ ... matching screenshot)
                    Surface(
                        modifier = Modifier
                            .clickable { showWalletDialog = true }
                            .testTag("pandit_top_wallet_pill"),
                        shape = RoundedCornerShape(50),
                        color = PanditWalletBg,
                        border = BorderStroke(1.dp, PanditWalletBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = "Wallet Earnings",
                                tint = PanditBurntOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "₹ $walletBalance",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PanditBurntOrange
                            )
                        }
                    }

                    // Settings Gear icon
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("pandit_top_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings & Sign Out",
                            tint = PanditInkDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                // Exact screenshot circular burnt-orange FAB with warm gold border & sparkle wand icon
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(PanditBurntOrange)
                        .border(3.dp, PanditGoldRing, CircleShape)
                        .clickable { showQuickActionsDialog = true }
                        .testTag("pandit_quick_action_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = "Quick Pandit Controls",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        bottomBar = {
            // Exact screenshot 3-tab bottom bar: Home | History | Profile
            Surface(
                color = PanditCardBg,
                shadowElevation = 6.dp,
                border = BorderStroke(0.5.dp, PanditDivider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PanditBottomNavItem(
                        label = if (isHindi) "होम" else "Home",
                        icon = Icons.Filled.Home,
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        testTag = "pandit_nav_home"
                    )
                    PanditBottomNavItem(
                        label = if (isHindi) "इतिहास" else "History",
                        icon = Icons.Filled.HistoryEdu,
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        testTag = "pandit_nav_history"
                    )
                    PanditBottomNavItem(
                        label = if (isHindi) "प्रोफाइल" else "Profile",
                        icon = Icons.Filled.AccountCircle,
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        testTag = "pandit_nav_profile"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PanditJiHomeTab(
                    uiState = uiState,
                    app = app,
                    hasRegisteredApplication = hasRegisteredApplication,
                    isHindi = isHindi,
                    onOpenAvailabilitySheet = { showAvailabilityDialog = true },
                    onToggleAcceptChats = { enabled ->
                        if (!hasRegisteredApplication) {
                            editingPendingRegistration = true
                        } else {
                            viewModel.updatePanditChannelPreferences(
                                acceptChats = enabled,
                                acceptCalls = app.acceptCalls,
                                acceptVideoCalls = app.acceptVideoCalls,
                                chatRate = app.chatRate,
                                callRate = app.callRate,
                                videoCallRate = app.videoCallRate,
                                chatDiscountPercent = app.chatDiscountPercent,
                                callDiscountPercent = app.callDiscountPercent,
                                successHint = if (enabled) "Accept Chats turned ON live!" else "Accept Chats turned OFF."
                            )
                        }
                    },
                    onToggleAcceptCalls = { enabled ->
                        if (!hasRegisteredApplication) {
                            editingPendingRegistration = true
                        } else {
                            viewModel.updatePanditChannelPreferences(
                                acceptChats = app.acceptChats,
                                acceptCalls = enabled,
                                acceptVideoCalls = app.acceptVideoCalls,
                                chatRate = app.chatRate,
                                callRate = app.callRate,
                                videoCallRate = app.videoCallRate,
                                chatDiscountPercent = app.chatDiscountPercent,
                                callDiscountPercent = app.callDiscountPercent,
                                successHint = if (enabled) "Accept Calls turned ON live!" else "Accept Calls turned OFF."
                            )
                        }
                    },
                    onToggleAcceptVideoCalls = { enabled ->
                        if (!hasRegisteredApplication) {
                            editingPendingRegistration = true
                        } else {
                            viewModel.updatePanditChannelPreferences(
                                acceptChats = app.acceptChats,
                                acceptCalls = app.acceptCalls,
                                acceptVideoCalls = enabled,
                                chatRate = app.chatRate,
                                callRate = app.callRate,
                                videoCallRate = app.videoCallRate,
                                chatDiscountPercent = app.chatDiscountPercent,
                                callDiscountPercent = app.callDiscountPercent,
                                successHint = if (enabled) "Accept Video Calls turned ON live!" else "Accept Video Calls turned OFF."
                            )
                        }
                    },
                    onOpenGoLiveSheet = { showGoLiveDialog = true },
                    onOpenChatDiscountDialog = { showChatDiscountDialog = true },
                    onOpenCallDiscountDialog = { showCallDiscountDialog = true },
                    onOpenHistoryTab = { selectedTab = 1 },
                    onCompleteRegistration = { editingPendingRegistration = true },
                    onDismissMessage = { viewModel.clearPanditPortalFeedback() },
                    onDismissRegistrationSuccess = { viewModel.dismissPanditRegistrationSuccess() }
                )

                1 -> PanditJiHistoryTab(
                    uiState = uiState,
                    isHindi = isHindi,
                    onRespondToBooking = { booking, action, samagriVerified, note ->
                        viewModel.respondToIncomingPanditBooking(booking, action, samagriVerified, note)
                    }
                )

                else -> PanditJiProfileTab(
                    uiState = uiState,
                    app = app,
                    isHindi = isHindi,
                    onEditPendingRegistration = { editingPendingRegistration = true },
                    onSignOut = performSignOut
                )
            }
        }
    }

    // ==================== GO LIVE (ONLINE / OFFLINE) DIALOG ====================
    if (showGoLiveDialog) {
        var cityInput by remember(app.city) { mutableStateOf(app.city) }
        var locInput by remember(app.currentLocation) { mutableStateOf(app.currentLocation) }
        var timeFrameInput by remember(app.availabilityTimeFrame) { mutableStateOf(app.availabilityTimeFrame) }
        val isApproved = app.verificationStatus == PanditVerificationStatus.APPROVED

        AlertDialog(
            onDismissRequest = { showGoLiveDialog = false },
            containerColor = PanditCardBg,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = PanditLivePink)
                    Text(
                        text = if (isHindi) "Go Live (ऑनलाइन / ऑफलाइन)" else "Go Live • Online / Offline",
                        fontWeight = FontWeight.Bold,
                        color = PanditInkDark
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isApproved) {
                        Text(
                            text = if (isHindi)
                                "आपकी प्रोफाइल अभी बैकएंड एडमिन वेरिफिकेशन के अधीन है। एडमिन द्वारा अप्रूव होने के बाद आप 1 क्लिक में ऑनलाइन आ सकेंगे।"
                            else
                                "Your profile is awaiting Backend Admin approval. Once verified & approved by Admin, you can go LIVE instantly.",
                            color = PanditBurntOrange,
                            fontSize = 13.sp
                        )
                    } else {
                        Text(
                            text = if (app.isLiveOnline)
                                "You are currently ONLINE & visible to all Devotees."
                            else
                                "You are currently OFFLINE. Go ONLINE to receive live Puja & consultation bookings.",
                            fontSize = 13.sp,
                            color = PanditInkMuted
                        )
                        OutlinedTextField(
                            value = cityInput,
                            onValueChange = { cityInput = it },
                            label = { Text("Live City") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = locInput,
                            onValueChange = { locInput = it },
                            label = { Text("Current Location") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = timeFrameInput,
                            onValueChange = { timeFrameInput = it },
                            label = { Text("Available Time Frame") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (isApproved) {
                    Button(
                        onClick = {
                            viewModel.togglePanditLivePresence(
                                liveOnline = !app.isLiveOnline,
                                currentLocation = locInput.ifBlank { cityInput },
                                city = cityInput.ifBlank { app.city },
                                state = app.state,
                                availableFromTime = app.availableFromTime,
                                availableToTime = app.availableToTime,
                                availabilityTimeFrame = timeFrameInput.ifBlank { app.availabilityTimeFrame }
                            )
                            showGoLiveDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (app.isLiveOnline) PanditInkMuted else PanditEmerald
                        )
                    ) {
                        Text(
                            text = if (app.isLiveOnline) {
                                if (isHindi) "ऑफलाइन जाएं (Go Offline)" else "Go Offline"
                            } else {
                                if (isHindi) "ऑनलाइन आएं (Go LIVE)" else "Go LIVE Online"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoLiveDialog = false }) {
                    Text(if (isHindi) "बंद करें" else "Close", color = PanditInkMuted)
                }
            }
        )
    }

    // ==================== AVAILABILITY SCHEDULE DIALOG ====================
    if (showAvailabilityDialog) {
        var fromTime by remember(app.availableFromTime) { mutableStateOf(app.availableFromTime) }
        var toTime by remember(app.availableToTime) { mutableStateOf(app.availableToTime) }
        var cityEdit by remember(app.city) { mutableStateOf(app.city) }
        AlertDialog(
            onDismissRequest = { showAvailabilityDialog = false },
            containerColor = PanditCardBg,
            title = { Text(if (isHindi) "उपलब्धता समय अपडेट करें" else "Update Availability", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = fromTime, onValueChange = { fromTime = it }, label = { Text("Available From (e.g., 06:00 AM)") }, singleLine = true)
                    OutlinedTextField(value = toTime, onValueChange = { toTime = it }, label = { Text("Available Till (e.g., 09:00 PM)") }, singleLine = true)
                    OutlinedTextField(value = cityEdit, onValueChange = { cityEdit = it }, label = { Text("Current City") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.togglePanditLivePresence(
                            liveOnline = app.isLiveOnline,
                            currentLocation = cityEdit.ifBlank { app.currentLocation },
                            city = cityEdit.ifBlank { app.city },
                            state = app.state,
                            availableFromTime = fromTime.ifBlank { "06:00 AM" },
                            availableToTime = toTime.ifBlank { "09:00 PM" },
                            availabilityTimeFrame = "${fromTime.ifBlank { "06:00 AM" }} to ${toTime.ifBlank { "09:00 PM" }}"
                        )
                        showAvailabilityDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)
                ) {
                    Text(if (isHindi) "सेव करें" else "Save Live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAvailabilityDialog = false }) { Text("Cancel", color = PanditInkMuted) }
            }
        )
    }

    // ==================== CHAT DISCOUNT & RATE DIALOG ====================
    if (showChatDiscountDialog) {
        var chatRateInput by remember(app.chatRate) { mutableStateOf(app.chatRate.toString()) }
        var chatDiscountInput by remember(app.chatDiscountPercent) { mutableStateOf(app.chatDiscountPercent.toString()) }
        AlertDialog(
            onDismissRequest = { showChatDiscountDialog = false },
            containerColor = PanditCardBg,
            title = { Text(if (isHindi) "चैट शुल्क व डिस्काउंट" else "Chat Rate & Discount", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = chatRateInput,
                        onValueChange = { chatRateInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("Chat Rate (₹ per min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = chatDiscountInput,
                        onValueChange = { chatDiscountInput = it.filter(Char::isDigit).take(2) },
                        label = { Text("Chat Discount (% 0–80)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePanditChannelPreferences(
                            acceptChats = app.acceptChats,
                            acceptCalls = app.acceptCalls,
                            acceptVideoCalls = app.acceptVideoCalls,
                            chatRate = chatRateInput.toIntOrNull() ?: app.chatRate,
                            callRate = app.callRate,
                            videoCallRate = app.videoCallRate,
                            chatDiscountPercent = (chatDiscountInput.toIntOrNull() ?: 0).coerceIn(0, 80),
                            callDiscountPercent = app.callDiscountPercent,
                            successHint = "Chat rate & discount updated live!"
                        )
                        showChatDiscountDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)
                ) {
                    Text("Save Live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChatDiscountDialog = false }) { Text("Cancel", color = PanditInkMuted) }
            }
        )
    }

    // ==================== CALL & VIDEO DISCOUNT DIALOG ====================
    if (showCallDiscountDialog) {
        var callRateInput by remember(app.callRate) { mutableStateOf(app.callRate.toString()) }
        var videoRateInput by remember(app.videoCallRate) { mutableStateOf(app.videoCallRate.toString()) }
        var callDiscountInput by remember(app.callDiscountPercent) { mutableStateOf(app.callDiscountPercent.toString()) }
        AlertDialog(
            onDismissRequest = { showCallDiscountDialog = false },
            containerColor = PanditCardBg,
            title = { Text(if (isHindi) "कॉल / वीडियो शुल्क व डिस्काउंट" else "Call & Video Rate / Discount", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = callRateInput,
                        onValueChange = { callRateInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("Voice Call Rate (₹ per min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = videoRateInput,
                        onValueChange = { videoRateInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("Video Call Rate (₹ per min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = callDiscountInput,
                        onValueChange = { callDiscountInput = it.filter(Char::isDigit).take(2) },
                        label = { Text("Call Discount (% 0–80)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePanditChannelPreferences(
                            acceptChats = app.acceptChats,
                            acceptCalls = app.acceptCalls,
                            acceptVideoCalls = app.acceptVideoCalls,
                            chatRate = app.chatRate,
                            callRate = callRateInput.toIntOrNull() ?: app.callRate,
                            videoCallRate = videoRateInput.toIntOrNull() ?: app.videoCallRate,
                            chatDiscountPercent = app.chatDiscountPercent,
                            callDiscountPercent = (callDiscountInput.toIntOrNull() ?: 0).coerceIn(0, 80),
                            successHint = "Call/Video rate & discount updated live!"
                        )
                        showCallDiscountDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)
                ) {
                    Text("Save Live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDiscountDialog = false }) { Text("Cancel", color = PanditInkMuted) }
            }
        )
    }

    // ==================== WALLET DIALOG ====================
    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            containerColor = PanditCardBg,
            title = { Text(if (isHindi) "पंडित जी वॉलेट व पेआउट" else "Pandit Ji Wallet & Payouts", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total Confirmed Dakshina: ${formatInr(walletBalance)}", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PanditBurntOrange)
                    Text("Bank Verification: ${if (app.bankVerified) "Verified ✓" else "Pending Admin Check"}", fontSize = 13.sp, color = PanditInkDark)
                    if (app.bankName.isNotBlank()) {
                        Text("Payout Bank: ${app.bankName} (${app.bankIfscCode})", fontSize = 12.sp, color = PanditInkMuted)
                    }
                    if (app.upiId.isNotBlank()) {
                        Text("UPI ID: ${app.upiId}", fontSize = 12.sp, color = PanditInkMuted)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showWalletDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)) {
                    Text("OK")
                }
            }
        )
    }

    // ==================== NOTIFICATIONS DIALOG ====================
    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = PanditCardBg,
            title = { Text(if (isHindi) "सूचनाएं (Notifications)" else "Notifications", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                if (uiState.notifications.isEmpty()) {
                    Text("No notifications yet.", color = PanditInkMuted)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.notifications.take(15), key = { it.id }) { notif ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (notif.isRead) PanditCreamBg else PanditWalletBg,
                                border = BorderStroke(0.8.dp, PanditCardBorder)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PanditInkDark)
                                    Text(notif.message, fontSize = 12.sp, color = PanditInkMuted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.markAllNotificationsRead()
                    showNotificationsDialog = false
                }) { Text("Mark All Read", color = PanditBurntOrange) }
            }
        )
    }

    // ==================== SETTINGS / QUICK ACTIONS DIALOGS ====================
    if (showSettingsDialog || showQuickActionsDialog) {
        AlertDialog(
            onDismissRequest = {
                showSettingsDialog = false
                showQuickActionsDialog = false
            },
            containerColor = PanditCardBg,
            title = {
                Text(
                    text = if (showQuickActionsDialog) (if (isHindi) "त्वरित नियंत्रण" else "Quick Pandit Controls")
                    else (if (isHindi) "सेटिंग्स व अकाउंट" else "Settings & Account"),
                    fontWeight = FontWeight.Bold,
                    color = PanditInkDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            showQuickActionsDialog = false
                            showGoLiveDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (app.isLiveOnline) "Switch Online / Offline (Currently LIVE)" else "Go LIVE Online", color = PanditInkDark)
                    }
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            showQuickActionsDialog = false
                            showAvailabilityDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit Availability Hours & City", color = PanditInkDark)
                    }
                    OutlinedButton(
                        onClick = {
                            isHindi = !isHindi
                            showSettingsDialog = false
                            showQuickActionsDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isHindi) "Switch Language to English" else "भाषा हिंदी में बदलें (Hindi)", color = PanditInkDark)
                    }
                    Button(
                        onClick = {
                            showSettingsDialog = false
                            showQuickActionsDialog = false
                            performSignOut()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PanditDangerRed)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    showQuickActionsDialog = false
                }) { Text("Close", color = PanditInkMuted) }
            }
        )
    }
}

@Composable
private fun PanditBottomNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) PanditPeachPill else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PanditBurntOrange else Color(0xFF8C8277),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PanditBurntOrange else Color(0xFF7B7166)
        )
    }
}

/**
 * Dedicated Login, Sign Up & New Pandit Ji Registration screen for "The Spiritual Shop, Pandit Ji".
 */
@Composable
private fun PanditJiAuthAndRegistrationScreen(
    uiState: SpiritualShopUiState,
    existingApp: PanditApplication?,
    initialShowRegistration: Boolean = false,
    isHindi: Boolean,
    isEditingExisting: Boolean,
    onBack: (() -> Unit)? = null,
    onToggleLanguage: () -> Unit,
    onCancelEdit: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onForgotPassword: (String, () -> Unit) -> Unit,
    onSubmitRegistration: (PanditApplication, String?) -> Unit,
    onSignOut: () -> Unit,
    onClearMessages: () -> Unit
) {
    val isSignedIn = uiState.userProfile.isSignedIn
    var showRegistration by remember(initialShowRegistration, isSignedIn, isEditingExisting) {
        mutableStateOf(initialShowRegistration || isEditingExisting || isSignedIn)
    }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }
    var forgotSent by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PanditCreamBg,
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isEditingExisting) {
                        IconButton(onClick = onCancelEdit, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Back", tint = PanditInkDark)
                        }
                    } else if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Back to Home", tint = PanditInkDark)
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_brand_logo),
                        contentDescription = "The Spiritual Shop, Pandit Ji Logo",
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "The Spiritual Shop, Pandit Ji",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PanditInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "केवल पंडित जी के लिए समर्पित ऐप" else "Dedicated Partner App for Pandit Ji",
                            fontSize = 11.sp,
                            color = PanditInkMuted
                        )
                    }
                    IconButton(onClick = onToggleLanguage) {
                        Icon(Icons.Filled.Translate, contentDescription = "Language", tint = PanditBurntOrange)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Brand Welcome Card with Official Logo
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PanditCardBg,
                    border = BorderStroke(1.dp, PanditCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_brand_logo),
                            contentDescription = "The Spiritual Shop, Pandit Ji",
                            modifier = Modifier.height(74.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text(
                            text = "The Spiritual Shop, Pandit Ji",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = PanditInkDark
                        )
                        Text(
                            text = if (isHindi)
                                "लॉगिन करें या नया पंडित जी रजिस्ट्रेशन भरें — सीधे यूजर ऐप और बैकएंड एडमिन पैनल से लाइव जुड़ा हुआ।"
                            else
                                "Login, Sign Up & Go Live — directly connected to Devotee Users and Backend Admin Panel.",
                            fontSize = 12.sp,
                            color = PanditInkMuted
                        )
                    }
                }
            }

            val err = uiState.panditPortalError ?: uiState.authError ?: localError
            if (!err.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFDECEC),
                        border = BorderStroke(1.dp, PanditDangerRed.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(err, color = PanditDangerRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { localError = null; onClearMessages() }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = PanditDangerRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            if (!isSignedIn) {
                // Login vs Sign Up / Registration Switcher
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showRegistration = false },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pandit_standalone_login_tab"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!showRegistration) PanditBurntOrange else PanditCardBg,
                                contentColor = if (!showRegistration) Color.White else PanditInkDark
                            ),
                            border = if (!showRegistration) null else BorderStroke(1.dp, PanditCardBorder)
                        ) {
                            Text(if (isHindi) "लॉगिन (Login)" else "Login / Sign In", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showRegistration = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pandit_standalone_signup_tab"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showRegistration) PanditBurntOrange else PanditCardBg,
                                contentColor = if (showRegistration) Color.White else PanditInkDark
                            ),
                            border = if (showRegistration) null else BorderStroke(1.dp, PanditCardBorder)
                        ) {
                            Text(if (isHindi) "नया रजिस्ट्रेशन" else "Sign Up / Register", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!showRegistration) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = PanditCardBg,
                            border = BorderStroke(1.dp, PanditCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "पंडित जी लॉगिन" else "Pandit Ji Login",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PanditInkDark
                                )
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it; localError = null },
                                    label = { Text("Email ID") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("pandit_standalone_email_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it; localError = null },
                                    label = { Text("Password") },
                                    singleLine = true,
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = "Toggle password visibility"
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("pandit_standalone_password_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        forgotEmail = email
                                        forgotSent = false
                                        showForgotDialog = true
                                    }) {
                                        Text(if (isHindi) "पासवर्ड भूल गए?" else "Forgot Password?", color = PanditBurntOrange)
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (email.isBlank() || password.length < 6) {
                                            localError = "Please enter valid Email ID and Password (min 6 chars)."
                                        } else {
                                            onSignIn(email.trim(), password)
                                        }
                                    },
                                    enabled = !uiState.isAuthLoading,
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pandit_standalone_signin_btn"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)
                                ) {
                                    if (uiState.isAuthLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(if (isHindi) "साइन इन करें (Sign In)" else "Sign In as Pandit Ji", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showRegistration = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, PanditBurntOrange)
                                ) {
                                    Text(
                                        text = if (isHindi) "नए पंडित जी? यहाँ रजिस्ट्रेशन करें" else "New Pandit Ji? Complete Registration",
                                        color = PanditBurntOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (!isEditingExisting) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = PanditWalletBg,
                        border = BorderStroke(1.dp, PanditWalletBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Signed in as ${uiState.userProfile.email}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PanditInkDark)
                                Text("Complete your Pandit Ji Registration below to connect with Backend Admin Panel.", fontSize = 11.sp, color = PanditInkMuted)
                            }
                            TextButton(onClick = onSignOut) {
                                Text("Sign Out", color = PanditDangerRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (showRegistration) {
                item {
                    PanditRegistrationFormCard(
                        existingApplication = existingApp,
                        isSignedIn = isSignedIn,
                        defaultEmail = uiState.userProfile.email,
                        defaultMobile = uiState.userProfile.mobile,
                        isSubmitting = uiState.isPanditSubmitting,
                        serverError = uiState.panditPortalError,
                        onSubmit = onSubmitRegistration,
                        onCancel = if (isEditingExisting) onCancelEdit else null
                    )
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = PanditCardBg,
            title = { Text("Reset Password", fontWeight = FontWeight.Bold, color = PanditInkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { Text("Registered Email ID") },
                        singleLine = true
                    )
                    if (forgotSent) {
                        Text("Password reset email sent! Check your inbox.", color = PanditEmerald, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (forgotEmail.isNotBlank()) {
                            onForgotPassword(forgotEmail.trim()) { forgotSent = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanditBurntOrange)
                ) { Text("Send Reset Link") }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Close", color = PanditInkMuted) }
            }
        )
    }
}
