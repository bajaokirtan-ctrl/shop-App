package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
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
import com.example.data.mock.MockServices
import com.example.data.model.PujaKathaService
import com.example.data.model.SamagriOption
import com.example.data.model.UserProfile
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@Composable
fun PujaKathaListingScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onServiceClick: (String) -> Unit
) {
    var selectedTag by remember { mutableStateOf("All") }
    val tags = remember(uiState.pujaServices) {
        listOf("All") + uiState.pujaServices.map { it.categoryTag }.distinct()
    }
    val filtered = remember(uiState.pujaServices, selectedTag) {
        if (selectedTag == "All") uiState.pujaServices
        else uiState.pujaServices.filter { it.categoryTag == selectedTag }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Puja & Katha Booking",
                subtitle = "${filtered.size} sacred rituals & kathas",
                onBack = onBack,
                cartCount = uiState.totalCartCount,
                onCartClick = onCartClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tags) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    DemoNoticeBanner("Sacred Puja & Katha Packages • Pan India Pandit + Samagri arrangements")
                }
                items(filtered, key = { it.id }) { service ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onServiceClick(service.id) }
                            .testTag("puja_card_${service.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, GoldenBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            CatalogImage(
                                imageUrl = service.imageUrl,
                                fallbackRes = service.imageRes,
                                contentDescription = service.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = SaffronSoft) {
                                        Text(
                                            service.categoryTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepMaroon,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    RatingPill(rating = service.rating, reviewCount = service.reviewCount)
                                }
                                Text(service.name, style = MaterialTheme.typography.titleLarge, color = DarkText)
                                Text(service.shortDescription, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = GoldenAccent, modifier = Modifier.size(15.dp))
                                    Text("Duration: ${service.duration}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                HorizontalDivider(color = DividerWarm, modifier = Modifier.padding(vertical = 4.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Starting Estimate", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                        Text(formatInr(service.startingPrice), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onServiceClick(service.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                                    ) {
                                        Text("Explore & Book", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                    }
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
fun PujaKathaDetailScreen(
    service: PujaKathaService?,
    relatedServices: List<PujaKathaService>,
    onBack: () -> Unit,
    onBookPuja: (String) -> Unit,
    onRelatedClick: (String) -> Unit
) {
    if (service == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Puja Details", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Service not found") }
        }
        return
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = service.name, subtitle = service.categoryTag, onBack = onBack) },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp, border = BorderStroke(0.5.dp, DividerWarm)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Starting Price / Quote", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(formatInr(service.startingPrice), style = MaterialTheme.typography.headlineSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onBookPuja(service.id) },
                        modifier = Modifier.height(50.dp).testTag("puja_detail_book_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text("Book This Puja", color = PureWhite, style = MaterialTheme.typography.labelLarge)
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
                modifier = Modifier.fillMaxWidth().height(230.dp)
            )
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SaffronSoft) {
                        Text(service.duration, style = MaterialTheme.typography.labelMedium, color = DeepMaroon, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    RatingPill(rating = service.rating, reviewCount = service.reviewCount)
                }

                Text(service.name, style = MaterialTheme.typography.headlineMedium, color = DarkText)
                Text(service.fullDescription, style = MaterialTheme.typography.bodyLarge, color = DarkText)

                InfoSectionCard("Significance & Importance of Puja") {
                    Text(service.importance, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                }

                InfoSectionCard("Samagri Requirements") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        service.samagriRequirements.forEach { req ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text(req, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                        }
                    }
                }

                if (relatedServices.isNotEmpty()) {
                    Text("Related Puja & Katha Services", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(relatedServices, key = { it.id }) { rel ->
                            Card(
                                modifier = Modifier.width(190.dp).clickable { onRelatedClick(rel.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, DividerWarm)
                            ) {
                                Column {
                                    CatalogImage(
                                        imageUrl = rel.imageUrl,
                                        fallbackRes = rel.imageRes,
                                        contentDescription = rel.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(96.dp)
                                    )
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(rel.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("From ${formatInr(rel.startingPrice)}", style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PujaBookingFormScreen(
    service: PujaKathaService?,
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSubmitBooking: (
        service: PujaKathaService,
        customerName: String,
        mobile: String,
        email: String,
        preferredDate: String,
        preferredTime: String,
        city: String,
        stateName: String,
        pinCode: String,
        address: String,
        participants: String,
        specialInstructions: String,
        samagriOption: SamagriOption
    ) -> Unit
) {
    if (service == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Book Puja", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Service not found") }
        }
        return
    }

    var customerName by remember { mutableStateOf(userProfile.fullName) }
    var mobile by remember { mutableStateOf(userProfile.mobile) }
    var email by remember { mutableStateOf(userProfile.email) }
    var preferredDate by remember { mutableStateOf("08 Dec 2026") }
    var preferredTime by remember { mutableStateOf("08:30 AM") }
    var city by remember { mutableStateOf("Gurugram") }
    var stateName by remember { mutableStateOf("Haryana") }
    var pinCode by remember { mutableStateOf("122018") }
    var address by remember { mutableStateOf("") }
    var participants by remember { mutableStateOf("20") }
    var specialInstructions by remember { mutableStateOf("") }
    var samagriOption by remember { mutableStateOf(SamagriOption.PANDIT_PLUS_SAMAGRI) }
    var stateExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val total = service.startingPrice + samagriOption.extraCharge

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "Book ${service.name}", subtitle = "Choose date, time & arrangement details", onBack = onBack) },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp, border = BorderStroke(0.5.dp, DividerWarm)) {
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Estimated Total", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(formatInr(total), style = MaterialTheme.typography.headlineSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            when {
                                customerName.isBlank() -> errorMsg = "Customer name is required."
                                mobile.length != 10 -> errorMsg = "Valid 10-digit mobile number is required."
                                !email.contains("@") -> errorMsg = "Valid email is required."
                                preferredDate.isBlank() -> errorMsg = "Please select a puja date from the calendar."
                                preferredTime.isBlank() -> errorMsg = "Please select a preferred puja time."
                                city.isBlank() -> errorMsg = "City is required."
                                pinCode.length != 6 -> errorMsg = "Valid 6-digit PIN code is required."
                                address.isBlank() -> errorMsg = "Full address is required."
                                else -> onSubmitBooking(
                                    service, customerName, mobile, email, preferredDate, preferredTime,
                                    city, stateName, pinCode, address, participants, specialInstructions, samagriOption
                                )
                            }
                        },
                        modifier = Modifier.height(50.dp).testTag("puja_submit_booking_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        Text("Submit Booking Request", color = PureWhite, style = MaterialTheme.typography.labelLarge)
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
            DemoNoticeBanner("Live Puja & Katha Booking • Synced with real-time confirmation alerts")

            OutlinedTextField(
                value = service.name, onValueChange = {}, readOnly = true,
                label = { Text("Selected Puja / Katha") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customerName, onValueChange = { customerName = it; errorMsg = null },
                label = { Text("Customer Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = mobile, onValueChange = { if (it.length <= 10 && it.all(Char::isDigit)) mobile = it; errorMsg = null },
                    label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = participants, onValueChange = { if (it.all(Char::isDigit)) participants = it },
                    label = { Text("Participants") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.7f)
                )
            }
            OutlinedTextField(
                value = email, onValueChange = { email = it; errorMsg = null },
                label = { Text("Email *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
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
                sectionTitle = "Select Puja Date & Time *"
            )

            Text("Select Arrangement Package", style = MaterialTheme.typography.titleSmall, color = DeepMaroon)
            SamagriOption.entries.forEach { opt ->
                val selected = samagriOption == opt
                val label = when (opt) {
                    SamagriOption.PANDIT_ONLY -> "1. Only Pandit Ji"
                    SamagriOption.PANDIT_PLUS_SAMAGRI -> "2. Pandit Ji + Puja Samagri"
                    SamagriOption.COMPLETE_ARRANGEMENT -> "3. Complete Puja Arrangement"
                }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { samagriOption = opt },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (selected) WarmCream else PureWhite),
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DeepMaroon else DividerWarm)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = { samagriOption = opt }, colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon))
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                        }
                        Text(if (opt.extraCharge == 0) "Base" else "+${formatInr(opt.extraCharge)}", style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city, onValueChange = { city = it; errorMsg = null },
                    label = { Text("City *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pinCode, onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinCode = it; errorMsg = null },
                    label = { Text("PIN Code *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.8f)
                )
            }

            ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = it }) {
                OutlinedTextField(
                    value = stateName, onValueChange = {}, readOnly = true,
                    label = { Text("State *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                    MockServices.indianStates.forEach { st ->
                        DropdownMenuItem(text = { Text(st) }, onClick = { stateName = st; stateExpanded = false })
                    }
                }
            }

            OutlinedTextField(
                value = address, onValueChange = { address = it; errorMsg = null },
                label = { Text("Full Address *") }, minLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = specialInstructions, onValueChange = { specialInstructions = it },
                label = { Text("Special Instructions (Optional)") }, minLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
