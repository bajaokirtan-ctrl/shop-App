package com.example.ui.panditapp

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.*
import com.example.ui.components.CatalogImage
import com.example.ui.components.formatInr
import com.example.viewmodel.SpiritualShopUiState

// Exact warm organic palette modeled directly after the user's attached Pandit Ji reference UI
internal val PanditCreamBg = Color(0xFFFBF7EC)
internal val PanditCardBg = Color(0xFFFFFDF7)
internal val PanditCardBorder = Color(0xFFDDD1B8)
internal val PanditDivider = Color(0xFFEDE3CE)
internal val PanditBurntOrange = Color(0xFFC85000)
internal val PanditGoldRing = Color(0xFFC59318)
internal val PanditPeachPill = Color(0xFFFCE7D2)
internal val PanditWalletBg = Color(0xFFFFF4E3)
internal val PanditWalletBorder = Color(0xFFE2B986)
internal val PanditInactiveTrack = Color(0xFFEFE3CA)
internal val PanditInactiveBorder = Color(0xFFB08B63)
internal val PanditInactiveThumb = Color(0xFFA67C52)
internal val PanditInkDark = Color(0xFF1A1410)
internal val PanditInkMuted = Color(0xFF5D5348)
internal val PanditEmerald = Color(0xFF2E8B57)
internal val PanditLivePink = Color(0xFFEC1C69)
internal val PanditDangerRed = Color(0xFFC62828)

/**
 * Custom burnt-orange / warm-beige capsule switch matching the exact reference screenshot.
 */
@Composable
fun PanditWarmSwitch(
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) PanditBurntOrange else PanditInactiveTrack,
        label = "pandit_switch_track"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) PanditBurntOrange else PanditInactiveBorder,
        label = "pandit_switch_border"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else PanditInactiveThumb,
        label = "pandit_switch_thumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "pandit_switch_offset"
    )

    Box(
        modifier = modifier
            .size(width = 54.dp, height = 30.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) trackColor else trackColor.copy(alpha = 0.55f))
            .border(1.5.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.5f), RoundedCornerShape(50))
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun PanditJiHomeTab(
    uiState: SpiritualShopUiState,
    app: PanditApplication,
    hasRegisteredApplication: Boolean = true,
    isHindi: Boolean,
    onOpenAvailabilitySheet: () -> Unit,
    onToggleAcceptChats: (Boolean) -> Unit,
    onToggleAcceptCalls: (Boolean) -> Unit,
    onToggleAcceptVideoCalls: (Boolean) -> Unit,
    onOpenGoLiveSheet: () -> Unit,
    onOpenChatDiscountDialog: () -> Unit,
    onOpenCallDiscountDialog: () -> Unit,
    onOpenHistoryTab: () -> Unit,
    onCompleteRegistration: () -> Unit = {},
    onDismissMessage: () -> Unit,
    onDismissRegistrationSuccess: () -> Unit
) {
    val isApproved = app.verificationStatus == PanditVerificationStatus.APPROVED
    val pendingBookings = remember(uiState.panditIncomingBookings) {
        uiState.panditIncomingBookings.filter { it.panditVerificationStatus == "PENDING" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PanditCreamBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Registration Complete Celebration Card
        if (uiState.panditRegistrationJustCompleted) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFEAF7EE),
                    border = BorderStroke(1.2.dp, PanditEmerald)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Registration Complete",
                            tint = PanditEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isHindi) "रजिस्ट्रेशन सफलतापूर्वक पूर्ण!" else "Registration Complete!",
                                fontWeight = FontWeight.Bold,
                                color = PanditInkDark,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isHindi)
                                    "आपका डेटा बैकएंड एडमिन पैनल पर भेज दिया गया है। एडमिन वेरिफिकेशन के बाद आपकी प्रोफाइल लाइव हो जाएगी।"
                                else
                                    "Your profile & bank details are live in Backend Admin Panel. Once verified & approved by Admin, you can go LIVE.",
                                color = PanditInkMuted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        IconButton(
                            onClick = onDismissRegistrationSuccess,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = PanditInkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Status / Error toast banners
        if (!uiState.panditPortalMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEAF7EE),
                    border = BorderStroke(1.dp, PanditEmerald.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PanditEmerald, modifier = Modifier.size(18.dp))
                        Text(
                            text = uiState.panditPortalMessage,
                            color = PanditInkDark,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissMessage, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = PanditInkMuted, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
        if (!uiState.panditPortalError.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFDECEC),
                    border = BorderStroke(1.dp, PanditDangerRed.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = PanditDangerRed, modifier = Modifier.size(18.dp))
                        Text(
                            text = uiState.panditPortalError,
                            color = PanditDangerRed,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissMessage, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = PanditDangerRed, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // 1. PROFILE SUMMARY CARD (Exact match to screenshot top card)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PanditCardBg,
                border = BorderStroke(1.dp, PanditCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Avatar + Live Status Dot
                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (app.profileImageUrl.isNotBlank()) {
                            CatalogImage(
                                imageUrl = app.profileImageUrl,
                                fallbackRes = R.drawable.img_pandit_portrait,
                                contentDescription = app.fullName.ifBlank { "Pandit Ji" },
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, PanditCardBorder, RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF3ECDD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Pandit Ji Silhouette",
                                    tint = PanditInkDark,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                        // Live Online/Offline indicator dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(PanditCardBg)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !isApproved -> PanditGoldRing
                                        app.isLiveOnline -> PanditEmerald
                                        else -> PanditInkMuted
                                    }
                                )
                        )
                    }

                    // Name, Phone, Experience, Green Underlined Availability, Version (exact screenshot layout)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = app.fullName.ifBlank { uiState.userProfile.fullName.ifBlank { "Pandit Ji" } },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PanditInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (app.mobile.isNotBlank()) "+91-${app.mobile}" else app.email.ifBlank { "+91-0000000000" },
                            fontSize = 14.sp,
                            color = PanditInkDark
                        )

                        Text(
                            text = if (isHindi) "अनुभव ${app.experienceYears} वर्ष" else "Experience ${app.experienceYears} years",
                            fontSize = 14.sp,
                            color = PanditInkDark
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = if (isHindi) "उपलब्धता (Availability)" else "Availability",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = PanditEmerald,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable(onClick = onOpenAvailabilitySheet)
                                .padding(vertical = 2.dp)
                                .testTag("pandit_app_availability_link")
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Version: 1.0.19",
                            fontSize = 13.sp,
                            color = PanditInkMuted
                        )
                    }
                }
            }
        }

        // Complete Registration CTA when signed in without a Pandit application yet
        if (!hasRegisteredApplication) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCompleteRegistration)
                        .testTag("pandit_complete_registration_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = PanditWalletBg,
                    border = BorderStroke(1.2.dp, PanditBurntOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = PanditBurntOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "पंडित जी रजिस्ट्रेशन फॉर्म भरें" else "Complete Pandit Ji Registration",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PanditInkDark
                            )
                            Text(
                                text = if (isHindi)
                                    "एडमिन वेरिफिकेशन और लाइव बुकिंग के लिए यहाँ क्लिक करें"
                                else
                                    "Tap here to submit your details & bank info for Admin verification",
                                fontSize = 12.sp,
                                color = PanditInkMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = PanditBurntOrange
                        )
                    }
                }
            }
        } else if (!isApproved) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF6E5),
                    border = BorderStroke(1.dp, PanditWalletBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = PanditBurntOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isHindi)
                                "एडमिन वेरिफिकेशन जारी है — अप्रूव होते ही लाइव ऑनलाइन व बुकिंग शुरू हो जाएँगी।"
                            else
                                "Pending Backend Admin Verification — Online & live bookings unlock automatically once approved.",
                            fontSize = 12.sp,
                            color = PanditInkDark,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 2. UPDATE AVAILABILITY STATUS SECTION (Exact match to screenshot)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHindi) "उपलब्धता स्थिति अपडेट करें" else "Update Availability Status",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PanditInkDark
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PanditCardBg,
                    border = BorderStroke(1.dp, PanditCardBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AvailabilityToggleRow(
                            label = if (isHindi) "चैट स्वीकार करें (₹${app.chatRate})" else "Accept Chats (₹${app.chatRate})",
                            checked = app.acceptChats && isApproved && app.isLiveOnline,
                            enabled = !uiState.isPanditSubmitting,
                            onCheckedChange = onToggleAcceptChats,
                            testTag = "toggle_accept_chats"
                        )
                        HorizontalDivider(color = PanditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        AvailabilityToggleRow(
                            label = if (isHindi) "कॉल स्वीकार करें (₹${app.callRate})" else "Accept Calls (₹${app.callRate})",
                            checked = app.acceptCalls && isApproved && app.isLiveOnline,
                            enabled = !uiState.isPanditSubmitting,
                            onCheckedChange = onToggleAcceptCalls,
                            testTag = "toggle_accept_calls"
                        )
                        HorizontalDivider(color = PanditDivider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                        AvailabilityToggleRow(
                            label = if (isHindi) "वीडियो कॉल स्वीकार करें (₹${app.videoCallRate})" else "Accept Video Calls (₹${app.videoCallRate})",
                            checked = app.acceptVideoCalls && isApproved && app.isLiveOnline,
                            enabled = !uiState.isPanditSubmitting,
                            onCheckedChange = onToggleAcceptVideoCalls,
                            testTag = "toggle_accept_video_calls"
                        )
                    }
                }
            }
        }

        // 3. GO LIVE SECTION (Exact match to screenshot)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHindi) "लाइव जाएं (ऑनलाइन / ऑफलाइन)" else "Go Live",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PanditInkDark
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenGoLiveSheet)
                        .testTag("pandit_go_live_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = PanditCardBg,
                    border = BorderStroke(
                        width = if (isApproved && app.isLiveOnline) 1.5.dp else 1.dp,
                        color = if (isApproved && app.isLiveOnline) PanditEmerald else PanditCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "Go Live",
                            tint = PanditLivePink,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isApproved && app.isLiveOnline -> if (isHindi) "LIVE ऑनलाइन • ऑफलाइन करें" else "Go Live (Online Now)"
                                    else -> if (isHindi) "Go Live" else "Go Live"
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PanditInkDark
                            )
                            if (isApproved && app.isLiveOnline) {
                                Text(
                                    text = "${app.currentLocation.ifBlank { app.city }} • ${app.availabilityTimeFrame}",
                                    fontSize = 12.sp,
                                    color = PanditEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Go Live Controls",
                            tint = PanditInkDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // 4. UPDATE CHAT & CALL DISCOUNTS SECTION (Exact match to screenshot)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHindi) "चैट और कॉल डिस्काउंट अपडेट करें" else "Update Chat & Call Discounts",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PanditInkDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clickable(onClick = onOpenChatDiscountDialog)
                            .testTag("btn_add_chat_discounts"),
                        shape = RoundedCornerShape(16.dp),
                        color = PanditCardBg,
                        border = BorderStroke(1.dp, PanditCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isHindi) "चैट डिस्काउंट जोड़ें" else "Add Chat Discounts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PanditInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (app.chatDiscountPercent > 0) {
                                Text(
                                    text = "${app.chatDiscountPercent}% OFF Active",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PanditBurntOrange
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clickable(onClick = onOpenCallDiscountDialog)
                            .testTag("btn_add_call_discounts"),
                        shape = RoundedCornerShape(16.dp),
                        color = PanditCardBg,
                        border = BorderStroke(1.dp, PanditCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isHindi) "कॉल डिस्काउंट जोड़ें" else "Add Call Discounts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PanditInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (app.callDiscountPercent > 0) {
                                Text(
                                    text = "${app.callDiscountPercent}% OFF Active",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PanditBurntOrange
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. LIVE DEVOTEE BOOKING ALERT BANNER (if incoming requests exist)
        if (pendingBookings.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenHistoryTab)
                        .testTag("pandit_pending_bookings_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = PanditWalletBg,
                    border = BorderStroke(1.2.dp, PanditBurntOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "New Puja Booking",
                            tint = PanditBurntOrange,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi)
                                    "${pendingBookings.size} नई पूजा बुकिंग प्रतीक्षा में है!"
                                else
                                    "${pendingBookings.size} New Devotee Booking Request(s)!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PanditInkDark
                            )
                            Text(
                                text = if (isHindi)
                                    "सत्यापित और कन्फर्म करने के लिए History खोलें"
                                else
                                    "Tap to review Puja & Samagri details in History",
                                fontSize = 12.sp,
                                color = PanditInkMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = PanditBurntOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailabilityToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = PanditInkDark,
            modifier = Modifier.weight(1f)
        )
        PanditWarmSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun PanditJiHistoryTab(
    uiState: SpiritualShopUiState,
    isHindi: Boolean,
    onRespondToBooking: (
        booking: PanditIncomingBooking,
        action: String,
        samagriVerified: Boolean,
        panditNote: String
    ) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }
    val allBookings = uiState.panditIncomingBookings
    val filteredBookings = remember(allBookings, selectedFilter) {
        when (selectedFilter) {
            1 -> allBookings.filter { it.panditVerificationStatus == "PENDING" }
            2 -> allBookings.filter { it.panditVerificationStatus == "CONFIRMED" || it.status == BookingStatus.CONFIRMED }
            else -> allBookings
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PanditCreamBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHindi) "बुकिंग इतिहास और लाइव अनुरोध" else "Booking History & Live Requests",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PanditInkDark
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(
                        if (isHindi) "सभी (${allBookings.size})" else "All (${allBookings.size})",
                        if (isHindi) "नए (${allBookings.count { it.panditVerificationStatus == "PENDING" }})" else "Pending (${allBookings.count { it.panditVerificationStatus == "PENDING" }})",
                        if (isHindi) "कन्फर्म" else "Confirmed"
                    )
                    chips.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedFilter == idx,
                            onClick = { selectedFilter = idx },
                            label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PanditBurntOrange,
                                selectedLabelColor = Color.White,
                                containerColor = PanditCardBg,
                                labelColor = PanditInkDark
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == idx,
                                borderColor = PanditCardBorder
                            )
                        )
                    }
                }
            }
        }

        if (filteredBookings.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PanditCardBg,
                    border = BorderStroke(1.dp, PanditCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventNote,
                            contentDescription = null,
                            tint = PanditBurntOrange,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (isHindi) "अभी कोई बुकिंग नहीं है" else "No Bookings Yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PanditInkDark
                        )
                        Text(
                            text = if (isHindi)
                                "जब भक्त The Spiritual Shop ऐप से आपको बुक करेंगे, तो सभी पूजा और सामग्री विवरण यहां लाइव दिखाई देंगे।"
                            else
                                "When devotees book you from The Spiritual Shop app, all Puja & Samagri details appear here live.",
                            fontSize = 13.sp,
                            color = PanditInkMuted
                        )
                    }
                }
            }
        } else {
            items(filteredBookings, key = { it.bookingId }) { booking ->
                PanditHistoryBookingCard(
                    booking = booking,
                    isBusy = uiState.isPanditSubmitting,
                    isHindi = isHindi,
                    onRespond = onRespondToBooking
                )
            }
        }
    }
}

@Composable
private fun PanditHistoryBookingCard(
    booking: PanditIncomingBooking,
    isBusy: Boolean,
    isHindi: Boolean,
    onRespond: (PanditIncomingBooking, String, Boolean, String) -> Unit
) {
    var samagriChecked by remember(booking.bookingId, booking.samagriVerified) {
        mutableStateOf(booking.samagriVerified)
    }
    var noteText by remember(booking.bookingId, booking.panditNote) {
        mutableStateOf(booking.panditNote)
    }
    val isPending = booking.panditVerificationStatus == "PENDING" || booking.panditVerificationStatus == "VERIFIED"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PanditCardBg,
        border = BorderStroke(1.dp, PanditCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.pujaType,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PanditInkDark,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (booking.panditVerificationStatus) {
                        "CONFIRMED" -> Color(0xFFE5F6EC)
                        "DECLINED" -> Color(0xFFFDECEC)
                        else -> PanditPeachPill
                    }
                ) {
                    Text(
                        text = booking.panditVerificationStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (booking.panditVerificationStatus) {
                            "CONFIRMED" -> PanditEmerald
                            "DECLINED" -> PanditDangerRed
                            else -> PanditBurntOrange
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${booking.customerName} • +91-${booking.mobile}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = PanditInkDark
            )
            Text(
                text = "${booking.preferredDate} at ${booking.preferredTime} • ${booking.city}",
                fontSize = 12.sp,
                color = PanditInkMuted
            )
            Text(
                text = "${booking.samagriOption.label} • Dakshina ${formatInr(booking.totalAmount)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PanditBurntOrange
            )

            if (isPending) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { samagriChecked = !samagriChecked }
                ) {
                    Checkbox(
                        checked = samagriChecked,
                        onCheckedChange = { samagriChecked = it },
                        colors = CheckboxDefaults.colors(checkedColor = PanditBurntOrange)
                    )
                    Text(
                        text = if (isHindi) "पूजा व सामग्री विवरण सत्यापित किया" else "Verified Puja & Samagri arrangement",
                        fontSize = 12.sp,
                        color = PanditInkDark
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(if (isHindi) "भक्त के लिए संदेश (वैकल्पिक)" else "Message for Devotee (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onRespond(booking, "CONFIRM", samagriChecked, noteText) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PanditEmerald)
                    ) {
                        Text(if (isHindi) "कन्फर्म करें" else "Confirm", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onRespond(booking, "DECLINE", samagriChecked, noteText) },
                        enabled = !isBusy,
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PanditDangerRed)
                    ) {
                        Text(if (isHindi) "अस्वीकार" else "Decline", color = PanditDangerRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PanditJiProfileTab(
    uiState: SpiritualShopUiState,
    app: PanditApplication,
    isHindi: Boolean,
    onEditPendingRegistration: () -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PanditCreamBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand & Account Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PanditCardBg,
                border = BorderStroke(1.dp, PanditCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_brand_logo),
                            contentDescription = "The Spiritual Shop, Pandit Ji Logo",
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Fit
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "The Spiritual Shop, Pandit Ji",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = PanditInkDark
                            )
                            Text(
                                text = app.email.ifBlank { uiState.userProfile.email },
                                fontSize = 12.sp,
                                color = PanditInkMuted
                            )
                        }
                    }

                    HorizontalDivider(color = PanditDivider)

                    ProfileInfoRow(
                        label = if (isHindi) "वेरिफिकेशन स्थिति" else "Admin Verification",
                        value = app.verificationStatus.label,
                        valueColor = if (app.verificationStatus == PanditVerificationStatus.APPROVED) PanditEmerald else PanditBurntOrange
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "बैंक / IFSC वेरिफिकेशन" else "Bank / IFSC Verification",
                        value = if (app.bankVerified) "Verified ✓" else "Pending Admin Match",
                        valueColor = if (app.bankVerified) PanditEmerald else PanditInkMuted
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "योग्यता" else "Qualification",
                        value = app.qualification.ifBlank { "Vedic Acharya" }
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "पूजा व कथा कौशल" else "Puja & Katha Skills",
                        value = app.skills.joinToString(", ").ifBlank { "Griha Pravesh, Satyanarayan Katha" }
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "भाषाएँ" else "Languages",
                        value = app.languages.joinToString(", ").ifBlank { "Hindi, Sanskrit" }
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "समय सीमा" else "Availability Hours",
                        value = app.availabilityTimeFrame.ifBlank { "${app.availableFromTime} to ${app.availableToTime}" }
                    )
                    ProfileInfoRow(
                        label = if (isHindi) "पता / शहर" else "Address / City",
                        value = listOf(app.address, app.city, app.state).filter { it.isNotBlank() }.joinToString(", ")
                    )
                }
            }
        }

        // Edit registration only when Pending or Rejected (never show raw form below approved account)
        if (app.verificationStatus != PanditVerificationStatus.APPROVED) {
            item {
                OutlinedButton(
                    onClick = onEditPendingRegistration,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pandit_profile_edit_registration"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, PanditBurntOrange)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = PanditBurntOrange)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "रजिस्ट्रेशन विवरण अपडेट करें" else "Edit & Resubmit Registration Details",
                        color = PanditBurntOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Sign Out Button
        item {
            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pandit_app_sign_out_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PanditDangerRed,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out")
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "साइन आउट करें (Sign Out)" else "Sign Out",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    valueColor: Color = PanditInkDark
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, fontSize = 11.sp, color = PanditInkMuted, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 14.sp, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}
