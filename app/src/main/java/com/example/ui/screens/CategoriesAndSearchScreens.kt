package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.mock.MockServices
import com.example.data.model.MainCategoryType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@Composable
fun CategoriesScreen(
    categories: List<com.example.data.model.CategoryCatalog> = MockServices.mainCategories,
    cartCount: Int,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onOpenProductListing: (String, String?) -> Unit,
    onOpenPandits: (String?) -> Unit,
    onOpenPujaKatha: () -> Unit,
    onOpenConsultancy: () -> Unit
) {
    var expandedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id ?: MainCategoryType.PUJA_SAMAGRI.name) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "All Categories",
                subtitle = "Explore Products, Pandits, Pujas & Consultancy",
                cartCount = cartCount,
                onCartClick = onCartClick,
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = DarkText)
                    }
                }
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
            items(categories, key = { it.id }) { catalog ->
                val isExpanded = expandedCategoryId == catalog.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, if (isExpanded) GoldenAccent else DividerWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 2.dp else 0.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedCategoryId = if (isExpanded) "" else catalog.id
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CatalogImage(
                                imageUrl = catalog.imageUrl,
                                fallbackRes = catalog.imageRes,
                                contentDescription = catalog.displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = catalog.displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = catalog.displayDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${catalog.subcategories.size} offerings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumSaffron,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = {
                                    val isBuiltInService = catalog.id == catalog.type.name && catalog.type in setOf(
                                        MainCategoryType.PANDIT_BOOKING,
                                        MainCategoryType.PUJA_KATHA,
                                        MainCategoryType.EXPERT_CONSULTANCY
                                    )
                                    if (isBuiltInService) {
                                        when (catalog.type) {
                                            MainCategoryType.PANDIT_BOOKING -> onOpenPandits(null)
                                            MainCategoryType.PUJA_KATHA -> onOpenPujaKatha()
                                            MainCategoryType.EXPERT_CONSULTANCY -> onOpenConsultancy()
                                            else -> onOpenProductListing(catalog.id, null)
                                        }
                                    } else {
                                        onOpenProductListing(catalog.id, null)
                                    }
                                }
                            ) {
                                Text("Open", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        if (isExpanded) {
                            HorizontalDivider(color = DividerWarm)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(WarmCream.copy(alpha = 0.55f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                catalog.subcategories.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEach { sub ->
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        val isBuiltInService = catalog.id == catalog.type.name && catalog.type in setOf(
                                                            MainCategoryType.PANDIT_BOOKING,
                                                            MainCategoryType.PUJA_KATHA,
                                                            MainCategoryType.EXPERT_CONSULTANCY
                                                        )
                                                        if (isBuiltInService) {
                                                            when (catalog.type) {
                                                                MainCategoryType.PANDIT_BOOKING -> onOpenPandits(sub)
                                                                MainCategoryType.PUJA_KATHA -> onOpenPujaKatha()
                                                                MainCategoryType.EXPERT_CONSULTANCY -> onOpenConsultancy()
                                                                else -> onOpenProductListing(catalog.id, sub)
                                                            }
                                                        } else {
                                                            onOpenProductListing(catalog.id, sub)
                                                        }
                                                    },
                                                shape = RoundedCornerShape(10.dp),
                                                color = PureWhite,
                                                border = BorderStroke(0.8.dp, GoldenBorder)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = sub,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = DarkText,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                        contentDescription = null,
                                                        tint = GoldenAccent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onAddRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onProductClick: (String) -> Unit,
    onPanditClick: (String) -> Unit,
    onPujaClick: (String) -> Unit,
    onConsultancyClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedScope by remember { mutableStateOf("All") }
    val scopes = listOf("All", "Products", "Pandit Ji", "Puja & Katha", "Consultancy")
    val suggestions = listOf(
        "Puja Thali", "Rudraksha", "Crystal Bracelet", "Shri Yantra",
        "Spiritual Gifts", "Griha Pravesh", "Bhagwat Katha", "Vedic Astrology", "Numerology"
    )

    val trimmed = query.trim()
    val matchedProducts = remember(trimmed, uiState.products) {
        if (trimmed.isBlank()) emptyList()
        else uiState.products.filter {
            it.name.contains(trimmed, true) ||
                it.subcategory.contains(trimmed, true) ||
                it.brand.contains(trimmed, true) ||
                it.shortDescription.contains(trimmed, true)
        }
    }
    val matchedPandits = remember(trimmed, uiState.pandits) {
        if (trimmed.isBlank()) emptyList()
        else uiState.pandits.filter {
            it.name.contains(trimmed, true) ||
                it.city.contains(trimmed, true) ||
                it.state.contains(trimmed, true) ||
                it.specializations.any { s -> s.contains(trimmed, true) }
        }
    }
    val matchedPujas = remember(trimmed, uiState.pujaServices) {
        if (trimmed.isBlank()) emptyList()
        else uiState.pujaServices.filter {
            it.name.contains(trimmed, true) ||
                it.categoryTag.contains(trimmed, true) ||
                it.shortDescription.contains(trimmed, true)
        }
    }
    val matchedConsultancies = remember(trimmed, uiState.consultancyServices) {
        if (trimmed.isBlank()) emptyList()
        else uiState.consultancyServices.filter {
            it.name.contains(trimmed, true) ||
                it.shortDescription.contains(trimmed, true) ||
                it.expertName.contains(trimmed, true)
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            Surface(color = IvoryWhite, shadowElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DeepMaroon)
                        }
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search Puja Products, Pandit Ji, Services…", maxLines = 1) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("universal_search_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(scopes) { scope ->
                            FilterChip(
                                selected = selectedScope == scope,
                                onClick = { selectedScope = scope },
                                label = { Text(scope) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trimmed.isBlank()) {
                if (uiState.recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recent Searches", style = MaterialTheme.typography.titleMedium, color = DarkText)
                            TextButton(onClick = onClearRecentSearches) {
                                Text("Clear", color = DeepMaroon)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            uiState.recentSearches.forEach { term ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { query = term }
                                        .padding(vertical = 8.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = MutedText, modifier = Modifier.size(18.dp))
                                    Text(term, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Popular Searches", style = MaterialTheme.typography.titleMedium, color = DarkText)
                    Spacer(modifier = Modifier.height(10.dp))
                    suggestions.chunked(3).forEach { chunk ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chunk.forEach { suggestion ->
                                AssistChip(
                                    onClick = {
                                        query = suggestion
                                        onAddRecentSearch(suggestion)
                                    },
                                    label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {
                val showProducts = selectedScope == "All" || selectedScope == "Products"
                val showPandits = selectedScope == "All" || selectedScope == "Pandit Ji"
                val showPujas = selectedScope == "All" || selectedScope == "Puja & Katha"
                val showConsult = selectedScope == "All" || selectedScope == "Consultancy"

                val totalMatches = (if (showProducts) matchedProducts.size else 0) +
                    (if (showPandits) matchedPandits.size else 0) +
                    (if (showPujas) matchedPujas.size else 0) +
                    (if (showConsult) matchedConsultancies.size else 0)

                if (totalMatches == 0) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.SearchOff,
                            title = "No matches for \"$trimmed\"",
                            subtitle = "Try searching for Rudraksha, Puja Thali, Griha Pravesh, Bhagwat Katha, or Astrology.",
                            ctaText = "Clear Search",
                            onCtaClick = { query = "" }
                        )
                    }
                } else {
                    if (showProducts && matchedProducts.isNotEmpty()) {
                        item {
                            Text("Spiritual Products (${matchedProducts.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        }
                        items(matchedProducts, key = { "sp_${it.id}" }) { p ->
                            SearchResultRow(
                                imageRes = p.primaryFallbackRes,
                                imageUrl = p.primaryImageUrl,
                                title = p.name,
                                subtitle = "${p.subcategory} • ${p.brand}",
                                priceText = formatInr(p.price),
                                onClick = {
                                    onAddRecentSearch(trimmed)
                                    onProductClick(p.id)
                                }
                            )
                        }
                    }

                    if (showPandits && matchedPandits.isNotEmpty()) {
                        item {
                            Text("Pandit Ji (${matchedPandits.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        }
                        items(matchedPandits, key = { "spnd_${it.id}" }) { pandit ->
                            SearchResultRow(
                                imageRes = pandit.imageRes,
                                imageUrl = pandit.imageUrl,
                                title = pandit.name,
                                subtitle = "${pandit.city}, ${pandit.state} • ${pandit.experienceYears} yrs exp",
                                priceText = "From ${formatInr(pandit.startingPrice)}",
                                onClick = {
                                    onAddRecentSearch(trimmed)
                                    onPanditClick(pandit.id)
                                }
                            )
                        }
                    }

                    if (showPujas && matchedPujas.isNotEmpty()) {
                        item {
                            Text("Puja & Katha Services (${matchedPujas.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        }
                        items(matchedPujas, key = { "spuj_${it.id}" }) { service ->
                            SearchResultRow(
                                imageRes = service.imageRes,
                                imageUrl = service.imageUrl,
                                title = service.name,
                                subtitle = "${service.categoryTag} • ${service.duration}",
                                priceText = "From ${formatInr(service.startingPrice)}",
                                onClick = {
                                    onAddRecentSearch(trimmed)
                                    onPujaClick(service.id)
                                }
                            )
                        }
                    }

                    if (showConsult && matchedConsultancies.isNotEmpty()) {
                        item {
                            Text("Expert Consultancy (${matchedConsultancies.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        }
                        items(matchedConsultancies, key = { "scon_${it.id}" }) { service ->
                            SearchResultRow(
                                imageRes = service.imageRes,
                                imageUrl = service.imageUrl,
                                title = service.name,
                                subtitle = "${service.duration} • ${service.expertName}",
                                priceText = formatInr(service.fee),
                                onClick = {
                                    onAddRecentSearch(trimmed)
                                    onConsultancyClick(service.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    imageRes: Int,
    imageUrl: String? = null,
    title: String,
    subtitle: String,
    priceText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, DividerWarm)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CatalogImage(
                imageUrl = imageUrl,
                fallbackRes = imageRes,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = DarkText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(priceText, style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GoldenAccent)
        }
    }
}
