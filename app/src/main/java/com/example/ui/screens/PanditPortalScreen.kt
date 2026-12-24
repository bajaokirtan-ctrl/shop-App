package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.PanditJiAppActivity
import com.example.R
import com.example.data.model.*
import com.example.ui.components.CatalogImage
import com.example.ui.components.SpiritualTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@Composable
fun PanditPortalScreen(
    uiState: SpiritualShopUiState,
    openRegistrationInitially: Boolean = false,
    onBack: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onForgotPassword: (email: String, onSent: () -> Unit) -> Unit,
    onSubmitRegistration: (PanditApplication, String?) -> Unit,
    onToggleLivePresence: (
        liveOnline: Boolean,
        currentLocation: String,
        city: String,
        state: String,
        availableFrom: String,
        availableTo: String,
        timeFrame: String
    ) -> Unit,
    onRespondToBooking: (
        booking: PanditIncomingBooking,
        action: String,
        samagriVerified: Boolean,
        panditNote: String
    ) -> Unit,
    onLogout: () -> Unit,
    onClearMessages: () -> Unit,
    onDismissRegistrationSuccess: () -> Unit = {}
) {
    val isSignedIn = uiState.userProfile.isSignedIn
    val app = uiState.panditApplication
    // Once a Pandit Ji has registered (app != null), NEVER auto-open the registration form below their account.
    var showRegistrationForm by remember(openRegistrationInitially, isSignedIn, app != null) {
        mutableStateOf(if (app != null) false else openRegistrationInitially)
    }

    // Login state when not signed in
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }
    var loginLocalError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }
    var forgotSentSuccess by remember { mutableStateOf(false) }

    // Live Location & Timeframe state for approved Pandit Ji
    var liveCity by remember(app?.city) { mutableStateOf(app?.city.orEmpty()) }
    var liveLocation by remember(app?.currentLocation) { mutableStateOf(app?.currentLocation.orEmpty()) }
    var liveTimeFrame by remember(app?.availabilityTimeFrame) { mutableStateOf(app?.availabilityTimeFrame.orEmpty()) }

    // Real-time Incoming Puja Request Popup tracker so Pandit Ji never misses a new client booking
    val pendingBookings = remember(uiState.panditIncomingBookings) {
        uiState.panditIncomingBookings.filter { it.panditVerificationStatus == "PENDING" }
    }
    var acknowledgedPopupIds by remember { mutableStateOf(setOf<String>()) }
    val activePopupBooking = remember(pendingBookings, acknowledgedPopupIds, app?.verificationStatus) {
        if (isSignedIn && app?.verificationStatus == PanditVerificationStatus.APPROVED) {
            pendingBookings.firstOrNull { it.bookingId !in acknowledgedPopupIds }
        } else {
            null
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Pandit Ji Portal",
                subtitle = "पंडित जी लॉगिन, रजिस्ट्रेशन एवं लाइव सेवा",
                onBack = onBack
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
            // Devotional Hero Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, GoldenAccent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(DeepMaroonDark, DeepMaroon, PremiumSaffron)))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(GoldenAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("ॐ", fontFamily = DevanagariFontFamily, fontSize = 24.sp, color = DeepMaroonDark, fontWeight = FontWeight.Bold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pandit Ji Partner Access",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Sign In • Sign Up • Go Live ON/OFF • Verify Puja & Samagri Bookings",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmCream
                                    )
                                }
                            }
                            val portalContext = LocalContext.current
                            Button(
                                onClick = {
                                    portalContext.startActivity(
                                        Intent(portalContext, PanditJiAppActivity::class.java)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("open_dedicated_pandit_ji_app_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldenAccent,
                                    contentColor = DeepMaroonDark
                                )
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Open 'The Spiritual Shop, Pandit Ji' App",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Feedback banners
            if (!uiState.panditPortalMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SuccessGreenSoft,
                        border = BorderStroke(1.dp, SuccessGreen)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Text(uiState.panditPortalMessage, style = MaterialTheme.typography.bodySmall, color = DarkText, modifier = Modifier.weight(1f))
                            IconButton(onClick = onClearMessages, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = MutedText, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            val errText = uiState.panditPortalError ?: uiState.authError ?: loginLocalError
            if (!errText.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WishlistRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.4f))
                    ) {
                        Text(errText, style = MaterialTheme.typography.bodySmall, color = WishlistRed, modifier = Modifier.fillMaxWidth().padding(12.dp))
                    }
                }
            }

            // ==================== CASE A: NOT SIGNED IN ====================
            if (!isSignedIn) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, GoldenBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Clear Sign In | Sign Up Mode Switcher for Pandit Ji
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showRegistrationForm = false },
                                    modifier = Modifier.weight(1f).height(44.dp).testTag("pandit_tab_signin"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!showRegistrationForm) DeepMaroon else WarmCream,
                                        contentColor = if (!showRegistrationForm) PureWhite else DeepMaroon
                                    )
                                ) {
                                    Text("Sign In", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { showRegistrationForm = true },
                                    modifier = Modifier.weight(1f).height(44.dp).testTag("pandit_tab_signup"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (showRegistrationForm) DeepMaroon else WarmCream,
                                        contentColor = if (showRegistrationForm) PureWhite else DeepMaroon
                                    )
                                ) {
                                    Text("Sign Up", fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Login, contentDescription = null, tint = DeepMaroon)
                                Text(
                                    text = "Pandit Ji Login (Email & Password)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Already registered as a Pandit Ji? Sign in with your Email ID & Password to go LIVE and confirm Puja & Samagri requests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it; loginLocalError = null },
                                label = { Text("Registered Email / Gmail ID") },
                                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = DeepMaroon) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("pandit_login_email")
                            )
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it; loginLocalError = null },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = DeepMaroon) },
                                trailingIcon = {
                                    IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                        Icon(if (showLoginPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle password")
                                    }
                                },
                                visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("pandit_login_password")
                            )

                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                TextButton(onClick = {
                                    forgotEmail = loginEmail
                                    forgotSentSuccess = false
                                    showForgotDialog = true
                                }) {
                                    Text("Forgot Password?", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            Button(
                                onClick = {
                                    when {
                                        !loginEmail.contains("@") -> loginLocalError = "Please enter a valid Email ID."
                                        loginPassword.length < 6 -> loginLocalError = "Please enter your password (6+ characters)."
                                        else -> onSignIn(loginEmail.trim(), loginPassword)
                                    }
                                },
                                enabled = !uiState.isAuthLoading,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pandit_login_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                            ) {
                                if (uiState.isAuthLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = PureWhite)
                                } else {
                                    Text("Pandit Ji Login", color = PureWhite, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Prominent "New Pandit Ji Registration" Toggle Button right below Login
                item {
                    OutlinedButton(
                        onClick = { showRegistrationForm = !showRegistrationForm },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_pandit_registration_form_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, PremiumSaffron),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (showRegistrationForm) SaffronSoft else PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = if (showRegistrationForm) Icons.Filled.ExpandLess else Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = DeepMaroon
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (showRegistrationForm) "Hide New Pandit Ji Registration Form" else "New Pandit Ji Registration (Sign Up Form)",
                            color = DeepMaroon,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (showRegistrationForm) {
                    item {
                        PanditRegistrationFormCard(
                            existingApplication = null,
                            isSignedIn = false,
                            defaultEmail = loginEmail,
                            defaultMobile = "",
                            isSubmitting = uiState.isPanditSubmitting,
                            serverError = uiState.panditPortalError,
                            onSubmit = { application, pwd ->
                                onSubmitRegistration(application, pwd)
                            }
                        )
                    }
                }
            } else {
                // ==================== CASE B: SIGNED IN ====================
                // Signed-In Account & Logout Bar
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmCream),
                        border = BorderStroke(1.dp, GoldenBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(DeepMaroon)
                                    .border(2.dp, GoldenAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!app?.profileImageUrl.isNullOrBlank()) {
                                    CatalogImage(
                                        imageUrl = app!!.profileImageUrl,
                                        fallbackRes = R.drawable.img_pandit_portrait,
                                        contentDescription = app.fullName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                } else {
                                    Text(
                                        text = (app?.fullName ?: uiState.userProfile.fullName).take(1).uppercase().ifBlank { "P" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!app?.fullName.isNullOrBlank()) "Pt. ${app!!.fullName}" else uiState.userProfile.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = uiState.userProfile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, WishlistRed),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("pandit_portal_logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = WishlistRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Logout", color = WishlistRed, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // If signed in user has NOT registered as Pandit Ji yet
                if (app == null) {
                    if (uiState.isPanditSubmitting) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, GoldenBorder)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp), color = DeepMaroon, strokeWidth = 3.dp)
                                    Column {
                                        Text("Creating Pandit Ji Account...", style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                        Text("Submitting your details to Backend Admin for verification.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, GoldenBorder)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Join as Verified Vedic Pandit Ji", style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                    Text(
                                        "You are signed in as ${uiState.userProfile.email}. Complete your Pandit Ji Registration below to submit your profile to Backend Admin for verification.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedText
                                    )
                                    Button(
                                        onClick = { showRegistrationForm = !showRegistrationForm },
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("signedin_open_pandit_form_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                                    ) {
                                        Text(if (showRegistrationForm) "Hide Registration Form" else "Complete Pandit Ji Registration", color = PureWhite)
                                    }
                                }
                            }
                        }

                        if (showRegistrationForm) {
                            item {
                                PanditRegistrationFormCard(
                                    existingApplication = null,
                                    isSignedIn = true,
                                    defaultEmail = uiState.userProfile.email,
                                    defaultMobile = uiState.userProfile.mobile,
                                    isSubmitting = uiState.isPanditSubmitting,
                                    serverError = uiState.panditPortalError,
                                    onSubmit = { application, _ ->
                                        onSubmitRegistration(application, null)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // ==================== REGISTERED PANDIT JI SEPARATE ACCOUNT DASHBOARD ====================
                    // Prominent Registration Successfully Completed Banner right on top
                    if (uiState.panditRegistrationJustCompleted) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pandit_registration_complete_banner"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SuccessGreenSoft),
                                border = BorderStroke(1.5.dp, SuccessGreen)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(28.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Registration Successfully Completed!",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SuccessGreen,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = "पंडित जी रजिस्ट्रेशन सफलतापूर्वक पूर्ण हुआ",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DeepMaroon,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        IconButton(onClick = onDismissRegistrationSuccess, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = MutedText, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = "आपका सेपरेट पंडित जी अकाउंट बन गया है और वेरिफिकेशन के लिए बैकएंड एडमिन को भेज दिया गया है। एडमिन द्वारा सभी विवरण वेरीफाई व अप्रूव होने के बाद ही आपकी प्रोफाइल लाइव होगी।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DarkText
                                    )
                                }
                            }
                        }
                    }

                    // Status Card (PENDING / APPROVED / REJECTED)
                    item {
                        val (bgColor, accentColor, statusTitle, statusDesc) = when (app.verificationStatus) {
                            PanditVerificationStatus.APPROVED -> Quadruple(
                                SuccessGreenSoft,
                                SuccessGreen,
                                "Verified & Approved Pandit Ji",
                                "बधाई हो! बैकएंड एडमिन द्वारा आपकी प्रोफाइल और विवरण वेरीफाई व अप्रूव हो चुके हैं। अब नीचे से अपनी प्रोफाइल LIVE ON/OFF करें।"
                            )
                            PanditVerificationStatus.REJECTED -> Quadruple(
                                WishlistRed.copy(alpha = 0.08f),
                                WishlistRed,
                                "Application Needs Attention",
                                app.adminNotes.ifBlank { "Admin requested corrections to your profile details. Please update and resubmit." }
                            )
                            PanditVerificationStatus.PENDING -> Quadruple(
                                SaffronSoft,
                                PremiumSaffron,
                                "Pending Backend Admin Verification",
                                "आपका डेटा बैकएंड एडमिन में सेव हो गया है। एडमिन द्वारा सभी विवरण और वेरिफिकेशन अप्रूव करने के बाद ही आपकी प्रोफाइल लाइव (LIVE ON/OFF) होगी।"
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            border = BorderStroke(1.2.dp, accentColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = when (app.verificationStatus) {
                                            PanditVerificationStatus.APPROVED -> Icons.Filled.Verified
                                            PanditVerificationStatus.REJECTED -> Icons.Filled.ErrorOutline
                                            PanditVerificationStatus.PENDING -> Icons.Filled.HourglassTop
                                        },
                                        contentDescription = null,
                                        tint = accentColor
                                    )
                                    Text(statusTitle, style = MaterialTheme.typography.titleMedium, color = accentColor, fontWeight = FontWeight.Bold)
                                }
                                Text(statusDesc, style = MaterialTheme.typography.bodySmall, color = DarkText)
                                Text(
                                    text = "Location: ${app.currentLocation.ifBlank { app.city }} • Timing: ${app.availabilityTimeFrame}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.SemiBold
                                )

                                // Verification Progress Checklist & Locked Live Notice while PENDING
                                if (app.verificationStatus == PanditVerificationStatus.PENDING) {
                                    HorizontalDivider(color = GoldenBorder)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("✓ 1. Registration Completed & Separate Account Active", style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                        Text("⏳ 2. Backend Admin Verification & Details Approval (In Progress)", style = MaterialTheme.typography.labelMedium, color = PremiumSaffron, fontWeight = FontWeight.Bold)
                                        Text("🔒 3. Go LIVE ON/OFF & Accept Bookings (Unlocks After Admin Approval)", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                    }
                                    if (app.skills.isNotEmpty() || app.qualification.isNotBlank()) {
                                        HorizontalDivider(color = GoldenBorder)
                                        if (app.qualification.isNotBlank()) {
                                            Text("Qualification: ${app.qualification} • ${app.experienceYears} yrs exp", style = MaterialTheme.typography.bodySmall, color = DarkText)
                                        }
                                        if (app.skills.isNotEmpty()) {
                                            Text("Pujas / Skills: ${app.skills.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        }
                                    }
                                }

                                // Only allow editing if Admin explicitly REJECTED & requested changes (NEVER show New Registration form while PENDING/APPROVED)
                                if (app.verificationStatus == PanditVerificationStatus.REJECTED) {
                                    OutlinedButton(
                                        onClick = { showRegistrationForm = !showRegistrationForm },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DeepMaroon)
                                    ) {
                                        Text(if (showRegistrationForm) "Close Correction Form" else "Update Requested Details", color = DeepMaroon)
                                    }
                                }
                            }
                        }
                    }

                    // ==================== APPROVED PANDIT: LIVE INCOMING BOOKING ALERT BANNER ====================
                    if (app.verificationStatus == PanditVerificationStatus.APPROVED && pendingBookings.isNotEmpty()) {
                        val latestReq = pendingBookings.first()
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pandit_urgent_incoming_booking_banner"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = DeepMaroon),
                                border = BorderStroke(1.5.dp, GoldenAccent),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = GoldenAccent, modifier = Modifier.size(22.dp))
                                        Text(
                                            text = "${pendingBookings.size} Live Client Puja Request(s) Waiting!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = "${latestReq.pujaType} • ${latestReq.customerName} (${latestReq.city}) • ${latestReq.preferredDate} at ${latestReq.preferredTime}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmCream
                                    )
                                    Text(
                                        text = "Samagri: ${latestReq.samagriOption.label} • ${formatInr(latestReq.totalAmount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldenAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onRespondToBooking(latestReq, "CONFIRM", true, "Confirmed live by Pandit Ji") },
                                            enabled = !uiState.isPanditSubmitting,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Confirm Now", color = PureWhite, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        }
                                        OutlinedButton(
                                            onClick = { onRespondToBooking(latestReq, "VERIFY", true, "Samagri & schedule verified") },
                                            enabled = !uiState.isPanditSubmitting,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GoldenAccent)
                                        ) {
                                            Text("Verify Samagri", color = GoldenAccent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==================== APPROVED PANDIT: LIVE ON / OFF CONTROL PANEL ====================
                    if (app.verificationStatus == PanditVerificationStatus.APPROVED) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pandit_live_toggle_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.5.dp, if (app.isLiveOnline) SuccessGreen else GoldenBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clip(CircleShape)
                                                        .background(if (app.isLiveOnline) SuccessGreen else MutedText)
                                                )
                                                Text(
                                                    text = if (app.isLiveOnline) "PROFILE IS LIVE (ON)" else "PROFILE IS OFFLINE (OFF)",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (app.isLiveOnline) SuccessGreen else MutedText,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                            Text(
                                                text = if (app.isLiveOnline) {
                                                    "Devotees can see you LIVE now in ${app.city.ifBlank { app.currentLocation }}!"
                                                } else {
                                                    "Turn ON to appear LIVE to devotees searching for Puja bookings."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedText
                                            )
                                        }
                                        Switch(
                                            checked = app.isLiveOnline,
                                            enabled = !uiState.isPanditSubmitting,
                                            onCheckedChange = { checked ->
                                                onToggleLivePresence(
                                                    checked,
                                                    liveLocation.ifBlank { app.currentLocation },
                                                    liveCity.ifBlank { app.city },
                                                    app.state,
                                                    app.availableFromTime,
                                                    app.availableToTime,
                                                    liveTimeFrame.ifBlank { app.availabilityTimeFrame }
                                                )
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = PureWhite,
                                                checkedTrackColor = SuccessGreen,
                                                uncheckedThumbColor = PureWhite,
                                                uncheckedTrackColor = MutedText
                                            ),
                                            modifier = Modifier.testTag("pandit_live_online_switch")
                                        )
                                    }

                                    HorizontalDivider(color = DividerWarm)

                                    Text("Update Live City / Location & Availability Timing", style = MaterialTheme.typography.labelLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = liveCity,
                                            onValueChange = { liveCity = it },
                                            label = { Text("City") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = liveLocation,
                                            onValueChange = { liveLocation = it },
                                            label = { Text("Location / Area") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1.2f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = liveTimeFrame,
                                        onValueChange = { liveTimeFrame = it },
                                        label = { Text("Available Time Frame") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onToggleLivePresence(
                                                app.isLiveOnline,
                                                liveLocation,
                                                liveCity,
                                                app.state,
                                                app.availableFromTime,
                                                app.availableToTime,
                                                liveTimeFrame
                                            )
                                        },
                                        enabled = !uiState.isPanditSubmitting,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.MyLocation, contentDescription = null, tint = GoldenAccent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save Live Location & Timing", color = PureWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // ==================== INCOMING PUJA & SAMAGRI BOOKINGS ====================
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Incoming Puja & Samagri Bookings",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepMaroon,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Live booking notifications • Verify Samagri choice & confirm directly",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText
                                    )
                                }
                                if (uiState.pendingPanditRequestsCount > 0) {
                                    Badge(containerColor = DeepMaroon, contentColor = PureWhite) {
                                        Text("${uiState.pendingPanditRequestsCount} New")
                                    }
                                }
                            }
                        }

                        if (uiState.panditIncomingBookings.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = WarmCream,
                                    border = BorderStroke(1.dp, GoldenBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(30.dp))
                                        Text("No Puja Requests Yet", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Keep your profile LIVE ON. Whenever a devotee books your Puja, you will receive an instant notification right here with full Samagri details!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedText
                                        )
                                    }
                                }
                            }
                        } else {
                            items(uiState.panditIncomingBookings, key = { it.bookingId }) { req ->
                                PanditIncomingBookingCard(
                                    booking = req,
                                    isBusy = uiState.isPanditSubmitting,
                                    onAction = { action, samagriChecked, note ->
                                        onRespondToBooking(req, action, samagriChecked, note)
                                    }
                                )
                            }
                        }

                        // Verified Bank / UPI Payout Summary Card (Masked)
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, DividerWarm)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                                        Text("Payout Bank & UPI Status (Private)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                    }
                                    val maskedAcc = if (app.bankAccountNumber.length >= 4) {
                                        "XXXX-XXXX-${app.bankAccountNumber.takeLast(4)}"
                                    } else {
                                        "Managed by Admin"
                                    }
                                    Text("Account Holder: ${app.bankAccountHolderName.ifBlank { app.fullName }}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                                    Text("Bank / Account: ${app.bankName.ifBlank { "Pending Admin Setup" }} • $maskedAcc", style = MaterialTheme.typography.bodySmall, color = DarkText)
                                    if (app.bankIfscCode.isNotBlank()) {
                                        Text("IFSC: ${app.bankIfscCode}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    if (app.upiId.isNotBlank()) {
                                        Text("UPI ID: ${app.upiId}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(
                                        text = if (app.bankVerified) "✓ Bank & Payout Verified by Admin" else "⏳ Bank / UPI Verification Managed by Admin",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (app.bankVerified) SuccessGreen else PremiumSaffron,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (showRegistrationForm && app.verificationStatus == PanditVerificationStatus.REJECTED) {
                        item {
                            PanditRegistrationFormCard(
                                existingApplication = app,
                                isSignedIn = true,
                                defaultEmail = uiState.userProfile.email,
                                defaultMobile = uiState.userProfile.mobile,
                                isSubmitting = uiState.isPanditSubmitting,
                                serverError = uiState.panditPortalError,
                                onSubmit = { updatedApp, _ ->
                                    showRegistrationForm = false
                                    onSubmitRegistration(updatedApp, null)
                                },
                                onCancel = { showRegistrationForm = false }
                            )
                        }
                    }
                }
            }
        }
    }

    // Celebratory Registration Complete Popup Notification right after Pandit Ji submits
    if (uiState.panditRegistrationJustCompleted && app != null) {
        AlertDialog(
            onDismissRequest = onDismissRegistrationSuccess,
            containerColor = IvoryWhite,
            icon = {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(40.dp))
            },
            title = {
                Text(
                    text = "Registration Complete! 🎉",
                    color = SuccessGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Namaste Pt. ${app.fullName.ifBlank { uiState.userProfile.fullName }}!",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "आपका पंडित जी रजिस्ट्रेशन सफलतापूर्वक पूर्ण हो गया है और आपका सेपरेट अकाउंट बन गया है।",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkText
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronSoft,
                        border = BorderStroke(1.dp, GoldenAccent)
                    ) {
                        Text(
                            text = "⏳ आपका प्रोफाइल डेटा बैकएंड एडमिन में सेव हो गया है। एडमिन द्वारा वेरीफाई व अप्रूव करने के बाद आपकी प्रोफाइल ऑटोमैटिक लाइव (LIVE ON/OFF) हो जाएगी और आपको नोटिफिकेशन मिलेगा।",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepMaroon,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissRegistrationSuccess,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    modifier = Modifier.testTag("pandit_reg_complete_ok_button")
                ) {
                    Text("OK, Got It", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (activePopupBooking != null) {
        AlertDialog(
            onDismissRequest = {
                acknowledgedPopupIds = acknowledgedPopupIds + activePopupBooking.bookingId
            },
            containerColor = IvoryWhite,
            icon = {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(30.dp))
            },
            title = {
                Text("New Puja Booking Request!", color = DeepMaroon, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(activePopupBooking.pujaType, style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    Text("Client: ${activePopupBooking.customerName} (+91 ${activePopupBooking.mobile})", style = MaterialTheme.typography.bodySmall, color = DarkText)
                    Text("Date & Time: ${activePopupBooking.preferredDate} at ${activePopupBooking.preferredTime}", style = MaterialTheme.typography.bodySmall, color = DeepMaroon, fontWeight = FontWeight.SemiBold)
                    Text("Venue: ${activePopupBooking.address}, ${activePopupBooking.city}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                    Surface(shape = RoundedCornerShape(10.dp), color = SaffronSoft, border = BorderStroke(1.dp, GoldenAccent)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                            Text("Samagri Choice: ${activePopupBooking.samagriOption.label}", style = MaterialTheme.typography.labelMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                            Text("Amount: ${formatInr(activePopupBooking.totalAmount)}", style = MaterialTheme.typography.labelSmall, color = DarkText)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        acknowledgedPopupIds = acknowledgedPopupIds + activePopupBooking.bookingId
                        onRespondToBooking(activePopupBooking, "CONFIRM", true, "Confirmed live by Pandit Ji")
                    },
                    enabled = !uiState.isPanditSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Confirm Puja", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        acknowledgedPopupIds = acknowledgedPopupIds + activePopupBooking.bookingId
                    }
                ) {
                    Text("Review Details", color = DeepMaroon)
                }
            }
        )
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = IvoryWhite,
            title = { Text("Reset Pandit Ji Password", color = DeepMaroon, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (forgotSentSuccess) {
                        Text("Password reset link sent to $forgotEmail. Please check your inbox.", color = SuccessGreen)
                    } else {
                        Text("Enter your registered Email ID to receive a password reset link:")
                        OutlinedTextField(
                            value = forgotEmail,
                            onValueChange = { forgotEmail = it },
                            label = { Text("Email ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (forgotSentSuccess) {
                            showForgotDialog = false
                        } else if (forgotEmail.contains("@")) {
                            onForgotPassword(forgotEmail.trim()) { forgotSentSuccess = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text(if (forgotSentSuccess) "Done" else "Send Reset Link", color = PureWhite)
                }
            },
            dismissButton = {
                if (!forgotSentSuccess) {
                    TextButton(onClick = { showForgotDialog = false }) { Text("Cancel", color = MutedText) }
                }
            }
        )
    }
}

@Composable
private fun PanditIncomingBookingCard(
    booking: PanditIncomingBooking,
    isBusy: Boolean,
    onAction: (action: String, samagriVerified: Boolean, note: String) -> Unit
) {
    var samagriChecked by remember(booking.bookingId, booking.samagriVerified) {
        mutableStateOf(booking.samagriVerified || booking.panditVerificationStatus in listOf("VERIFIED", "CONFIRMED"))
    }
    var panditNote by remember(booking.bookingId, booking.panditNote) {
        mutableStateOf(booking.panditNote)
    }

    val statusColor = when (booking.panditVerificationStatus) {
        "CONFIRMED" -> SuccessGreen
        "VERIFIED" -> PremiumSaffron
        "DECLINED" -> WishlistRed
        else -> DeepMaroon
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pandit_incoming_booking_${booking.bookingId}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.2.dp, if (booking.panditVerificationStatus == "PENDING") PremiumSaffron else GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.pujaType, style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    Text("#${booking.bookingId} • Booked ${booking.bookingDate}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.14f)) {
                    Text(
                        text = booking.panditVerificationStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Devotee & Venue Info
            Surface(shape = RoundedCornerShape(12.dp), color = WarmCream, border = BorderStroke(1.dp, DividerWarm)) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Devotee: ${booking.customerName} • +91 ${booking.mobile}", style = MaterialTheme.typography.bodySmall, color = DarkText, fontWeight = FontWeight.SemiBold)
                    Text("Schedule: ${booking.preferredDate} at ${booking.preferredTime}", style = MaterialTheme.typography.bodySmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    Text("Venue: ${booking.locationPreference.label} — ${booking.address}, ${booking.city}, ${booking.state} - ${booking.pinCode}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                    if (booking.participants.isNotBlank() || booking.languagePreference.isNotBlank()) {
                        Text("Participants: ${booking.participants.ifBlank { "-" }} • Language: ${booking.languagePreference.ifBlank { "Hindi" }}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                    if (booking.specialRequirements.isNotBlank()) {
                        Text("Client Note: ${booking.specialRequirements}", style = MaterialTheme.typography.labelSmall, color = PremiumSaffron)
                    }
                }
            }

            // Highlighted Samagri Choice & Verification Box
            Surface(shape = RoundedCornerShape(12.dp), color = SaffronSoft, border = BorderStroke(1.dp, GoldenAccent)) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("User's Samagri Choice", style = MaterialTheme.typography.labelLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        Text(formatInr(booking.totalAmount), style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(booking.samagriOption.label, style = MaterialTheme.typography.bodyMedium, color = DarkText, fontWeight = FontWeight.SemiBold)
                    if (booking.samagriDetails.isNotBlank()) {
                        Text(booking.samagriDetails, style = MaterialTheme.typography.bodySmall, color = DarkText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = samagriChecked,
                            onCheckedChange = { samagriChecked = it },
                            colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                        )
                        Text("Samagri choice & ceremony requirements verified", style = MaterialTheme.typography.labelMedium, color = DarkText)
                    }
                }
            }

            OutlinedTextField(
                value = panditNote,
                onValueChange = { panditNote = it },
                label = { Text("Pandit Ji Note / Muhurat Instructions (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Action Buttons (Verify / Confirm / Decline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (booking.panditVerificationStatus == "PENDING") {
                    OutlinedButton(
                        onClick = { onAction("VERIFY", samagriChecked, panditNote) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PremiumSaffron),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Verify", color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                }
                if (booking.panditVerificationStatus != "CONFIRMED" && booking.panditVerificationStatus != "DECLINED") {
                    Button(
                        onClick = { onAction("CONFIRM", true, panditNote) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Confirm Puja", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onAction("DECLINE", samagriChecked, panditNote) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WishlistRed),
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text("Decline", color = WishlistRed)
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
