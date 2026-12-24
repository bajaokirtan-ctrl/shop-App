package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.CatalogImage
import com.example.ui.components.SpiritualTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerAdminScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onTestLiveSync: () -> Unit,
    onPublishFullCatalog: () -> Unit,
    onSaveProduct: (Product, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (CategoryCatalog, () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBanner: (PromoBanner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveSettings: (StoreSettings) -> Unit,
    onRefreshOrders: () -> Unit,
    onUpdateOrderStatus: (String, String, OrderStep, OrderCategoryStatus) -> Unit,
    onClearAdminStatus: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Products", "Categories", "Banners", "Orders", "Live Sync")

    var productQuery by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showNewProductSheet by remember { mutableStateOf(false) }

    var editingCategory by remember { mutableStateOf<CategoryCatalog?>(null) }
    var showNewCategorySheet by remember { mutableStateOf(false) }

    var editingBanner by remember { mutableStateOf<PromoBanner?>(null) }
    var showNewBannerSheet by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 3 && uiState.isStoreOwner) {
            onRefreshOrders()
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Seller Admin Panel",
                subtitle = "Live Firebase Sync • ${uiState.userProfile.email}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (uiState.isStoreOwner && selectedTab in 0..2) {
                ExtendedFloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> showNewProductSheet = true
                            1 -> showNewCategorySheet = true
                            2 -> showNewBannerSheet = true
                        }
                    },
                    containerColor = DeepMaroon,
                    contentColor = PureWhite,
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = {
                        Text(
                            when (selectedTab) {
                                0 -> "Add Product"
                                1 -> "New Category"
                                else -> "New Banner"
                            }
                        )
                    },
                    modifier = Modifier.testTag("admin_fab_add")
                )
            }
        }
    ) { innerPadding ->
        if (!uiState.isStoreOwner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(44.dp))
                        Text("Store Owner Access Only", style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        Text(
                            "Sign in with your store owner account to edit products, prices, photos, banners & categories live.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Sync Status Banner
            LiveSyncHeaderCard(
                uiState = uiState,
                onTestLiveSync = onTestLiveSync,
                onPublishFullCatalog = onPublishFullCatalog,
                onClearAdminStatus = onClearAdminStatus
            )

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = IvoryWhite,
                contentColor = DeepMaroon,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("admin_tab_$idx"),
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) DeepMaroon else MutedText
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminProductsTab(
                    products = uiState.products,
                    query = productQuery,
                    onQueryChange = { productQuery = it },
                    onEdit = { editingProduct = it },
                    onDelete = onDeleteProduct
                )
                1 -> AdminCategoriesTab(
                    categories = uiState.categories,
                    onEdit = { editingCategory = it },
                    onDelete = onDeleteCategory
                )
                2 -> AdminBannersTab(
                    banners = uiState.banners,
                    onEdit = { editingBanner = it },
                    onDelete = onDeleteBanner
                )
                3 -> AdminOrdersTab(
                    orders = uiState.adminOrders,
                    isBusy = uiState.isAdminBusy,
                    onRefresh = onRefreshOrders,
                    onUpdateStatus = onUpdateOrderStatus
                )
                4 -> AdminSettingsTab(
                    settings = uiState.storeSettings,
                    isBusy = uiState.isAdminBusy,
                    onSaveSettings = onSaveSettings,
                    onPublishFullCatalog = onPublishFullCatalog,
                    onTestLiveSync = onTestLiveSync,
                    onCopyRules = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("firestore.rules", LIVE_FIRESTORE_RULES_SNIPPET))
                        Toast.makeText(context, "firestore.rules copied! Paste & Publish in Firebase Console.", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }

    if (showNewProductSheet || editingProduct != null) {
        ProductEditorSheet(
            existing = editingProduct,
            categories = uiState.categories,
            isBusy = uiState.isAdminBusy,
            onDismiss = {
                showNewProductSheet = false
                editingProduct = null
            },
            onSave = { updated ->
                onSaveProduct(updated) {
                    showNewProductSheet = false
                    editingProduct = null
                }
            }
        )
    }

    if (showNewCategorySheet || editingCategory != null) {
        CategoryEditorSheet(
            existing = editingCategory,
            isBusy = uiState.isAdminBusy,
            onDismiss = {
                showNewCategorySheet = false
                editingCategory = null
            },
            onSave = { updated ->
                onSaveCategory(updated) {
                    showNewCategorySheet = false
                    editingCategory = null
                }
            }
        )
    }

    if (showNewBannerSheet || editingBanner != null) {
        BannerEditorSheet(
            existing = editingBanner,
            isBusy = uiState.isAdminBusy,
            onDismiss = {
                showNewBannerSheet = false
                editingBanner = null
            },
            onSave = { updated ->
                onSaveBanner(updated) {
                    showNewBannerSheet = false
                    editingBanner = null
                }
            }
        )
    }
}

@Composable
private fun LiveSyncHeaderCard(
    uiState: SpiritualShopUiState,
    onTestLiveSync: () -> Unit,
    onPublishFullCatalog: () -> Unit,
    onClearAdminStatus: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GoldenBorder)
    ) {
        Column(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(DeepMaroon, DeepMaroon.copy(alpha = 0.86f))))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Firebase Connected • Instant Live Sync",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.products.size} products • ${uiState.categories.size} categories • ${uiState.banners.size} banners",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmCream
                    )
                }
                if (uiState.isAdminBusy) {
                    CircularProgressIndicator(
                        color = GoldenAccent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPublishFullCatalog,
                    enabled = !uiState.isAdminBusy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldenAccent, contentColor = DeepMaroon),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("admin_publish_all_button")
                ) {
                    Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Publish Full Catalog Live", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onTestLiveSync,
                    enabled = !uiState.isAdminBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmCream),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("admin_test_sync_button")
                ) {
                    Text("Test Sync", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                }
            }
            if (uiState.adminSyncStatus != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SuccessGreen.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(uiState.adminSyncStatus, color = PureWhite, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = onClearAdminStatus, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = PureWhite, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            if (uiState.adminSyncError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WishlistRed.copy(alpha = 0.28f)
                ) {
                    Text(
                        text = uiState.adminSyncError,
                        color = PureWhite,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminProductsTab(
    products: List<Product>,
    query: String,
    onQueryChange: (String) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (String) -> Unit
) {
    val filtered = remember(products, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) products
        else products.filter {
            it.name.lowercase().contains(q) ||
                it.categoryId.lowercase().contains(q) ||
                it.subcategory.lowercase().contains(q)
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search products to edit price, photo or stock...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DeepMaroon) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CatalogImage(
                            imageUrl = product.primaryImageUrl,
                            fallbackRes = product.primaryFallbackRes,
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(product.name, style = MaterialTheme.typography.titleSmall, color = DarkText, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${formatInr(product.price)}  (MRP ${formatInr(product.mrp)})", style = MaterialTheme.typography.bodySmall, color = DeepMaroon, fontWeight = FontWeight.SemiBold)
                            Text("Stock: ${product.closingStock} • ${product.subcategory}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            IconButton(onClick = { onEdit(product) }, modifier = Modifier.testTag("admin_edit_product_${product.id}")) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit product", tint = DeepMaroon)
                            }
                            IconButton(onClick = { onDelete(product.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete product", tint = WishlistRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<CategoryCatalog>,
    onEdit: (CategoryCatalog) -> Unit,
    onDelete: (String) -> Unit
) {
    val builtInIds = remember { MainCategoryType.entries.map { it.name }.toSet() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, DividerWarm)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CatalogImage(
                        imageUrl = cat.imageUrl.ifBlank { null },
                        fallbackRes = cat.imageRes,
                        contentDescription = cat.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(58.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(cat.displayTitle, style = MaterialTheme.typography.titleSmall, color = DarkText, fontWeight = FontWeight.Bold)
                        Text(cat.displayDesc, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${cat.subcategories.size} subcategories • Order #${cat.sortOrder}", style = MaterialTheme.typography.labelSmall, color = GoldenAccent)
                    }
                    IconButton(onClick = { onEdit(cat) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit category", tint = DeepMaroon)
                    }
                    if (cat.id !in builtInIds) {
                        IconButton(onClick = { onDelete(cat.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete category", tint = WishlistRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBannersTab(
    banners: List<PromoBanner>,
    onEdit: (PromoBanner) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(banners, key = { it.id }) { banner ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogImage(
                        imageUrl = banner.imageUrl.ifBlank { null },
                        fallbackRes = banner.imageRes,
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(banner.badge, style = MaterialTheme.typography.labelSmall, color = GoldenAccent, fontWeight = FontWeight.Bold)
                            Text(banner.title, style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                            Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onEdit(banner) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit banner", tint = DeepMaroon)
                        }
                        IconButton(onClick = { onDelete(banner.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete banner", tint = WishlistRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<AdminOrderSummary>,
    isBusy: Boolean,
    onRefresh: () -> Unit,
    onUpdateStatus: (String, String, OrderStep, OrderCategoryStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${orders.size} Live Customer Order(s)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                TextButton(onClick = onRefresh, enabled = !isBusy) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh")
                }
            }
        }
        if (orders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Text(
                        text = "No customer orders placed yet. New COD orders from app users will appear here live.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }
        items(orders, key = { "${it.userId}_${it.orderId}" }) { ord ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ord.orderId, style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        Text(formatInr(ord.totalAmount), style = MaterialTheme.typography.titleSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                    Text("${ord.customerName} • ${ord.customerMobile}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                    Text(ord.itemsPreview, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Status: ${ord.currentStep.label} (${ord.status.label})", style = MaterialTheme.typography.labelMedium, color = PremiumSaffron, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OrderStep.entries.forEach { step ->
                            FilterChip(
                                selected = ord.currentStep == step && ord.status != OrderCategoryStatus.CANCELLED,
                                onClick = {
                                    val st = if (step == OrderStep.DELIVERED) OrderCategoryStatus.DELIVERED else OrderCategoryStatus.ACTIVE
                                    onUpdateStatus(ord.userId, ord.orderId, step, st)
                                },
                                label = { Text(step.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    settings: StoreSettings,
    isBusy: Boolean,
    onSaveSettings: (StoreSettings) -> Unit,
    onPublishFullCatalog: () -> Unit,
    onTestLiveSync: () -> Unit,
    onCopyRules: () -> Unit
) {
    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var announcement by remember(settings) { mutableStateOf(settings.announcementBar) }
    var freeThreshold by remember(settings) { mutableStateOf(settings.freeDeliveryThreshold.toString()) }
    var deliveryCharge by remember(settings) { mutableStateOf(settings.deliveryCharge.toString()) }
    var codEnabled by remember(settings) { mutableStateOf(settings.codEnabled) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Store Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("App Tagline") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = announcement,
                onValueChange = { announcement = it },
                label = { Text("Live Announcement Bar (Shown on Home)") },
                placeholder = { Text("e.g., Flat 15% OFF on Navratri Puja Kits!") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = freeThreshold,
                    onValueChange = { if (it.all(Char::isDigit)) freeThreshold = it },
                    label = { Text("Free Delivery Above (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = deliveryCharge,
                    onValueChange = { if (it.all(Char::isDigit)) deliveryCharge = it },
                    label = { Text("Delivery Charge (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cash on Delivery (COD) Enabled", style = MaterialTheme.typography.titleSmall, color = DarkText)
                Switch(checked = codEnabled, onCheckedChange = { codEnabled = it })
            }
        }
        item {
            Button(
                onClick = {
                    onSaveSettings(
                        settings.copy(
                            storeName = storeName.trim().ifBlank { "The Spiritual Shop" },
                            tagline = tagline.trim(),
                            announcementBar = announcement.trim(),
                            freeDeliveryThreshold = freeThreshold.toIntOrNull() ?: 999,
                            deliveryCharge = deliveryCharge.toIntOrNull() ?: 79,
                            codEnabled = codEnabled
                        )
                    )
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_settings_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text("Save Settings Live to App", color = PureWhite)
            }
        }
        item {
            HorizontalDivider(color = DividerWarm)
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCream),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Firebase Live Sync Tools", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    Text(
                        "If you see PERMISSION_DENIED when testing sync, copy the rules below and click Publish in Firebase Console → Firestore Database → Rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onCopyRules, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text("Copy firestore.rules", color = DeepMaroon)
                        }
                        OutlinedButton(onClick = onTestLiveSync, enabled = !isBusy, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text("Verify Live Sync", color = DeepMaroon)
                        }
                    }
                    Button(
                        onClick = onPublishFullCatalog,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumSaffron)
                    ) {
                        Text("Push All 30+ Products, Banners & Categories to Cloud", color = PureWhite)
                    }
                }
            }
        }
    }
}
