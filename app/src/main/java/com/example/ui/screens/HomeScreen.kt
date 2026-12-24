package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.mock.MockServices
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: SpiritualShopUiState,
    onSearchClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCategoryClick: (MainCategoryType) -> Unit,
    onCatalogCategoryClick: (com.example.data.model.CategoryCatalog) -> Unit = { onCategoryClick(it.type) },
    onProductClick: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onPanditClick: (String) -> Unit,
    onBookPanditClick: (String) -> Unit,
    onPujaServiceClick: (String) -> Unit,
    onConsultancyClick: (String) -> Unit,
    onViewAllProducts: () -> Unit,
    onUserLoginClick: () -> Unit = onProfileClick,
    onPanditLoginClick: () -> Unit = {}
) {
    val banners = uiState.banners
    val bannerPagerState = rememberPagerState(pageCount = { banners.size.coerceAtLeast(1) })

    LaunchedEffect(bannerPagerState, banners.size) {
        if (banners.size <= 1) return@LaunchedEffect
        while (true) {
            delay(4500)
            val next = (bannerPagerState.currentPage + 1) % banners.size
            bannerPagerState.animateScrollToPage(next)
        }
    }

    val toggles = uiState.featureToggles
    val visibleCategories = remember(uiState.categories, toggles) {
        uiState.categories.filter { cat ->
            when (cat.type) {
                MainCategoryType.PUJA_SAMAGRI -> toggles.pujaSamagriEnabled
                MainCategoryType.SPIRITUAL_PRODUCTS -> toggles.spiritualProductsEnabled
                MainCategoryType.SPIRITUAL_GIFTS -> toggles.spiritualGiftsEnabled
                MainCategoryType.PARTY_DECORATION -> toggles.partyDecorationEnabled
                MainCategoryType.PARTY_DISPOSABLES -> toggles.partyDisposablesEnabled
                MainCategoryType.PANDIT_BOOKING -> toggles.panditBookingEnabled
                MainCategoryType.PUJA_KATHA -> toggles.pujaBookingEnabled
                MainCategoryType.EXPERT_CONSULTANCY -> toggles.consultancyEnabled
            }
        }
    }
    val bestsellers = remember(uiState.products) {
        val marked = uiState.products.filter {
            it.isBestseller &&
                it.category != MainCategoryType.PARTY_DECORATION &&
                it.category != MainCategoryType.PARTY_DISPOSABLES
        }
        (if (marked.isNotEmpty()) marked else uiState.products).take(12)
    }
    val partyDecorProducts = remember(uiState.products) {
        uiState.products.filter {
            it.category == MainCategoryType.PARTY_DECORATION ||
                it.categoryId.equals(MainCategoryType.PARTY_DECORATION.name, ignoreCase = true)
        }
    }
    val partyDisposableProducts = remember(uiState.products) {
        uiState.products.filter {
            it.category == MainCategoryType.PARTY_DISPOSABLES ||
                it.categoryId.equals(MainCategoryType.PARTY_DISPOSABLES.name, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryWhite),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Official Brand Header + Quick Icons
        item {
            Surface(
                color = IvoryWhite,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite,
                                border = BorderStroke(0.8.dp, GoldenBorder)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_brand_logo),
                                    contentDescription = "The Spiritual Shop Official Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .height(44.dp)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = uiState.storeSettings.storeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = uiState.storeSettings.tagline,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 11.sp,
                                    color = MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier.testTag("home_header_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (uiState.unreadNotificationCount > 0) {
                                            Badge(containerColor = DeepMaroon, contentColor = PureWhite) {
                                                Text(
                                                    text = if (uiState.unreadNotificationCount > 9) "9+" else uiState.unreadNotificationCount.toString(),
                                                    fontSize = 9.sp
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifications",
                                        tint = DarkText
                                    )
                                }
                            }

                            if (toggles.wishlistEnabled) {
                                IconButton(
                                    onClick = onWishlistClick,
                                    modifier = Modifier.testTag("home_header_wishlist_button")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.wishlistIds.isNotEmpty()) {
                                                Badge(containerColor = WishlistRed, contentColor = PureWhite) {
                                                    Text(uiState.wishlistIds.size.toString(), fontSize = 9.sp)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Wishlist",
                                            tint = DarkText
                                        )
                                    }
                                }
                            }

                            if (toggles.cartEnabled) {
                                CartIconWithBadge(
                                    count = uiState.totalCartCount,
                                    onClick = onCartClick
                                )
                            }

                            IconButton(
                                onClick = onProfileClick,
                                modifier = Modifier.testTag("home_header_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = "My Account",
                                    tint = DeepMaroon
                                )
                            }
                        }
                    }

                    if (toggles.searchEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Search Bar
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable(onClick = onSearchClick)
                                .testTag("home_search_bar"),
                            shape = RoundedCornerShape(14.dp),
                            color = LightGrey,
                            border = BorderStroke(1.dp, DividerWarm)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = DeepMaroon,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Live Announcement Bar from Admin Panel
        if (uiState.storeSettings.announcementBar.isNotBlank()) {
            item {
                Surface(
                    color = DeepMaroon,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.storeSettings.announcementBar,
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Guest-only Welcome Back bar with User Login & Pandit Ji Login (strictly hidden once logged in)
        if (!uiState.userProfile.isSignedIn) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("home_welcome_back_role_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.2.dp, GoldenAccent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Welcome Back",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepMaroon,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Select User Login or Pandit Ji Login to Sign In / Sign Up",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onUserLoginClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("home_user_login_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Person, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("User Login", color = PureWhite, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onPanditLoginClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("home_pandit_login_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.3.dp, PremiumSaffron),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.SelfImprovement, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pandit Ji Login", color = DeepMaroon, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 2. Promotional Banner Carousel
        item {
            Spacer(modifier = Modifier.height(14.dp))
            if (banners.isNotEmpty()) {
                HorizontalPager(
                    state = bannerPagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val banner = banners[page.coerceIn(0, banners.lastIndex)]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                            .clickable { onCategoryClick(banner.targetCategory) }
                            .testTag("promo_banner_${banner.id}"),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, GoldenBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CatalogImage(
                                imageUrl = banner.imageUrl,
                                fallbackRes = banner.imageRes,
                                contentDescription = banner.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xE03A0D19),
                                            Color(0xAD4F1424),
                                            Color(0x33242424)
                                        )
                                    )
                                )
                        )
                        // Subtle official logo mark in top-right corner of banner
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = PureWhite.copy(alpha = 0.94f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_brand_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .height(26.dp)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PremiumSaffron.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = banner.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                                Text(
                                    text = banner.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = banner.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryWhite.copy(alpha = 0.92f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = IvoryWhite
                                ) {
                                    Text(
                                        text = banner.ctaText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepMaroon,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Carousel Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(banners.size) { index ->
                    val selected = bannerPagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) DeepMaroon else GoldenBorder)
                    )
                }
            }
        }

        // 3. All 6 Main Shopping & Service Categories
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Shop & Book by Category",
                subtitle = "Sacred products, Pandits, Pujas & Vedic guidance"
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                visibleCategories.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            HomeCategoryCard(
                                catalog = cat,
                                onClick = { onCatalogCategoryClick(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4. Bestselling Spiritual Products
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                title = "Sacred Bestsellers",
                subtitle = "Handcrafted brass, Rudraksha & festive hampers",
                actionText = "View All",
                onActionClick = onViewAllProducts
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bestsellers, key = { it.id }) { product ->
                    ProductGridCard(
                        product = product,
                        isWishlisted = product.id in uiState.wishlistIds,
                        onProductClick = { onProductClick(product.id) },
                        onWishlistToggle = { onToggleWishlist(product.id) },
                        onQuickAddCart = { onAddToCart(product) },
                        modifier = Modifier.width(172.dp)
                    )
                }
            }
        }

        // 5. Book Experienced Pandit Ji (Pan India)
        if (toggles.panditBookingEnabled) {
            item {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(
                    title = "Book Pandit Ji Online",
                    subtitle = "Experienced Vedic Acharyas across India",
                    actionText = "See All",
                    onActionClick = { onCategoryClick(MainCategoryType.PANDIT_BOOKING) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.pandits.filter { it.availabilityStatus != "INACTIVE" }.take(6), key = { it.id }) { pandit ->
                        HomePanditHighlightCard(
                            pandit = pandit,
                            onViewProfile = { onPanditClick(pandit.id) },
                            onBookNow = { onBookPanditClick(pandit.id) }
                        )
                    }
                }
            }
        }

        // 6. Puja & Katha Packages
        if (toggles.pujaBookingEnabled) {
            item {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(
                    title = "Puja & Katha Arrangements",
                    subtitle = "Complete Vedic rituals with Pandit & Samagri",
                    actionText = "Explore All",
                    onActionClick = { onCategoryClick(MainCategoryType.PUJA_KATHA) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.pujaServices.filter { it.availabilityStatus != "INACTIVE" }.take(6), key = { it.id }) { service ->
                        HomeServiceCompactCard(
                            title = service.name,
                            subtitle = "${service.duration} • ${service.categoryTag}",
                            priceText = "From ${formatInr(service.startingPrice)}",
                            rating = service.rating,
                            imageRes = service.imageRes,
                            imageUrl = service.imageUrl,
                            onClick = { onPujaServiceClick(service.id) }
                        )
                    }
                }
            }
        }

        // 7. Expert Spiritual Consultancy
        if (toggles.consultancyEnabled) {
            item {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(
                    title = "Expert Spiritual Consultancy",
                    subtitle = "Vedic Astrology, Numerology, Vastu & Tarot",
                    actionText = "Explore All",
                    onActionClick = { onCategoryClick(MainCategoryType.EXPERT_CONSULTANCY) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.consultancyServices.filter { it.availabilityStatus != "INACTIVE" }.take(6), key = { it.id }) { service ->
                        HomeServiceCompactCard(
                            title = service.name,
                            subtitle = "${service.duration} • Phone / Video",
                            priceText = formatInr(service.fee),
                            rating = service.rating,
                            imageRes = service.imageRes,
                            imageUrl = service.imageUrl,
                            onClick = { onConsultancyClick(service.id) }
                        )
                    }
                }
            }
        }

        // 7B. Birthday & Party Decoration Section
        if (toggles.partyDecorationEnabled && partyDecorProducts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(
                    title = "Birthday & Party Decoration",
                    subtitle = "Balloons, Happy Birthday foil banners, arch kits & poppers",
                    actionText = "View All (${partyDecorProducts.size})",
                    onActionClick = { onCategoryClick(MainCategoryType.PARTY_DECORATION) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("home_party_decoration_row")
                ) {
                    items(partyDecorProducts.take(12), key = { it.id }) { product ->
                        ProductGridCard(
                            product = product,
                            isWishlisted = product.id in uiState.wishlistIds,
                            onProductClick = { onProductClick(product.id) },
                            onWishlistToggle = { onToggleWishlist(product.id) },
                            onQuickAddCart = { onAddToCart(product) },
                            modifier = Modifier.width(172.dp)
                        )
                    }
                }
            }
        }

        // 7C. Party Disposables & Serveware Section
        if (toggles.partyDisposablesEnabled && partyDisposableProducts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(
                    title = "Party Disposables & Serveware",
                    subtitle = "Disposable glasses, dinner plates, spoons, donas & eco leaf thalis",
                    actionText = "View All (${partyDisposableProducts.size})",
                    onActionClick = { onCategoryClick(MainCategoryType.PARTY_DISPOSABLES) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("home_party_disposables_row")
                ) {
                    items(partyDisposableProducts.take(10), key = { it.id }) { product ->
                        ProductGridCard(
                            product = product,
                            isWishlisted = product.id in uiState.wishlistIds,
                            onProductClick = { onProductClick(product.id) },
                            onWishlistToggle = { onToggleWishlist(product.id) },
                            onQuickAddCart = { onAddToCart(product) },
                            modifier = Modifier.width(172.dp)
                        )
                    }
                }
            }
        }

        // 8. Brand Promise & Demo Notice
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCream),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "The Spiritual Shop Promise",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepMaroon
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PromiseBadge(Icons.Outlined.LocalShipping, "Pan India\nDelivery", Modifier.weight(1f))
                        PromiseBadge(Icons.Outlined.Verified, "Authentic\nSamagri", Modifier.weight(1f))
                        PromiseBadge(Icons.Outlined.Payments, "Cash on\nDelivery", Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            DemoNoticeBanner(
                text = "Free Pan India shipping above ${formatInr(uiState.storeSettings.freeDeliveryThreshold)} • Live Firebase Cloud Storefront",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HomeCategoryCard(
    catalog: CategoryCatalog,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(152.dp)
            .clickable(onClick = onClick)
            .testTag("home_category_${catalog.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
            ) {
                CatalogImage(
                    imageUrl = catalog.imageUrl,
                    fallbackRes = catalog.imageRes,
                    contentDescription = catalog.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x443A0D19))
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = catalog.displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = catalog.displayDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomePanditHighlightCard(
    pandit: PanditProfile,
    onViewProfile: () -> Unit,
    onBookNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(228.dp)
            .clickable(onClick = onViewProfile),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CatalogImage(
                    imageUrl = pandit.imageUrl,
                    fallbackRes = pandit.imageRes,
                    contentDescription = pandit.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pandit.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pandit.city} • ${pandit.experienceYears} yrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = pandit.specializations.take(2).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RatingPill(rating = pandit.rating, reviewCount = pandit.reviewCount)
                Text(
                    text = "From ${formatInr(pandit.startingPrice)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepMaroon
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onBookNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Book Pandit Ji", style = MaterialTheme.typography.labelMedium, color = PureWhite)
            }
        }
    }
}

@Composable
private fun HomeServiceCompactCard(
    title: String,
    subtitle: String,
    priceText: String,
    rating: Float,
    imageRes: Int,
    imageUrl: String = "",
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(206.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, DividerWarm),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            CatalogImage(
                imageUrl = imageUrl,
                fallbackRes = imageRes,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    RatingPill(rating = rating)
                }
            }
        }
    }
}

@Composable
private fun PromiseBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = PremiumSaffron, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DarkText,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
