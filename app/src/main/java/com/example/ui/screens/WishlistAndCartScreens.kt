package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItem
import com.example.data.model.Product
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState

@Composable
fun WishlistScreen(
    uiState: SpiritualShopUiState,
    onProductClick: (String) -> Unit,
    onRemoveWishlist: (String) -> Unit,
    onMoveToCart: (Product) -> Unit,
    onCartClick: () -> Unit,
    onExploreProducts: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val wishlistProducts = remember(uiState.products, uiState.wishlistIds) {
        uiState.products.filter { it.id in uiState.wishlistIds }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "My Wishlist",
                subtitle = "${wishlistProducts.size} saved items",
                onBack = onBack,
                cartCount = uiState.totalCartCount,
                onCartClick = onCartClick
            )
        }
    ) { innerPadding ->
        if (wishlistProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Your Wishlist is Empty",
                    subtitle = "Save sacred puja thalis, Rudraksha malas, idols, and hampers here for quick ordering anytime.",
                    ctaText = "Explore Spiritual Products",
                    onCtaClick = onExploreProducts
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(wishlistProducts, key = { it.id }) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(product.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, DividerWarm),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CatalogImage(
                                imageUrl = product.primaryImageUrl,
                                fallbackRes = product.primaryFallbackRes,
                                contentDescription = product.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = product.brand,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldenAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DarkText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = formatInr(product.price),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepMaroon,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (product.mrp > product.price) {
                                        Text(
                                            text = formatInr(product.mrp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedText,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                        Text(
                                            text = "${product.discountPercent}% off",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onMoveToCart(product) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .testTag("wishlist_move_to_cart_${product.id}"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                        contentPadding = PaddingValues(horizontal = 10.dp)
                                    ) {
                                        Text("Move to Cart", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                                    }
                                    OutlinedIconButton(
                                        onClick = { onRemoveWishlist(product.id) },
                                        modifier = Modifier.size(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DividerWarm)
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove from Wishlist",
                                            tint = WishlistRed,
                                            modifier = Modifier.size(18.dp)
                                        )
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
fun CartScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSaveForLater: (Product) -> Unit,
    onMoveSavedToCart: (Product) -> Unit,
    onProceedToCheckout: () -> Unit,
    onExploreProducts: () -> Unit
) {
    val items = uiState.cartItems
    val settings = uiState.storeSettings
    val mrpSubtotal = items.sumOf { it.product.mrp * it.quantity }
    val sellingTotal = items.sumOf { it.product.price * it.quantity }
    val totalDiscount = (mrpSubtotal - sellingTotal).coerceAtLeast(0)
    val deliveryCharge = if (items.isEmpty() || sellingTotal >= settings.freeDeliveryThreshold) 0 else settings.deliveryCharge
    val finalTotal = sellingTotal + deliveryCharge

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Shopping Cart",
                subtitle = "${uiState.totalCartCount} item(s)",
                onBack = onBack
            )
        },
        bottomBar = {
            if (items.isNotEmpty()) {
                Surface(
                    color = PureWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(0.5.dp, DividerWarm)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Payable", style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text(
                                text = formatInr(finalTotal),
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepMaroon,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onProceedToCheckout,
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("cart_proceed_checkout_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                            contentPadding = PaddingValues(horizontal = 24.dp)
                        ) {
                            Text("Proceed to Checkout", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (items.isEmpty() && uiState.savedForLater.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Outlined.ShoppingBag,
                    title = "Your Shopping Cart is Empty",
                    subtitle = "Add sacred puja essentials, Rudraksha malas, or auspicious gift hampers to begin.",
                    ctaText = "Start Shopping",
                    onCtaClick = onExploreProducts
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (items.isNotEmpty()) {
                    if (sellingTotal < settings.freeDeliveryThreshold) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SaffronSoft,
                                border = BorderStroke(1.dp, GoldenBorder)
                            ) {
                                Text(
                                    text = "Add ${formatInr(settings.freeDeliveryThreshold - sellingTotal)} more for FREE Pan India shipping!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SuccessGreenSoft
                            ) {
                                Text(
                                    text = "Congratulations! You unlocked FREE Pan India Delivery.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    items(items, key = { it.product.id }) { cartItem ->
                        CartItemCard(
                            cartItem = cartItem,
                            onProductClick = { onProductClick(cartItem.product.id) },
                            onDecrease = { onUpdateQuantity(cartItem.product.id, -1) },
                            onIncrease = { onUpdateQuantity(cartItem.product.id, 1) },
                            onRemove = { onRemoveItem(cartItem.product.id) },
                            onSaveForLater = { onSaveForLater(cartItem.product) }
                        )
                    }

                    // Order Summary Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmCream),
                            border = BorderStroke(1.dp, GoldenBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Order Summary", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                                SummaryLine("Subtotal (MRP)", formatInr(mrpSubtotal))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Discount", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    Text("- ${formatInr(totalDiscount)}", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                                }
                                SummaryLine(
                                    "Delivery Charges",
                                    if (deliveryCharge == 0) "FREE" else formatInr(deliveryCharge)
                                )
                                HorizontalDivider(color = GoldenBorder)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total Amount", style = MaterialTheme.typography.titleMedium, color = DarkText)
                                    Text(formatInr(finalTotal), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (uiState.savedForLater.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Saved for Later (${uiState.savedForLater.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                    }
                    items(uiState.savedForLater, key = { "saved_${it.id}" }) { saved ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                    imageUrl = saved.primaryImageUrl,
                                    fallbackRes = saved.primaryFallbackRes,
                                    contentDescription = saved.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(saved.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(formatInr(saved.price), style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                                }
                                OutlinedButton(
                                    onClick = { onMoveSavedToCart(saved) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, DeepMaroon)
                                ) {
                                    Text("Move to Cart", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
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
private fun CartItemCard(
    cartItem: CartItem,
    onProductClick: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
    onSaveForLater: () -> Unit
) {
    val product = cartItem.product
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, DividerWarm)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.clickable(onClick = onProductClick),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CatalogImage(
                    imageUrl = product.primaryImageUrl,
                    fallbackRes = product.primaryFallbackRes,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(product.brand, style = MaterialTheme.typography.labelSmall, color = GoldenAccent, fontWeight = FontWeight.SemiBold)
                    Text(product.name, style = MaterialTheme.typography.titleSmall, color = DarkText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(formatInr(product.price), style = MaterialTheme.typography.titleMedium, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        if (product.mrp > product.price) {
                            Text(formatInr(product.mrp), style = MaterialTheme.typography.bodySmall, color = MutedText, textDecoration = TextDecoration.LineThrough)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DividerWarm)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream)
                ) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = DeepMaroon, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = cartItem.quantity.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(onClick = onIncrease, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = DeepMaroon, modifier = Modifier.size(16.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onSaveForLater, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = MutedText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save for Later", style = MaterialTheme.typography.labelMedium, color = MutedText)
                    }
                    TextButton(onClick = onRemove, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = WishlistRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Remove", style = MaterialTheme.typography.labelMedium, color = WishlistRed)
                    }
                }
            }
        }
    }
}
