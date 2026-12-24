package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.mock.MockServices
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpiritualShopUiState
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryAddressScreen(
    uiState: SpiritualShopUiState,
    isCheckoutMode: Boolean,
    onBack: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onSaveAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSetDefault: (String) -> Unit,
    onContinueToCheckout: () -> Unit
) {
    var editingAddress by remember { mutableStateOf<Address?>(null) }
    var showAddressForm by remember { mutableStateOf(uiState.addresses.isEmpty()) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = if (isCheckoutMode) "Delivery Address" else "My Saved Addresses",
                subtitle = if (isCheckoutMode) "Step 1 of 2 • Select or add address" else "${uiState.addresses.size} saved",
                onBack = onBack
            )
        },
        bottomBar = {
            if (isCheckoutMode && !showAddressForm && uiState.addresses.isNotEmpty()) {
                Surface(
                    color = PureWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(0.5.dp, DividerWarm)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        Button(
                            onClick = onContinueToCheckout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("address_continue_checkout_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                        ) {
                            Text("Continue to Checkout", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (showAddressForm) {
            AddressFormSection(
                initial = editingAddress,
                defaultUser = uiState.userProfile,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onCancel = {
                    editingAddress = null
                    showAddressForm = false
                },
                onSave = { addr ->
                    onSaveAddress(addr)
                    editingAddress = null
                    showAddressForm = false
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = {
                            editingAddress = null
                            showAddressForm = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_new_address_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, DeepMaroon)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = DeepMaroon)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add New Delivery Address", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
                    }
                }

                items(uiState.addresses, key = { it.id }) { addr ->
                    val selected = addr.id == uiState.selectedAddressId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAddress(addr.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DeepMaroon else DividerWarm)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onSelectAddress(addr.id) },
                                        colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon)
                                    )
                                    Text(addr.fullName, style = MaterialTheme.typography.titleMedium, color = DarkText)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = WarmCream, border = BorderStroke(0.8.dp, GoldenBorder)) {
                                        Text(
                                            addr.type.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepMaroon,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (addr.isDefault) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenSoft) {
                                            Text(
                                                "Default",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = addr.formattedSingleLine(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                            Text(
                                text = "Mobile: +91 ${addr.mobile}  •  ${addr.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkText,
                                modifier = Modifier.padding(start = 12.dp)
                            )

                            HorizontalDivider(color = DividerWarm, modifier = Modifier.padding(top = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!addr.isDefault) {
                                    TextButton(onClick = { onSetDefault(addr.id) }) {
                                        Text("Set Default", color = PremiumSaffron, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                TextButton(onClick = {
                                    editingAddress = addr
                                    showAddressForm = true
                                }) {
                                    Text("Edit", color = DeepMaroon, style = MaterialTheme.typography.labelMedium)
                                }
                                TextButton(onClick = { onDeleteAddress(addr.id) }) {
                                    Text("Delete", color = WishlistRed, style = MaterialTheme.typography.labelMedium)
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
private fun AddressFormSection(
    initial: Address?,
    defaultUser: UserProfile,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
    onSave: (Address) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: defaultUser.fullName) }
    var mobile by remember { mutableStateOf(initial?.mobile ?: defaultUser.mobile) }
    var altMobile by remember { mutableStateOf(initial?.alternateMobile ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: defaultUser.email) }
    var houseFlat by remember { mutableStateOf(initial?.houseFlat ?: "") }
    var streetArea by remember { mutableStateOf(initial?.streetArea ?: "") }
    var landmark by remember { mutableStateOf(initial?.landmark ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "") }
    var stateName by remember { mutableStateOf(initial?.state ?: "Maharashtra") }
    var pinCode by remember { mutableStateOf(initial?.pinCode ?: "") }
    var addressType by remember { mutableStateOf(initial?.type ?: AddressType.HOME) }
    var saveForFuture by remember { mutableStateOf(true) }
    var stateExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initial == null) "Add New Delivery Address" else "Edit Delivery Address",
            style = MaterialTheme.typography.headlineSmall,
            color = DeepMaroon
        )

        OutlinedTextField(
            value = fullName, onValueChange = { fullName = it; errorMsg = null },
            label = { Text("Full Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = mobile,
                onValueChange = { if (it.length <= 10 && it.all(Char::isDigit)) mobile = it; errorMsg = null },
                label = { Text("Mobile Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = altMobile,
                onValueChange = { if (it.length <= 10 && it.all(Char::isDigit)) altMobile = it },
                label = { Text("Alt. Mobile (Opt)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = email, onValueChange = { email = it; errorMsg = null },
            label = { Text("Email Address *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = houseFlat, onValueChange = { houseFlat = it; errorMsg = null },
            label = { Text("House / Flat Number *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = streetArea, onValueChange = { streetArea = it; errorMsg = null },
            label = { Text("Street / Area / Colony *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = landmark, onValueChange = { landmark = it },
            label = { Text("Landmark *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = city, onValueChange = { city = it; errorMsg = null },
                label = { Text("City *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = pinCode,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinCode = it; errorMsg = null },
                label = { Text("PIN Code *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.9f)
            )
        }

        ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = it }) {
            OutlinedTextField(
                value = stateName,
                onValueChange = {},
                readOnly = true,
                label = { Text("State *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                MockServices.indianStates.forEach { st ->
                    DropdownMenuItem(
                        text = { Text(st) },
                        onClick = { stateName = st; stateExpanded = false }
                    )
                }
            }
        }

        Text("Address Type", style = MaterialTheme.typography.titleSmall, color = DarkText)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AddressType.entries.forEach { t ->
                FilterChip(
                    selected = addressType == t,
                    onClick = { addressType = t },
                    label = { Text(t.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = PureWhite)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = saveForFuture,
                onCheckedChange = { saveForFuture = it },
                colors = CheckboxDefaults.colors(checkedColor = DeepMaroon)
            )
            Text("Save this address for future orders", style = MaterialTheme.typography.bodyMedium, color = DarkText)
        }

        if (errorMsg != null) {
            Text(errorMsg!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel", color = MutedText)
            }
            Button(
                onClick = {
                    when {
                        fullName.isBlank() -> errorMsg = "Full Name is required."
                        mobile.length != 10 -> errorMsg = "Enter a valid 10-digit Mobile Number."
                        !email.contains("@") -> errorMsg = "Enter a valid Email Address."
                        houseFlat.isBlank() -> errorMsg = "House/Flat Number is required."
                        streetArea.isBlank() -> errorMsg = "Street/Area is required."
                        landmark.isBlank() -> errorMsg = "Landmark is required."
                        city.isBlank() -> errorMsg = "City is required."
                        pinCode.length != 6 -> errorMsg = "Enter a valid 6-digit Indian PIN Code."
                        else -> {
                            onSave(
                                Address(
                                    id = initial?.id ?: "addr_${UUID.randomUUID().toString().take(6)}",
                                    fullName = fullName.trim(),
                                    mobile = mobile.trim(),
                                    alternateMobile = altMobile.trim(),
                                    email = email.trim(),
                                    houseFlat = houseFlat.trim(),
                                    streetArea = streetArea.trim(),
                                    landmark = landmark.trim(),
                                    city = city.trim(),
                                    state = stateName,
                                    pinCode = pinCode.trim(),
                                    type = addressType,
                                    isDefault = initial?.isDefault ?: saveForFuture
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1.3f).height(50.dp).testTag("save_address_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text("Save Address", color = PureWhite, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CheckoutScreen(
    uiState: SpiritualShopUiState,
    onBack: () -> Unit,
    onChangeAddress: () -> Unit,
    onPlaceOrder: () -> Unit,
    onApplyCoupon: (String) -> Unit = {},
    onRemoveCoupon: () -> Unit = {}
) {
    val items = uiState.activeCheckoutItems()
    val address = uiState.selectedAddress
    val settings = uiState.storeSettings
    val mrpSubtotal = items.sumOf { it.product.mrp * it.quantity }
    val sellingTotal = items.sumOf { it.product.price * it.quantity }
    val mrpDiscount = (mrpSubtotal - sellingTotal).coerceAtLeast(0)
    val couponDiscount = uiState.appliedCouponDiscount.coerceIn(0, sellingTotal)
    val discountedSelling = (sellingTotal - couponDiscount).coerceAtLeast(0)
    val shipping = if (discountedSelling >= settings.freeDeliveryThreshold || items.isEmpty()) 0 else settings.deliveryCharge
    val finalAmount = discountedSelling + shipping
    var codSelected by remember(settings.codEnabled) { mutableStateOf(settings.codEnabled) }
    var couponInput by remember(uiState.appliedCouponCode) { mutableStateOf(uiState.appliedCouponCode) }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Checkout & Payment",
                subtitle = "Step 2 of 2 • Review & Place Order",
                onBack = onBack
            )
        },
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
                        Text("Payable on Delivery", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(formatInr(finalAmount), style = MaterialTheme.typography.headlineSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onPlaceOrder,
                        enabled = items.isNotEmpty() && address != null && codSelected,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("checkout_place_order_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 28.dp)
                    ) {
                        Text("Place Order", style = MaterialTheme.typography.labelLarge, color = PureWhite)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Delivery Address
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Delivery Address", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                            TextButton(onClick = onChangeAddress) {
                                Text("Change", color = PremiumSaffron, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (address != null) {
                            Text("${address.fullName} (${address.type.label})", style = MaterialTheme.typography.titleSmall, color = DarkText)
                            Text(address.formattedSingleLine(), style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Text("+91 ${address.mobile}", style = MaterialTheme.typography.bodySmall, color = DarkText)
                        } else {
                            Text("No address selected. Please add a delivery address.", color = WishlistRed, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Selected Products
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Order Items (${items.sumOf { it.quantity }})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        items.forEach { cartItem ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CatalogImage(
                                    imageUrl = cartItem.product.primaryImageUrl,
                                    fallbackRes = cartItem.product.primaryFallbackRes,
                                    contentDescription = cartItem.product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cartItem.product.name, style = MaterialTheme.typography.bodyMedium, color = DarkText, maxLines = 1)
                                    Text("Qty: ${cartItem.quantity}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                Text(formatInr(cartItem.product.price * cartItem.quantity), style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Payment Method — ONLY Cash on Delivery (Phase 1)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.5.dp, DeepMaroon)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Payment Method", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCream)
                                .clickable { codSelected = true }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = codSelected,
                                onClick = { codSelected = true },
                                colors = RadioButtonDefaults.colors(selectedColor = DeepMaroon)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.cod_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                                Text(
                                    text = stringResource(R.string.cod_description),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                            Icon(Icons.Outlined.Payments, contentDescription = null, tint = SuccessGreen)
                        }
                    }
                }
            }

            // Live Coupon Code Card (Admin-Managed)
            if (uiState.featureToggles.couponsEnabled) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, DividerWarm)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Apply Coupon Code", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it.uppercase() },
                                    placeholder = { Text("Enter promo code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("checkout_coupon_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                if (uiState.appliedCouponCode.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            couponInput = ""
                                            onRemoveCoupon()
                                        },
                                        modifier = Modifier.height(52.dp).testTag("checkout_remove_coupon_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Remove", color = WishlistRed)
                                    }
                                } else {
                                    Button(
                                        onClick = { onApplyCoupon(couponInput) },
                                        modifier = Modifier.height(52.dp).testTag("checkout_apply_coupon_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                                    ) {
                                        Text("Apply", color = PureWhite)
                                    }
                                }
                            }
                            if (uiState.coupons.isNotEmpty() && uiState.appliedCouponCode.isBlank()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    uiState.coupons.take(3).forEach { coupon ->
                                        AssistChip(
                                            onClick = {
                                                couponInput = coupon.code
                                                onApplyCoupon(coupon.code)
                                            },
                                            label = { Text(coupon.code, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                            uiState.couponFeedback?.let { feedback ->
                                Text(
                                    text = feedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.appliedCouponCode.isNotBlank()) SuccessGreen else WishlistRed
                                )
                            }
                        }
                    }
                }
            }

            // Price Breakdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Price Details", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        SummaryLine("Subtotal (MRP)", formatInr(mrpSubtotal))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Catalog Discount", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Text("- ${formatInr(mrpDiscount)}", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        }
                        if (couponDiscount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon (${uiState.appliedCouponCode})", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Text("- ${formatInr(couponDiscount)}", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                        SummaryLine("Shipping Charges", if (shipping == 0) "FREE" else formatInr(shipping))
                        HorizontalDivider(color = GoldenBorder)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Final Payable Amount", style = MaterialTheme.typography.titleMedium, color = DarkText)
                            Text(formatInr(finalAmount), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(
    order: Order?,
    onTrackOrder: (String) -> Unit,
    onContinueShopping: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(containerColor = IvoryWhite) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(SuccessGreenSoft)
                        .border(2.dp, SuccessGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Success", tint = SuccessGreen, modifier = Modifier.size(60.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.order_placed_heading),
                style = MaterialTheme.typography.headlineLarge,
                color = DeepMaroon,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.order_placed_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (order != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryLine("Order ID", order.id)
                        SummaryLine("Order Date", order.orderDate)
                        SummaryLine("Delivery Address", order.address.formattedSingleLine())
                        SummaryLine("Payment Method", order.paymentMethod)
                        HorizontalDivider(color = DividerWarm)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Order Total", style = MaterialTheme.typography.titleMedium, color = DarkText)
                            Text(formatInr(order.totalAmount), style = MaterialTheme.typography.titleLarge, color = DeepMaroon, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            DemoNoticeBanner("Order Request Submitted • You will receive a live notification as soon as our team confirms or updates your order")
            Spacer(modifier = Modifier.height(24.dp))

            if (order != null) {
                Button(
                    onClick = { onTrackOrder(order.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("order_success_track_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text("Track Order", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedButton(
                onClick = onContinueShopping,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("order_success_continue_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldenAccent)
            ) {
                Text("Continue Shopping", style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: Order?,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            SpiritualTopBar(
                title = "Track Order",
                subtitle = order?.id ?: "",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (order == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Order not found.", color = MutedText)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DemoNoticeBanner("Live Order Tracking • Order confirmation & shipment updates are sent directly by The Spiritual Shop team")
            }

            // Order Header Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldenBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryLine("Order Number", order.id)
                        SummaryLine("Order Date", order.orderDate)
                        SummaryLine("Expected Delivery", order.expectedDeliveryDate)
                        SummaryLine("Payment Method", order.paymentMethod)
                        SummaryLine("Order Total", formatInr(order.totalAmount))
                        HorizontalDivider(color = DividerWarm)
                        Text("Delivery Address", style = MaterialTheme.typography.labelMedium, color = DeepMaroon)
                        Text(order.address.formattedSingleLine(), style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                }
            }

            // Vertical 6-step timeline
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Shipment Timeline", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        Spacer(modifier = Modifier.height(12.dp))

                        val steps = OrderStep.entries
                        steps.forEachIndexed { idx, step ->
                            val reached = step.index <= order.currentStep.index
                            val isCurrent = step == order.currentStep
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(30.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (reached) SuccessGreen else WarmCream)
                                            .border(1.5.dp, if (reached) SuccessGreen else GoldenBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (reached) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    if (idx < steps.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(42.dp)
                                                .background(if (step.index < order.currentStep.index) SuccessGreen else DividerWarm)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.padding(bottom = 14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = step.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (reached) DarkText else MutedText,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                                        )
                                        if (isCurrent) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = SaffronSoft) {
                                                Text(
                                                    "Current",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DeepMaroon,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(step.subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                            }
                        }
                    }
                }
            }

            // Products in this order
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Items in Order", style = MaterialTheme.typography.titleMedium, color = DeepMaroon)
                        order.items.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CatalogImage(
                                    imageUrl = item.product.primaryImageUrl,
                                    fallbackRes = item.product.primaryFallbackRes,
                                    contentDescription = item.product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.product.name, style = MaterialTheme.typography.titleSmall, color = DarkText, maxLines = 2)
                                    Text("Qty: ${item.quantity} • ${formatInr(item.product.price)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
