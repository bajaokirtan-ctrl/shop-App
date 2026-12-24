package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.mock.MockServices
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanditListingScreen(
    uiState: SpiritualShopUiState,
    initialPujaFilter: String? = null,
    onBack: (() -> Unit)? = null,
    onCartClick: () -> Unit,
    onViewProfile: (String) -> Unit,
    onBookNow: (String) -> Unit,
    onOpenPanditPortal: (register: Boolean) -> Unit = {}
) {
    var selectedCity by remember { mutableStateOf<String?>(null) }
    var selectedState by remember { mutableStateOf<String?>(null) }
    var selectedPuja by remember { mutableStateOf(initialPujaFilter?.takeIf { it != "all" }) }
    var selectedLanguage by remember { mutableStateOf<String?>(null) }
    var minExperience by remember { mutableIntStateOf(0) }
    var maxPrice by remember { mutableFloatStateOf(4000f) }
    var minRating by remember { mutableFloatStateOf(0f) }
    var showFilters by remember { mutableStateOf(false) }

    val cities = remember(uiState.pandits) { uiState.pandits.map { it.city }.distinct().sorted() }
    val states = remember(uiState.pandits) { uiState.pandits.map { it.state }.distinct().sorted() }
    val languages = remember(uiState.pandits) { uiState.pandits.flatMap { it.languages }.distinct().sorted() }
    val pujaTypes = remember(uiState.categories) {
        uiState.categories.firstOrNull { it.type == MainCategoryType.PANDIT_BOOKING }?.subcategories
            ?: MockServices.mainCategories.first { it.type == MainCategoryType.PANDIT_BOOKING }.subcategories
    }

    val filteredPandits = remember(
        uiState.pandits, selectedCity, selectedState, selectedPuja,
        selectedLanguage, minExperience, maxPrice, minRating
    ) {
        uiState.pandits.filter { p ->
            (selectedCity == null || p.city == selectedCity) &&
                (selectedState == null || p.state == selectedState) &&
                (selectedPuja == null || p.specializations.any { it.equals(selectedPuja, true) }) &&
                (selectedLanguage == null || p.languages.any { it.equals(selectedLanguage, true) }) &&
                p.experienceYears >= minExperience &&
                p.startingPrice <= maxPrice.toInt() &&
                p.rating >= minRating
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Book Pandit Ji",
                subtitle = "${filteredPandits.size} Verified Vedic Pandits across India",
                onBack = onBack,
                cartCount = uiState.totalCartCount,
                onCartClick = onCartClick,
                actions = {
                    IconButton(
                        onClick = { showFilters = true },
                        modifier = Modifier.testTag("pandit_filter_button")
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = "Filter Pandits", tint = DeepMaroon)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Quick Puja Type Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedPuja == null,
                        onClick = { selectedPuja = null },
                        label = { Text("All Ceremonies") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                    )
                }
                items(pujaTypes) { puja ->
                    FilterChip(
                        selected = selectedPuja == puja,
                        onClick = { selectedPuja = if (selectedPuja == puja) null else puja },
                        label = { Text(puja) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                    )
                }
            }

            if (filteredPandits.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.PersonSearch,
                    title = "No Pandits Match Filters",
                    subtitle = "Try expanding your city, language, or price filters to view more Vedic scholars.",
                    ctaText = "Reset Filters",
                    onCtaClick = {
                        selectedCity = null; selectedState = null; selectedPuja = null
                        selectedLanguage = null; minExperience = 0; maxPrice = 4000f; minRating = 0f
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        DemoNoticeBanner("Verified Vedic Pandits • LIVE availability & location synced across India")
                    }
                    items(filteredPandits, key = { it.id }) { pandit ->
                        PanditCard(
                            pandit = pandit,
                            onViewProfile = { onViewProfile(pandit.id) },
                            onBookNow = { onBookNow(pandit.id) }
                        )
                    }
                }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            containerColor = IvoryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Filter Pandit Ji", style = MaterialTheme.typography.headlineSmall, color = DeepMaroon)

                Text("City", style = MaterialTheme.typography.titleSmall, color = DarkText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCity == null,
                            onClick = { selectedCity = null },
                            label = { Text("All Cities") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                    items(cities) { c ->
                        FilterChip(
                            selected = selectedCity == c,
                            onClick = { selectedCity = if (selectedCity == c) null else c },
                            label = { Text(c) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Text("State", style = MaterialTheme.typography.titleSmall, color = DarkText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedState == null,
                            onClick = { selectedState = null },
                            label = { Text("All States") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                    items(states) { s ->
                        FilterChip(
                            selected = selectedState == s,
                            onClick = { selectedState = if (selectedState == s) null else s },
                            label = { Text(s) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Text("Language", style = MaterialTheme.typography.titleSmall, color = DarkText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLanguage == null,
                            onClick = { selectedLanguage = null },
                            label = { Text("Any") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                    items(languages) { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = if (selectedLanguage == lang) null else lang },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Text("Minimum Experience", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Any", 15 to "15+ yrs", 20 to "20+ yrs").forEach { (exp, label) ->
                        FilterChip(
                            selected = minExperience == exp,
                            onClick = { minExperience = exp },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Text("Max Starting Fee: ${formatInr(maxPrice.toInt())}", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 2000f..4000f,
                    colors = SliderDefaults.colors(thumbColor = DeepMaroon, activeTrackColor = PremiumSaffron)
                )

                Text("Minimum Rating", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f to "Any", 4.8f to "4.8★+", 4.9f to "4.9★+").forEach { (r, label) ->
                        FilterChip(
                            selected = minRating == r,
                            onClick = { minRating = r },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            selectedCity = null; selectedState = null; selectedPuja = null
                            selectedLanguage = null; minExperience = 0; maxPrice = 4000f; minRating = 0f
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", color = DeepMaroon)
                    }
                    Button(
                        onClick = { showFilters = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Show (${filteredPandits.size})", color = PureWhite)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PanditCard(
    pandit: PanditProfile,
    onViewProfile: () -> Unit,
    onBookNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("pandit_card_${pandit.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                CatalogImage(
                    imageUrl = pandit.imageUrl,
                    fallbackRes = pandit.imageRes,
                    contentDescription = pandit.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            pandit.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (pandit.isLiveOnline) SuccessGreenSoft else WarmCreamDarker,
                            border = BorderStroke(1.dp, if (pandit.isLiveOnline) SuccessGreen else DividerWarm)
                        ) {
                            Text(
                                text = if (pandit.isLiveOnline) "● LIVE" else "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pandit.isLiveOnline) SuccessGreen else MutedText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val locationLabel = pandit.currentLocation.ifBlank { "${pandit.city}, ${pandit.state}" }
                    Text("${pandit.experienceYears} Yrs Exp • $locationLabel", style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Languages: ${pandit.languages.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = DeepMaroon)
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RatingPill(rating = pandit.rating, reviewCount = pandit.reviewCount)
                        Surface(shape = RoundedCornerShape(6.dp), color = if (pandit.isLiveOnline) SuccessGreenSoft else WarmCream) {
                            Text(
                                pandit.availableTimeFrame.ifBlank { pandit.availabilityText },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pandit.isLiveOnline) SuccessGreen else MutedText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Specializations
            Text(
                text = "Specializes in: ${pandit.specializations.take(4).joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = DividerWarm)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Starting Dakshina", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Text(formatInr(pandit.startingPrice), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onViewProfile,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldenAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("View Profile", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onBookNow,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("pandit_book_now_${pandit.id}")
                    ) {
                        Text("Book Now", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun PanditDetailScreen(
    pandit: PanditProfile?,
    onBack: () -> Unit,
    onBookPandit: (String) -> Unit
) {
    if (pandit == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Pandit Profile", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Profile not found") }
        }
        return
    }

    var selectedDate by remember(pandit.id) { mutableStateOf(pandit.availableDates.firstOrNull() ?: "Tomorrow") }
    var showContactDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "Pandit Ji Profile", subtitle = "${pandit.city}, ${pandit.state}", onBack = onBack) },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp, border = BorderStroke(0.5.dp, DividerWarm)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showContactDialog = true },
                        modifier = Modifier.weight(0.8f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, GoldenAccent)
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Enquire", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onBookPandit(pandit.id) },
                        modifier = Modifier.weight(1.2f).height(50.dp).testTag("pandit_detail_book_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Book Pandit Ji", color = PureWhite, style = MaterialTheme.typography.labelLarge)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Profile Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCream),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CatalogImage(
                        imageUrl = pandit.imageUrl,
                        fallbackRes = pandit.imageRes,
                        contentDescription = pandit.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (pandit.isLiveOnline) SuccessGreenSoft else WarmCreamDarker,
                        border = BorderStroke(1.dp, if (pandit.isLiveOnline) SuccessGreen else DividerWarm)
                    ) {
                        Text(
                            text = if (pandit.isLiveOnline) "● LIVE NOW • Available in ${pandit.city}" else "Currently Offline • ${pandit.city}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pandit.isLiveOnline) SuccessGreen else MutedText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(pandit.name, style = MaterialTheme.typography.headlineMedium, color = DeepMaroon)
                    Text(
                        "${pandit.experienceYears} Years Vedic Experience • ${pandit.currentLocation.ifBlank { "${pandit.city}, ${pandit.state}" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                    if (pandit.availableTimeFrame.isNotBlank()) {
                        Text(
                            "Availability Timing: ${pandit.availableTimeFrame}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepMaroon,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        RatingPill(rating = pandit.rating, reviewCount = pandit.reviewCount)
                        Surface(shape = RoundedCornerShape(8.dp), color = PureWhite, border = BorderStroke(1.dp, GoldenBorder)) {
                            Text(
                                "From ${formatInr(pandit.startingPrice)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepMaroon,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bio
            InfoSectionCard("Biography") {
                Text(pandit.biography, style = MaterialTheme.typography.bodyMedium, color = DarkText)
            }

            // Qualifications
            InfoSectionCard("Vedic & Religious Qualifications") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    pandit.qualifications.forEach { q ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = PremiumSaffron, modifier = Modifier.size(18.dp))
                            Text(q, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                        }
                    }
                }
            }

            // Specializations
            InfoSectionCard("Puja Specializations") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pandit.specializations.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { spec ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = WarmCream,
                                    border = BorderStroke(0.8.dp, GoldenBorder)
                                ) {
                                    Text(
                                        spec,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepMaroon,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Languages & Service Locations
            InfoSectionCard("Languages & Service Locations") {
                SummaryLine("Languages", pandit.languages.joinToString(", "))
                Spacer(modifier = Modifier.height(6.dp))
                SummaryLine("Service Cities", pandit.serviceLocations.joinToString(", "))
            }

            // Available Dates
            InfoSectionCard("Available Dates") {
                Text("Select an auspicious date to check availability:", style = MaterialTheme.typography.bodySmall, color = MutedText)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pandit.availableDates) { dt ->
                        val active = selectedDate == dt
                        FilterChip(
                            selected = active,
                            onClick = { selectedDate = dt },
                            label = { Text(dt) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Selected Date: $selectedDate • Morning & Evening Muhurats open", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
            }

            // Reviews
            InfoSectionCard("Devotee Reviews") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pandit.reviews.forEach { r ->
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

    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            containerColor = IvoryWhite,
            title = { Text("Book & Connect with Pandit Ji", color = DeepMaroon) },
            text = {
                Text("Submit your ceremony date, time, and address through the 'Book Pandit Ji' form. Our team will confirm your booking with ${pandit.name} and send you a notification.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showContactDialog = false
                        onBookPandit(pandit.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text("Proceed to Book", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialog = false }) { Text("Close", color = MutedText) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanditBookingFormScreen(
    pandit: PanditProfile?,
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSubmitBooking: (
        pandit: PanditProfile,
        customerName: String,
        mobile: String,
        email: String,
        pujaType: String,
        preferredDate: String,
        preferredTime: String,
        city: String,
        stateName: String,
        pinCode: String,
        address: String,
        participants: String,
        languagePreference: String,
        specialRequirements: String,
        locationPreference: PujaLocationPreference,
        samagriOption: SamagriOption
    ) -> Unit
) {
    if (pandit == null) {
        Scaffold(containerColor = IvoryWhite, topBar = { SpiritualTopBar("Book Pandit Ji", onBack = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) { Text("Pandit not found") }
        }
        return
    }

    var customerName by remember { mutableStateOf(userProfile.fullName) }
    var mobile by remember { mutableStateOf(userProfile.mobile) }
    var email by remember { mutableStateOf(userProfile.email) }
    var pujaType by remember { mutableStateOf(pandit.specializations.firstOrNull() ?: "Satyanarayan Puja") }
    var preferredDate by remember { mutableStateOf("${pandit.availableDates.firstOrNull() ?: "10 Dec"} 2026") }
    var preferredTime by remember { mutableStateOf("09:00 AM") }
    var city by remember { mutableStateOf(pandit.city) }
    var stateName by remember { mutableStateOf(pandit.state) }
    var pinCode by remember { mutableStateOf("110001") }
    var address by remember { mutableStateOf("") }
    var participants by remember { mutableStateOf("10") }
    var languagePref by remember { mutableStateOf(pandit.languages.firstOrNull() ?: "Hindi") }
    var specialReq by remember { mutableStateOf("") }
    var locationPref by remember { mutableStateOf(PujaLocationPreference.HOME) }
    var samagriOption by remember { mutableStateOf(SamagriOption.PANDIT_PLUS_SAMAGRI) }

    var pujaDropdown by remember { mutableStateOf(false) }
    var stateDropdown by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val panditCharges = pandit.startingPrice
    val samagriCharges = samagriOption.extraCharge
    val serviceCharges = 200
    val totalEstimated = panditCharges + samagriCharges + serviceCharges

    Scaffold(
        containerColor = IvoryWhite,
        topBar = { SpiritualTopBar(title = "Book ${pandit.name}", subtitle = "Choose date, time & ceremony details", onBack = onBack) },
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
                        Text("Total Estimated", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(formatInr(totalEstimated), style = MaterialTheme.typography.headlineSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            when {
                                customerName.isBlank() -> errorMsg = "Please enter customer name."
                                mobile.length != 10 -> errorMsg = "Enter a valid 10-digit mobile number."
                                !email.contains("@") -> errorMsg = "Enter a valid email address."
                                preferredDate.isBlank() -> errorMsg = "Please select a puja date from the calendar."
                                preferredTime.isBlank() -> errorMsg = "Please select a preferred puja time."
                                city.isBlank() -> errorMsg = "Please enter city."
                                pinCode.length != 6 -> errorMsg = "Enter a valid 6-digit PIN code."
                                address.isBlank() -> errorMsg = "Please enter complete ceremony address."
                                else -> onSubmitBooking(
                                    pandit, customerName, mobile, email, pujaType, preferredDate, preferredTime,
                                    city, stateName, pinCode, address, participants, languagePref, specialReq,
                                    locationPref, samagriOption
                                )
                            }
                        },
                        modifier = Modifier.height(50.dp).testTag("pandit_confirm_booking_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text("Confirm Booking", color = PureWhite, style = MaterialTheme.typography.labelLarge)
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
            DemoNoticeBanner("Live Pandit Ji Booking • Instant confirmation & real-time updates")

            OutlinedTextField(
                value = customerName, onValueChange = { customerName = it; errorMsg = null },
                label = { Text("Customer Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10 && it.all(Char::isDigit)) mobile = it; errorMsg = null },
                    label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = participants,
                    onValueChange = { if (it.all(Char::isDigit)) participants = it },
                    label = { Text("Participants") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.7f)
                )
            }
            OutlinedTextField(
                value = email, onValueChange = { email = it; errorMsg = null },
                label = { Text("Email Address *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            // Puja Type Dropdown
            ExposedDropdownMenuBox(expanded = pujaDropdown, onExpandedChange = { pujaDropdown = it }) {
                OutlinedTextField(
                    value = pujaType, onValueChange = {}, readOnly = true,
                    label = { Text("Puja / Katha Type *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pujaDropdown) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = pujaDropdown, onDismissRequest = { pujaDropdown = false }) {
                    (pandit.specializations + "Other Religious Ceremony").distinct().forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { pujaType = item; pujaDropdown = false })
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
                sectionTitle = "Select Puja Date & Time *",
                quickDates = pandit.availableDates
            )

            // Location Preferences
            Text("Booking Preference", style = MaterialTheme.typography.titleSmall, color = DeepMaroon)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PujaLocationPreference.entries.forEach { pref ->
                    FilterChip(
                        selected = locationPref == pref,
                        onClick = { locationPref = pref },
                        label = { Text(pref.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                    )
                }
            }

            // Samagri Options
            Text("Samagri Options", style = MaterialTheme.typography.titleSmall, color = DeepMaroon)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SamagriOption.entries.forEach { opt ->
                    val selected = samagriOption == opt
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { samagriOption = opt },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (selected) WarmCream else PureWhite),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DeepMaroon else DividerWarm)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selected, onClick = { samagriOption = opt }, colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon))
                                Text(opt.label, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                            Text(
                                if (opt.extraCharge == 0) "Included" else "+${formatInr(opt.extraCharge)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepMaroon
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city, onValueChange = { city = it; errorMsg = null },
                    label = { Text("City *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinCode = it; errorMsg = null },
                    label = { Text("PIN Code *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.8f)
                )
            }

            ExposedDropdownMenuBox(expanded = stateDropdown, onExpandedChange = { stateDropdown = it }) {
                OutlinedTextField(
                    value = stateName, onValueChange = {}, readOnly = true,
                    label = { Text("State *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdown) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = stateDropdown, onDismissRequest = { stateDropdown = false }) {
                    MockServices.indianStates.forEach { st ->
                        DropdownMenuItem(text = { Text(st) }, onClick = { stateName = st; stateDropdown = false })
                    }
                }
            }

            OutlinedTextField(
                value = address, onValueChange = { address = it; errorMsg = null },
                label = { Text("Complete Address *") }, minLines = 2, shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_booking_address_input")
            )

            OutlinedTextField(
                value = languagePref, onValueChange = { languagePref = it },
                label = { Text("Language Preference") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = specialReq, onValueChange = { specialReq = it },
                label = { Text("Special Requirements (Optional)") }, minLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            // Price Breakdown
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCream),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Estimated Booking Charges", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                    SummaryLine("Pandit Booking Charges", formatInr(panditCharges))
                    SummaryLine("Samagri / Arrangement Charges", if (samagriCharges == 0) "₹0" else formatInr(samagriCharges))
                    SummaryLine("Coordination & Travel Allowance", formatInr(serviceCharges))
                    HorizontalDivider(color = GoldenBorder)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Estimated Amount", style = MaterialTheme.typography.titleMedium, color = DarkText)
                        Text(formatInr(totalEstimated), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun InfoSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, DividerWarm)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
            content()
        }
    }
}
