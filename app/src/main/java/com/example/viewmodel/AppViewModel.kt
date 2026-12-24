package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.SpiritualShopRepository
import com.example.data.mock.MockProducts
import com.example.data.mock.MockServices
import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class SpiritualShopUiState(
    val hasCompletedOnboarding: Boolean = false,
    val isAuthReady: Boolean = false,
    val currentUid: String? = null,
    val isAuthLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val authError: String? = null,
    val syncError: String? = null,
    val userMessage: String? = null,
    val userProfile: UserProfile = UserProfile(),
    val storeSettings: StoreSettings = StoreSettings(),
    val featureToggles: FeatureToggles = FeatureToggles(),
    val coupons: List<Coupon> = emptyList(),
    val appliedCouponCode: String = "",
    val appliedCouponDiscount: Int = 0,
    val couponFeedback: String? = null,
    val banners: List<PromoBanner> = MockServices.promotionalBanners,
    val categories: List<CategoryCatalog> = MockServices.mainCategories,
    val products: List<Product> = MockProducts.allProducts,
    val pandits: List<PanditProfile> = MockServices.panditProfiles,
    val pujaServices: List<PujaKathaService> = MockServices.pujaKathaServices,
    val consultancyServices: List<ConsultancyService> = MockServices.consultancyServices,
    val mantras: List<SpiritualMantra> = MockServices.defaultMantras,
    val wishlistIds: Set<String> = emptySet(),
    val cartItems: List<CartItem> = emptyList(),
    val savedForLater: List<Product> = emptyList(),
    val buyNowItem: CartItem? = null,
    val addresses: List<Address> = emptyList(),
    val selectedAddressId: String = "",
    val orders: List<Order> = emptyList(),
    val panditBookings: List<PanditBooking> = emptyList(),
    val pujaBookings: List<PujaBooking> = emptyList(),
    val consultancyBookings: List<ConsultancyBooking> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val latestLiveAlert: AppNotification? = null,
    val recentSearches: List<String> = emptyList(),
    val latestConfirmation: BookingConfirmation? = null,
    val adminOrders: List<AdminOrderSummary> = emptyList(),
    val isAdminBusy: Boolean = false,
    val adminSyncStatus: String? = null,
    val adminSyncError: String? = null,
    // Pandit Ji Partner Portal & Live Booking Verification
    val panditApplication: PanditApplication? = null,
    val panditIncomingBookings: List<PanditIncomingBooking> = emptyList(),
    val isPanditSubmitting: Boolean = false,
    val panditRegistrationJustCompleted: Boolean = false,
    val panditPortalMessage: String? = null,
    val panditPortalError: String? = null
) {
    val totalCartCount: Int get() = cartItems.sumOf { it.quantity }
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val pendingPanditRequestsCount: Int
        get() = panditIncomingBookings.count { it.panditVerificationStatus == "PENDING" }
    val isStoreOwner: Boolean
        get() = userProfile.isSignedIn &&
            userProfile.email.trim().equals(SpiritualShopRepository.STORE_OWNER_EMAIL, ignoreCase = true)
    val selectedAddress: Address?
        get() = addresses.find { it.id == selectedAddressId }
            ?: addresses.find { it.isDefault }
            ?: addresses.firstOrNull()

    fun activeCheckoutItems(): List<CartItem> = buyNowItem?.let { listOf(it) } ?: cartItems
}

class AppViewModel(
    private val repository: SpiritualShopRepository = SpiritualShopRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpiritualShopUiState())
    val uiState: StateFlow<SpiritualShopUiState> = _uiState.asStateFlow()

    private val _incomingNotifications = MutableSharedFlow<AppNotification>(extraBufferCapacity = 16)
    val incomingNotifications: SharedFlow<AppNotification> = _incomingNotifications.asSharedFlow()

    private val listenerJobs = mutableListOf<Job>()
    private val catalogListenerJobs = mutableListOf<Job>()
    private var activeUid: String? = null
    private var latestRawCart: List<Pair<String, Int>> = emptyList()
    private var rawLiveProducts: List<Product> = emptyList()
    private var rawLiveBanners: List<PromoBanner> = emptyList()
    private var rawLiveCategories: List<CategoryCatalog> = emptyList()
    private var rawLivePandits: List<PanditProfile> = emptyList()
    private var rawLivePujas: List<PujaKathaService> = emptyList()
    private var rawLiveConsultancies: List<ConsultancyService> = emptyList()
    private var rawLiveMantras: List<SpiritualMantra> = emptyList()
    private var hasReceivedAnyLiveCatalog: Boolean = false
    private var hasLoadedInitialNotifications: Boolean = false
    private val seenNotificationIds = mutableSetOf<String>()
    private var hasLoadedInitialPanditRequests: Boolean = false
    private val seenPanditRequestIds = mutableSetOf<String>()

    init {
        startPublicCatalogListeners()
        observeAuthSession()
    }

    private fun stopCatalogListeners() {
        catalogListenerJobs.forEach { it.cancel() }
        catalogListenerJobs.clear()
    }

    fun ensureLiveCatalogSynced() {
        val anyStopped = catalogListenerJobs.isEmpty() || catalogListenerJobs.any { !it.isActive }
        if (anyStopped || !hasReceivedAnyLiveCatalog) {
            startPublicCatalogListeners()
        }
    }

    private fun <T> mergeCatalogItems(
        live: List<T>,
        defaults: List<T>,
        catalogSeeded: Boolean,
        idOf: (T) -> String
    ): List<T> {
        if (live.isEmpty()) return defaults
        if (catalogSeeded) return live
        val liveById = live.associateBy(idOf)
        val defaultIds = defaults.mapTo(mutableSetOf(), idOf)
        val addedNew = live.filter { idOf(it) !in defaultIds }
        val overlaidDefaults = defaults.map { def -> liveById[idOf(def)] ?: def }
        return addedNew + overlaidDefaults
    }

    private fun recomputeCatalogState() {
        val seeded = _uiState.value.storeSettings.catalogSeeded
        val baseProducts = mergeCatalogItems(rawLiveProducts, MockProducts.allProducts, seeded) { it.id }
        val mergedWithBundles = if (seeded && rawLiveProducts.isNotEmpty()) {
            val existingIds = baseProducts.mapTo(mutableSetOf()) { it.id }
            val newlyBundled = (com.example.data.mock.UploadedCatalogProducts.all + com.example.data.mock.PartyCatalogProducts.all)
                .filter { it.id !in existingIds }
            newlyBundled + baseProducts
        } else {
            baseProducts
        }
        val resolvedProducts = mergedWithBundles.filter { it.active }

        val baseBanners = mergeCatalogItems(rawLiveBanners, MockServices.promotionalBanners, seeded) { it.id }
        val mergedBanners = if (seeded && rawLiveBanners.isNotEmpty()) {
            val existingBannerIds = baseBanners.mapTo(mutableSetOf()) { it.id }
            val newCoreBanners = MockServices.promotionalBanners.filter {
                it.id in setOf("banner_6", "banner_7") && it.id !in existingBannerIds
            }
            baseBanners + newCoreBanners
        } else {
            baseBanners
        }
        val resolvedBanners = mergedBanners
            .filter { it.active }
            .sortedBy { it.sortOrder }

        val defaultCategoriesByType = MockServices.mainCategories.associateBy { it.type }
        val baseCategories = mergeCatalogItems(rawLiveCategories, MockServices.mainCategories, seeded) { it.id }
        val mergedCategories = if (seeded && rawLiveCategories.isNotEmpty()) {
            val existingCatIds = baseCategories.mapTo(mutableSetOf()) { it.id }
            val newCoreCats = MockServices.mainCategories.filter {
                it.type in setOf(MainCategoryType.PARTY_DECORATION, MainCategoryType.PARTY_DISPOSABLES) &&
                    it.id !in existingCatIds
            }
            baseCategories + newCoreCats
        } else {
            baseCategories
        }
        val resolvedCategories = mergedCategories
            .filter { it.active }
            .map { cat ->
                val defaultSubs = defaultCategoriesByType[cat.type]?.subcategories.orEmpty()
                if (cat.id == cat.type.name && defaultSubs.isNotEmpty()) {
                    cat.copy(subcategories = (defaultSubs + cat.subcategories).distinct())
                } else cat
            }
            .sortedBy { it.sortOrder }
        val resolvedPandits = mergeCatalogItems(rawLivePandits, MockServices.panditProfiles, seeded) { it.id }
        val resolvedPujas = mergeCatalogItems(rawLivePujas, MockServices.pujaKathaServices, seeded) { it.id }
        val resolvedConsultancies = mergeCatalogItems(rawLiveConsultancies, MockServices.consultancyServices, seeded) { it.id }
        val resolvedMantras = mergeCatalogItems(rawLiveMantras, MockServices.defaultMantras, seeded) { it.id }
            .filter { it.active }
            .sortedWith(compareBy<SpiritualMantra> { !it.featured }.thenBy { it.sortOrder }.thenBy { it.title })

        _uiState.update { state ->
            val hydratedCart = hydrateCartItems(latestRawCart, resolvedProducts)
            val refreshedBuyNow = state.buyNowItem?.let { current ->
                val updatedProduct = resolvedProducts.find { it.id == current.product.id }
                if (updatedProduct != null) current.copy(product = updatedProduct) else current
            }
            state.copy(
                products = resolvedProducts,
                banners = resolvedBanners,
                categories = resolvedCategories,
                pandits = resolvedPandits,
                pujaServices = resolvedPujas,
                consultancyServices = resolvedConsultancies,
                mantras = resolvedMantras,
                cartItems = hydratedCart,
                buyNowItem = refreshedBuyNow
            )
        }
    }

    private fun <T> launchResilientCatalogStream(
        flowProvider: () -> Flow<T>,
        onData: (T) -> Unit
    ) {
        catalogListenerJobs += viewModelScope.launch {
            while (isActive) {
                try {
                    flowProvider().collect { value ->
                        hasReceivedAnyLiveCatalog = true
                        onData(value)
                    }
                } catch (e: CancellationException) {
                    if (e.cause is FirebaseFirestoreException) {
                        // Retry after short delay (e.g., if Firestore rules were just published or network reconnected)
                    } else {
                        throw e
                    }
                } catch (_: Exception) {
                    // Transient Firestore error; retry automatically
                }
                delay(5000)
            }
        }
    }

    private fun startPublicCatalogListeners() {
        stopCatalogListeners()
        launchResilientCatalogStream({ repository.observeCatalogProducts() }) { liveProducts ->
            rawLiveProducts = liveProducts
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observeBanners() }) { liveBanners ->
            rawLiveBanners = liveBanners
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observeCategories() }) { liveCategories ->
            rawLiveCategories = liveCategories
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observePandits() }) { livePandits ->
            rawLivePandits = livePandits
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observePujaServices() }) { livePujas ->
            rawLivePujas = livePujas
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observeConsultancyServices() }) { liveConsultancies ->
            rawLiveConsultancies = liveConsultancies
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observeMantras() }) { liveMantras ->
            rawLiveMantras = liveMantras
            recomputeCatalogState()
        }
        launchResilientCatalogStream({ repository.observeStoreSettings() }) { liveSettings ->
            if (liveSettings != null) {
                _uiState.update { it.copy(storeSettings = liveSettings) }
                recomputeCatalogState()
            }
        }
        launchResilientCatalogStream({ repository.observeFeatureToggles() }) { liveToggles ->
            if (liveToggles != null) {
                _uiState.update { it.copy(featureToggles = liveToggles) }
            }
        }
        launchResilientCatalogStream({ repository.observeActiveCoupons() }) { liveCoupons ->
            _uiState.update { it.copy(coupons = liveCoupons) }
        }
    }

    private fun hydrateCartItems(raw: List<Pair<String, Int>>, catalog: List<Product>): List<CartItem> {
        return raw.mapNotNull { (productId, qty) ->
            val product = catalog.find { it.id == productId }
                ?: MockProducts.allProducts.find { it.id == productId }
                ?: return@mapNotNull null
            CartItem(product = product, quantity = qty)
        }
    }

    private fun observeAuthSession() {
        viewModelScope.launch {
            repository.observeAuthUser().collect { user ->
                val uid = user?.uid
                if (uid != null && uid.isNotBlank()) {
                    if (activeUid != uid) {
                        stopListeners()
                        activeUid = uid
                        _uiState.update { state ->
                            state.copy(
                                isAuthReady = true,
                                hasCompletedOnboarding = true,
                                currentUid = uid,
                                authError = null,
                                userProfile = state.userProfile.copy(
                                    fullName = state.userProfile.fullName.ifBlank {
                                        user.displayName.orEmpty().ifBlank {
                                            user.email.orEmpty().substringBefore("@").replaceFirstChar { it.uppercase() }
                                        }
                                    },
                                    email = user.email.orEmpty().ifBlank { state.userProfile.email },
                                    isSignedIn = true
                                )
                            )
                        }
                        startPublicCatalogListeners()
                        startUserSyncListeners(uid)
                    }
                } else {
                    stopListeners()
                    activeUid = null
                    _uiState.update { state ->
                        state.copy(
                            isAuthReady = true,
                            currentUid = null,
                            userProfile = UserProfile(isSignedIn = false),
                            wishlistIds = emptySet(),
                            cartItems = emptyList(),
                            savedForLater = emptyList(),
                            buyNowItem = null,
                            addresses = emptyList(),
                            selectedAddressId = "",
                            orders = emptyList(),
                            panditBookings = emptyList(),
                            pujaBookings = emptyList(),
                            consultancyBookings = emptyList(),
                            notifications = emptyList(),
                            latestLiveAlert = null,
                            recentSearches = emptyList(),
                            latestConfirmation = null,
                            panditApplication = null,
                            panditIncomingBookings = emptyList(),
                            panditRegistrationJustCompleted = false,
                            panditPortalMessage = null,
                            panditPortalError = null
                        )
                    }
                }
            }
        }
    }

    private fun startUserSyncListeners(uid: String) {
        launchFirestoreStream({ repository.observeUserDocument(uid) }) { syncedDoc ->
            if (syncedDoc != null) {
                _uiState.update { state ->
                    state.copy(
                        userProfile = syncedDoc.profile,
                        wishlistIds = syncedDoc.wishlistIds,
                        recentSearches = syncedDoc.recentSearches
                    )
                }
            }
        }

        launchFirestoreStream({ repository.observeCartRaw(uid) }) { rawItems ->
            latestRawCart = rawItems
            _uiState.update { state ->
                state.copy(cartItems = hydrateCartItems(rawItems, state.products))
            }
        }

        launchFirestoreStream({ repository.observeAddresses(uid) }) { list ->
            _uiState.update { state ->
                val validSelected = when {
                    list.any { it.id == state.selectedAddressId } -> state.selectedAddressId
                    else -> list.find { it.isDefault }?.id ?: list.firstOrNull()?.id.orEmpty()
                }
                state.copy(addresses = list, selectedAddressId = validSelected)
            }
        }

        launchFirestoreStream({ repository.observeOrders(uid) }) { list ->
            _uiState.update { it.copy(orders = list) }
        }

        launchFirestoreStream({ repository.observePanditBookings(uid) }) { list ->
            _uiState.update { it.copy(panditBookings = list) }
        }

        launchFirestoreStream({ repository.observePujaBookings(uid) }) { list ->
            _uiState.update { it.copy(pujaBookings = list) }
        }

        launchFirestoreStream({ repository.observeConsultancyBookings(uid) }) { list ->
            _uiState.update { it.copy(consultancyBookings = list) }
        }

        launchFirestoreStream({ repository.observeNotifications(uid) }) { list ->
            if (!hasLoadedInitialNotifications) {
                hasLoadedInitialNotifications = true
                seenNotificationIds.clear()
                list.forEach { seenNotificationIds.add(it.id) }
                _uiState.update { it.copy(notifications = list) }
            } else {
                val newlyArrivedUnread = list.filter { it.id !in seenNotificationIds && !it.isRead }
                list.forEach { seenNotificationIds.add(it.id) }
                newlyArrivedUnread.asReversed().forEach { notif ->
                    _incomingNotifications.tryEmit(notif)
                }
                val newestAlert = newlyArrivedUnread.firstOrNull()
                _uiState.update { state ->
                    state.copy(
                        notifications = list,
                        latestLiveAlert = newestAlert ?: state.latestLiveAlert
                    )
                }
            }
        }

        // Pandit Ji Partner Profile & Incoming Puja/Samagri Requests
        launchFirestoreStream({ repository.observeMyPanditApplication(uid) }) { app ->
            val prevStatus = _uiState.value.panditApplication?.verificationStatus
            if (prevStatus == PanditVerificationStatus.PENDING && app?.verificationStatus == PanditVerificationStatus.APPROVED) {
                val approvalAlert = AppNotification(
                    id = "pandit_approved_${uid}_${System.currentTimeMillis()}",
                    title = "Pandit Ji Profile Verified & LIVE!",
                    message = "बधाई हो! बैकएंड एडमिन ने आपकी प्रोफाइल वेरीफाई और अप्रूव कर दी है। अब आप अपने पोर्टल से LIVE ON/OFF कर सकते हैं।",
                    timeAgo = "Just now",
                    category = "Pandit Portal",
                    isRead = false
                )
                _incomingNotifications.tryEmit(approvalAlert)
                _uiState.update {
                    it.copy(
                        panditApplication = app,
                        latestLiveAlert = approvalAlert,
                        panditPortalMessage = "🎉 बधाई हो! एडमिन द्वारा वेरीफाई व अप्रूव हो गया है — अब आपकी प्रोफाइल लाइव है!"
                    )
                }
            } else {
                _uiState.update { it.copy(panditApplication = app) }
            }
        }

        launchFirestoreStream({ repository.observeIncomingBookingsForPandit(uid) }) { requests ->
            if (!hasLoadedInitialPanditRequests) {
                hasLoadedInitialPanditRequests = true
                seenPanditRequestIds.clear()
                requests.forEach { seenPanditRequestIds.add(it.bookingId) }
                _uiState.update { it.copy(panditIncomingBookings = requests) }
            } else {
                val brandNew = requests.filter { it.bookingId !in seenPanditRequestIds }
                requests.forEach { seenPanditRequestIds.add(it.bookingId) }
                brandNew.forEach { req ->
                    val alert = AppNotification(
                        id = "pnd_live_${req.bookingId}",
                        title = "New Puja Booking: ${req.pujaType}",
                        message = "${req.customerName} (${req.city}) • ${req.preferredDate} ${req.preferredTime} • Samagri: ${req.samagriOption.label}. Open Pandit Portal to verify.",
                        timeAgo = "Just now",
                        category = "Pandit Portal",
                        isRead = false
                    )
                    _incomingNotifications.tryEmit(alert)
                    _uiState.update { it.copy(latestLiveAlert = alert) }
                }
                _uiState.update { it.copy(panditIncomingBookings = requests) }
            }
        }
    }

    private fun <T> launchFirestoreStream(
        flowProvider: () -> Flow<T>,
        onData: (T) -> Unit
    ) {
        val job = viewModelScope.launch {
            try {
                flowProvider().collect { value ->
                    onData(value)
                }
            } catch (e: CancellationException) {
                val cause = e.cause
                if (cause is FirebaseFirestoreException) {
                    _uiState.update { it.copy(syncError = friendlyFirestoreError(cause)) }
                } else {
                    throw e
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(syncError = friendlyFirestoreError(e)) }
            }
        }
        listenerJobs += job
    }

    private fun stopListeners() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
        hasLoadedInitialNotifications = false
        seenNotificationIds.clear()
        hasLoadedInitialPanditRequests = false
        seenPanditRequestIds.clear()
    }

    override fun onCleared() {
        stopCatalogListeners()
        stopListeners()
        super.onCleared()
    }

    private fun todayFormatted(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearFeedbackMessages() {
        _uiState.update { it.copy(syncError = null, userMessage = null) }
    }

    private fun requireSignedInOrNotify(actionLabel: String): Boolean {
        if (!_uiState.value.userProfile.isSignedIn || activeUid == null) {
            _uiState.update { it.copy(syncError = "Please sign in with your account to $actionLabel.") }
            return false
        }
        return true
    }

    // ==================== ONBOARDING & FIREBASE AUTH ====================

    fun completeOnboarding() {
        _uiState.update { it.copy(hasCompletedOnboarding = true) }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            val result = repository.signInWithEmail(email, password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isAuthLoading = false, hasCompletedOnboarding = true, authError = null) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = friendlyAuthError(err)) }
                }
            )
        }
    }

    fun signUp(
        fullName: String,
        mobile: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            val result = repository.signUpWithEmail(fullName, mobile, email, password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isAuthLoading = false, hasCompletedOnboarding = true, authError = null) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = friendlyAuthError(err)) }
                }
            )
        }
    }

    fun sendPasswordReset(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            val result = repository.sendPasswordReset(email)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isAuthLoading = false, authError = null) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = friendlyAuthError(err)) }
                }
            )
        }
    }

    fun continueAsGuest() {
        _uiState.update { state ->
            state.copy(hasCompletedOnboarding = true, authError = null)
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                stopListeners()
                activeUid = null
                repository.signOut()
            }
            _uiState.update { state ->
                state.copy(
                    currentUid = null,
                    userProfile = UserProfile(isSignedIn = false),
                    wishlistIds = emptySet(),
                    cartItems = emptyList(),
                    savedForLater = emptyList(),
                    buyNowItem = null,
                    addresses = emptyList(),
                    selectedAddressId = "",
                    orders = emptyList(),
                    panditBookings = emptyList(),
                    pujaBookings = emptyList(),
                    consultancyBookings = emptyList(),
                    notifications = emptyList(),
                    latestLiveAlert = null,
                    recentSearches = emptyList(),
                    latestConfirmation = null,
                    panditApplication = null,
                    panditIncomingBookings = emptyList(),
                    panditRegistrationJustCompleted = false,
                    panditPortalMessage = null,
                    panditPortalError = null,
                    authError = null,
                    syncError = null
                )
            }
            onComplete()
        }
    }

    fun updateProfile(fullName: String, mobile: String, email: String, avatarIndex: Int, onSuccess: () -> Unit = {}) {
        if (!requireSignedInOrNotify("update your profile")) return
        viewModelScope.launch {
            val result = repository.updateUserProfile(fullName, mobile, email, avatarIndex)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(userMessage = "Profile synced with cloud.") }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    // ==================== WISHLIST ====================

    fun toggleWishlist(productId: String) {
        if (!_uiState.value.featureToggles.wishlistEnabled) {
            _uiState.update { it.copy(syncError = _uiState.value.featureToggles.unavailableMessage) }
            return
        }
        if (!requireSignedInOrNotify("save wishlist items")) return
        val nextSet = if (productId in _uiState.value.wishlistIds) {
            _uiState.value.wishlistIds - productId
        } else {
            _uiState.value.wishlistIds + productId
        }
        viewModelScope.launch {
            repository.updateWishlist(nextSet).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    // ==================== CART & BUY NOW ====================

    fun addToCart(product: Product, quantity: Int = 1) {
        if (!_uiState.value.featureToggles.cartEnabled) {
            _uiState.update { it.copy(syncError = _uiState.value.featureToggles.unavailableMessage) }
            return
        }
        if (!product.active || !product.inStock || product.closingStock <= 0) {
            _uiState.update { it.copy(syncError = "This product is currently out of stock.") }
            return
        }
        if (!requireSignedInOrNotify("add items to your cart")) return
        val existingQty = _uiState.value.cartItems.find { it.product.id == product.id }?.quantity ?: 0
        val nextQty = (existingQty + quantity).coerceIn(1, minOf(10, product.closingStock.coerceAtLeast(1)))
        _uiState.update { state ->
            state.copy(savedForLater = state.savedForLater.filterNot { it.id == product.id })
        }
        viewModelScope.launch {
            repository.upsertCartItem(product.id, nextQty).fold(
                onSuccess = { _uiState.update { it.copy(userMessage = "Added to cart") } },
                onFailure = { err -> _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) } }
            )
        }
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        if (!requireSignedInOrNotify("update your cart")) return
        val current = _uiState.value.cartItems.find { it.product.id == productId } ?: return
        val nextQty = current.quantity + delta
        viewModelScope.launch {
            val result = if (nextQty <= 0) {
                repository.removeCartItem(productId)
            } else {
                repository.upsertCartItem(productId, nextQty.coerceAtMost(10))
            }
            result.onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun removeFromCart(productId: String) {
        if (!requireSignedInOrNotify("update your cart")) return
        viewModelScope.launch {
            repository.removeCartItem(productId).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun saveForLater(product: Product) {
        if (!requireSignedInOrNotify("save items for later")) return
        _uiState.update { state ->
            state.copy(savedForLater = state.savedForLater.filterNot { it.id == product.id } + product)
        }
        val nextWishlist = _uiState.value.wishlistIds + product.id
        viewModelScope.launch {
            repository.removeCartItem(product.id).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
            repository.updateWishlist(nextWishlist).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun moveWishlistToCart(product: Product) {
        if (!requireSignedInOrNotify("move items to cart")) return
        val existingQty = _uiState.value.cartItems.find { it.product.id == product.id }?.quantity ?: 0
        val nextQty = (existingQty + 1).coerceAtMost(10)
        val nextWishlist = _uiState.value.wishlistIds - product.id
        viewModelScope.launch {
            repository.upsertCartItem(product.id, nextQty).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
            repository.updateWishlist(nextWishlist).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun startBuyNow(product: Product): Boolean {
        if (!requireSignedInOrNotify("buy products")) return false
        _uiState.update { it.copy(buyNowItem = CartItem(product, 1)) }
        return true
    }

    fun clearBuyNow() {
        _uiState.update { it.copy(buyNowItem = null) }
    }

    // ==================== ADDRESSES ====================

    fun selectAddress(addressId: String) {
        _uiState.update { it.copy(selectedAddressId = addressId) }
    }

    fun saveAddress(address: Address, makeSelected: Boolean = true) {
        if (!requireSignedInOrNotify("save delivery addresses")) return
        val existing = _uiState.value.addresses
        viewModelScope.launch {
            repository.saveAddress(address, existing).fold(
                onSuccess = { savedId ->
                    if (makeSelected) {
                        _uiState.update { it.copy(selectedAddressId = savedId, userMessage = "Address saved") }
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun deleteAddress(addressId: String) {
        if (!requireSignedInOrNotify("delete addresses")) return
        viewModelScope.launch {
            repository.deleteAddress(addressId).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun setDefaultAddress(addressId: String) {
        if (!requireSignedInOrNotify("set default address")) return
        val existing = _uiState.value.addresses
        viewModelScope.launch {
            repository.setDefaultAddress(addressId, existing).fold(
                onSuccess = { _uiState.update { it.copy(selectedAddressId = addressId) } },
                onFailure = { err -> _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) } }
            )
        }
    }

    // ==================== COUPONS & ORDERS ====================

    fun applyCouponCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        val state = _uiState.value
        if (!state.featureToggles.couponsEnabled) {
            _uiState.update { it.copy(couponFeedback = "Coupons are currently disabled.", appliedCouponCode = "", appliedCouponDiscount = 0) }
            return
        }
        if (code.isBlank()) {
            _uiState.update { it.copy(couponFeedback = "Please enter a coupon code.", appliedCouponCode = "", appliedCouponDiscount = 0) }
            return
        }
        val coupon = state.coupons.find { it.code.equals(code, ignoreCase = true) && it.isActive }
        if (coupon == null) {
            _uiState.update { it.copy(couponFeedback = "Invalid or inactive coupon code.", appliedCouponCode = "", appliedCouponDiscount = 0) }
            return
        }
        val sellingTotal = state.activeCheckoutItems().sumOf { it.product.price * it.quantity }
        if (sellingTotal < coupon.minOrderValue) {
            _uiState.update {
                it.copy(
                    couponFeedback = "Minimum order of ₹${coupon.minOrderValue} required for ${coupon.code}.",
                    appliedCouponCode = "",
                    appliedCouponDiscount = 0
                )
            }
            return
        }
        val rawDiscount = if (coupon.discountType.equals("percentage", ignoreCase = true)) {
            val pct = (sellingTotal * coupon.discountValue) / 100
            if (coupon.maxDiscount > 0) minOf(pct, coupon.maxDiscount) else pct
        } else {
            coupon.discountValue
        }
        val finalDiscount = rawDiscount.coerceIn(0, sellingTotal)
        _uiState.update {
            it.copy(
                appliedCouponCode = coupon.code,
                appliedCouponDiscount = finalDiscount,
                couponFeedback = "Coupon ${coupon.code} applied! You save ₹$finalDiscount."
            )
        }
    }

    fun removeCoupon() {
        _uiState.update { it.copy(appliedCouponCode = "", appliedCouponDiscount = 0, couponFeedback = null) }
    }

    fun placeCodOrder(onSuccess: (Order) -> Unit) {
        val state = _uiState.value
        if (!state.featureToggles.codCheckoutEnabled || !state.storeSettings.codEnabled) {
            _uiState.update { it.copy(syncError = state.featureToggles.unavailableMessage) }
            return
        }
        if (!requireSignedInOrNotify("place an order")) return
        val items = state.activeCheckoutItems()
        val address = state.selectedAddress
        if (address == null || items.isEmpty()) {
            _uiState.update { it.copy(syncError = "Please select a delivery address and ensure your cart is not empty.") }
            return
        }

        val mrpTotal = items.sumOf { it.product.mrp * it.quantity }
        val sellingTotal = items.sumOf { it.product.price * it.quantity }
        val couponDiscount = state.appliedCouponDiscount.coerceIn(0, sellingTotal)
        val discount = (mrpTotal - sellingTotal).coerceAtLeast(0) + couponDiscount
        val discountedSelling = (sellingTotal - couponDiscount).coerceAtLeast(0)
        val settings = state.storeSettings
        val delivery = if (discountedSelling >= settings.freeDeliveryThreshold) 0 else settings.deliveryCharge
        val payable = discountedSelling + delivery
        val orderId = "TSS-ORD-${Random.nextInt(100000, 999999)}"
        val isBuyNow = state.buyNowItem != null
        val cartIdsToClear = if (isBuyNow) emptyList() else state.cartItems.map { it.product.id }

        val newOrder = Order(
            id = orderId,
            orderDate = todayFormatted(),
            expectedDeliveryDate = "Within 4–6 Days (Pan India)",
            items = items,
            address = address,
            subtotal = mrpTotal,
            discount = discount,
            deliveryCharge = delivery,
            totalAmount = payable,
            paymentMethod = if (state.appliedCouponCode.isNotBlank()) {
                "Cash on Delivery (COD) • Coupon ${state.appliedCouponCode}"
            } else {
                "Cash on Delivery (COD)"
            },
            currentStep = OrderStep.PLACED,
            status = OrderCategoryStatus.ACTIVE
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.createOrder(newOrder)
            result.fold(
                onSuccess = {
                    if (cartIdsToClear.isNotEmpty()) {
                        repository.clearCart(cartIdsToClear)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            buyNowItem = null,
                            appliedCouponCode = "",
                            appliedCouponDiscount = 0,
                            couponFeedback = null
                        )
                    }
                    onSuccess(newOrder)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    // ==================== PANDIT BOOKING ====================

    fun submitPanditBooking(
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
        samagriOption: SamagriOption,
        onSuccess: () -> Unit
    ) {
        val toggles = _uiState.value.featureToggles
        if (!toggles.panditBookingEnabled) {
            _uiState.update { it.copy(syncError = toggles.unavailableMessage) }
            return
        }
        if (!pandit.availabilityStatus.equals("ACTIVE", ignoreCase = true)) {
            _uiState.update {
                it.copy(syncError = pandit.unavailableMessage.ifBlank { "${pandit.name} is currently unavailable for booking." })
            }
            return
        }
        if (!requireSignedInOrNotify("book a Pandit Ji")) return
        val bookingId = "TSS-PND-${Random.nextInt(1000, 9999)}"
        val panditCharges = pandit.startingPrice
        val samagriCharges = samagriOption.extraCharge
        val serviceCharges = 200
        val total = panditCharges + samagriCharges + serviceCharges

        val samagriDetails = when (samagriOption) {
            SamagriOption.PANDIT_ONLY -> "Customer will arrange Puja Samagri (Pandit Only)"
            SamagriOption.PANDIT_PLUS_SAMAGRI -> "Pandit + Complete Puja Samagri Kit (Kalash, Havan Samagri, Roli, Moli, Dhoop, Ghee, Flowers, Fruits)"
            SamagriOption.COMPLETE_ARRANGEMENT -> "Complete Puja & Mandap Arrangement with Full Vedic Samagri Kit"
        }

        val booking = PanditBooking(
            id = bookingId,
            panditId = pandit.id,
            panditName = pandit.name,
            panditImageRes = pandit.imageRes,
            customerName = customerName,
            mobile = mobile,
            email = email,
            pujaType = pujaType,
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            city = city,
            state = stateName,
            pinCode = pinCode,
            address = address,
            participants = participants,
            languagePreference = languagePreference,
            specialRequirements = specialRequirements,
            locationPreference = locationPreference,
            samagriOption = samagriOption,
            panditCharges = panditCharges,
            samagriCharges = samagriCharges,
            serviceCharges = serviceCharges,
            totalAmount = total,
            bookingDate = todayFormatted(),
            panditUserId = pandit.panditUserId,
            samagriDetails = samagriDetails,
            panditVerificationStatus = "PENDING"
        )

        val confirmation = BookingConfirmation(
            bookingId = bookingId,
            typeLabel = "Pandit Ji Booking",
            title = pandit.name,
            subtitle = "$pujaType • ${samagriOption.label}",
            dateAndTime = "$preferredDate at $preferredTime",
            locationOrMode = "${locationPreference.label} • $city, $stateName",
            amount = total,
            targetHistoryTab = 1
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.createPanditBooking(booking).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, latestConfirmation = confirmation) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    // ==================== PUJA & KATHA BOOKING ====================

    fun submitPujaBooking(
        service: PujaKathaService,
        customerName: String,
        mobile: String,
        email: String,
        preferredDate: String,
        preferredTime: String,
        city: String,
        stateName: String,
        pinCode: String,
        address: String,
        participants: String,
        specialInstructions: String,
        samagriOption: SamagriOption,
        onSuccess: () -> Unit
    ) {
        val toggles = _uiState.value.featureToggles
        if (!toggles.pujaBookingEnabled) {
            _uiState.update { it.copy(syncError = toggles.unavailableMessage) }
            return
        }
        if (!service.availabilityStatus.equals("ACTIVE", ignoreCase = true)) {
            _uiState.update {
                it.copy(syncError = service.unavailableMessage.ifBlank { "${service.name} is currently unavailable for booking." })
            }
            return
        }
        if (!requireSignedInOrNotify("book a Puja or Katha")) return
        val bookingId = "TSS-PUJ-${Random.nextInt(1000, 9999)}"
        val total = service.startingPrice + samagriOption.extraCharge

        val booking = PujaBooking(
            id = bookingId,
            serviceId = service.id,
            serviceName = service.name,
            serviceImageRes = service.imageRes,
            customerName = customerName,
            mobile = mobile,
            email = email,
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            city = city,
            state = stateName,
            pinCode = pinCode,
            address = address,
            participants = participants,
            specialInstructions = specialInstructions,
            samagriOption = samagriOption,
            totalEstimatedAmount = total,
            bookingDate = todayFormatted()
        )

        val confirmation = BookingConfirmation(
            bookingId = bookingId,
            typeLabel = "Puja & Katha Booking",
            title = service.name,
            subtitle = samagriOption.label,
            dateAndTime = "$preferredDate at $preferredTime",
            locationOrMode = "$city, $stateName - $pinCode",
            amount = total,
            targetHistoryTab = 2
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.createPujaBooking(booking).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, latestConfirmation = confirmation) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    // ==================== EXPERT CONSULTANCY BOOKING ====================

    fun submitConsultancyBooking(
        service: ConsultancyService,
        fullName: String,
        mobile: String,
        email: String,
        dateOfBirth: String,
        birthTime: String,
        birthPlace: String,
        consultationMode: ConsultationMode,
        preferredDate: String,
        preferredTime: String,
        additionalInfo: String,
        onSuccess: () -> Unit
    ) {
        val toggles = _uiState.value.featureToggles
        if (!toggles.consultancyEnabled) {
            _uiState.update { it.copy(syncError = toggles.unavailableMessage) }
            return
        }
        if (!service.availabilityStatus.equals("ACTIVE", ignoreCase = true)) {
            _uiState.update {
                it.copy(syncError = service.unavailableMessage.ifBlank { "${service.name} is currently unavailable for booking." })
            }
            return
        }
        if (!requireSignedInOrNotify("book a consultation")) return
        val bookingId = "TSS-CON-${Random.nextInt(1000, 9999)}"

        val booking = ConsultancyBooking(
            id = bookingId,
            serviceId = service.id,
            serviceName = service.name,
            expertName = service.expertName,
            serviceImageRes = service.imageRes,
            fullName = fullName,
            mobile = mobile,
            email = email,
            dateOfBirth = dateOfBirth,
            birthTime = birthTime,
            birthPlace = birthPlace,
            consultationMode = consultationMode,
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            additionalInfo = additionalInfo,
            fee = service.fee,
            bookingDate = todayFormatted()
        )

        val confirmation = BookingConfirmation(
            bookingId = bookingId,
            typeLabel = "Consultancy Booking",
            title = service.name,
            subtitle = service.expertName,
            dateAndTime = "$preferredDate at $preferredTime",
            locationOrMode = consultationMode.label,
            amount = service.fee,
            targetHistoryTab = 3
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.createConsultancyBooking(booking).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, latestConfirmation = confirmation) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, syncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    // ==================== NOTIFICATIONS & SEARCH ====================

    fun dismissLiveAlert() {
        _uiState.update { it.copy(latestLiveAlert = null) }
    }

    fun markNotificationRead(id: String) {
        if (!requireSignedInOrNotify("update notifications")) return
        _uiState.update { state ->
            if (state.latestLiveAlert?.id == id) state.copy(latestLiveAlert = null) else state
        }
        viewModelScope.launch {
            repository.markNotificationRead(id).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun markAllNotificationsRead() {
        if (!requireSignedInOrNotify("update notifications")) return
        _uiState.update { it.copy(latestLiveAlert = null) }
        val unreadIds = _uiState.value.notifications.filter { !it.isRead }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(unreadIds).onFailure { err ->
                _uiState.update { it.copy(syncError = friendlyFirestoreError(err)) }
            }
        }
    }

    fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + _uiState.value.recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(8)
        _uiState.update { it.copy(recentSearches = updated) }
        if (_uiState.value.userProfile.isSignedIn && activeUid != null) {
            viewModelScope.launch {
                repository.updateRecentSearches(updated)
            }
        }
    }

    fun clearRecentSearches() {
        _uiState.update { it.copy(recentSearches = emptyList()) }
        if (_uiState.value.userProfile.isSignedIn && activeUid != null) {
            viewModelScope.launch {
                repository.updateRecentSearches(emptyList())
            }
        }
    }

    // ==================== FRIENDLY ERROR FORMATTING ====================

    private fun friendlyAuthError(error: Throwable): String {
        if (error is FirebaseAuthException) {
            return when (error.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Invalid email or password. Please check and try again."
                "ERROR_USER_NOT_FOUND" -> "No account found with this email. Please create a new account."
                "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with this email already exists. Please sign in instead."
                "ERROR_WEAK_PASSWORD" -> "Password is too weak. Please use at least 6 characters."
                "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait a moment and try again."
                "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Please check your internet connection."
                else -> error.localizedMessage ?: "Authentication failed. Please try again."
            }
        }
        return error.localizedMessage ?: "Authentication failed. Please try again."
    }

    private fun friendlyFirestoreError(error: Throwable): String {
        if (error is FirebaseFirestoreException) {
            return when (error.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Cloud sync permission denied. Please verify your Firestore security rules are published."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Unable to reach Firebase Cloud right now. Changes will sync once connected."
                FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                    "Your session expired. Please sign in again."
                else -> error.localizedMessage ?: "Failed to sync with Firebase."
            }
        }
        return error.localizedMessage ?: "Failed to sync with Firebase."
    }

    // ==================== IN-APP SELLER ADMIN ACTIONS (OWNER ONLY) ====================

    fun clearAdminStatus() {
        _uiState.update { it.copy(adminSyncStatus = null, adminSyncError = null) }
    }

    fun adminTestLiveSync() {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminTestLiveSync().fold(
                onSuccess = { msg ->
                    ensureLiveCatalogSynced()
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncStatus = msg) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminPublishFullCatalog() {
        if (!_uiState.value.isStoreOwner) return
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminPublishFullCatalogToFirebase(
                products = s.products,
                banners = s.banners,
                categories = s.categories,
                pandits = s.pandits,
                pujaServices = s.pujaServices,
                consultancyServices = s.consultancyServices,
                mantras = s.mantras,
                settings = s.storeSettings
            ).fold(
                onSuccess = { count ->
                    ensureLiveCatalogSynced()
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "Published $count items live to Firebase! App & Web Admin are now synced."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminSaveProduct(product: Product, onSaved: () -> Unit = {}) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminSaveProduct(product).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "LIVE SYNCED: ${product.name} (₹${product.price})"
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminDeleteProduct(productId: String) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminDeleteProduct(productId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncStatus = "Product deleted live from Firebase.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminSaveCategory(category: CategoryCatalog, onSaved: () -> Unit = {}) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminSaveCategory(category).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "LIVE SYNCED Category: ${category.displayTitle}"
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminDeleteCategory(categoryId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncStatus = "Category removed live.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminSaveBanner(banner: PromoBanner, onSaved: () -> Unit = {}) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminSaveBanner(banner).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "LIVE SYNCED Banner: ${banner.title}"
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminDeleteBanner(bannerId: String) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminDeleteBanner(bannerId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncStatus = "Banner removed live.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminSaveStoreSettings(settings: StoreSettings) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminSaveStoreSettings(settings).fold(
                onSuccess = {
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncStatus = "LIVE SYNCED Store Settings!") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminRefreshOrders() {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null) }
            repository.adminFetchAllOrders().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isAdminBusy = false, adminOrders = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminUpdateOrderStatus(
        userId: String,
        orderId: String,
        nextStep: OrderStep,
        nextStatus: OrderCategoryStatus
    ) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null) }
            repository.adminUpdateCustomerOrderStatus(userId, orderId, nextStep, nextStatus).fold(
                onSuccess = {
                    _uiState.update { state ->
                        val updated = state.adminOrders.map { o ->
                            if (o.orderId == orderId && o.userId == userId) {
                                o.copy(currentStep = nextStep, status = nextStatus)
                            } else o
                        }
                        state.copy(
                            isAdminBusy = false,
                            adminOrders = updated,
                            adminSyncStatus = "Order #$orderId updated to ${nextStep.label}"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isAdminBusy = false, adminSyncError = friendlyFirestoreError(err)) }
                }
            )
        }
    }

    fun adminSaveMantra(mantra: SpiritualMantra, onSaved: () -> Unit = {}) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminSaveMantra(mantra).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "LIVE SYNCED Mantra: ${mantra.title}",
                            userMessage = "Mantra '${mantra.title}' synced live to Firebase!"
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncError = friendlyFirestoreError(err),
                            syncError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }

    fun adminDeleteMantra(mantraId: String) {
        if (!_uiState.value.isStoreOwner) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminBusy = true, adminSyncError = null, adminSyncStatus = null) }
            repository.adminDeleteMantra(mantraId).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncStatus = "Mantra removed live.",
                            userMessage = "Mantra deleted live from Firebase."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isAdminBusy = false,
                            adminSyncError = friendlyFirestoreError(err),
                            syncError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }

    // ==================== PANDIT JI PARTNER PORTAL ====================

    fun clearPanditPortalFeedback() {
        _uiState.update { it.copy(panditPortalMessage = null, panditPortalError = null) }
    }

    fun dismissPanditRegistrationSuccess() {
        _uiState.update { it.copy(panditRegistrationJustCompleted = false) }
    }

    fun registerOrSubmitPanditApplication(
        application: PanditApplication,
        passwordForNewAccount: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isPanditSubmitting = true, panditPortalError = null, panditPortalMessage = null)
            }
            // If Pandit Ji is not signed in yet, create their separate Firebase Auth account first
            if (repository.currentAuthUser() == null) {
                val pwd = passwordForNewAccount?.trim().orEmpty()
                if (pwd.length < 6) {
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalError = "Please set a password (minimum 6 characters) to create your Pandit Ji login."
                        )
                    }
                    return@launch
                }
                val signUpResult = repository.signUpWithEmail(
                    fullName = application.fullName.ifBlank { application.firstName },
                    mobile = application.mobile,
                    email = application.email,
                    password = pwd
                )
                if (signUpResult.isFailure) {
                    val err = signUpResult.exceptionOrNull() ?: Exception("Sign up failed")
                    val isEmailInUse = err is FirebaseAuthException && err.errorCode == "ERROR_EMAIL_ALREADY_IN_USE"
                    if (isEmailInUse) {
                        val signInFallback = repository.signInWithEmail(application.email, pwd)
                        if (signInFallback.isFailure) {
                            _uiState.update {
                                it.copy(
                                    isPanditSubmitting = false,
                                    panditPortalError = "This email already has an account. Please sign in above with your existing password, or enter the same password to complete Pandit registration."
                                )
                            }
                            return@launch
                        }
                    } else {
                        _uiState.update {
                            it.copy(isPanditSubmitting = false, panditPortalError = friendlyAuthError(err))
                        }
                        return@launch
                    }
                }
            }

            repository.submitPanditApplication(application).fold(
                onSuccess = {
                    val uidNow = repository.currentAuthUser()?.uid.orEmpty()
                    val submittedApp = application.copy(
                        userId = uidNow.ifBlank { application.userId },
                        verificationStatus = PanditVerificationStatus.PENDING,
                        bankVerified = false,
                        isLiveOnline = false,
                        livePanditId = if (uidNow.isNotBlank()) "pandit_$uidNow" else application.livePanditId
                    )
                    val displayName = submittedApp.fullName.ifBlank { "Pandit Ji" }
                    val regNotification = AppNotification(
                        id = "pandit_reg_local_${System.currentTimeMillis()}",
                        title = "Registration Complete! 🎉",
                        message = "Namaste Pt. $displayName! आपका रजिस्ट्रेशन सफलतापूर्वक पूर्ण हुआ। बैकएंड एडमिन वेरिफिकेशन व अप्रूवल के बाद आपकी प्रोफाइल लाइव होगी।",
                        timeAgo = "Just now",
                        category = "Pandit Portal",
                        isRead = false
                    )
                    _incomingNotifications.tryEmit(regNotification)
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditApplication = submittedApp,
                            panditRegistrationJustCompleted = true,
                            latestLiveAlert = regNotification,
                            panditPortalMessage = "✅ Successful Registration Complete! आपका सेपरेट पंडित जी अकाउंट बन गया है और बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है। एडमिन द्वारा वेरीफाई व अप्रूव होने के बाद ही आपकी प्रोफाइल लाइव होगी।",
                            userMessage = "Registration Complete! Sent for Backend Admin verification."
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }

    fun togglePanditLivePresence(
        liveOnline: Boolean,
        currentLocation: String,
        city: String,
        state: String,
        availableFromTime: String,
        availableToTime: String,
        availabilityTimeFrame: String
    ) {
        val currentApp = _uiState.value.panditApplication ?: return
        if (currentApp.verificationStatus != PanditVerificationStatus.APPROVED) {
            _uiState.update {
                it.copy(panditPortalError = "Admin approval is required before switching your profile LIVE.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPanditSubmitting = true, panditPortalError = null, panditPortalMessage = null) }
            repository.updatePanditLivePresence(
                liveOnline = liveOnline,
                livePanditId = currentApp.livePanditId,
                currentLocation = currentLocation,
                city = city,
                state = state,
                availableFromTime = availableFromTime,
                availableToTime = availableToTime,
                availabilityTimeFrame = availabilityTimeFrame
            ).fold(
                onSuccess = {
                    val msg = if (liveOnline) {
                        "Your profile is now LIVE! Devotees in $city can see you LIVE now."
                    } else {
                        "Your profile is now OFFLINE. Toggle back ON whenever you are available."
                    }
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalMessage = msg,
                            userMessage = msg
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }

    fun updatePanditChannelPreferences(
        acceptChats: Boolean,
        acceptCalls: Boolean,
        acceptVideoCalls: Boolean,
        chatRate: Int,
        callRate: Int,
        videoCallRate: Int,
        chatDiscountPercent: Int,
        callDiscountPercent: Int,
        successHint: String = "Availability & discounts synced live!"
    ) {
        val currentApp = _uiState.value.panditApplication ?: return
        if (currentApp.verificationStatus != PanditVerificationStatus.APPROVED) {
            _uiState.update {
                it.copy(panditPortalError = "Backend Admin verification is required before updating live Chat/Call/Video availability.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPanditSubmitting = true, panditPortalError = null, panditPortalMessage = null) }
            repository.updatePanditChannelPreferences(
                livePanditId = currentApp.livePanditId,
                acceptChats = acceptChats,
                acceptCalls = acceptCalls,
                acceptVideoCalls = acceptVideoCalls,
                chatRate = chatRate,
                callRate = callRate,
                videoCallRate = videoCallRate,
                chatDiscountPercent = chatDiscountPercent,
                callDiscountPercent = callDiscountPercent
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalMessage = successHint,
                            userMessage = successHint
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }

    fun respondToIncomingPanditBooking(
        booking: PanditIncomingBooking,
        action: String, // "VERIFY", "CONFIRM", "DECLINE"
        samagriVerified: Boolean,
        panditNote: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPanditSubmitting = true, panditPortalError = null, panditPortalMessage = null) }
            val (verStatus, nextStatus, successLabel) = when (action.uppercase()) {
                "VERIFY" -> Triple("VERIFIED", BookingStatus.UPCOMING, "Booking & Samagri details verified!")
                "CONFIRM" -> Triple("CONFIRMED", BookingStatus.CONFIRMED, "Booking confirmed! Devotee & Admin notified.")
                else -> Triple("DECLINED", BookingStatus.CANCELLED, "Booking declined and devotee notified.")
            }
            repository.respondToIncomingBooking(
                booking = booking,
                verificationStatus = verStatus,
                nextBookingStatus = nextStatus,
                samagriVerified = samagriVerified,
                panditNote = panditNote
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalMessage = successLabel,
                            userMessage = successLabel
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPanditSubmitting = false,
                            panditPortalError = friendlyFirestoreError(err)
                        )
                    }
                }
            )
        }
    }
}
