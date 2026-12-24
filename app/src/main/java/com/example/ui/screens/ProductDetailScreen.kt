package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    product: Product?,
    isWishlisted: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {
    if (product == null) {
        Scaffold(
            containerColor = IvoryWhite,
            topBar = { SpiritualTopBar(title = "Product Details", onBack = onBack) }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Product not found.", color = MutedText)
            }
        }
        return
    }

    val galleryCount = if (product.imageUrls.isNotEmpty()) product.imageUrls.size else product.images.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { galleryCount })
    var zoomState by remember { mutableStateOf<Pair<String?, Int>?>(null) }
    var pinCode by remember { mutableStateOf("") }
    var deliveryStatus by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = IvoryWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpiritualTopBar(
                title = product.subcategory,
                onBack = onBack,
                cartCount = cartCount,
                onCartClick = onCartClick
            )
        },
        bottomBar = {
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedIconButton(
                        onClick = { onToggleWishlist(product.id) },
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("detail_wishlist_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isWishlisted) WishlistRed else GoldenBorder)
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) WishlistRed else DarkText
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onAddToCart(product)
                            scope.launch {
                                snackbarHostState.showSnackbar("Added to Shopping Cart")
                            }
                        },
                        enabled = product.inStock,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_add_to_cart_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (product.inStock) DeepMaroon else DividerWarm)
                    ) {
                        Text(
                            if (product.inStock) "Add to Cart" else "Out of Stock",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (product.inStock) DeepMaroon else MutedText
                        )
                    }

                    Button(
                        onClick = { onBuyNow(product) },
                        enabled = product.inStock,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_buy_now_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Buy Now", style = MaterialTheme.typography.labelLarge, color = PureWhite)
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
            // 1. Swipeable Product Gallery with Tap-to-Zoom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(PureWhite)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val url = product.imageUrls.getOrNull(page)
                    val fallbackRes = product.images.getOrElse(page) { product.primaryFallbackRes }
                    CatalogImage(
                        imageUrl = url,
                        fallbackRes = fallbackRes,
                        contentDescription = product.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .clickable { zoomState = url to fallbackRes }
                    )
                }
                HorizontalDivider(
                    color = DividerWarm,
                    thickness = 1.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .clickable {
                            val page = pagerState.currentPage
                            val url = product.imageUrls.getOrNull(page)
                            val fallbackRes = product.images.getOrElse(page) { product.primaryFallbackRes }
                            zoomState = url to fallbackRes
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom", tint = DeepMaroon, modifier = Modifier.size(16.dp))
                        Text("Tap to Zoom", style = MaterialTheme.typography.labelSmall, color = DeepMaroon, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (galleryCount > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(galleryCount) { idx ->
                            val selected = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (selected) 20.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) DeepMaroon else PureWhite.copy(alpha = 0.7f))
                            )
                        }
                    }
                }
            }

            // 2. Core Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.brand.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldenAccent,
                        fontWeight = FontWeight.Bold
                    )
                    RatingPill(rating = product.rating, reviewCount = product.reviewCount)
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkText
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = formatInr(product.price),
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.mrp > product.price) {
                        Text(
                            text = "MRP ${formatInr(product.mrp)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedText,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SuccessGreenSoft
                        ) {
                            Text(
                                text = "Save ${product.discountPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                val stockText = when {
                    !product.inStock || product.closingStock <= 0 -> "Currently Out of Stock"
                    product.closingStock <= product.lowStockThreshold -> "Hurry! Only ${product.closingStock} left in stock"
                    else -> "In Stock (${product.closingStock} available) • Cash on Delivery across India"
                }
                Text(
                    text = stockText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!product.inStock || product.closingStock <= 0) WishlistRed else SuccessGreen,
                    fontWeight = FontWeight.SemiBold
                )

                HorizontalDivider(color = DividerWarm)

                Text(
                    text = product.fullDescription,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DarkText
                )

                // 3. Delivery & PIN Code Check
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.LocalShipping, contentDescription = null, tint = DeepMaroon)
                            Text("Pan India Delivery Check", style = MaterialTheme.typography.titleMedium, color = DarkText)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pinCode,
                                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinCode = it },
                                placeholder = { Text("Enter 6-digit PIN Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = PureWhite, unfocusedContainerColor = PureWhite),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pincode_input")
                            )
                            Button(
                                onClick = {
                                    deliveryStatus = if (pinCode.length == 6) {
                                        "Pan India Delivery available to $pinCode! Estimated delivery: 4–6 working days. Cash on Delivery supported."
                                    } else {
                                        "Please enter a valid 6-digit Indian PIN code."
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumSaffron),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("pincode_check_button")
                            ) {
                                Text("Check", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (deliveryStatus != null) {
                            Text(
                                text = deliveryStatus!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pinCode.length == 6) SuccessGreen else WishlistRed,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "• Free Pan India shipping on orders above ₹999 (₹79 standard below ₹999)\n• 7-Day Replacement Policy for damaged or incorrect items upon unboxing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                    }
                }

                // 4. Material & Dimensions + Specifications
                DetailInfoCard(title = "Material & Dimensions") {
                    Text(product.materialAndDimensions, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                }

                DetailInfoCard(title = "Product Specifications") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.specifications.forEach { (k, v) ->
                            SummaryLine(label = k, value = v)
                        }
                    }
                }

                DetailInfoCard(title = "Spiritual & Practical Benefits") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        product.benefits.forEach { benefit ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text(benefit, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                        }
                    }
                }

                DetailInfoCard(title = "What's Included in the Package") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        product.packageContents.forEach { item ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = PremiumSaffron, modifier = Modifier.size(18.dp))
                                Text(item, style = MaterialTheme.typography.bodyMedium, color = DarkText)
                            }
                        }
                    }
                }

                // 5. Customer Reviews
                DetailInfoCard(title = "Customer Reviews") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        product.reviews.forEach { review ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${review.reviewerName} • ${review.city}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DarkText
                                    )
                                    RatingPill(rating = review.rating)
                                }
                                Text(review.comment, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Text(review.date, style = MaterialTheme.typography.labelSmall, color = GoldenAccent)
                                HorizontalDivider(color = DividerWarm)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (zoomState != null) {
        ZoomableImageDialog(
            imageRes = zoomState!!.second,
            imageUrl = zoomState!!.first,
            contentDescription = product.name,
            onDismiss = { zoomState = null }
        )
    }
}

@Composable
private fun DetailInfoCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, DividerWarm)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
            content()
        }
    }
}
