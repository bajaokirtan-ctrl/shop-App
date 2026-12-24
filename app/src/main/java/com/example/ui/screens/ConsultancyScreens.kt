package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ConsultancyService
import com.example.data.model.ConsultationMode
import com.example.data.model.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@Composable
fun ConsultancyListingScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onServiceClick: (String) -> Unit
) {
    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Expert Consultancy",
                subtitle = "Vedic Astrology, Numerology, Vastu & Tarot",
                onBack = onBack,
                cartCount = uiState.totalCartCount,
                onCartClick = onCartClick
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
            item {
                DemoNoticeBanner("Expert Vedic Consultancy • Live booking & confirmation updates from our team")
            }

            items(uiState.consultancyServices, key = { it.id }) { service ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onServiceClick(service.id) }
                        .testTag("consultancy_card_${service.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldenBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CatalogImage(
                            imageUrl = service.imageUrl,
                            fallbackRes = service.imageRes,
                            contentDescription = service.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(104.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    service.duration,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumSaffron,
                                    fontWeight = FontWeight.Bold
                                )
                                RatingPill(rating = service.rating)
                            }
                            Text(service.name, style = MaterialTheme.typography.titleMedium, color = DarkText, fontWeight = FontWeight.Bold)
                            Text(
                                service.shortDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Consultation Fee", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                    Text(formatInr(service.fee), style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onServiceClick(service.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Explore Service", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultancyDetailScreen(
    service: ConsultancyService?,
    onBack: () -> Unit,
    onBookConsultation: (String) -> Unit
) {
    if (service == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Consultancy", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Service not found") }
        }
        return
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = service.name, subtitle = service.expertName, onBack = onBack) },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp, border = BorderStroke(0.5.dp, DividerWarm)) {
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Session Fee (${service.duration})", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(formatInr(service.fee), style = MaterialTheme.typography.headlineSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onBookConsultation(service.id) },
                        modifier = Modifier.height(50.dp).testTag("consultancy_detail_book_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text("Book Consultation", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            CatalogImage(
                imageUrl = service.imageUrl,
                fallbackRes = service.imageRes,
                contentDescription = service.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(220.dp)
            )

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SaffronSoft) {
                        Text(service.duration, style = MaterialTheme.typography.labelMedium, color = DeepMaroon, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    RatingPill(rating = service.rating, reviewCount = service.reviewCount)
                }

                Text(service.name, style = MaterialTheme.typography.headlineMedium, color = DarkText)
                Text("Guided by: ${service.expertName}", style = MaterialTheme.typography.titleSmall, color = GoldenAccent)
                Text(service.fullDescription, style = MaterialTheme.typography.bodyLarge, color = DarkText)

                InfoSectionCard("Available Consultation Modes") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        service.modes.forEach { mode ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = WarmCream,
                                border = BorderStroke(0.8.dp, GoldenBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val icon = when (mode) {
                                        ConsultationMode.PHONE -> Icons.Outlined.PhoneInTalk
                                        ConsultationMode.VIDEO -> Icons.Outlined.Videocam
                                        ConsultationMode.ONLINE -> Icons.Outlined.Chat
                                    }
                                    Icon(icon, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        mode.label.replace(" Consultation", ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DarkText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                InfoSectionCard("Key Benefits") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        service.benefits.forEach { b ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text(b, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                        }
                    }
                }

                InfoSectionCard("Consultation Process") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        service.processSteps.forEachIndexed { idx, step ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                Surface(shape = RoundedCornerShape(6.dp), color = DeepMaroon) {
                                    Text(
                                        "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(step, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                        }
                    }
                }

                InfoSectionCard("Client Reviews") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        service.reviews.forEach { r ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${r.reviewerName} • ${r.city}", style = MaterialTheme.typography.titleSmall, color = DarkText)
                                    RatingPill(rating = r.rating)
                                }
                                Text(r.comment, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                HorizontalDivider(color = DividerWarm)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultancyBookingFormScreen(
    service: ConsultancyService?,
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSubmitBooking: (
        service: ConsultancyService,
        fullName: String,
        mobile: String,
        email: String,
        dob: String,
        birthTime: String,
        birthPlace: String,
        mode: ConsultationMode,
        preferredDate: String,
        preferredTime: String,
        additionalInfo: String
    ) -> Unit
) {
    if (service == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Book Consultation", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Service not found") }
        }
        return
    }

    var fullName by remember { mutableStateOf(userProfile.fullName) }
    var mobile by remember { mutableStateOf(userProfile.mobile) }
    var email by remember { mutableStateOf(userProfile.email) }
    var dob by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(service.modes.firstOrNull() ?: ConsultationMode.PHONE) }
    var preferredDate by remember { mutableStateOf("03 Dec 2026") }
    var preferredTime by remember { mutableStateOf("06:30 PM") }
    var additionalInfo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "Book ${service.name}", subtitle = "Fee: ${formatInr(service.fee)} • ${service.duration}", onBack = onBack) },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp, border = BorderStroke(0.5.dp, DividerWarm)) {
                Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    Button(
                        onClick = {
                            when {
                                fullName.isBlank() -> errorMsg = "Full Name is required."
                                mobile.length != 10 -> errorMsg = "Enter a valid 10-digit Mobile Number."
                                !email.contains("@") -> errorMsg = "Enter a valid Email Address."
                                service.requiresBirthDetails && dob.isBlank() -> errorMsg = "Date of Birth is required for ${service.name}."
                                preferredDate.isBlank() -> errorMsg = "Please select a consultation date from the calendar."
                                preferredTime.isBlank() -> errorMsg = "Please select a preferred consultation time."
                                else -> onSubmitBooking(
                                    service, fullName, mobile, email, dob, birthTime, birthPlace,
                                    selectedMode, preferredDate, preferredTime, additionalInfo
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("consultancy_confirm_booking_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Confirm Consultation Booking (${formatInr(service.fee)})", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DemoNoticeBanner("Live Consultancy Booking • Synced with real-time confirmation alerts")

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

            if (service.requiresBirthDetails) {
                Text("Birth Details (For Accurate Vedic Chart)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dob, onValueChange = { dob = it; errorMsg = null },
                        label = { Text("Date of Birth *") }, placeholder = { Text("DD/MM/YYYY") },
                        singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = birthTime, onValueChange = { birthTime = it },
                        label = { Text("Birth Time") }, placeholder = { Text("07:30 AM") },
                        singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = birthPlace, onValueChange = { birthPlace = it },
                    label = { Text("Birth Place (City, State)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Select Consultation Type", style = MaterialTheme.typography.titleSmall, color = DeepMaroon)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                service.modes.forEach { mode ->
                    val active = selectedMode == mode
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedMode = mode },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (active) WarmCream else PureWhite),
                        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) DeepMaroon else DividerWarm)
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = active, onClick = { selectedMode = mode }, colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon))
                            Text(mode.label, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                        }
                    }
                }
            }

            ScheduleDateTimeSelector(
                selectedDate = preferredDate,
                selectedTime = preferredTime,
                onDateSelected = {
                    preferredDate = it
                    errorMsg = null
                },
                onTimeSelected = {
                    preferredTime = it
                    errorMsg = null
                },
                sectionTitle = "Select Consultation Date & Time *"
            )

            OutlinedTextField(
                value = additionalInfo, onValueChange = { additionalInfo = it },
                label = { Text("Questions / Additional Information") }, minLines = 3, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
