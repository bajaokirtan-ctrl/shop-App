package com.example.data.firebase

import android.util.Log
import com.example.R
import com.example.data.mock.MockProducts
import com.example.data.mock.MockServices
import com.example.data.model.*
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SyncedUserDocument(
    val profile: UserProfile,
    val wishlistIds: Set<String>,
    val recentSearches: List<String>
)

class SpiritualShopRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun cartCol(uid: String) = userDocRef(uid).collection("cart")
    private fun addressesCol(uid: String) = userDocRef(uid).collection("addresses")
    private fun ordersCol(uid: String) = userDocRef(uid).collection("orders")
    private fun panditBookingsCol(uid: String) = userDocRef(uid).collection("panditBookings")
    private fun pujaBookingsCol(uid: String) = userDocRef(uid).collection("pujaBookings")
    private fun consultancyBookingsCol(uid: String) = userDocRef(uid).collection("consultancyBookings")
    private fun notificationsCol(uid: String) = userDocRef(uid).collection("notifications")

    // Public Storefront Catalog Collections (Controlled live from Admin Panel)
    private fun productsCol() = db.collection("products")
    private fun bannersCol() = db.collection("banners")
    private fun categoriesCol() = db.collection("categories")
    private fun panditsCol() = db.collection("pandits")
    private fun pujaServicesCol() = db.collection("pujaServices")
    private fun consultancyServicesCol() = db.collection("consultancyServices")
    private fun mantrasCol() = db.collection("mantras")
    private fun couponsCol() = db.collection("coupons")
    private fun panditApplicationsCol() = db.collection("panditApplications")
    private fun panditBookingRequestsCol() = db.collection("panditBookingRequests")
    private fun storeSettingsDoc() = db.collection("appConfig").document("storeSettings")
    private fun featureTogglesDoc() = db.collection("appConfig").document("featureToggles")

    private fun fallbackDrawableForCategory(category: MainCategoryType): Int = when (category) {
        MainCategoryType.PUJA_SAMAGRI -> R.drawable.img_puja_samagri
        MainCategoryType.SPIRITUAL_PRODUCTS -> R.drawable.img_spiritual_products
        MainCategoryType.SPIRITUAL_GIFTS -> R.drawable.img_spiritual_gifts
        MainCategoryType.PANDIT_BOOKING -> R.drawable.img_pandit_portrait
        MainCategoryType.PUJA_KATHA -> R.drawable.img_pandit_puja
        MainCategoryType.EXPERT_CONSULTANCY -> R.drawable.img_consultancy_astrology
        MainCategoryType.PARTY_DECORATION -> R.drawable.prod_party_red_gold_crown_kit
        MainCategoryType.PARTY_DISPOSABLES -> R.drawable.img_party_disposables
    }

    private fun parseIntField(value: Any?, fallback: Int): Int = when (value) {
        is Number -> value.toInt()
        is String -> value.trim().replace(",", "").toDoubleOrNull()?.toInt() ?: fallback
        else -> fallback
    }

    private fun parseFloatField(value: Any?, fallback: Float): Float = when (value) {
        is Number -> value.toFloat()
        is String -> value.trim().toFloatOrNull() ?: fallback
        else -> fallback
    }

    private fun parseSingleImageUrl(data: Map<String, Any>): String {
        val candidates = listOf(data["imageUrl"], data["image"], data["photoUrl"], data["bannerUrl"])
        for (candidate in candidates) {
            val url = (candidate as? String)?.trim()
            if (!url.isNullOrBlank()) return url
        }
        return ""
    }

    private fun parseProductImageUrls(data: Map<String, Any>): List<String> {
        val fromImageUrls = (data["imageUrls"] as? List<*>)
            ?.mapNotNull { (it as? String)?.trim()?.takeIf { url -> url.isNotBlank() } }
            ?: emptyList()
        if (fromImageUrls.isNotEmpty()) return fromImageUrls

        val fromImages = (data["images"] as? List<*>)
            ?.mapNotNull { (it as? String)?.trim()?.takeIf { url -> url.isNotBlank() } }
            ?: emptyList()
        if (fromImages.isNotEmpty()) return fromImages

        val single = parseSingleImageUrl(data)
        return if (single.isNotBlank()) listOf(single) else emptyList()
    }

    // ==================== LIVE STOREFRONT CATALOG STREAMS ====================

    private fun handlePublicCatalogError(error: FirebaseFirestoreException, path: String) {
        if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            Log.w(
                "CatalogSync",
                "Falling back to bundled catalog for '$path' (publish firestore.rules in Firebase Console for live storefront sync)."
            )
        } else {
            Log.w("CatalogSync", "Transient catalog listener error for '$path': ${error.message}")
        }
    }

    fun observeCatalogProducts(): Flow<List<Product>> = callbackFlow {
        val path = "products"
        val registration = productsCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val isActive = (data["active"] as? Boolean) ?: ((data["status"] as? String)?.lowercase() != "inactive")
                val mockMatch = MockProducts.allProducts.find { it.id == doc.id }
                val rawCat = (data["category"] as? String).orEmpty()
                val category = MainCategoryType.entries.firstOrNull { it.name == rawCat || it.id == rawCat }
                    ?: mockMatch?.category ?: MainCategoryType.PUJA_SAMAGRI
                val imageUrls = parseProductImageUrls(data)
                val fallbackImages = mockMatch?.images ?: listOf(fallbackDrawableForCategory(category))
                val openingStock = parseIntField(data["openingStock"], 50).coerceAtLeast(0)
                val closingStock = parseIntField(data["closingStock"], openingStock).coerceAtLeast(0)
                val lowStockThreshold = parseIntField(data["lowStockThreshold"], 5).coerceAtLeast(0)
                val inStock = (data["inStock"] as? Boolean) ?: (closingStock > 0)
                val specsMap = (data["specifications"] as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { (k, v) ->
                        val ks = k as? String
                        val vs = v as? String
                        if (!ks.isNullOrBlank() && vs != null) ks to vs else null
                    }?.toMap() ?: mockMatch?.specifications ?: mapOf("Origin" to "India")
                val benefits = (data["benefits"] as? List<*>)?.mapNotNull { it as? String }
                    ?: mockMatch?.benefits ?: emptyList()
                val pkgContents = (data["packageContents"] as? List<*>)?.mapNotNull { it as? String }
                    ?: mockMatch?.packageContents ?: emptyList()

                Product(
                    id = doc.id,
                    name = (data["name"] as? String).orEmpty().ifBlank { mockMatch?.name ?: "Sacred Product" },
                    category = category,
                    subcategory = (data["subcategory"] as? String).orEmpty().ifBlank { mockMatch?.subcategory ?: "Puja Essentials" },
                    brand = (data["brand"] as? String).orEmpty().ifBlank { "The Spiritual Shop" },
                    price = parseIntField(data["price"], mockMatch?.price ?: 0).coerceAtLeast(0),
                    mrp = parseIntField(data["mrp"], mockMatch?.mrp ?: 0).coerceAtLeast(0),
                    rating = parseFloatField(data["rating"], mockMatch?.rating ?: 4.8f).coerceIn(1f, 5f),
                    reviewCount = parseIntField(data["reviewCount"], mockMatch?.reviewCount ?: 12).coerceAtLeast(0),
                    shortDescription = (data["shortDescription"] as? String).orEmpty().ifBlank { mockMatch?.shortDescription ?: "" },
                    fullDescription = (data["fullDescription"] as? String).orEmpty().ifBlank { mockMatch?.fullDescription ?: "" },
                    specifications = specsMap,
                    materialAndDimensions = (data["materialAndDimensions"] as? String).orEmpty().ifBlank { mockMatch?.materialAndDimensions ?: "Standard" },
                    benefits = benefits,
                    packageContents = pkgContents,
                    images = fallbackImages,
                    imageUrls = imageUrls,
                    inStock = inStock && closingStock > 0,
                    openingStock = openingStock,
                    closingStock = closingStock,
                    lowStockThreshold = lowStockThreshold,
                    isBestseller = (data["isBestseller"] as? Boolean) ?: (mockMatch?.isBestseller ?: false),
                    isNewArrival = (data["isNewArrival"] as? Boolean) ?: (mockMatch?.isNewArrival ?: false),
                    reviews = mockMatch?.reviews ?: emptyList(),
                    categoryId = rawCat.ifBlank { category.name },
                    active = isActive
                )
            } ?: emptyList()
            Log.i("CatalogSync", "Live products snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeBanners(): Flow<List<PromoBanner>> = callbackFlow {
        val path = "banners"
        val registration = bannersCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (data["active"] as? Boolean) ?: true
                val rawCat = (data["targetCategory"] as? String).orEmpty()
                val targetCat = MainCategoryType.entries.firstOrNull { it.name == rawCat || it.id == rawCat }
                    ?: MainCategoryType.PUJA_SAMAGRI
                val mockMatch = MockServices.promotionalBanners.find { it.id == doc.id }
                PromoBanner(
                    id = doc.id,
                    badge = (data["badge"] as? String).orEmpty().ifBlank { "FEATURED" },
                    title = (data["title"] as? String).orEmpty().ifBlank { "The Spiritual Shop" },
                    subtitle = (data["subtitle"] as? String).orEmpty(),
                    ctaText = (data["ctaText"] as? String).orEmpty().ifBlank { "Explore Now" },
                    targetCategory = targetCat,
                    imageRes = mockMatch?.imageRes ?: fallbackDrawableForCategory(targetCat),
                    imageUrl = parseSingleImageUrl(data),
                    active = active,
                    sortOrder = parseIntField(data["sortOrder"], 0)
                )
            }?.sortedBy { it.sortOrder } ?: emptyList()
            Log.i("CatalogSync", "Live banners snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeCategories(): Flow<List<CategoryCatalog>> = callbackFlow {
        val path = "categories"
        val registration = categoriesCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (data["active"] as? Boolean) ?: true
                val rawType = (data["type"] as? String).orEmpty().ifBlank { doc.id }
                val catType = MainCategoryType.entries.firstOrNull { it.name == rawType || it.id == rawType }
                    ?: MainCategoryType.PUJA_SAMAGRI
                val mockMatch = MockServices.mainCategories.find { it.type == catType && doc.id == catType.name }
                val subs = (data["subcategories"] as? List<*>)
                    ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotBlank() } }
                    ?: mockMatch?.subcategories ?: emptyList()
                CategoryCatalog(
                    type = catType,
                    imageRes = mockMatch?.imageRes ?: fallbackDrawableForCategory(catType),
                    subcategories = subs,
                    id = doc.id,
                    displayTitle = (data["title"] as? String).orEmpty()
                        .ifBlank { (data["name"] as? String).orEmpty() }
                        .ifBlank { catType.title },
                    displayDesc = (data["shortDesc"] as? String).orEmpty()
                        .ifBlank { (data["description"] as? String).orEmpty() }
                        .ifBlank { catType.shortDesc },
                    imageUrl = parseSingleImageUrl(data),
                    active = active,
                    sortOrder = parseIntField(data["sortOrder"], 0)
                )
            }?.sortedBy { it.sortOrder } ?: emptyList()
            Log.i("CatalogSync", "Live categories snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observePandits(): Flow<List<PanditProfile>> = callbackFlow {
        val path = "pandits"
        val registration = panditsCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (data["active"] as? Boolean) ?: true
                if (!active) return@mapNotNull null
                val verStatus = (data["verificationStatus"] as? String).orEmpty().uppercase()
                if (verStatus.isNotBlank() && verStatus != "APPROVED") return@mapNotNull null
                val mockMatch = MockServices.panditProfiles.find { it.id == doc.id }
                PanditProfile(
                    id = doc.id,
                    name = (data["name"] as? String).orEmpty().ifBlank { mockMatch?.name ?: "Pandit Ji" },
                    experienceYears = parseIntField(data["experienceYears"], mockMatch?.experienceYears ?: 10).coerceAtLeast(1),
                    city = (data["city"] as? String).orEmpty().ifBlank { "Varanasi" },
                    state = (data["state"] as? String).orEmpty().ifBlank { "Uttar Pradesh" },
                    languages = (data["languages"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.languages ?: listOf("Hindi", "Sanskrit"),
                    specializations = (data["specializations"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.specializations ?: listOf("Griha Pravesh"),
                    rating = parseFloatField(data["rating"], mockMatch?.rating ?: 4.9f).coerceIn(1f, 5f),
                    reviewCount = parseIntField(data["reviewCount"], mockMatch?.reviewCount ?: 25).coerceAtLeast(0),
                    startingPrice = parseIntField(data["startingPrice"], mockMatch?.startingPrice ?: 2100).coerceAtLeast(0),
                    availabilityText = (data["availabilityText"] as? String).orEmpty().ifBlank { "Available Pan India" },
                    biography = (data["biography"] as? String).orEmpty().ifBlank { mockMatch?.biography ?: "" },
                    qualifications = (data["qualifications"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.qualifications ?: listOf("Vedic Acharya"),
                    serviceLocations = (data["serviceLocations"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.serviceLocations ?: listOf("Pan India"),
                    availableDates = (data["availableDates"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.availableDates ?: listOf("Tomorrow", "This Weekend", "Next Week"),
                    imageRes = mockMatch?.imageRes ?: R.drawable.img_pandit_portrait,
                    imageUrl = parseSingleImageUrl(data),
                    active = active,
                    availabilityStatus = (data["availabilityStatus"] as? String).orEmpty().ifBlank { "ACTIVE" },
                    unavailableMessage = (data["unavailableMessage"] as? String).orEmpty(),
                    panditUserId = (data["panditUserId"] as? String).orEmpty(),
                    isLiveOnline = (data["isLiveOnline"] as? Boolean) ?: true,
                    currentLocation = (data["currentLocation"] as? String).orEmpty().ifBlank {
                        listOf((data["city"] as? String).orEmpty(), (data["state"] as? String).orEmpty())
                            .filter { it.isNotBlank() }.joinToString(", ")
                    },
                    availableTimeFrame = (data["availableTimeFrame"] as? String).orEmpty()
                        .ifBlank { (data["availabilityText"] as? String).orEmpty() },
                    gender = (data["gender"] as? String).orEmpty(),
                    acceptChats = (data["acceptChats"] as? Boolean) ?: true,
                    acceptCalls = (data["acceptCalls"] as? Boolean) ?: false,
                    acceptVideoCalls = (data["acceptVideoCalls"] as? Boolean) ?: false,
                    chatRate = parseIntField(data["chatRate"], 25).coerceAtLeast(0),
                    callRate = parseIntField(data["callRate"], 0).coerceAtLeast(0),
                    videoCallRate = parseIntField(data["videoCallRate"], 15).coerceAtLeast(0),
                    chatDiscountPercent = parseIntField(data["chatDiscountPercent"], 0).coerceIn(0, 80),
                    callDiscountPercent = parseIntField(data["callDiscountPercent"], 0).coerceIn(0, 80),
                    reviews = mockMatch?.reviews ?: emptyList()
                )
            } ?: emptyList()
            Log.i("CatalogSync", "Live pandits snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observePujaServices(): Flow<List<PujaKathaService>> = callbackFlow {
        val path = "pujaServices"
        val registration = pujaServicesCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (data["active"] as? Boolean) ?: true
                if (!active) return@mapNotNull null
                val mockMatch = MockServices.pujaKathaServices.find { it.id == doc.id }
                PujaKathaService(
                    id = doc.id,
                    name = (data["name"] as? String).orEmpty().ifBlank { mockMatch?.name ?: "Vedic Puja" },
                    categoryTag = (data["categoryTag"] as? String).orEmpty().ifBlank { "Vedic Ritual" },
                    shortDescription = (data["shortDescription"] as? String).orEmpty().ifBlank { mockMatch?.shortDescription ?: "" },
                    fullDescription = (data["fullDescription"] as? String).orEmpty().ifBlank { mockMatch?.fullDescription ?: "" },
                    importance = (data["importance"] as? String).orEmpty().ifBlank { mockMatch?.importance ?: "" },
                    duration = (data["duration"] as? String).orEmpty().ifBlank { "2–3 Hours" },
                    samagriRequirements = (data["samagriRequirements"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.samagriRequirements ?: emptyList(),
                    startingPrice = parseIntField(data["startingPrice"], mockMatch?.startingPrice ?: 3100).coerceAtLeast(0),
                    rating = parseFloatField(data["rating"], mockMatch?.rating ?: 4.9f).coerceIn(1f, 5f),
                    reviewCount = parseIntField(data["reviewCount"], mockMatch?.reviewCount ?: 20).coerceAtLeast(0),
                    imageRes = mockMatch?.imageRes ?: R.drawable.img_pandit_puja,
                    imageUrl = parseSingleImageUrl(data),
                    active = active,
                    availabilityStatus = (data["availabilityStatus"] as? String).orEmpty().ifBlank { "ACTIVE" },
                    unavailableMessage = (data["unavailableMessage"] as? String).orEmpty()
                )
            } ?: emptyList()
            Log.i("CatalogSync", "Live pujaServices snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeConsultancyServices(): Flow<List<ConsultancyService>> = callbackFlow {
        val path = "consultancyServices"
        val registration = consultancyServicesCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (data["active"] as? Boolean) ?: true
                if (!active) return@mapNotNull null
                val mockMatch = MockServices.consultancyServices.find { it.id == doc.id }
                val modes = (data["modes"] as? List<*>)?.mapNotNull { raw ->
                    ConsultationMode.entries.firstOrNull { it.name == (raw as? String) }
                }?.takeIf { it.isNotEmpty() } ?: mockMatch?.modes ?: listOf(ConsultationMode.PHONE, ConsultationMode.VIDEO)
                ConsultancyService(
                    id = doc.id,
                    name = (data["name"] as? String).orEmpty().ifBlank { mockMatch?.name ?: "Spiritual Consultation" },
                    expertName = (data["expertName"] as? String).orEmpty().ifBlank { "Senior Vedic Acharya" },
                    shortDescription = (data["shortDescription"] as? String).orEmpty().ifBlank { mockMatch?.shortDescription ?: "" },
                    fullDescription = (data["fullDescription"] as? String).orEmpty().ifBlank { mockMatch?.fullDescription ?: "" },
                    benefits = (data["benefits"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.benefits ?: emptyList(),
                    processSteps = (data["processSteps"] as? List<*>)?.mapNotNull { it as? String } ?: mockMatch?.processSteps ?: emptyList(),
                    modes = modes,
                    duration = (data["duration"] as? String).orEmpty().ifBlank { "30–45 mins" },
                    fee = parseIntField(data["fee"], mockMatch?.fee ?: 1100).coerceAtLeast(0),
                    rating = parseFloatField(data["rating"], mockMatch?.rating ?: 4.9f).coerceIn(1f, 5f),
                    reviewCount = parseIntField(data["reviewCount"], mockMatch?.reviewCount ?: 18).coerceAtLeast(0),
                    requiresBirthDetails = (data["requiresBirthDetails"] as? Boolean) ?: (mockMatch?.requiresBirthDetails ?: true),
                    imageRes = mockMatch?.imageRes ?: R.drawable.img_consultancy_astrology,
                    imageUrl = parseSingleImageUrl(data),
                    active = active,
                    availabilityStatus = (data["availabilityStatus"] as? String).orEmpty().ifBlank { "ACTIVE" },
                    unavailableMessage = (data["unavailableMessage"] as? String).orEmpty(),
                    reviews = mockMatch?.reviews ?: emptyList()
                )
            } ?: emptyList()
            Log.i("CatalogSync", "Live consultancyServices snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeMantras(): Flow<List<SpiritualMantra>> = callbackFlow {
        val path = "mantras"
        val registration = mantrasCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val mockMatch = MockServices.defaultMantras.find { it.id == doc.id }
                val title = (data["title"] as? String).orEmpty().trim().ifBlank { mockMatch?.title ?: "" }
                val sanskritText = (data["sanskritText"] as? String).orEmpty().trim().ifBlank { mockMatch?.sanskritText ?: "" }
                val parsedAudioUrl = listOf(
                    data["audioUrl"],
                    data["mp3Url"],
                    data["mpegUrl"],
                    data["audio"],
                    data["bhajanUrl"],
                    data["audioFile"],
                    data["mp3"]
                )
                    .firstNotNullOfOrNull { (it as? String)?.trim()?.takeIf { u -> u.isNotBlank() } }
                    .orEmpty()
                if (title.isBlank() && sanskritText.isBlank() && parsedAudioUrl.isBlank()) return@mapNotNull null
                val parsedRecommendedCount = parseIntField(data["recommendedCount"], mockMatch?.recommendedCount ?: 108).coerceIn(1, 1008)
                val parsedLoopEnabled = (data["loopEnabled"] as? Boolean)
                    ?: (data["allowLoop"] as? Boolean)
                    ?: (mockMatch?.loopEnabled ?: false)
                val rawLoopCount = data["loopCount"] ?: data["repeatCount"]
                val parsedLoopCount = if (rawLoopCount != null) {
                    parseIntField(rawLoopCount, if (parsedLoopEnabled) parsedRecommendedCount else 1).coerceIn(0, 1008)
                } else {
                    if (parsedLoopEnabled) parsedRecommendedCount else 1
                }
                SpiritualMantra(
                    id = doc.id,
                    title = title.ifBlank { "Sacred Mantra" },
                    deity = (data["deity"] as? String).orEmpty().trim().ifBlank { mockMatch?.deity ?: "Vedic Devotion" },
                    category = (data["category"] as? String).orEmpty().trim().ifBlank { mockMatch?.category ?: "Daily Chants" },
                    sanskritText = sanskritText,
                    transliteration = (data["transliteration"] as? String).orEmpty().trim().ifBlank { mockMatch?.transliteration ?: "" },
                    meaning = (data["meaning"] as? String).orEmpty().trim().ifBlank { mockMatch?.meaning ?: "" },
                    benefits = (data["benefits"] as? String).orEmpty().trim().ifBlank { mockMatch?.benefits ?: "" },
                    bestTime = (data["bestTime"] as? String).orEmpty().trim().ifBlank { mockMatch?.bestTime ?: "Morning & Evening" },
                    recommendedCount = parsedRecommendedCount,
                    loopEnabled = parsedLoopEnabled,
                    loopCount = parsedLoopCount,
                    showText = (data["showText"] as? Boolean) ?: (mockMatch?.showText ?: true),
                    imageRes = mockMatch?.imageRes ?: R.drawable.img_puja_samagri,
                    imageUrl = parseSingleImageUrl(data),
                    audioUrl = parsedAudioUrl,
                    audioDuration = (data["audioDuration"] as? String).orEmpty().trim(),
                    sortOrder = parseIntField(data["sortOrder"], mockMatch?.sortOrder ?: 99),
                    featured = (data["featured"] as? Boolean) ?: (mockMatch?.featured ?: false),
                    active = (data["active"] as? Boolean) ?: true
                )
            } ?: emptyList()
            Log.i("CatalogSync", "Live mantras snapshot received: ${list.size} item(s)")
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeStoreSettings(): Flow<StoreSettings?> = callbackFlow {
        val path = "appConfig/storeSettings"
        val registration = storeSettingsDoc().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val data = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: emptyMap()
            trySend(
                StoreSettings(
                    storeName = (data["storeName"] as? String).orEmpty().ifBlank { "The Spiritual Shop" },
                    tagline = (data["tagline"] as? String).orEmpty().ifBlank { "पूजन सामग्री, Spiritual Gifts & Expert Consultancy" },
                    announcementBar = (data["announcementBar"] as? String).orEmpty(),
                    freeDeliveryThreshold = parseIntField(data["freeDeliveryThreshold"], 999).coerceAtLeast(0),
                    deliveryCharge = parseIntField(data["deliveryCharge"], 79).coerceAtLeast(0),
                    codEnabled = (data["codEnabled"] as? Boolean) ?: true,
                    supportPhone = (data["supportPhone"] as? String).orEmpty().ifBlank { "+91 98765 43210" },
                    supportEmail = (data["supportEmail"] as? String).orEmpty().ifBlank { "support@thespiritualshop.app" },
                    catalogSeeded = (data["catalogSeeded"] as? Boolean) ?: false
                )
            )
        }
        awaitClose { registration.remove() }
    }

    fun observeFeatureToggles(): Flow<FeatureToggles?> = callbackFlow {
        val path = "appConfig/featureToggles"
        val registration = featureTogglesDoc().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val d = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: emptyMap()
            trySend(
                FeatureToggles(
                    productShoppingEnabled = (d["productShoppingEnabled"] as? Boolean) ?: true,
                    pujaSamagriEnabled = (d["pujaSamagriEnabled"] as? Boolean) ?: true,
                    spiritualProductsEnabled = (d["spiritualProductsEnabled"] as? Boolean) ?: true,
                    spiritualGiftsEnabled = (d["spiritualGiftsEnabled"] as? Boolean) ?: true,
                    partyDecorationEnabled = (d["partyDecorationEnabled"] as? Boolean) ?: true,
                    partyDisposablesEnabled = (d["partyDisposablesEnabled"] as? Boolean) ?: true,
                    panditBookingEnabled = (d["panditBookingEnabled"] as? Boolean) ?: true,
                    pujaBookingEnabled = (d["pujaBookingEnabled"] as? Boolean) ?: true,
                    kathaBookingEnabled = (d["kathaBookingEnabled"] as? Boolean) ?: true,
                    consultancyEnabled = (d["consultancyEnabled"] as? Boolean) ?: true,
                    wishlistEnabled = (d["wishlistEnabled"] as? Boolean) ?: true,
                    cartEnabled = (d["cartEnabled"] as? Boolean) ?: true,
                    codCheckoutEnabled = (d["codCheckoutEnabled"] as? Boolean) ?: true,
                    couponsEnabled = (d["couponsEnabled"] as? Boolean) ?: true,
                    reviewsEnabled = (d["reviewsEnabled"] as? Boolean) ?: true,
                    searchEnabled = (d["searchEnabled"] as? Boolean) ?: true,
                    orderTrackingEnabled = (d["orderTrackingEnabled"] as? Boolean) ?: true,
                    notificationsEnabled = (d["notificationsEnabled"] as? Boolean) ?: true,
                    festivalOffersEnabled = (d["festivalOffersEnabled"] as? Boolean) ?: true,
                    unavailableMessage = (d["unavailableMessage"] as? String).orEmpty()
                        .ifBlank { "This feature is temporarily unavailable. Please check back soon." }
                )
            )
        }
        awaitClose { registration.remove() }
    }

    fun observeActiveCoupons(): Flow<List<Coupon>> = callbackFlow {
        val path = "coupons"
        val registration = couponsCol().addSnapshotListener { snapshot, error ->
            if (error != null) {
                handlePublicCatalogError(error, path)
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val d = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val active = (d["active"] as? Boolean) ?: true
                if (!active) return@mapNotNull null
                val code = (d["code"] as? String).orEmpty().trim().uppercase()
                if (code.isBlank()) return@mapNotNull null
                Coupon(
                    id = doc.id,
                    code = code,
                    discountType = (d["discountType"] as? String).orEmpty().uppercase().ifBlank { "PERCENTAGE" },
                    discountValue = parseIntField(d["discountValue"], 10).coerceAtLeast(1),
                    minOrderValue = parseIntField(d["minOrderValue"], 0).coerceAtLeast(0),
                    maxDiscount = parseIntField(d["maxDiscount"], 0).coerceAtLeast(0),
                    active = active,
                    expiryDate = (d["expiryDate"] as? String).orEmpty(),
                    description = (d["description"] as? String).orEmpty()
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeCartRaw(uid: String): Flow<List<Pair<String, Int>>> = callbackFlow {
        val path = "users/$uid/cart"
        val registration = cartCol(uid)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val productId = (data["productId"] as? String) ?: doc.id
                    val qty = ((data["quantity"] as? Number)?.toInt() ?: 1).coerceIn(1, 10)
                    productId to qty
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in to sync your account with Firebase.")

    private fun sanitizeDocId(rawId: String, fallbackPrefix: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(120)
        return cleaned.ifBlank { "${fallbackPrefix}_${System.currentTimeMillis()}" }
    }

    // ==================== FIREBASE AUTHENTICATION ====================

    fun currentAuthUser(): FirebaseUser? = auth.currentUser

    fun observeAuthUser(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: throw IllegalStateException("Sign-in succeeded but user account was missing.")
            ensureUserProfileExists(
                uid = user.uid,
                fullName = user.displayName?.takeIf { it.isNotBlank() }
                    ?: email.trim().substringBefore("@").replaceFirstChar { it.uppercase() },
                mobile = "",
                email = user.email ?: email.trim()
            )
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(
        fullName: String,
        mobile: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        val cleanName = fullName.trim().take(100)
        val cleanMobile = mobile.trim().take(15)
        val cleanEmail = email.trim().take(160)
        return try {
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user ?: throw IllegalStateException("Account creation failed.")
            runCatching {
                user.updateProfile(userProfileChangeRequest { displayName = cleanName }).await()
            }
            ensureUserProfileExists(
                uid = user.uid,
                fullName = cleanName,
                mobile = cleanMobile,
                email = cleanEmail
            )
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    // ==================== USER PROFILE, WISHLIST & SEARCHES ====================

    private suspend fun ensureUserProfileExists(
        uid: String,
        fullName: String,
        mobile: String,
        email: String
    ) {
        val path = "users/$uid"
        try {
            val ref = userDocRef(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "Devotee" }.take(100),
                    "mobile" to mobile.trim().take(20),
                    "email" to email.trim().ifBlank { "user@thespiritualshop.app" }.take(160),
                    "avatarIndex" to 0,
                    "wishlistIds" to emptyList<String>(),
                    "recentSearches" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            throw e
        }
    }

    fun observeUserDocument(uid: String): Flow<SyncedUserDocument?> = callbackFlow {
        val path = "users/$uid"
        val registration = userDocRef(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, path)
                close(error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val data = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: emptyMap()
            val profile = UserProfile(
                fullName = (data["fullName"] as? String).orEmpty().ifBlank {
                    auth.currentUser?.displayName.orEmpty().ifBlank { "Devotee" }
                },
                mobile = (data["mobile"] as? String).orEmpty(),
                email = (data["email"] as? String).orEmpty().ifBlank { auth.currentUser?.email.orEmpty() },
                avatarIndex = ((data["avatarIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, 10),
                isSignedIn = true
            )
            val wishlist = (data["wishlistIds"] as? List<*>)
                ?.mapNotNull { it as? String }
                ?.toSet()
                ?: emptySet()
            val recent = (data["recentSearches"] as? List<*>)
                ?.mapNotNull { it as? String }
                ?: emptyList()
            trySend(SyncedUserDocument(profile = profile, wishlistIds = wishlist, recentSearches = recent))
        }
        awaitClose { registration.remove() }
    }

    suspend fun updateUserProfile(
        fullName: String,
        mobile: String,
        email: String,
        avatarIndex: Int
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            ensureUserProfileExists(uid, fullName, mobile, email)
            val updates = mapOf<String, Any>(
                "fullName" to fullName.trim().take(100),
                "mobile" to mobile.trim().take(20),
                "email" to email.trim().take(160),
                "avatarIndex" to avatarIndex.coerceIn(0, 10),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDocRef(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWishlist(wishlistIds: Set<String>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val user = auth.currentUser
            ensureUserProfileExists(
                uid = uid,
                fullName = user?.displayName ?: "Devotee",
                mobile = "",
                email = user?.email ?: "user@thespiritualshop.app"
            )
            val updates = mapOf<String, Any>(
                "wishlistIds" to wishlistIds.take(100).toList(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDocRef(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRecentSearches(searches: List<String>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val user = auth.currentUser
            ensureUserProfileExists(
                uid = uid,
                fullName = user?.displayName ?: "Devotee",
                mobile = "",
                email = user?.email ?: "user@thespiritualshop.app"
            )
            val updates = mapOf<String, Any>(
                "recentSearches" to searches.take(15),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDocRef(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ==================== SHOPPING CART ====================

    fun observeCart(uid: String): Flow<List<CartItem>> = callbackFlow {
        val path = "users/$uid/cart"
        val registration = cartCol(uid)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val productId = (data["productId"] as? String) ?: doc.id
                    val product = MockProducts.allProducts.find { it.id == productId } ?: return@mapNotNull null
                    val qty = ((data["quantity"] as? Number)?.toInt() ?: 1).coerceIn(1, 10)
                    CartItem(product = product, quantity = qty)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun upsertCartItem(productId: String, quantity: Int): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(productId, "prod")
        val path = "users/$uid/cart/$docId"
        val clampedQty = quantity.coerceIn(1, 10)
        return try {
            val ref = cartCol(uid).document(docId)
            val existing = ref.get().await()
            if (existing.exists()) {
                val updates = mapOf<String, Any>(
                    "quantity" to clampedQty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            } else {
                val payload = mapOf<String, Any>(
                    "productId" to docId,
                    "quantity" to clampedQty,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(productId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(productId, "prod")
        val path = "users/$uid/cart/$docId"
        return try {
            cartCol(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearCart(productIds: List<String>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/cart"
        if (productIds.isEmpty()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            productIds.forEach { productId ->
                val docId = sanitizeDocId(productId, "prod")
                batch.delete(cartCol(uid).document(docId))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ==================== ADDRESSES ====================

    fun observeAddresses(uid: String): Flow<List<Address>> = callbackFlow {
        val path = "users/$uid/addresses"
        val registration = addressesCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val rawType = (data["type"] as? String).orEmpty()
                    val parsedType = AddressType.entries.firstOrNull { it.name == rawType } ?: AddressType.HOME
                    Address(
                        id = doc.id,
                        fullName = (data["fullName"] as? String).orEmpty(),
                        mobile = (data["mobile"] as? String).orEmpty(),
                        alternateMobile = (data["alternateMobile"] as? String).orEmpty(),
                        email = (data["email"] as? String).orEmpty(),
                        houseFlat = (data["houseFlat"] as? String).orEmpty(),
                        streetArea = (data["streetArea"] as? String).orEmpty(),
                        landmark = (data["landmark"] as? String).orEmpty(),
                        city = (data["city"] as? String).orEmpty(),
                        state = (data["state"] as? String).orEmpty(),
                        pinCode = (data["pinCode"] as? String).orEmpty(),
                        type = parsedType,
                        isDefault = (data["defaultAddress"] as? Boolean) ?: false
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveAddress(
        address: Address,
        existingAddresses: List<Address>
    ): Result<String> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(address.id, "addr")
        val path = "users/$uid/addresses/$docId"
        val isUpdate = existingAddresses.any { it.id == docId }
        val shouldBeDefault = address.isDefault || existingAddresses.isEmpty()
        val fallbackEmail = auth.currentUser?.email.orEmpty().ifBlank { "user@thespiritualshop.app" }

        return try {
            val batch = db.batch()
            if (shouldBeDefault) {
                existingAddresses
                    .filter { it.id != docId && it.isDefault }
                    .forEach { other ->
                        batch.update(
                            addressesCol(uid).document(other.id),
                            mapOf(
                                "defaultAddress" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
            }

            val ref = addressesCol(uid).document(docId)
            if (isUpdate) {
                val updates = mapOf<String, Any?>(
                    "fullName" to address.fullName.trim().take(100),
                    "mobile" to address.mobile.trim().take(15),
                    "alternateMobile" to address.alternateMobile.trim().take(15),
                    "email" to address.email.trim().ifBlank { fallbackEmail }.take(160),
                    "houseFlat" to address.houseFlat.trim().take(120),
                    "streetArea" to address.streetArea.trim().take(160),
                    "landmark" to address.landmark.trim().take(120),
                    "city" to address.city.trim().take(80),
                    "state" to address.state.trim().take(80),
                    "pinCode" to address.pinCode.trim().take(6),
                    "type" to address.type.name,
                    "defaultAddress" to shouldBeDefault,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.update(ref, updates)
            } else {
                val payload = mapOf<String, Any?>(
                    "fullName" to address.fullName.trim().take(100),
                    "mobile" to address.mobile.trim().take(15),
                    "alternateMobile" to address.alternateMobile.trim().take(15),
                    "email" to address.email.trim().ifBlank { fallbackEmail }.take(160),
                    "houseFlat" to address.houseFlat.trim().take(120),
                    "streetArea" to address.streetArea.trim().take(160),
                    "landmark" to address.landmark.trim().take(120),
                    "city" to address.city.trim().take(80),
                    "state" to address.state.trim().take(80),
                    "pinCode" to address.pinCode.trim().take(6),
                    "type" to address.type.name,
                    "defaultAddress" to shouldBeDefault,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(ref, payload)
            }

            batch.commit().await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(addressId, "addr")
        val path = "users/$uid/addresses/$docId"
        return try {
            addressesCol(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setDefaultAddress(addressId: String, existingAddresses: List<Address>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/addresses/$addressId"
        return try {
            val batch = db.batch()
            existingAddresses.forEach { addr ->
                val targetDefault = addr.id == addressId
                if (addr.isDefault != targetDefault) {
                    batch.update(
                        addressesCol(uid).document(addr.id),
                        mapOf(
                            "defaultAddress" to targetDefault,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ==================== ORDERS ====================

    fun observeOrders(uid: String): Flow<List<Order>> = callbackFlow {
        val path = "users/$uid/orders"
        val registration = ordersCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val rawItems = (data["items"] as? List<*>) ?: emptyList<Any>()
                    val items = rawItems.mapNotNull { entry ->
                        val map = entry as? Map<*, *> ?: return@mapNotNull null
                        val prodId = (map["productId"] as? String).orEmpty()
                        val prodName = (map["productName"] as? String).orEmpty().ifBlank { "Sacred Product" }
                        val price = (map["price"] as? Number)?.toInt() ?: 0
                        val mrp = (map["mrp"] as? Number)?.toInt() ?: price
                        val qty = ((map["quantity"] as? Number)?.toInt() ?: 1).coerceAtLeast(1)
                        val catalogProd = MockProducts.allProducts.find { it.id == prodId } ?: Product(
                            id = prodId.ifBlank { "prod_custom" },
                            name = prodName,
                            category = MainCategoryType.PUJA_SAMAGRI,
                            subcategory = "Puja Essentials",
                            brand = "The Spiritual Shop",
                            price = price,
                            mrp = mrp,
                            rating = 4.8f,
                            reviewCount = 1,
                            shortDescription = prodName,
                            fullDescription = prodName,
                            specifications = emptyMap(),
                            materialAndDimensions = "Standard",
                            benefits = emptyList(),
                            packageContents = emptyList(),
                            images = listOf(R.drawable.img_puja_samagri)
                        )
                        CartItem(product = catalogProd, quantity = qty)
                    }
                    val addressSummary = (data["addressSummary"] as? String).orEmpty()
                    val reconstructedAddress = Address(
                        id = "order_addr_${doc.id}",
                        fullName = (data["addressName"] as? String).orEmpty(),
                        mobile = (data["addressMobile"] as? String).orEmpty(),
                        email = (data["addressEmail"] as? String).orEmpty(),
                        houseFlat = addressSummary,
                        streetArea = "",
                        landmark = "",
                        city = "",
                        state = "",
                        pinCode = (data["addressPinCode"] as? String).orEmpty(),
                        type = AddressType.HOME,
                        isDefault = false
                    )
                    val rawStep = (data["currentStep"] as? String).orEmpty()
                    val step = OrderStep.entries.firstOrNull { it.name == rawStep } ?: OrderStep.PLACED
                    val rawStatus = (data["status"] as? String).orEmpty()
                    val status = OrderCategoryStatus.entries.firstOrNull { it.name == rawStatus } ?: OrderCategoryStatus.ACTIVE

                    Order(
                        id = doc.id,
                        orderDate = (data["orderDate"] as? String).orEmpty(),
                        expectedDeliveryDate = (data["expectedDeliveryDate"] as? String).orEmpty(),
                        items = items,
                        address = reconstructedAddress,
                        subtotal = (data["subtotal"] as? Number)?.toInt() ?: 0,
                        discount = (data["discount"] as? Number)?.toInt() ?: 0,
                        deliveryCharge = (data["deliveryCharge"] as? Number)?.toInt() ?: 0,
                        totalAmount = (data["totalAmount"] as? Number)?.toInt() ?: 0,
                        paymentMethod = (data["paymentMethod"] as? String).orEmpty().ifBlank { "Cash on Delivery (COD)" },
                        currentStep = step,
                        status = status
                    )
                } ?: emptyList()
                trySend(orders)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createOrder(order: Order): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(order.id, "TSS-ORD")
        val path = "users/$uid/orders/$docId"
        return try {
            val serializedItems = order.items.take(30).map { item ->
                mapOf(
                    "productId" to item.product.id,
                    "productName" to item.product.name.take(120),
                    "price" to item.product.price.coerceAtLeast(0),
                    "mrp" to item.product.mrp.coerceAtLeast(0),
                    "quantity" to item.quantity.coerceIn(1, 10)
                )
            }
            val addressSummary = order.address.formattedSingleLine().trim().let {
                if (it.length >= 5) it.take(400) else "India Delivery Address"
            }
            val payload = mapOf<String, Any?>(
                "orderDate" to order.orderDate.take(40),
                "expectedDeliveryDate" to order.expectedDeliveryDate.take(80),
                "items" to serializedItems,
                "addressSummary" to addressSummary,
                "addressName" to order.address.fullName.trim().ifBlank { "Customer" }.take(100),
                "addressMobile" to order.address.mobile.trim().padEnd(10, '0').take(15),
                "addressEmail" to order.address.email.trim().take(160),
                "addressPinCode" to order.address.pinCode.trim().take(10),
                "subtotal" to order.subtotal.coerceIn(0, 5_000_000),
                "discount" to order.discount.coerceIn(0, 5_000_000),
                "deliveryCharge" to order.deliveryCharge.coerceIn(0, 50_000),
                "totalAmount" to order.totalAmount.coerceIn(0, 5_000_000),
                "paymentMethod" to order.paymentMethod.take(60),
                "currentStep" to OrderStep.PLACED.name,
                "status" to OrderCategoryStatus.ACTIVE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            ordersCol(uid).document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ==================== PANDIT JI BOOKINGS ====================

    fun observePanditBookings(uid: String): Flow<List<PanditBooking>> = callbackFlow {
        val path = "users/$uid/panditBookings"
        val registration = panditBookingsCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val panditId = (data["panditId"] as? String).orEmpty()
                    val imageRes = MockServices.panditProfiles.find { it.id == panditId }?.imageRes
                        ?: R.drawable.img_pandit_portrait
                    val locPref = PujaLocationPreference.entries.firstOrNull {
                        it.name == (data["locationPreference"] as? String)
                    } ?: PujaLocationPreference.HOME
                    val samagriOpt = SamagriOption.entries.firstOrNull {
                        it.name == (data["samagriOption"] as? String)
                    } ?: SamagriOption.PANDIT_ONLY
                    val status = BookingStatus.entries.firstOrNull {
                        it.name == (data["status"] as? String)
                    } ?: BookingStatus.UPCOMING

                    PanditBooking(
                        id = doc.id,
                        panditId = panditId,
                        panditName = (data["panditName"] as? String).orEmpty(),
                        panditImageRes = imageRes,
                        customerName = (data["customerName"] as? String).orEmpty(),
                        mobile = (data["mobile"] as? String).orEmpty(),
                        email = (data["email"] as? String).orEmpty(),
                        pujaType = (data["pujaType"] as? String).orEmpty(),
                        preferredDate = (data["preferredDate"] as? String).orEmpty(),
                        preferredTime = (data["preferredTime"] as? String).orEmpty(),
                        city = (data["city"] as? String).orEmpty(),
                        state = (data["state"] as? String).orEmpty(),
                        pinCode = (data["pinCode"] as? String).orEmpty(),
                        address = (data["address"] as? String).orEmpty(),
                        participants = (data["participants"] as? String).orEmpty(),
                        languagePreference = (data["languagePreference"] as? String).orEmpty(),
                        specialRequirements = (data["specialRequirements"] as? String).orEmpty(),
                        locationPreference = locPref,
                        samagriOption = samagriOpt,
                        panditCharges = (data["panditCharges"] as? Number)?.toInt() ?: 0,
                        samagriCharges = (data["samagriCharges"] as? Number)?.toInt() ?: 0,
                        serviceCharges = (data["serviceCharges"] as? Number)?.toInt() ?: 0,
                        totalAmount = (data["totalAmount"] as? Number)?.toInt() ?: 0,
                        bookingDate = (data["bookingDate"] as? String).orEmpty(),
                        status = status,
                        panditUserId = (data["panditUserId"] as? String).orEmpty(),
                        samagriDetails = (data["samagriDetails"] as? String).orEmpty(),
                        panditVerificationStatus = (data["panditVerificationStatus"] as? String).orEmpty().ifBlank { "PENDING" },
                        panditNote = (data["panditNote"] as? String).orEmpty()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createPanditBooking(booking: PanditBooking): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(booking.id, "TSS-PND")
        val path = "users/$uid/panditBookings/$docId"
        val fallbackEmail = auth.currentUser?.email.orEmpty().ifBlank { "user@thespiritualshop.app" }
        val samagriSummary = booking.samagriDetails.trim().ifBlank {
            when (booking.samagriOption) {
                SamagriOption.PANDIT_ONLY -> "Customer will arrange Puja Samagri (Pandit Only)"
                SamagriOption.PANDIT_PLUS_SAMAGRI -> "Pandit + Complete Puja Samagri Kit (Kalash, Havan Samagri, Roli, Moli, Dhoop, Ghee, Flowers, Fruits)"
                SamagriOption.COMPLETE_ARRANGEMENT -> "Complete Puja & Mandap Arrangement with Full Vedic Samagri Kit"
            }
        }.take(750)
        return try {
            val payload = mapOf<String, Any?>(
                "panditId" to booking.panditId.take(64),
                "panditUserId" to booking.panditUserId.trim().take(128),
                "panditName" to booking.panditName.take(120),
                "customerName" to booking.customerName.trim().take(100),
                "mobile" to booking.mobile.trim().take(15),
                "email" to booking.email.trim().ifBlank { fallbackEmail }.take(160),
                "pujaType" to booking.pujaType.trim().take(120),
                "preferredDate" to booking.preferredDate.trim().take(40),
                "preferredTime" to booking.preferredTime.trim().take(40),
                "city" to booking.city.trim().take(80),
                "state" to booking.state.trim().take(80),
                "pinCode" to booking.pinCode.trim().take(6),
                "address" to booking.address.trim().take(300),
                "participants" to booking.participants.trim().take(20),
                "languagePreference" to booking.languagePreference.trim().take(60),
                "specialRequirements" to booking.specialRequirements.trim().take(500),
                "locationPreference" to booking.locationPreference.name,
                "samagriOption" to booking.samagriOption.name,
                "samagriDetails" to samagriSummary,
                "panditVerificationStatus" to "PENDING",
                "panditNote" to "",
                "panditCharges" to booking.panditCharges.coerceIn(0, 1_000_000),
                "samagriCharges" to booking.samagriCharges.coerceIn(0, 1_000_000),
                "serviceCharges" to booking.serviceCharges.coerceIn(0, 100_000),
                "totalAmount" to booking.totalAmount.coerceIn(0, 2_000_000),
                "bookingDate" to booking.bookingDate.take(40),
                "status" to BookingStatus.UPCOMING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            panditBookingsCol(uid).document(docId).set(payload).await()

            // Mirror to shared live dispatch queue for Assigned Pandit Ji & Admin Panel visibility
            val dispatchPayload = mapOf<String, Any>(
                "bookingId" to docId,
                "customerId" to uid,
                "panditId" to booking.panditId.take(64),
                "panditUserId" to booking.panditUserId.trim().take(128),
                "panditName" to booking.panditName.take(120),
                "customerName" to booking.customerName.trim().take(100),
                "mobile" to booking.mobile.trim().take(15),
                "email" to booking.email.trim().ifBlank { fallbackEmail }.take(160),
                "pujaType" to booking.pujaType.trim().take(120),
                "preferredDate" to booking.preferredDate.trim().take(40),
                "preferredTime" to booking.preferredTime.trim().take(40),
                "city" to booking.city.trim().take(80),
                "state" to booking.state.trim().take(80),
                "pinCode" to booking.pinCode.trim().take(6),
                "address" to booking.address.trim().take(300),
                "participants" to booking.participants.trim().take(20),
                "languagePreference" to booking.languagePreference.trim().take(60),
                "specialRequirements" to booking.specialRequirements.trim().take(500),
                "locationPreference" to booking.locationPreference.name,
                "samagriOption" to booking.samagriOption.name,
                "samagriDetails" to samagriSummary,
                "samagriVerified" to false,
                "panditCharges" to booking.panditCharges.coerceIn(0, 1_000_000),
                "samagriCharges" to booking.samagriCharges.coerceIn(0, 1_000_000),
                "serviceCharges" to booking.serviceCharges.coerceIn(0, 100_000),
                "totalAmount" to booking.totalAmount.coerceIn(0, 2_000_000),
                "bookingDate" to booking.bookingDate.take(40),
                "status" to BookingStatus.UPCOMING.name,
                "panditVerificationStatus" to "PENDING",
                "panditNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching {
                panditBookingRequestsCol().document(docId).set(dispatchPayload).await()
            }

            // Send immediate mobile notification to the assigned Pandit Ji if linked to a Pandit account
            val targetPanditUid = booking.panditUserId.trim()
            if (targetPanditUid.isNotBlank()) {
                runCatching {
                    val notifId = sanitizeDocId("pnd_req_$docId", "notif")
                    notificationsCol(targetPanditUid).document(notifId).set(
                        mapOf(
                            "title" to "New Puja Request: ${booking.pujaType.take(40)}",
                            "message" to "${booking.customerName} booked ${booking.pujaType} on ${booking.preferredDate} at ${booking.preferredTime} (${booking.city}). Samagri: ${booking.samagriOption.label}. Open Pandit Portal to verify & confirm.",
                            "category" to "Pandit Booking",
                            "bookingId" to docId,
                            "readFlag" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ==================== PUJA & KATHA BOOKINGS ====================

    fun observePujaBookings(uid: String): Flow<List<PujaBooking>> = callbackFlow {
        val path = "users/$uid/pujaBookings"
        val registration = pujaBookingsCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val serviceId = (data["serviceId"] as? String).orEmpty()
                    val imageRes = MockServices.pujaKathaServices.find { it.id == serviceId }?.imageRes
                        ?: R.drawable.img_pandit_puja
                    val samagriOpt = SamagriOption.entries.firstOrNull {
                        it.name == (data["samagriOption"] as? String)
                    } ?: SamagriOption.PANDIT_ONLY
                    val status = BookingStatus.entries.firstOrNull {
                        it.name == (data["status"] as? String)
                    } ?: BookingStatus.UPCOMING

                    PujaBooking(
                        id = doc.id,
                        serviceId = serviceId,
                        serviceName = (data["serviceName"] as? String).orEmpty(),
                        serviceImageRes = imageRes,
                        customerName = (data["customerName"] as? String).orEmpty(),
                        mobile = (data["mobile"] as? String).orEmpty(),
                        email = (data["email"] as? String).orEmpty(),
                        preferredDate = (data["preferredDate"] as? String).orEmpty(),
                        preferredTime = (data["preferredTime"] as? String).orEmpty(),
                        city = (data["city"] as? String).orEmpty(),
                        state = (data["state"] as? String).orEmpty(),
                        pinCode = (data["pinCode"] as? String).orEmpty(),
                        address = (data["address"] as? String).orEmpty(),
                        participants = (data["participants"] as? String).orEmpty(),
                        specialInstructions = (data["specialInstructions"] as? String).orEmpty(),
                        samagriOption = samagriOpt,
                        totalEstimatedAmount = (data["totalEstimatedAmount"] as? Number)?.toInt() ?: 0,
                        bookingDate = (data["bookingDate"] as? String).orEmpty(),
                        status = status
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createPujaBooking(booking: PujaBooking): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(booking.id, "TSS-PUJ")
        val path = "users/$uid/pujaBookings/$docId"
        val fallbackEmail = auth.currentUser?.email.orEmpty().ifBlank { "user@thespiritualshop.app" }
        return try {
            val payload = mapOf<String, Any?>(
                "serviceId" to booking.serviceId.take(64),
                "serviceName" to booking.serviceName.take(140),
                "customerName" to booking.customerName.trim().take(100),
                "mobile" to booking.mobile.trim().take(15),
                "email" to booking.email.trim().ifBlank { fallbackEmail }.take(160),
                "preferredDate" to booking.preferredDate.trim().take(40),
                "preferredTime" to booking.preferredTime.trim().take(40),
                "city" to booking.city.trim().take(80),
                "state" to booking.state.trim().take(80),
                "pinCode" to booking.pinCode.trim().take(6),
                "address" to booking.address.trim().take(300),
                "participants" to booking.participants.trim().take(20),
                "specialInstructions" to booking.specialInstructions.trim().take(500),
                "samagriOption" to booking.samagriOption.name,
                "totalEstimatedAmount" to booking.totalEstimatedAmount.coerceIn(0, 5_000_000),
                "bookingDate" to booking.bookingDate.take(40),
                "status" to BookingStatus.UPCOMING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            pujaBookingsCol(uid).document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ==================== EXPERT CONSULTANCY BOOKINGS ====================

    fun observeConsultancyBookings(uid: String): Flow<List<ConsultancyBooking>> = callbackFlow {
        val path = "users/$uid/consultancyBookings"
        val registration = consultancyBookingsCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val serviceId = (data["serviceId"] as? String).orEmpty()
                    val imageRes = MockServices.consultancyServices.find { it.id == serviceId }?.imageRes
                        ?: R.drawable.img_consultancy_astrology
                    val mode = ConsultationMode.entries.firstOrNull {
                        it.name == (data["consultationMode"] as? String)
                    } ?: ConsultationMode.PHONE
                    val status = BookingStatus.entries.firstOrNull {
                        it.name == (data["status"] as? String)
                    } ?: BookingStatus.UPCOMING

                    ConsultancyBooking(
                        id = doc.id,
                        serviceId = serviceId,
                        serviceName = (data["serviceName"] as? String).orEmpty(),
                        expertName = (data["expertName"] as? String).orEmpty(),
                        serviceImageRes = imageRes,
                        fullName = (data["fullName"] as? String).orEmpty(),
                        mobile = (data["mobile"] as? String).orEmpty(),
                        email = (data["email"] as? String).orEmpty(),
                        dateOfBirth = (data["dateOfBirth"] as? String).orEmpty(),
                        birthTime = (data["birthTime"] as? String).orEmpty(),
                        birthPlace = (data["birthPlace"] as? String).orEmpty(),
                        consultationMode = mode,
                        preferredDate = (data["preferredDate"] as? String).orEmpty(),
                        preferredTime = (data["preferredTime"] as? String).orEmpty(),
                        additionalInfo = (data["additionalInfo"] as? String).orEmpty(),
                        fee = (data["fee"] as? Number)?.toInt() ?: 0,
                        bookingDate = (data["bookingDate"] as? String).orEmpty(),
                        status = status
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createConsultancyBooking(booking: ConsultancyBooking): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(booking.id, "TSS-CON")
        val path = "users/$uid/consultancyBookings/$docId"
        val fallbackEmail = auth.currentUser?.email.orEmpty().ifBlank { "user@thespiritualshop.app" }
        return try {
            val payload = mapOf<String, Any?>(
                "serviceId" to booking.serviceId.take(64),
                "serviceName" to booking.serviceName.take(140),
                "expertName" to booking.expertName.take(140),
                "fullName" to booking.fullName.trim().take(100),
                "mobile" to booking.mobile.trim().take(15),
                "email" to booking.email.trim().ifBlank { fallbackEmail }.take(160),
                "dateOfBirth" to booking.dateOfBirth.trim().take(30),
                "birthTime" to booking.birthTime.trim().take(30),
                "birthPlace" to booking.birthPlace.trim().take(120),
                "consultationMode" to booking.consultationMode.name,
                "preferredDate" to booking.preferredDate.trim().take(40),
                "preferredTime" to booking.preferredTime.trim().take(40),
                "additionalInfo" to booking.additionalInfo.trim().take(600),
                "fee" to booking.fee.coerceIn(0, 500_000),
                "bookingDate" to booking.bookingDate.take(40),
                "status" to BookingStatus.UPCOMING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            consultancyBookingsCol(uid).document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ==================== NOTIFICATIONS ====================

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = callbackFlow {
        val path = "users/$uid/notifications"
        val registration = notificationsCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val createdTs = data["createdAt"] as? Timestamp
                    AppNotification(
                        id = doc.id,
                        title = (data["title"] as? String).orEmpty(),
                        message = (data["message"] as? String).orEmpty(),
                        timeAgo = formatRelativeTime(createdTs),
                        category = (data["category"] as? String).orEmpty().ifBlank { "Update" },
                        isRead = (data["readFlag"] as? Boolean) ?: false
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addNotification(
        uid: String? = null,
        title: String,
        message: String,
        category: String
    ): Result<Unit> {
        val resolvedUid = uid ?: runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = "notif_${System.currentTimeMillis()}"
        val path = "users/$resolvedUid/notifications/$docId"
        return try {
            val payload = mapOf<String, Any>(
                "title" to title.trim().take(140),
                "message" to message.trim().take(500),
                "category" to category.trim().take(40),
                "readFlag" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            notificationsCol(resolvedUid).document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(notificationId, "notif")
        val path = "users/$uid/notifications/$docId"
        return try {
            notificationsCol(uid).document(docId).update(
                mapOf(
                    "readFlag" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/notifications"
        if (unreadIds.isEmpty()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            unreadIds.forEach { id ->
                batch.update(
                    notificationsCol(uid).document(id),
                    mapOf(
                        "readFlag" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun formatRelativeTime(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "Just now"
        val diffMs = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
        val days = TimeUnit.MILLISECONDS.toDays(diffMs)
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> SimpleDateFormat("dd MMM", Locale.ENGLISH).format(Date(date.time))
        }
    }

    // ==================== IN-APP SELLER ADMIN LIVE SYNC (OWNER ONLY) ====================

    companion object {
        const val STORE_OWNER_EMAIL = "bajaokirtan@gmail.com"
    }

    fun isStoreOwner(email: String? = auth.currentUser?.email): Boolean =
        email?.trim()?.equals(STORE_OWNER_EMAIL, ignoreCase = true) == true

    private fun requireStoreOwner(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Please sign in with your owner account ($STORE_OWNER_EMAIL) first.")
        if (!isStoreOwner(user.email)) {
            throw SecurityException("Access denied: Only store owner ($STORE_OWNER_EMAIL) can update live store data.")
        }
        return user.uid
    }

    suspend fun adminTestLiveSync(): Result<String> {
        val uid = runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val path = "appConfig/storeSettings"
        return try {
            val pingPayload = mapOf(
                "lastAdminSyncUid" to uid,
                "lastAdminSyncAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            storeSettingsDoc().set(pingPayload, SetOptions.merge()).await()
            val snap = storeSettingsDoc().get().await()
            if (snap.exists()) {
                Result.success("Live Firebase sync verified! Changes publish instantly to all app users.")
            } else {
                Result.failure(IllegalStateException("Write succeeded but document could not be read back."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun productToFirestoreMap(product: Product): Map<String, Any> {
        val cleanImageUrls = product.imageUrls
            .map { it.trim() }
            .filter {
                it.startsWith("https://", ignoreCase = true) ||
                    it.startsWith("http://", ignoreCase = true) ||
                    it.startsWith("data:image/", ignoreCase = true)
            }
            .take(12)
        val closing = product.closingStock.coerceIn(0, 1_000_000)
        val opening = product.openingStock.coerceIn(0, 1_000_000)
        val safeCategory = product.categoryId.trim().ifBlank { product.category.name }.take(128)
        return mapOf(
            "name" to product.name.trim().ifBlank { "Sacred Product" }.take(180),
            "category" to safeCategory,
            "subcategory" to product.subcategory.trim().ifBlank { "General" }.take(120),
            "brand" to product.brand.trim().ifBlank { "The Spiritual Shop" }.take(120),
            "price" to product.price.coerceIn(0, 5_000_000),
            "mrp" to product.mrp.coerceAtLeast(product.price).coerceIn(0, 5_000_000),
            "rating" to product.rating.coerceIn(1f, 5f),
            "reviewCount" to product.reviewCount.coerceAtLeast(0),
            "shortDescription" to product.shortDescription.trim().take(500),
            "fullDescription" to product.fullDescription.trim().ifBlank { product.shortDescription.trim() }.take(2000),
            "materialAndDimensions" to product.materialAndDimensions.trim().ifBlank { "Standard" }.take(200),
            "benefits" to product.benefits.take(12),
            "packageContents" to product.packageContents.take(15),
            "specifications" to product.specifications,
            "imageUrls" to cleanImageUrls,
            "openingStock" to opening,
            "closingStock" to closing,
            "lowStockThreshold" to product.lowStockThreshold.coerceIn(0, 10000),
            "inStock" to (product.inStock && closing > 0),
            "active" to product.active,
            "isBestseller" to product.isBestseller,
            "isNewArrival" to product.isNewArrival,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun bannerToFirestoreMap(banner: PromoBanner): Map<String, Any> = mapOf(
        "badge" to banner.badge.trim().ifBlank { "FEATURED" }.take(60),
        "title" to banner.title.trim().ifBlank { "The Spiritual Shop" }.take(140),
        "subtitle" to banner.subtitle.trim().take(320),
        "ctaText" to banner.ctaText.trim().ifBlank { "Explore Now" }.take(50),
        "targetCategory" to banner.targetCategory.name,
        "imageUrl" to banner.imageUrl.trim(),
        "active" to banner.active,
        "sortOrder" to banner.sortOrder.coerceIn(0, 999),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun categoryToFirestoreMap(category: CategoryCatalog): Map<String, Any> = mapOf(
        "type" to category.type.name,
        "title" to category.displayTitle.trim().ifBlank { category.type.title }.take(120),
        "shortDesc" to category.displayDesc.trim().take(240),
        "subcategories" to category.subcategories.map { it.trim() }.filter { it.isNotBlank() }.take(30),
        "imageUrl" to category.imageUrl.trim(),
        "active" to category.active,
        "sortOrder" to category.sortOrder.coerceIn(0, 999),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun settingsToFirestoreMap(settings: StoreSettings): Map<String, Any> = mapOf(
        "storeName" to settings.storeName.trim().ifBlank { "The Spiritual Shop" }.take(120),
        "tagline" to settings.tagline.trim().take(240),
        "announcementBar" to settings.announcementBar.trim().take(240),
        "freeDeliveryThreshold" to settings.freeDeliveryThreshold.coerceIn(0, 500_000),
        "deliveryCharge" to settings.deliveryCharge.coerceIn(0, 50_000),
        "codEnabled" to settings.codEnabled,
        "supportPhone" to settings.supportPhone.trim().take(30),
        "supportEmail" to settings.supportEmail.trim().take(160),
        "catalogSeeded" to settings.catalogSeeded,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    suspend fun adminSaveProduct(product: Product): Result<String> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(product.id, "prod")
        val path = "products/$docId"
        return try {
            productsCol().document(docId).set(productToFirestoreMap(product), SetOptions.merge()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteProduct(productId: String): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(productId, "prod")
        val path = "products/$docId"
        return try {
            productsCol().document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveBanner(banner: PromoBanner): Result<String> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(banner.id, "banner")
        val path = "banners/$docId"
        return try {
            bannersCol().document(docId).set(bannerToFirestoreMap(banner), SetOptions.merge()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteBanner(bannerId: String): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(bannerId, "banner")
        val path = "banners/$docId"
        return try {
            bannersCol().document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCategory(category: CategoryCatalog): Result<String> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(category.id, "cat")
        val path = "categories/$docId"
        return try {
            categoriesCol().document(docId).set(categoryToFirestoreMap(category), SetOptions.merge()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteCategory(categoryId: String): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(categoryId, "cat")
        val path = "categories/$docId"
        return try {
            categoriesCol().document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveStoreSettings(settings: StoreSettings): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val path = "appConfig/storeSettings"
        return try {
            storeSettingsDoc().set(settingsToFirestoreMap(settings), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveMantra(mantra: SpiritualMantra): Result<String> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(mantra.id, "mnt")
        val path = "mantras/$docId"
        return try {
            val payload = mapOf(
                "title" to mantra.title.take(140),
                "deity" to mantra.deity.take(100),
                "category" to mantra.category.take(60),
                "sanskritText" to mantra.sanskritText.take(2000),
                "transliteration" to mantra.transliteration.take(2000),
                "meaning" to mantra.meaning.take(1500),
                "benefits" to mantra.benefits.take(1000),
                "bestTime" to mantra.bestTime.take(120),
                "recommendedCount" to mantra.recommendedCount.coerceIn(1, 1008),
                "loopEnabled" to mantra.loopEnabled,
                "loopCount" to mantra.loopCount.coerceIn(0, 1008),
                "showText" to mantra.showText,
                "imageUrl" to mantra.imageUrl,
                "audioUrl" to mantra.audioUrl,
                "audioDuration" to mantra.audioDuration.take(30),
                "sortOrder" to mantra.sortOrder,
                "featured" to mantra.featured,
                "active" to mantra.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            mantrasCol().document(docId).set(payload, SetOptions.merge()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteMantra(mantraId: String): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(mantraId, "mnt")
        val path = "mantras/$docId"
        return try {
            mantrasCol().document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishFullCatalogToFirebase(
        products: List<Product>,
        banners: List<PromoBanner>,
        categories: List<CategoryCatalog>,
        pandits: List<PanditProfile>,
        pujaServices: List<PujaKathaService>,
        consultancyServices: List<ConsultancyService>,
        mantras: List<SpiritualMantra> = MockServices.defaultMantras,
        settings: StoreSettings
    ): Result<Int> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        return try {
            val operations = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()
            products.forEach { p ->
                operations += productsCol().document(sanitizeDocId(p.id, "prod")) to productToFirestoreMap(p)
            }
            banners.forEach { b ->
                operations += bannersCol().document(sanitizeDocId(b.id, "banner")) to bannerToFirestoreMap(b)
            }
            categories.forEach { c ->
                operations += categoriesCol().document(sanitizeDocId(c.id, "cat")) to categoryToFirestoreMap(c)
            }
            pandits.forEach { p ->
                val map = mapOf(
                    "name" to p.name.take(120),
                    "experienceYears" to p.experienceYears,
                    "city" to p.city.take(80),
                    "state" to p.state.take(80),
                    "languages" to p.languages,
                    "specializations" to p.specializations,
                    "rating" to p.rating,
                    "reviewCount" to p.reviewCount,
                    "startingPrice" to p.startingPrice,
                    "availabilityText" to p.availabilityText.take(80),
                    "biography" to p.biography.take(1000),
                    "qualifications" to p.qualifications,
                    "serviceLocations" to p.serviceLocations,
                    "availableDates" to p.availableDates,
                    "imageUrl" to p.imageUrl,
                    "active" to p.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                operations += panditsCol().document(sanitizeDocId(p.id, "pandit")) to map
            }
            pujaServices.forEach { s ->
                val map = mapOf(
                    "name" to s.name.take(140),
                    "categoryTag" to s.categoryTag.take(60),
                    "shortDescription" to s.shortDescription.take(400),
                    "fullDescription" to s.fullDescription.take(1500),
                    "importance" to s.importance.take(800),
                    "duration" to s.duration.take(80),
                    "samagriRequirements" to s.samagriRequirements,
                    "startingPrice" to s.startingPrice,
                    "rating" to s.rating,
                    "reviewCount" to s.reviewCount,
                    "imageUrl" to s.imageUrl,
                    "active" to s.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                operations += pujaServicesCol().document(sanitizeDocId(s.id, "puja")) to map
            }
            consultancyServices.forEach { s ->
                val map = mapOf(
                    "name" to s.name.take(140),
                    "expertName" to s.expertName.take(120),
                    "shortDescription" to s.shortDescription.take(400),
                    "fullDescription" to s.fullDescription.take(1500),
                    "benefits" to s.benefits,
                    "processSteps" to s.processSteps,
                    "modes" to s.modes.map { it.name },
                    "duration" to s.duration.take(60),
                    "fee" to s.fee,
                    "rating" to s.rating,
                    "reviewCount" to s.reviewCount,
                    "requiresBirthDetails" to s.requiresBirthDetails,
                    "imageUrl" to s.imageUrl,
                    "active" to s.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                operations += consultancyServicesCol().document(sanitizeDocId(s.id, "con")) to map
            }
            mantras.forEach { m ->
                val map = mapOf(
                    "title" to m.title.take(140),
                    "deity" to m.deity.take(100),
                    "category" to m.category.take(60),
                    "sanskritText" to m.sanskritText.take(2000),
                    "transliteration" to m.transliteration.take(2000),
                    "meaning" to m.meaning.take(1500),
                    "benefits" to m.benefits.take(1000),
                    "bestTime" to m.bestTime.take(120),
                    "recommendedCount" to m.recommendedCount,
                    "loopEnabled" to m.loopEnabled,
                    "loopCount" to m.loopCount.coerceIn(0, 1008),
                    "showText" to m.showText,
                    "imageUrl" to m.imageUrl,
                    "audioUrl" to m.audioUrl,
                    "audioDuration" to m.audioDuration.take(30),
                    "sortOrder" to m.sortOrder,
                    "featured" to m.featured,
                    "active" to m.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                operations += mantrasCol().document(sanitizeDocId(m.id, "mnt")) to map
            }
            operations += storeSettingsDoc() to settingsToFirestoreMap(settings.copy(catalogSeeded = true))

            operations.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, payload) ->
                    batch.set(ref, payload, SetOptions.merge())
                }
                batch.commit().await()
            }
            Result.success(operations.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_batch_seed")
            Result.failure(e)
        }
    }

    suspend fun adminFetchAllOrders(): Result<List<AdminOrderSummary>> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val path = "collectionGroup/orders"
        return try {
            val snapshot = db.collectionGroup("orders").get().await()
            val orders = snapshot.documents.mapNotNull { doc ->
                val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                val userId = doc.reference.parent.parent?.id ?: return@mapNotNull null
                val rawItems = (data["items"] as? List<*>) ?: emptyList<Any>()
                val names = rawItems.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val qty = parseIntField(map["quantity"], 1)
                    val title = (map["productName"] as? String).orEmpty().ifBlank { "Item" }
                    "${qty}x $title"
                }
                val itemCount = rawItems.sumOf { item ->
                    val map = item as? Map<*, *>
                    parseIntField(map?.get("quantity"), 1)
                }.coerceAtLeast(rawItems.size)
                val rawStep = (data["currentStep"] as? String).orEmpty()
                val rawStatus = (data["status"] as? String).orEmpty()
                AdminOrderSummary(
                    orderId = doc.id,
                    userId = userId,
                    customerName = (data["addressName"] as? String).orEmpty().ifBlank { "Customer" },
                    customerMobile = (data["addressMobile"] as? String).orEmpty(),
                    addressSummary = (data["addressSummary"] as? String).orEmpty(),
                    orderDate = (data["orderDate"] as? String).orEmpty().ifBlank { "Recent" },
                    itemCount = itemCount,
                    itemsPreview = names.joinToString(", ").ifBlank { "$itemCount item(s)" },
                    totalAmount = parseIntField(data["totalAmount"], 0),
                    paymentMethod = (data["paymentMethod"] as? String).orEmpty().ifBlank { "COD" },
                    currentStep = OrderStep.entries.firstOrNull { it.name == rawStep } ?: OrderStep.PLACED,
                    status = OrderCategoryStatus.entries.firstOrNull { it.name == rawStatus } ?: OrderCategoryStatus.ACTIVE
                )
            }
            Result.success(orders)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateCustomerOrderStatus(
        userId: String,
        orderId: String,
        nextStep: OrderStep,
        nextStatus: OrderCategoryStatus
    ): Result<Unit> {
        runCatching { requireStoreOwner() }.getOrElse { return Result.failure(it) }
        val cleanUid = sanitizeDocId(userId, "user")
        val cleanOrd = sanitizeDocId(orderId, "ord")
        val path = "users/$cleanUid/orders/$cleanOrd"
        return try {
            ordersCol(cleanUid).document(cleanOrd).update(
                mapOf(
                    "currentStep" to nextStep.name,
                    "status" to nextStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val (notifTitle, notifBody) = when {
                nextStatus == OrderCategoryStatus.CANCELLED ->
                    "Order #$cleanOrd Cancelled" to "Your order #$cleanOrd has been cancelled by The Spiritual Shop. Please contact support for assistance."
                nextStep == OrderStep.CONFIRMED ->
                    "Order #$cleanOrd Confirmed!" to "Namaste! Your order #$cleanOrd has been confirmed and is being prepared for sacred packing."
                nextStep == OrderStep.PACKED ->
                    "Order #$cleanOrd Packed" to "Your order #$cleanOrd has been carefully packed and is ready for dispatch."
                nextStep == OrderStep.SHIPPED ->
                    "Order #$cleanOrd Shipped" to "Great news! Your order #$cleanOrd has been shipped and is on its way to you."
                nextStep == OrderStep.OUT_FOR_DELIVERY ->
                    "Order #$cleanOrd Out for Delivery" to "Your order #$cleanOrd is out for delivery today. Please keep your phone handy."
                nextStep == OrderStep.DELIVERED || nextStatus == OrderCategoryStatus.DELIVERED ->
                    "Order #$cleanOrd Delivered!" to "Your order #$cleanOrd has been delivered. Thank you for shopping with The Spiritual Shop!"
                else ->
                    "Order #$cleanOrd: ${nextStep.label}" to "Your order status has been updated to ${nextStep.label} (${nextStatus.label})."
            }
            runCatching {
                addNotification(
                    uid = cleanUid,
                    title = notifTitle,
                    message = notifBody,
                    category = "Order"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ==================== PANDIT JI PARTNER PORTAL & BOOKING VERIFICATION ====================

    fun observeMyPanditApplication(uid: String): Flow<PanditApplication?> = callbackFlow {
        val path = "panditApplications/$uid"
        val registration = panditApplicationsCol().document(uid).addSnapshotListener { doc, error ->
            if (error != null) {
                if (error.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    handleFirestoreError(error, OperationType.GET, path)
                }
                trySend(null)
                return@addSnapshotListener
            }
            if (doc == null || !doc.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (data == null) {
                trySend(null)
                return@addSnapshotListener
            }
            val statusStr = (data["verificationStatus"] as? String).orEmpty().uppercase()
            val status = PanditVerificationStatus.entries.firstOrNull { it.name == statusStr }
                ?: PanditVerificationStatus.PENDING
            val app = PanditApplication(
                userId = (data["userId"] as? String).orEmpty().ifBlank { doc.id },
                firstName = (data["firstName"] as? String).orEmpty(),
                lastName = (data["lastName"] as? String).orEmpty(),
                dateOfBirth = (data["dateOfBirth"] as? String).orEmpty(),
                dobDay = (data["dobDay"] as? String).orEmpty().ifBlank { "01" },
                dobMonth = (data["dobMonth"] as? String).orEmpty().ifBlank { "01" },
                dobYear = (data["dobYear"] as? String).orEmpty().ifBlank { "1990" },
                gender = (data["gender"] as? String).orEmpty().ifBlank { "Male" },
                mobile = (data["mobile"] as? String).orEmpty(),
                whatsappNumber = (data["whatsappNumber"] as? String).orEmpty(),
                email = (data["email"] as? String).orEmpty(),
                qualification = (data["qualification"] as? String).orEmpty(),
                experienceYears = parseIntField(data["experienceYears"], 5).coerceIn(0, 80),
                skills = (data["skills"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                languages = (data["languages"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                currentLocation = (data["currentLocation"] as? String).orEmpty(),
                city = (data["city"] as? String).orEmpty(),
                state = (data["state"] as? String).orEmpty(),
                address = (data["address"] as? String).orEmpty(),
                availableFromTime = (data["availableFromTime"] as? String).orEmpty().ifBlank { "06:00 AM" },
                availableToTime = (data["availableToTime"] as? String).orEmpty().ifBlank { "09:00 PM" },
                availabilityTimeFrame = (data["availabilityTimeFrame"] as? String).orEmpty(),
                bio = (data["bio"] as? String).orEmpty(),
                profileImageUrl = (data["profileImageUrl"] as? String).orEmpty(),
                startingPrice = parseIntField(data["startingPrice"], 2100).coerceAtLeast(0),
                bankAccountHolderName = (data["bankAccountHolderName"] as? String).orEmpty(),
                bankName = (data["bankName"] as? String).orEmpty(),
                bankAccountNumber = (data["bankAccountNumber"] as? String).orEmpty(),
                bankIfscCode = (data["bankIfscCode"] as? String).orEmpty(),
                upiId = (data["upiId"] as? String).orEmpty(),
                bankVerified = (data["bankVerified"] as? Boolean) ?: false,
                nameMatched = (data["nameMatched"] as? Boolean) ?: false,
                accountVerified = (data["accountVerified"] as? Boolean) ?: false,
                ifscVerified = (data["ifscVerified"] as? Boolean) ?: false,
                upiVerified = (data["upiVerified"] as? Boolean) ?: false,
                verificationStatus = status,
                isLiveOnline = (data["isLiveOnline"] as? Boolean) ?: false,
                livePanditId = (data["livePanditId"] as? String).orEmpty().ifBlank { "pandit_$uid" },
                adminNotes = (data["adminNotes"] as? String).orEmpty(),
                acceptChats = (data["acceptChats"] as? Boolean) ?: true,
                acceptCalls = (data["acceptCalls"] as? Boolean) ?: false,
                acceptVideoCalls = (data["acceptVideoCalls"] as? Boolean) ?: false,
                chatRate = parseIntField(data["chatRate"], 25).coerceAtLeast(0),
                callRate = parseIntField(data["callRate"], 0).coerceAtLeast(0),
                videoCallRate = parseIntField(data["videoCallRate"], 15).coerceAtLeast(0),
                chatDiscountPercent = parseIntField(data["chatDiscountPercent"], 0).coerceIn(0, 80),
                callDiscountPercent = parseIntField(data["callDiscountPercent"], 0).coerceIn(0, 80)
            )
            trySend(app)
        }
        awaitClose { registration.remove() }
    }

    suspend fun submitPanditApplication(app: PanditApplication): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "panditApplications/$uid"
        return try {
            val cleanFirst = app.firstName.trim().ifBlank { "Pandit" }.take(80)
            val cleanLast = app.lastName.trim().ifBlank { "Ji" }.take(80)
            val cleanMobileDigits = app.mobile.filter(Char::isDigit).let {
                if (it.length >= 10) it.takeLast(10) else it.padEnd(10, '0')
            }
            val cleanWhatsappDigits = app.whatsappNumber.filter(Char::isDigit).let {
                if (it.length >= 10) it.takeLast(10) else cleanMobileDigits
            }
            val cleanEmail = app.email.trim().ifBlank { auth.currentUser?.email.orEmpty() }
                .ifBlank { "pandit_$uid@thespiritualshop.app" }.take(160)
            val cleanSkills = app.skills.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(60)
                .ifEmpty { listOf("Griha Pravesh", "Satyanarayan Katha") }
            val cleanLangs = app.languages.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(25)
                .ifEmpty { listOf("Hindi", "Sanskrit") }
            val formattedDob = app.dateOfBirth.trim().takeIf { it.length in 6..20 } ?: run {
                val d = app.dobDay.trim().ifBlank { "01" }.padStart(2, '0')
                val m = app.dobMonth.trim().ifBlank { "01" }.padStart(2, '0')
                val y = app.dobYear.trim().ifBlank { "1990" }
                "$d/$m/$y".take(20)
            }
            val timeSummary = app.availabilityTimeFrame.trim().ifBlank {
                "${app.availableFromTime.trim().ifBlank { "06:00 AM" }} to ${app.availableToTime.trim().ifBlank { "09:00 PM" }}"
            }.take(160)
            val resolvedCity = app.city.trim()
                .ifBlank { app.currentLocation.substringBefore(",").trim() }
                .ifBlank { "India" }.take(100)
            val resolvedState = app.state.trim().take(100)
            val rawLoc = app.currentLocation.trim()
            val resolvedLoc = (if (rawLoc.length >= 2) {
                rawLoc
            } else {
                listOf(resolvedCity, resolvedState).filter { it.isNotBlank() }.joinToString(", ")
                    .ifBlank { "India" }
            }).let { if (it.length >= 2) it else "India" }.take(240)
            val cleanPhoto = app.profileImageUrl.trim().take(450_000)

            val payload = mapOf<String, Any>(
                "userId" to uid,
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "fullName" to "$cleanFirst $cleanLast".trim().take(160),
                "dateOfBirth" to formattedDob,
                "dobDay" to app.dobDay.trim().ifBlank { "01" }.take(4),
                "dobMonth" to app.dobMonth.trim().ifBlank { "01" }.take(4),
                "dobYear" to app.dobYear.trim().ifBlank { "1990" }.take(6),
                "gender" to app.gender.trim().ifBlank { "Male" }.take(24),
                "mobile" to cleanMobileDigits,
                "whatsappNumber" to cleanWhatsappDigits,
                "email" to cleanEmail,
                "qualification" to app.qualification.trim().ifBlank { "Vedic Acharya" }.take(200),
                "experienceYears" to app.experienceYears.coerceIn(0, 80),
                "skills" to cleanSkills,
                "languages" to cleanLangs,
                "currentLocation" to resolvedLoc,
                "city" to resolvedCity,
                "state" to resolvedState,
                "address" to app.address.trim().ifBlank { resolvedLoc }.take(400),
                "availableFromTime" to app.availableFromTime.trim().ifBlank { "06:00 AM" }.take(30),
                "availableToTime" to app.availableToTime.trim().ifBlank { "09:00 PM" }.take(30),
                "availabilityTimeFrame" to timeSummary,
                "bio" to app.bio.trim().take(25000),
                "profileImageUrl" to cleanPhoto,
                "startingPrice" to app.startingPrice.coerceIn(0, 500000).let { if (it <= 0) 2100 else it },
                "bankAccountHolderName" to app.bankAccountHolderName.trim().take(120),
                "bankName" to app.bankName.trim().take(120),
                "bankAccountNumber" to app.bankAccountNumber.trim().take(32),
                "bankIfscCode" to app.bankIfscCode.trim().uppercase().take(20),
                "upiId" to app.upiId.trim().take(120),
                "bankVerified" to false,
                "nameMatched" to false,
                "accountVerified" to false,
                "ifscVerified" to false,
                "upiVerified" to false,
                "verificationStatus" to PanditVerificationStatus.PENDING.name,
                "isLiveOnline" to false,
                "livePanditId" to "pandit_$uid",
                "adminNotes" to "",
                "acceptChats" to app.acceptChats,
                "acceptCalls" to app.acceptCalls,
                "acceptVideoCalls" to app.acceptVideoCalls,
                "chatRate" to app.chatRate.coerceIn(0, 5000),
                "callRate" to app.callRate.coerceIn(0, 5000),
                "videoCallRate" to app.videoCallRate.coerceIn(0, 5000),
                "chatDiscountPercent" to app.chatDiscountPercent.coerceIn(0, 80),
                "callDiscountPercent" to app.callDiscountPercent.coerceIn(0, 80),
                "sourcePlatform" to "ANDROID_MOBILE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            panditApplicationsCol().document(uid).set(payload, SetOptions.merge()).await()
            Log.i("PanditSync", "Saved panditApplications/$uid to Firestore successfully")

            // Save unified locked PENDING Pandit profile into /pandits/pandit_{uid} (zero bank/UPI fields!)
            // Remains hidden from devotees (active=false, isVerified=false, isLiveOnline=false) until Admin verifies & approves.
            val realFullName = "$cleanFirst $cleanLast".trim().ifBlank { "Pandit Ji" }
            val displayName = if (realFullName.startsWith("Pt.", ignoreCase = true) || realFullName.startsWith("Acharya", ignoreCase = true)) {
                realFullName
            } else {
                "Pt. $realFullName"
            }
            val unifiedPanditDoc = mapOf<String, Any>(
                "panditUserId" to uid,
                "name" to displayName.take(120),
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "title" to app.qualification.trim().ifBlank { "Vedic Pandit & Karmakandi Acharya" }.take(200),
                "qualification" to app.qualification.trim().ifBlank { "Vedic Acharya" }.take(200),
                "qualifications" to listOf(app.qualification.trim().ifBlank { "Vedic Acharya" }.take(200)),
                "gender" to app.gender.trim().ifBlank { "Male" }.take(24),
                "experienceYears" to app.experienceYears.coerceIn(0, 80),
                "city" to resolvedCity,
                "state" to resolvedState,
                "currentLocation" to resolvedLoc,
                "availableFromTime" to app.availableFromTime.trim().ifBlank { "06:00 AM" }.take(30),
                "availableToTime" to app.availableToTime.trim().ifBlank { "09:00 PM" }.take(30),
                "availableTimeFrame" to timeSummary,
                "availabilityText" to "Pending Admin Verification",
                "availabilityStatus" to "PENDING_VERIFICATION",
                "languages" to cleanLangs,
                "specializations" to cleanSkills,
                "biography" to app.bio.trim().take(25000),
                "imageUrl" to cleanPhoto,
                "serviceLocations" to listOf(resolvedCity, resolvedState, "Online Video Puja").filter { it.isNotBlank() }.distinct(),
                "availableDates" to listOf("Tomorrow", "This Weekend", "Next Week"),
                "startingPrice" to app.startingPrice.coerceIn(0, 500000).let { if (it <= 0) 2100 else it },
                "rating" to 4.9,
                "reviewCount" to 0,
                "active" to false,
                "isLiveOnline" to false,
                "isVerified" to false,
                "verificationStatus" to PanditVerificationStatus.PENDING.name,
                "acceptChats" to app.acceptChats,
                "acceptCalls" to app.acceptCalls,
                "acceptVideoCalls" to app.acceptVideoCalls,
                "chatRate" to app.chatRate.coerceIn(0, 5000),
                "callRate" to app.callRate.coerceIn(0, 5000),
                "videoCallRate" to app.videoCallRate.coerceIn(0, 5000),
                "chatDiscountPercent" to app.chatDiscountPercent.coerceIn(0, 80),
                "callDiscountPercent" to app.callDiscountPercent.coerceIn(0, 80),
                "sourcePlatform" to "ANDROID_MOBILE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching {
                panditsCol().document("pandit_$uid").set(unifiedPanditDoc, SetOptions.merge()).await()
                Log.i("PanditSync", "Saved unified locked PENDING profile /pandits/pandit_$uid successfully")
            }.onFailure { err ->
                Log.e("PanditSync", "Primary write to /pandits/pandit_$uid failed: ${err.message}", err)
                runCatching {
                    panditsCol().document("pandit_$uid").set(unifiedPanditDoc).await()
                }.onFailure { retryErr ->
                    Log.e("PanditSync", "Fallback write to /pandits/pandit_$uid failed: ${retryErr.message}", retryErr)
                }
            }

            // Persist a Registration Complete notification directly to Pandit Ji's own notifications inbox
            runCatching {
                val notifId = sanitizeDocId("pandit_reg_${uid}_${System.currentTimeMillis()}", "pandit_reg")
                notificationsCol(uid).document(notifId).set(
                    mapOf(
                        "title" to "Pandit Ji Registration Complete!",
                        "message" to "Namaste $displayName! आपका रजिस्ट्रेशन सफलतापूर्वक पूर्ण हो गया है। आपका सेपरेट अकाउंट बन गया है और बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है। एडमिन अप्रूवल व वेरिफिकेशन के बाद आपकी प्रोफाइल लाइव होगी।",
                        "category" to "Pandit Portal",
                        "readFlag" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }.onFailure { err ->
                Log.w("PanditSync", "Notification write skipped: ${err.message}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePanditLivePresence(
        liveOnline: Boolean,
        livePanditId: String,
        currentLocation: String,
        city: String,
        state: String,
        availableFromTime: String,
        availableToTime: String,
        availabilityTimeFrame: String
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val cleanLoc = currentLocation.trim().take(240)
        val cleanCity = city.trim().ifBlank { cleanLoc.substringBefore(",").trim() }.take(100)
        val cleanState = state.trim().take(100)
        val cleanTimeFrame = availabilityTimeFrame.trim().ifBlank {
            "${availableFromTime.trim()} to ${availableToTime.trim()}"
        }.take(160)
        val statusText = if (liveOnline) {
            "LIVE Now • $cleanTimeFrame"
        } else {
            "Currently Offline • $cleanTimeFrame"
        }
        return try {
            panditApplicationsCol().document(uid).update(
                mapOf(
                    "isLiveOnline" to liveOnline,
                    "currentLocation" to cleanLoc,
                    "city" to cleanCity,
                    "state" to cleanState,
                    "availableFromTime" to availableFromTime.trim().take(30),
                    "availableToTime" to availableToTime.trim().take(30),
                    "availabilityTimeFrame" to cleanTimeFrame,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val targetPanditId = livePanditId.trim().ifBlank { "pandit_$uid" }
            runCatching {
                panditsCol().document(targetPanditId).update(
                    mapOf(
                        "isLiveOnline" to liveOnline,
                        "availabilityText" to statusText,
                        "availableTimeFrame" to cleanTimeFrame,
                        "currentLocation" to cleanLoc,
                        "city" to cleanCity,
                        "state" to cleanState,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "panditApplications/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePanditChannelPreferences(
        livePanditId: String,
        acceptChats: Boolean,
        acceptCalls: Boolean,
        acceptVideoCalls: Boolean,
        chatRate: Int,
        callRate: Int,
        videoCallRate: Int,
        chatDiscountPercent: Int,
        callDiscountPercent: Int
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val payload = mapOf<String, Any>(
            "acceptChats" to acceptChats,
            "acceptCalls" to acceptCalls,
            "acceptVideoCalls" to acceptVideoCalls,
            "chatRate" to chatRate.coerceIn(0, 5000),
            "callRate" to callRate.coerceIn(0, 5000),
            "videoCallRate" to videoCallRate.coerceIn(0, 5000),
            "chatDiscountPercent" to chatDiscountPercent.coerceIn(0, 80),
            "callDiscountPercent" to callDiscountPercent.coerceIn(0, 80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            panditApplicationsCol().document(uid).update(payload).await()
            val targetPanditId = livePanditId.trim().ifBlank { "pandit_$uid" }
            runCatching {
                panditsCol().document(targetPanditId).update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "panditApplications/$uid")
            Result.failure(e)
        }
    }

    fun observeIncomingBookingsForPandit(panditUid: String): Flow<List<PanditIncomingBooking>> = callbackFlow {
        val path = "panditBookingRequests"
        val registration = panditBookingRequestsCol()
            .whereEqualTo("panditUserId", panditUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    if (error.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return@mapNotNull null
                    val locPref = PujaLocationPreference.entries.firstOrNull {
                        it.name == (data["locationPreference"] as? String)
                    } ?: PujaLocationPreference.HOME
                    val samagriOpt = SamagriOption.entries.firstOrNull {
                        it.name == (data["samagriOption"] as? String)
                    } ?: SamagriOption.PANDIT_PLUS_SAMAGRI
                    val status = BookingStatus.entries.firstOrNull {
                        it.name == (data["status"] as? String)
                    } ?: BookingStatus.UPCOMING
                    PanditIncomingBooking(
                        bookingId = (data["bookingId"] as? String).orEmpty().ifBlank { doc.id },
                        customerId = (data["customerId"] as? String).orEmpty(),
                        panditId = (data["panditId"] as? String).orEmpty(),
                        panditUserId = (data["panditUserId"] as? String).orEmpty(),
                        panditName = (data["panditName"] as? String).orEmpty(),
                        customerName = (data["customerName"] as? String).orEmpty(),
                        mobile = (data["mobile"] as? String).orEmpty(),
                        email = (data["email"] as? String).orEmpty(),
                        pujaType = (data["pujaType"] as? String).orEmpty(),
                        preferredDate = (data["preferredDate"] as? String).orEmpty(),
                        preferredTime = (data["preferredTime"] as? String).orEmpty(),
                        city = (data["city"] as? String).orEmpty(),
                        state = (data["state"] as? String).orEmpty(),
                        pinCode = (data["pinCode"] as? String).orEmpty(),
                        address = (data["address"] as? String).orEmpty(),
                        participants = (data["participants"] as? String).orEmpty(),
                        languagePreference = (data["languagePreference"] as? String).orEmpty(),
                        specialRequirements = (data["specialRequirements"] as? String).orEmpty(),
                        locationPreference = locPref,
                        samagriOption = samagriOpt,
                        samagriDetails = (data["samagriDetails"] as? String).orEmpty(),
                        samagriVerified = (data["samagriVerified"] as? Boolean) ?: false,
                        panditCharges = parseIntField(data["panditCharges"], 0),
                        samagriCharges = parseIntField(data["samagriCharges"], 0),
                        serviceCharges = parseIntField(data["serviceCharges"], 0),
                        totalAmount = parseIntField(data["totalAmount"], 0),
                        bookingDate = (data["bookingDate"] as? String).orEmpty(),
                        status = status,
                        panditVerificationStatus = (data["panditVerificationStatus"] as? String).orEmpty().ifBlank { "PENDING" },
                        panditNote = (data["panditNote"] as? String).orEmpty()
                    )
                }?.sortedByDescending { it.bookingId } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun respondToIncomingBooking(
        booking: PanditIncomingBooking,
        verificationStatus: String,
        nextBookingStatus: BookingStatus,
        samagriVerified: Boolean,
        panditNote: String
    ): Result<Unit> {
        val docId = sanitizeDocId(booking.bookingId, "TSS-PND")
        val cleanNote = panditNote.trim().take(500)
        return try {
            val reqUpdates = mutableMapOf<String, Any>(
                "panditVerificationStatus" to verificationStatus,
                "status" to nextBookingStatus.name,
                "samagriVerified" to samagriVerified,
                "panditNote" to cleanNote,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (verificationStatus == "VERIFIED") {
                reqUpdates["verifiedAt"] = FieldValue.serverTimestamp()
            } else if (verificationStatus == "CONFIRMED") {
                reqUpdates["confirmedAt"] = FieldValue.serverTimestamp()
            }
            panditBookingRequestsCol().document(docId).update(reqUpdates).await()

            // Sync status back to customer's own booking document
            if (booking.customerId.isNotBlank()) {
                runCatching {
                    panditBookingsCol(booking.customerId).document(docId).update(
                        mapOf(
                            "status" to nextBookingStatus.name,
                            "panditVerificationStatus" to verificationStatus,
                            "panditNote" to cleanNote,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                val (title, msg) = when (verificationStatus) {
                    "VERIFIED" -> "Puja & Samagri Verified by ${booking.panditName}" to
                        "${booking.panditName} has verified your ${booking.pujaType} & Samagri choice (${booking.samagriOption.label}) for booking #$docId."
                    "CONFIRMED" -> "Booking Confirmed by ${booking.panditName}!" to
                        "Shubh! ${booking.panditName} has confirmed your ${booking.pujaType} on ${booking.preferredDate} at ${booking.preferredTime}. Samagri: ${booking.samagriOption.label}. ${if (cleanNote.isNotBlank()) "Note: $cleanNote" else ""}"
                    else -> "Update on Puja Booking #$docId" to
                        "${booking.panditName} updated your booking #$docId status to ${nextBookingStatus.label}. ${if (cleanNote.isNotBlank()) "Note: $cleanNote" else ""}"
                }
                runCatching {
                    val notifId = sanitizeDocId("pnd_${verificationStatus.lowercase()}_$docId", "notif")
                    notificationsCol(booking.customerId).document(notifId).set(
                        mapOf(
                            "title" to title.take(120),
                            "message" to msg.trim().take(500),
                            "category" to "Pandit Booking",
                            "bookingId" to docId,
                            "readFlag" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "panditBookingRequests/$docId")
            Result.failure(e)
        }
    }
}
