package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MainCategoryType
import com.example.data.model.Product
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

enum class ProductSortOption(val label: String) {
    POPULARITY("Popularity"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    NEW_ARRIVALS("New Arrivals"),
    CUSTOMER_RATING("Customer Rating")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListingScreen(
    uiState: SpiritualShopUiState,
    initialCategoryId: String?,
    initialSubcategory: String?,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    val productCategories = remember(uiState.categories) {
        uiState.categories.filter { cat ->
            val isBuiltInService = cat.id == cat.type.name && cat.type in setOf(
                MainCategoryType.PANDIT_BOOKING,
                MainCategoryType.PUJA_KATHA,
                MainCategoryType.EXPERT_CONSULTANCY
            )
            !isBuiltInService
        }
    }
    val initialSelectedKey = remember(initialCategoryId, uiState.categories) {
        val raw = initialCategoryId?.takeIf { it.isNotBlank() && !it.equals("all", ignoreCase = true) }
        if (raw == null) null
        else {
            val matchedCatalog = uiState.categories.firstOrNull {
                it.id.equals(raw, ignoreCase = true) ||
                    it.type.id.equals(raw, ignoreCase = true) ||
                    it.type.name.equals(raw, ignoreCase = true)
            }
            matchedCatalog?.id ?: MainCategoryType.entries.find {
                it.id.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            }?.name ?: raw
        }
    }
    val highestCatalogPrice = remember(uiState.products) {
        ((uiState.products.maxOfOrNull { it.price } ?: 4000).coerceAtLeast(4000)).toFloat()
    }
    var selectedCategoryKey by remember(initialSelectedKey) { mutableStateOf(initialSelectedKey) }
    var selectedSubcategory by remember { mutableStateOf(initialSubcategory?.takeIf { it != "all" }) }
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var maxPrice by remember(highestCatalogPrice) { mutableFloatStateOf(highestCatalogPrice) }
    var minRating by remember { mutableFloatStateOf(0f) }
    var inStockOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(ProductSortOption.POPULARITY) }

    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val selectedCatalog = remember(selectedCategoryKey, uiState.categories) {
        if (selectedCategoryKey == null) null
        else uiState.categories.firstOrNull {
            it.id.equals(selectedCategoryKey, ignoreCase = true) ||
                it.type.id.equals(selectedCategoryKey, ignoreCase = true) ||
                it.type.name.equals(selectedCategoryKey, ignoreCase = true)
        }
    }
    val selectedBuiltInType = remember(selectedCategoryKey, selectedCatalog) {
        if (selectedCategoryKey == null) null
        else MainCategoryType.entries.firstOrNull {
            it.id.equals(selectedCategoryKey, ignoreCase = true) ||
                it.name.equals(selectedCategoryKey, ignoreCase = true)
        } ?: selectedCatalog?.type
    }
    val isCustomSelectedCategory = remember(selectedCatalog) {
        selectedCatalog != null && !selectedCatalog.id.equals(selectedCatalog.type.name, ignoreCase = true)
    }

    val availableBrands = remember(uiState.products) {
        uiState.products.map { it.brand }.distinct().sorted()
    }
    val availableSubcategories = remember(selectedCategoryKey, selectedCatalog, selectedBuiltInType, isCustomSelectedCategory, uiState.products, uiState.categories) {
        val fromProducts = uiState.products
            .filter { p ->
                when {
                    selectedCategoryKey == null -> true
                    isCustomSelectedCategory && selectedCatalog != null ->
                        p.categoryId.equals(selectedCatalog.id, ignoreCase = true) ||
                            (selectedCatalog.subcategories.isNotEmpty() && selectedCatalog.subcategories.any { it.equals(p.subcategory, ignoreCase = true) })
                    else -> p.category == selectedBuiltInType || p.categoryId.equals(selectedCategoryKey, ignoreCase = true)
                }
            }
            .map { it.subcategory }
        val fromCategories = if (selectedCatalog != null) {
            selectedCatalog.subcategories
        } else {
            uiState.categories
                .filter { selectedBuiltInType == null || it.type == selectedBuiltInType }
                .flatMap { it.subcategories }
        }
        (fromCategories + fromProducts).filter { it.isNotBlank() }.distinct()
    }

    val filteredProducts = remember(
        uiState.products, selectedCategoryKey, selectedCatalog, selectedBuiltInType, isCustomSelectedCategory,
        selectedSubcategory, selectedBrand, maxPrice, minRating, inStockOnly, sortOption
    ) {
        val base = uiState.products.filter { p ->
            val matchesCategory = when {
                selectedCategoryKey == null -> true
                isCustomSelectedCategory && selectedCatalog != null ->
                    p.categoryId.equals(selectedCatalog.id, ignoreCase = true) ||
                        (selectedCatalog.subcategories.isNotEmpty() && selectedCatalog.subcategories.any { it.equals(p.subcategory, ignoreCase = true) })
                else -> p.category == selectedBuiltInType || p.categoryId.equals(selectedCategoryKey, ignoreCase = true)
            }
            matchesCategory &&
                (selectedSubcategory == null || p.subcategory.equals(selectedSubcategory, ignoreCase = true)) &&
                (selectedBrand == null || p.brand == selectedBrand) &&
                p.price <= maxPrice.toInt() &&
                p.rating >= minRating &&
                (!inStockOnly || p.inStock)
        }
        when (sortOption) {
            ProductSortOption.POPULARITY -> base.sortedByDescending { it.reviewCount }
            ProductSortOption.PRICE_LOW_HIGH -> base.sortedBy { it.price }
            ProductSortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.price }
            ProductSortOption.NEW_ARRIVALS -> base.sortedByDescending { it.isNewArrival }
            ProductSortOption.CUSTOMER_RATING -> base.sortedByDescending { it.rating }
        }
    }

    val screenTitle = selectedSubcategory ?: selectedCatalog?.displayTitle ?: selectedBuiltInType?.title ?: "All Spiritual Products"

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = screenTitle,
                subtitle = "${filteredProducts.size} items available",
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
            // Sort & Filter Action Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmCream)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showSortSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("product_sort_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldenBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sort: ${sortOption.label}", style = MaterialTheme.typography.labelMedium, color = DarkText, maxLines = 1)
                }

                OutlinedButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier
                        .weight(0.75f)
                        .height(40.dp)
                        .testTag("product_filter_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldenBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite)
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Filters", style = MaterialTheme.typography.labelMedium, color = DarkText)
                }
            }

            // Subcategory quick chips
            if (availableSubcategories.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubcategory == null,
                            onClick = { selectedSubcategory = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                    items(availableSubcategories) { sub ->
                        FilterChip(
                            selected = selectedSubcategory == sub,
                            onClick = { selectedSubcategory = if (selectedSubcategory == sub) null else sub },
                            label = { Text(sub) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Inventory2,
                    title = "No matching products",
                    subtitle = "Try adjusting your price range, brand, or rating filters.",
                    ctaText = "Reset All Filters",
                    onCtaClick = {
                        selectedCategoryKey = null
                        selectedSubcategory = null
                        selectedBrand = null
                        maxPrice = highestCatalogPrice
                        minRating = 0f
                        inStockOnly = false
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductGridCard(
                            product = product,
                            isWishlisted = product.id in uiState.wishlistIds,
                            onProductClick = { onProductClick(product.id) },
                            onWishlistToggle = { onToggleWishlist(product.id) },
                            onQuickAddCart = { onAddToCart(product) }
                        )
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = IvoryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text("Sort Products By", style = MaterialTheme.typography.headlineSmall, color = DeepMaroon)
                Spacer(modifier = Modifier.height(12.dp))
                ProductSortOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = sortOption == option,
                            onClick = {
                                sortOption = option
                                showSortSheet = false
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(option.label, style = MaterialTheme.typography.bodyLarge, color = DarkText)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = IvoryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Filter Products", style = MaterialTheme.typography.headlineSmall, color = DeepMaroon)

                // Category
                Text("Category", style = MaterialTheme.typography.titleSmall, color = DarkText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    item {
                        FilterChip(
                            selected = selectedCategoryKey == null,
                            onClick = {
                                selectedCategoryKey = null
                                selectedSubcategory = null
                            },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                    items(productCategories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryKey.equals(cat.id, ignoreCase = true),
                            onClick = {
                                selectedCategoryKey = cat.id
                                selectedSubcategory = null
                            },
                            label = { Text(cat.displayTitle) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                // Price Range
                Text("Maximum Price: ${formatInr(maxPrice.toInt())}", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 50f..highestCatalogPrice,
                    colors = SliderDefaults.colors(thumbColor = DeepMaroon, activeTrackColor = PremiumSaffron)
                )

                // Brand
                Text("Brand", style = MaterialTheme.typography.titleSmall, color = DarkText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedBrand == null,
                            onClick = { selectedBrand = null },
                            label = { Text("All Brands") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                    items(availableBrands) { brand ->
                        FilterChip(
                            selected = selectedBrand == brand,
                            onClick = { selectedBrand = if (selectedBrand == brand) null else brand },
                            label = { Text(brand) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                // Rating
                Text("Minimum Customer Rating", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f to "Any", 4.5f to "4.5★ & up", 4.8f to "4.8★ & up").forEach { (r, label) ->
                        FilterChip(
                            selected = minRating == r,
                            onClick = { minRating = r },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                        )
                    }
                }

                // Availability
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In Stock Only", style = MaterialTheme.typography.titleSmall, color = DarkText)
                    Switch(
                        checked = inStockOnly,
                        onCheckedChange = { inStockOnly = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepMaroon)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            selectedCategoryKey = null
                            selectedSubcategory = null
                            selectedBrand = null
                            maxPrice = highestCatalogPrice
                            minRating = 0f
                            inStockOnly = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", color = DeepMaroon)
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Apply (${filteredProducts.size})", color = PureWhite, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
