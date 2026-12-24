package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.*
import com.example.ui.components.CatalogImage
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

internal suspend fun encodePickedImageToDataUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.Default) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            var sampleSize = 1
            val maxRaw = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxRaw / sampleSize > 1400) {
                sampleSize *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            ) ?: return@withContext null

            val maxEdge = 680f
            val scale = min(1f, min(maxEdge / decoded.width, maxEdge / decoded.height))
            val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else decoded

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 74, baos)
            var jpegBytes = baos.toByteArray()
            if (jpegBytes.size > 160_000) {
                baos.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, 52, baos)
                jpegBytes = baos.toByteArray()
            }
            scaled.recycle()
            if (jpegBytes.size > 240_000) return@withContext null
            val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductEditorSheet(
    existing: Product?,
    categories: List<CategoryCatalog>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectableCategories = remember(categories) {
        val core = listOf(
            MainCategoryType.PUJA_SAMAGRI.name to MainCategoryType.PUJA_SAMAGRI.title,
            MainCategoryType.SPIRITUAL_PRODUCTS.name to MainCategoryType.SPIRITUAL_PRODUCTS.title,
            MainCategoryType.SPIRITUAL_GIFTS.name to MainCategoryType.SPIRITUAL_GIFTS.title,
            MainCategoryType.PARTY_DECORATION.name to MainCategoryType.PARTY_DECORATION.title,
            MainCategoryType.PARTY_DISPOSABLES.name to MainCategoryType.PARTY_DISPOSABLES.title
        )
        val extra = categories
            .filter { cat ->
                cat.id !in setOf(
                    MainCategoryType.PUJA_SAMAGRI.name,
                    MainCategoryType.SPIRITUAL_PRODUCTS.name,
                    MainCategoryType.SPIRITUAL_GIFTS.name,
                    MainCategoryType.PARTY_DECORATION.name,
                    MainCategoryType.PARTY_DISPOSABLES.name,
                    MainCategoryType.PANDIT_BOOKING.name,
                    MainCategoryType.PUJA_KATHA.name,
                    MainCategoryType.EXPERT_CONSULTANCY.name
                )
            }
            .map { it.id to it.displayTitle }
        core + extra
    }

    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var selectedCategoryId by remember {
        mutableStateOf(existing?.categoryId?.ifBlank { existing.category.name } ?: MainCategoryType.PUJA_SAMAGRI.name)
    }
    var subcategory by remember { mutableStateOf(existing?.subcategory ?: "Daily Puja Essentials") }
    var brand by remember { mutableStateOf(existing?.brand ?: "The Spiritual Shop") }
    var priceText by remember { mutableStateOf(existing?.price?.toString() ?: "499") }
    var mrpText by remember { mutableStateOf(existing?.mrp?.toString() ?: "699") }
    var openingStockText by remember { mutableStateOf((existing?.openingStock ?: 50).toString()) }
    var closingStockText by remember { mutableStateOf((existing?.closingStock ?: 50).toString()) }
    var shortDesc by remember { mutableStateOf(existing?.shortDescription.orEmpty()) }
    var imageUrl by remember { mutableStateOf(existing?.primaryImageUrl.orEmpty()) }
    var isBestseller by remember { mutableStateOf(existing?.isBestseller ?: false) }
    var isNewArrival by remember { mutableStateOf(existing?.isNewArrival ?: (existing == null)) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingPhoto = true
                formError = null
                val encoded = encodePickedImageToDataUri(context, uri)
                if (encoded != null) {
                    imageUrl = encoded
                } else {
                    formError = "Could not process selected photo. Try a smaller image or HTTPS link."
                }
                isEncodingPhoto = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryWhite,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldenAccent) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Add New Product (Live)" else "Edit Product (Live)",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepMaroon,
                fontWeight = FontWeight.Bold
            )

            // Photo Preview + Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CatalogImage(
                    imageUrl = imageUrl.ifBlank { null },
                    fallbackRes = existing?.primaryFallbackRes ?: R.drawable.img_puja_samagri,
                    contentDescription = "Product preview photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isEncodingPhoto,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumSaffron),
                        modifier = Modifier.testTag("admin_pick_product_photo")
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEncodingPhoto) "Optimizing..." else "Pick Gallery Photo")
                    }
                    if (imageUrl.startsWith("data:image/")) {
                        Text("Uploaded photo ready for live sync", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                    }
                }
            }

            OutlinedTextField(
                value = if (imageUrl.startsWith("data:image/")) "" else imageUrl,
                onValueChange = { imageUrl = it.trim() },
                label = { Text("Or Paste Image Link (https://...)") },
                placeholder = { Text("https://example.com/product.jpg") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; formError = null },
                label = { Text("Product Name *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_product_name_input")
            )

            Text("Category", style = MaterialTheme.typography.labelMedium, color = MutedText)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectableCategories.forEach { (catId, label) ->
                    FilterChip(
                        selected = selectedCategoryId == catId,
                        onClick = { selectedCategoryId = catId },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { if (it.all(Char::isDigit)) priceText = it; formError = null },
                    label = { Text("Selling Price (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("admin_product_price_input")
                )
                OutlinedTextField(
                    value = mrpText,
                    onValueChange = { if (it.all(Char::isDigit)) mrpText = it },
                    label = { Text("MRP (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = openingStockText,
                    onValueChange = { if (it.all(Char::isDigit)) openingStockText = it },
                    label = { Text("Opening Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = closingStockText,
                    onValueChange = { if (it.all(Char::isDigit)) closingStockText = it },
                    label = { Text("Closing Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = subcategory,
                    onValueChange = { subcategory = it },
                    label = { Text("Subcategory") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = shortDesc,
                onValueChange = { shortDesc = it },
                label = { Text("Short Description") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = isBestseller,
                    onClick = { isBestseller = !isBestseller },
                    label = { Text("Bestseller") }
                )
                FilterChip(
                    selected = isNewArrival,
                    onClick = { isNewArrival = !isNewArrival },
                    label = { Text("New Arrival") }
                )
            }

            if (formError != null) {
                Text(formError!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val parsedPrice = priceText.toIntOrNull()
                    if (name.isBlank()) {
                        formError = "Please enter product name."
                        return@Button
                    }
                    if (parsedPrice == null || parsedPrice < 0) {
                        formError = "Please enter a valid selling price."
                        return@Button
                    }
                    val parsedMrp = (mrpText.toIntOrNull() ?: parsedPrice).coerceAtLeast(parsedPrice)
                    val opening = openingStockText.toIntOrNull() ?: 50
                    val closing = closingStockText.toIntOrNull() ?: opening
                    val resolvedEnum = MainCategoryType.entries.firstOrNull { it.name == selectedCategoryId }
                        ?: MainCategoryType.PUJA_SAMAGRI
                    val finalImages = buildList {
                        if (imageUrl.isNotBlank()) add(imageUrl.trim())
                        existing?.imageUrls?.drop(1)?.forEach { add(it) }
                    }
                    val updated = Product(
                        id = existing?.id ?: "prod_${System.currentTimeMillis()}",
                        name = name.trim(),
                        category = resolvedEnum,
                        subcategory = subcategory.trim().ifBlank { "General" },
                        brand = brand.trim().ifBlank { "The Spiritual Shop" },
                        price = parsedPrice,
                        mrp = parsedMrp,
                        rating = existing?.rating ?: 4.9f,
                        reviewCount = existing?.reviewCount ?: 12,
                        shortDescription = shortDesc.trim().ifBlank { "Authentic sacred product from The Spiritual Shop." },
                        fullDescription = existing?.fullDescription?.ifBlank { shortDesc.trim() }
                            ?: shortDesc.trim().ifBlank { "Authentic sacred product from The Spiritual Shop." },
                        specifications = existing?.specifications ?: mapOf("Origin" to "India"),
                        materialAndDimensions = existing?.materialAndDimensions ?: "Standard",
                        benefits = existing?.benefits ?: listOf("Authentic Spiritual Shop quality"),
                        packageContents = existing?.packageContents ?: listOf("1x ${name.trim()}"),
                        images = existing?.images ?: listOf(R.drawable.img_puja_samagri),
                        imageUrls = finalImages,
                        inStock = closing > 0,
                        openingStock = opening,
                        closingStock = closing,
                        lowStockThreshold = existing?.lowStockThreshold ?: 5,
                        isBestseller = isBestseller,
                        isNewArrival = isNewArrival,
                        reviews = existing?.reviews ?: emptyList(),
                        categoryId = selectedCategoryId
                    )
                    onSave(updated)
                },
                enabled = !isBusy && !isEncodingPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_save_product_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text(
                    if (isBusy) "Syncing Live..." else "Save & Sync Live to App",
                    color = PureWhite,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryEditorSheet(
    existing: CategoryCatalog?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (CategoryCatalog) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existing?.displayTitle.orEmpty()) }
    var shortDesc by remember { mutableStateOf(existing?.displayDesc.orEmpty()) }
    var subcatsText by remember { mutableStateOf(existing?.subcategories?.joinToString(", ").orEmpty()) }
    var sortOrderText by remember { mutableStateOf((existing?.sortOrder ?: 7).toString()) }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingPhoto = true
                formError = null
                val encoded = encodePickedImageToDataUri(context, uri)
                if (encoded != null) imageUrl = encoded
                else formError = "Could not process selected photo."
                isEncodingPhoto = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryWhite,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldenAccent) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Create New Category (Live)" else "Edit Category (Live)",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepMaroon,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CatalogImage(
                    imageUrl = imageUrl.ifBlank { null },
                    fallbackRes = existing?.imageRes ?: R.drawable.img_puja_samagri,
                    contentDescription = "Category cover photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(14.dp))
                )
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isEncodingPhoto,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumSaffron)
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEncodingPhoto) "Optimizing..." else "Pick Category Photo")
                }
            }

            OutlinedTextField(
                value = if (imageUrl.startsWith("data:image/")) "" else imageUrl,
                onValueChange = { imageUrl = it.trim() },
                label = { Text("Or Image Link (https://...)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; formError = null },
                label = { Text("Category Name *") },
                placeholder = { Text("e.g., Rudraksha & Malas") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_category_title_input")
            )
            OutlinedTextField(
                value = shortDesc,
                onValueChange = { shortDesc = it },
                label = { Text("Short Description") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subcatsText,
                onValueChange = { subcatsText = it },
                label = { Text("Subcategories (comma separated)") },
                placeholder = { Text("Nepali Rudraksha, Tulsi Mala, Sphatik") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sortOrderText,
                onValueChange = { if (it.all(Char::isDigit)) sortOrderText = it },
                label = { Text("Display Order (1, 2, 3...)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (formError != null) {
                Text(formError!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        formError = "Please enter category name."
                        return@Button
                    }
                    val generatedId = existing?.id ?: title.trim()
                        .uppercase()
                        .replace(Regex("[^A-Z0-9]+"), "_")
                        .trim('_')
                        .ifBlank { "CAT_${System.currentTimeMillis()}" }
                    val subs = subcatsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val updated = CategoryCatalog(
                        type = existing?.type ?: MainCategoryType.PUJA_SAMAGRI,
                        imageRes = existing?.imageRes ?: R.drawable.img_puja_samagri,
                        subcategories = subs,
                        id = generatedId,
                        displayTitle = title.trim(),
                        displayDesc = shortDesc.trim().ifBlank { "Curated spiritual collection" },
                        imageUrl = imageUrl.trim(),
                        active = true,
                        sortOrder = sortOrderText.toIntOrNull() ?: 7
                    )
                    onSave(updated)
                },
                enabled = !isBusy && !isEncodingPhoto,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_save_category_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text(if (isBusy) "Syncing Live..." else "Save Category Live", color = PureWhite)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BannerEditorSheet(
    existing: PromoBanner?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (PromoBanner) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var badge by remember { mutableStateOf(existing?.badge ?: "FESTIVE OFFER") }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(existing?.subtitle.orEmpty()) }
    var ctaText by remember { mutableStateOf(existing?.ctaText ?: "Shop Now") }
    var targetCat by remember { mutableStateOf(existing?.targetCategory ?: MainCategoryType.PUJA_SAMAGRI) }
    var sortOrderText by remember { mutableStateOf((existing?.sortOrder ?: 1).toString()) }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingPhoto = true
                formError = null
                val encoded = encodePickedImageToDataUri(context, uri)
                if (encoded != null) imageUrl = encoded
                else formError = "Could not process selected banner image."
                isEncodingPhoto = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryWhite,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldenAccent) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Add Home Banner (Live)" else "Edit Home Banner (Live)",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepMaroon,
                fontWeight = FontWeight.Bold
            )

            CatalogImage(
                imageUrl = imageUrl.ifBlank { null },
                fallbackRes = existing?.imageRes ?: R.drawable.img_puja_samagri,
                contentDescription = "Banner preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Button(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                enabled = !isEncodingPhoto,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PremiumSaffron)
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEncodingPhoto) "Optimizing..." else "Pick Banner Photo")
            }

            OutlinedTextField(
                value = if (imageUrl.startsWith("data:image/")) "" else imageUrl,
                onValueChange = { imageUrl = it.trim() },
                label = { Text("Or Banner Image Link (https://...)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = badge,
                onValueChange = { badge = it },
                label = { Text("Top Badge") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; formError = null },
                label = { Text("Banner Headline *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_banner_title_input")
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Subtitle") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ctaText,
                    onValueChange = { ctaText = it },
                    label = { Text("Button Text") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { if (it.all(Char::isDigit)) sortOrderText = it },
                    label = { Text("Order") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(96.dp)
                )
            }

            Text("Tap Target Section", style = MaterialTheme.typography.labelMedium, color = MutedText)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MainCategoryType.entries.forEach { cat ->
                    FilterChip(
                        selected = targetCat == cat,
                        onClick = { targetCat = cat },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            if (formError != null) {
                Text(formError!!, color = WishlistRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        formError = "Please enter banner headline."
                        return@Button
                    }
                    val updated = PromoBanner(
                        id = existing?.id ?: "banner_${System.currentTimeMillis()}",
                        badge = badge.trim().ifBlank { "FEATURED" },
                        title = title.trim(),
                        subtitle = subtitle.trim(),
                        ctaText = ctaText.trim().ifBlank { "Explore Now" },
                        targetCategory = targetCat,
                        imageRes = existing?.imageRes ?: R.drawable.img_puja_samagri,
                        imageUrl = imageUrl.trim(),
                        active = true,
                        sortOrder = sortOrderText.toIntOrNull() ?: 1
                    )
                    onSave(updated)
                },
                enabled = !isBusy && !isEncodingPhoto,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_save_banner_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text(if (isBusy) "Syncing Live..." else "Save Banner Live", color = PureWhite)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

internal const val LIVE_FIRESTORE_RULES_SNIPPET = """rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} { allow read, write: if false; }

    function isSignedIn() { return request.auth != null; }
    function isOwner(userId) { return isSignedIn() && request.auth.uid == userId; }
    function isAdmin() {
      return isSignedIn() && (
        exists(/databases/${'$'}(database)/documents/admins/${'$'}(request.auth.uid)) ||
        ('email' in request.auth.token &&
         request.auth.token.email.lower() == 'bajaokirtan@gmail.com')
      );
    }
    function isValidId(id) {
      return id is string && id.size() >= 1 && id.size() <= 128 && id.matches('^[a-zA-Z0-9_\\-]+${'$'}');
    }
    function incoming() { return request.resource.data; }

    function isValidCatalogProduct(data) {
      return data.name is string && data.name.size() >= 1 && data.name.size() <= 180 &&
             data.category is string && data.category.size() >= 1 && data.category.size() <= 128 &&
             data.price is number && data.price >= 0 && data.price <= 5000000 &&
             (!('mrp' in data) || (data.mrp is number && data.mrp >= 0 && data.mrp <= 5000000)) &&
             (!('openingStock' in data) || (data.openingStock is number && data.openingStock >= 0 && data.openingStock <= 1000000)) &&
             (!('closingStock' in data) || (data.closingStock is number && data.closingStock >= 0 && data.closingStock <= 1000000)) &&
             (!('inStock' in data) || data.inStock is bool) &&
             (!('imageUrls' in data) || (data.imageUrls is list && data.imageUrls.size() <= 12));
    }

    match /admins/{adminId} { allow get: if isOwner(adminId); allow list, write: if false; }
    match /products/{productId} {
      allow read: if true;
      allow create, update: if isAdmin() && isValidId(productId) && isValidCatalogProduct(incoming());
      allow delete: if isAdmin() && isValidId(productId);
    }
    match /banners/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }
    match /categories/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }
    match /pandits/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }
    match /pujaServices/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }
    match /consultancyServices/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }
    match /appConfig/{id} { allow read: if true; allow write: if isAdmin() && isValidId(id); }

    match /{path=**}/orders/{orderId} { allow read: if isAdmin(); }
    match /{path=**}/panditBookings/{bookingId} { allow read: if isAdmin(); }
    match /{path=**}/pujaBookings/{bookingId} { allow read: if isAdmin(); }
    match /{path=**}/consultancyBookings/{bookingId} { allow read: if isAdmin(); }

    match /users/{userId} {
      allow get: if (isOwner(userId) && isValidId(userId)) || isAdmin();
      allow list: if isAdmin();
      allow create, update, delete: if isOwner(userId) && isValidId(userId);
      match /cart/{id} { allow read, write: if isOwner(userId) && isValidId(id); }
      match /addresses/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow write: if isOwner(userId) && isValidId(id); }
      match /orders/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow create: if isOwner(userId) && isValidId(id); allow update: if isValidId(id) && (isAdmin() || isOwner(userId)); allow delete: if false; }
      match /panditBookings/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow create: if isOwner(userId) && isValidId(id); allow update: if isValidId(id) && (isAdmin() || isOwner(userId)); allow delete: if false; }
      match /pujaBookings/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow create: if isOwner(userId) && isValidId(id); allow update: if isValidId(id) && (isAdmin() || isOwner(userId)); allow delete: if false; }
      match /consultancyBookings/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow create: if isOwner(userId) && isValidId(id); allow update: if isValidId(id) && (isAdmin() || isOwner(userId)); allow delete: if false; }
      match /notifications/{id} { allow read: if (isOwner(userId) && isValidId(id)) || isAdmin(); allow create: if (isOwner(userId) || isAdmin()) && isValidId(id); allow update, delete: if isOwner(userId) && isValidId(id); }
    }
  }
}"""
