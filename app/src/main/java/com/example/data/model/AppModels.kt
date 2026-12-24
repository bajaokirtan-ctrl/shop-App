package com.example.data.model

import androidx.annotation.DrawableRes

enum class MainCategoryType(val id: String, val title: String, val shortDesc: String) {
    PUJA_SAMAGRI(
        "puja_samagri",
        "Puja Samagri",
        "Thalis, Diyas, Kalash, Havan & Daily Essentials"
    ),
    SPIRITUAL_PRODUCTS(
        "spiritual_products",
        "Spiritual Products",
        "Rudraksha, Bracelets, Yantras, Idols & Vastu"
    ),
    SPIRITUAL_GIFTS(
        "spiritual_gifts",
        "Spiritual Gifts",
        "Festive Hampers, Puja Boxes & Housewarming Gifts"
    ),
    PANDIT_BOOKING(
        "pandit_booking",
        "Pandit Ji Booking",
        "Verified Vedic Pandits across India for every ritual"
    ),
    PUJA_KATHA(
        "puja_katha",
        "Puja & Katha",
        "Bhagwat Katha, Sundarkand, Rudrabhishek & Havans"
    ),
    EXPERT_CONSULTANCY(
        "expert_consultancy",
        "Expert Consultancy",
        "Vedic Astrology, Numerology, Vastu & Tarot"
    ),
    PARTY_DECORATION(
        "party_decoration",
        "Birthday & Party Decor",
        "Balloons, Foil Banners, Arch Kits & Poppers"
    ),
    PARTY_DISPOSABLES(
        "party_disposables",
        "Party Disposables",
        "Disposable Glasses, Plates, Spoons & Bowls"
    )
}

data class CategoryCatalog(
    val type: MainCategoryType,
    @DrawableRes val imageRes: Int,
    val subcategories: List<String>,
    val id: String = type.name,
    val displayTitle: String = type.title,
    val displayDesc: String = type.shortDesc,
    val imageUrl: String = "",
    val active: Boolean = true,
    val sortOrder: Int = 0
)

data class PromoBanner(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val targetCategory: MainCategoryType,
    @DrawableRes val imageRes: Int,
    val imageUrl: String = "",
    val active: Boolean = true,
    val sortOrder: Int = 0
)

data class ProductReview(
    val id: String,
    val reviewerName: String,
    val city: String,
    val rating: Float,
    val date: String,
    val comment: String
)

data class Product(
    val id: String,
    val name: String,
    val category: MainCategoryType,
    val subcategory: String,
    val brand: String,
    val price: Int,
    val mrp: Int,
    val rating: Float,
    val reviewCount: Int,
    val shortDescription: String,
    val fullDescription: String,
    val specifications: Map<String, String>,
    val materialAndDimensions: String,
    val benefits: List<String>,
    val packageContents: List<String>,
    @DrawableRes val images: List<Int>,
    val imageUrls: List<String> = emptyList(),
    val inStock: Boolean = true,
    val openingStock: Int = 50,
    val closingStock: Int = 50,
    val lowStockThreshold: Int = 5,
    val isBestseller: Boolean = false,
    val isNewArrival: Boolean = false,
    val reviews: List<ProductReview> = emptyList(),
    val categoryId: String = category.name,
    val active: Boolean = true
) {
    val discountPercent: Int
        get() = if (mrp > price) (((mrp - price) * 100) / mrp) else 0
    val primaryImageUrl: String?
        get() = imageUrls.firstOrNull { it.isNotBlank() }
    val primaryFallbackRes: Int
        get() = images.firstOrNull() ?: com.example.R.drawable.img_puja_samagri
}

data class CartItem(
    val product: Product,
    val quantity: Int = 1
)

enum class AddressType(val label: String) {
    HOME("Home"),
    OFFICE("Office"),
    OTHER("Other")
}

data class Address(
    val id: String,
    val fullName: String,
    val mobile: String,
    val alternateMobile: String = "",
    val email: String,
    val houseFlat: String,
    val streetArea: String,
    val landmark: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val type: AddressType = AddressType.HOME,
    val isDefault: Boolean = false
) {
    fun formattedSingleLine(): String =
        "$houseFlat, $streetArea${if (landmark.isNotBlank()) ", Near $landmark" else ""}, $city, $state - $pinCode"
}

enum class OrderStep(val index: Int, val label: String, val subtitle: String) {
    PLACED(0, "Order Placed", "We have received your order request"),
    CONFIRMED(1, "Order Confirmed", "Your items are verified and confirmed"),
    PACKED(2, "Packed", "Carefully packed in sacred protective packaging"),
    SHIPPED(3, "Shipped", "Handed over to delivery partner"),
    OUT_FOR_DELIVERY(4, "Out for Delivery", "Arriving shortly at your address"),
    DELIVERED(5, "Delivered", "Delivered safely to your doorstep")
}

enum class OrderCategoryStatus(val label: String) {
    ACTIVE("Active"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

data class Order(
    val id: String,
    val orderDate: String,
    val expectedDeliveryDate: String,
    val items: List<CartItem>,
    val address: Address,
    val subtotal: Int,
    val discount: Int,
    val deliveryCharge: Int,
    val totalAmount: Int,
    val paymentMethod: String = "Cash on Delivery (COD)",
    val currentStep: OrderStep = OrderStep.PLACED,
    val status: OrderCategoryStatus = OrderCategoryStatus.ACTIVE
)

data class PanditProfile(
    val id: String,
    val name: String,
    val experienceYears: Int,
    val city: String,
    val state: String,
    val languages: List<String>,
    val specializations: List<String>,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val availabilityText: String,
    val biography: String,
    val qualifications: List<String>,
    val serviceLocations: List<String>,
    val availableDates: List<String>,
    @DrawableRes val imageRes: Int,
    val imageUrl: String = "",
    val active: Boolean = true,
    val availabilityStatus: String = "ACTIVE",
    val unavailableMessage: String = "",
    val panditUserId: String = "",
    val isLiveOnline: Boolean = true,
    val currentLocation: String = "",
    val availableTimeFrame: String = "",
    val gender: String = "",
    val acceptChats: Boolean = true,
    val acceptCalls: Boolean = false,
    val acceptVideoCalls: Boolean = false,
    val chatRate: Int = 25,
    val callRate: Int = 0,
    val videoCallRate: Int = 15,
    val chatDiscountPercent: Int = 0,
    val callDiscountPercent: Int = 0,
    val reviews: List<ProductReview>
)

enum class PujaLocationPreference(val label: String) {
    HOME("Puja at Home"),
    TEMPLE("Puja at Temple"),
    OTHER("Other Location")
}

enum class SamagriOption(val label: String, val extraCharge: Int) {
    PANDIT_ONLY("Pandit Only", 0),
    PANDIT_PLUS_SAMAGRI("Pandit + Puja Samagri", 1499),
    COMPLETE_ARRANGEMENT("Complete Puja Arrangement", 3499)
}

enum class BookingStatus(val label: String) {
    UPCOMING("Upcoming"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class PanditBooking(
    val id: String,
    val panditId: String,
    val panditName: String,
    @DrawableRes val panditImageRes: Int,
    val customerName: String,
    val mobile: String,
    val email: String,
    val pujaType: String,
    val preferredDate: String,
    val preferredTime: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val address: String,
    val participants: String,
    val languagePreference: String,
    val specialRequirements: String,
    val locationPreference: PujaLocationPreference,
    val samagriOption: SamagriOption,
    val panditCharges: Int,
    val samagriCharges: Int,
    val serviceCharges: Int,
    val totalAmount: Int,
    val bookingDate: String,
    val status: BookingStatus = BookingStatus.UPCOMING,
    val panditUserId: String = "",
    val samagriDetails: String = "",
    val panditVerificationStatus: String = "PENDING",
    val panditNote: String = ""
)

data class PujaKathaService(
    val id: String,
    val name: String,
    val categoryTag: String,
    val shortDescription: String,
    val fullDescription: String,
    val importance: String,
    val duration: String,
    val samagriRequirements: List<String>,
    val startingPrice: Int,
    val rating: Float,
    val reviewCount: Int,
    @DrawableRes val imageRes: Int,
    val imageUrl: String = "",
    val active: Boolean = true,
    val availabilityStatus: String = "ACTIVE",
    val unavailableMessage: String = ""
)

data class PujaBooking(
    val id: String,
    val serviceId: String,
    val serviceName: String,
    @DrawableRes val serviceImageRes: Int,
    val customerName: String,
    val mobile: String,
    val email: String,
    val preferredDate: String,
    val preferredTime: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val address: String,
    val participants: String,
    val specialInstructions: String,
    val samagriOption: SamagriOption,
    val totalEstimatedAmount: Int,
    val bookingDate: String,
    val status: BookingStatus = BookingStatus.UPCOMING
)

enum class ConsultationMode(val label: String) {
    PHONE("Phone Consultation"),
    VIDEO("Video Consultation"),
    ONLINE("Online Consultation")
}

data class ConsultancyService(
    val id: String,
    val name: String,
    val expertName: String,
    val shortDescription: String,
    val fullDescription: String,
    val benefits: List<String>,
    val processSteps: List<String>,
    val modes: List<ConsultationMode>,
    val duration: String,
    val fee: Int,
    val rating: Float,
    val reviewCount: Int,
    val requiresBirthDetails: Boolean,
    @DrawableRes val imageRes: Int,
    val imageUrl: String = "",
    val active: Boolean = true,
    val availabilityStatus: String = "ACTIVE",
    val unavailableMessage: String = "",
    val reviews: List<ProductReview>
)

data class ConsultancyBooking(
    val id: String,
    val serviceId: String,
    val serviceName: String,
    val expertName: String,
    @DrawableRes val serviceImageRes: Int,
    val fullName: String,
    val mobile: String,
    val email: String,
    val dateOfBirth: String,
    val birthTime: String,
    val birthPlace: String,
    val consultationMode: ConsultationMode,
    val preferredDate: String,
    val preferredTime: String,
    val additionalInfo: String,
    val fee: Int,
    val bookingDate: String,
    val status: BookingStatus = BookingStatus.UPCOMING
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val category: String,
    val isRead: Boolean = false
)

data class UserProfile(
    val fullName: String = "",
    val mobile: String = "",
    val email: String = "",
    val avatarIndex: Int = 0,
    val isSignedIn: Boolean = false
)

data class BookingConfirmation(
    val bookingId: String,
    val typeLabel: String,
    val title: String,
    val subtitle: String,
    val dateAndTime: String,
    val locationOrMode: String,
    val amount: Int,
    val targetHistoryTab: Int
)

data class StoreSettings(
    val storeName: String = "The Spiritual Shop",
    val tagline: String = "पूजन सामग्री, Spiritual Gifts & Expert Consultancy",
    val announcementBar: String = "",
    val freeDeliveryThreshold: Int = 999,
    val deliveryCharge: Int = 79,
    val codEnabled: Boolean = true,
    val supportPhone: String = "+91 98765 43210",
    val supportEmail: String = "support@thespiritualshop.app",
    val catalogSeeded: Boolean = false
)

data class AdminOrderSummary(
    val orderId: String,
    val userId: String,
    val customerName: String,
    val customerMobile: String,
    val addressSummary: String,
    val orderDate: String,
    val itemCount: Int,
    val itemsPreview: String,
    val totalAmount: Int,
    val paymentMethod: String,
    val currentStep: OrderStep,
    val status: OrderCategoryStatus
)

data class FeatureToggles(
    val productShoppingEnabled: Boolean = true,
    val pujaSamagriEnabled: Boolean = true,
    val spiritualProductsEnabled: Boolean = true,
    val spiritualGiftsEnabled: Boolean = true,
    val partyDecorationEnabled: Boolean = true,
    val partyDisposablesEnabled: Boolean = true,
    val panditBookingEnabled: Boolean = true,
    val pujaBookingEnabled: Boolean = true,
    val kathaBookingEnabled: Boolean = true,
    val consultancyEnabled: Boolean = true,
    val wishlistEnabled: Boolean = true,
    val cartEnabled: Boolean = true,
    val codCheckoutEnabled: Boolean = true,
    val couponsEnabled: Boolean = true,
    val reviewsEnabled: Boolean = true,
    val searchEnabled: Boolean = true,
    val orderTrackingEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val festivalOffersEnabled: Boolean = true,
    val unavailableMessage: String = "This feature is temporarily unavailable. Please check back soon."
)

data class Coupon(
    val id: String,
    val code: String,
    val discountType: String = "PERCENTAGE", // PERCENTAGE or FIXED
    val discountValue: Int = 10,
    val minOrderValue: Int = 0,
    val maxDiscount: Int = 500,
    val active: Boolean = true,
    val expiryDate: String = "",
    val description: String = ""
) {
    val isActive: Boolean get() = active
}

data class SpiritualMantra(
    val id: String,
    val title: String,
    val deity: String,
    val category: String = "Daily Chants",
    val sanskritText: String,
    val transliteration: String = "",
    val meaning: String = "",
    val benefits: String = "",
    val bestTime: String = "Morning & Evening",
    val recommendedCount: Int = 108,
    val loopEnabled: Boolean = false,
    val loopCount: Int = 1,
    val showText: Boolean = true,
    @DrawableRes val imageRes: Int = 0,
    val imageUrl: String = "",
    val audioUrl: String = "",
    val audioDuration: String = "",
    val sortOrder: Int = 0,
    val featured: Boolean = false,
    val active: Boolean = true
)

enum class PanditVerificationStatus(val label: String) {
    PENDING("Under Admin Review"),
    APPROVED("Approved & Live"),
    REJECTED("Action Required")
}

data class PanditApplication(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val dateOfBirth: String = "",
    val dobDay: String = "01",
    val dobMonth: String = "01",
    val dobYear: String = "1990",
    val gender: String = "Male",
    val mobile: String = "",
    val whatsappNumber: String = "",
    val email: String = "",
    val qualification: String = "",
    val experienceYears: Int = 5,
    val skills: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val currentLocation: String = "",
    val city: String = "",
    val state: String = "",
    val address: String = "",
    val availableFromTime: String = "06:00 AM",
    val availableToTime: String = "09:00 PM",
    val availabilityTimeFrame: String = "06:00 AM to 09:00 PM • All Days",
    val bio: String = "",
    val profileImageUrl: String = "",
    val startingPrice: Int = 2100,
    // Strictly Private Payout / Bank Verification details (never exposed publicly)
    val bankAccountHolderName: String = "",
    val bankName: String = "",
    val bankAccountNumber: String = "",
    val bankIfscCode: String = "",
    val upiId: String = "",
    val bankVerified: Boolean = false,
    val nameMatched: Boolean = false,
    val accountVerified: Boolean = false,
    val ifscVerified: Boolean = false,
    val upiVerified: Boolean = false,
    val verificationStatus: PanditVerificationStatus = PanditVerificationStatus.PENDING,
    val isLiveOnline: Boolean = false,
    val livePanditId: String = "",
    val adminNotes: String = "",
    val acceptChats: Boolean = true,
    val acceptCalls: Boolean = false,
    val acceptVideoCalls: Boolean = false,
    val chatRate: Int = 25,
    val callRate: Int = 0,
    val videoCallRate: Int = 15,
    val chatDiscountPercent: Int = 0,
    val callDiscountPercent: Int = 0
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim()).filter { it.isNotBlank() }.joinToString(" ")
}

data class PanditIncomingBooking(
    val bookingId: String,
    val customerId: String,
    val panditId: String,
    val panditUserId: String,
    val panditName: String,
    val customerName: String,
    val mobile: String,
    val email: String,
    val pujaType: String,
    val preferredDate: String,
    val preferredTime: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val address: String,
    val participants: String,
    val languagePreference: String,
    val specialRequirements: String,
    val locationPreference: PujaLocationPreference = PujaLocationPreference.HOME,
    val samagriOption: SamagriOption = SamagriOption.PANDIT_PLUS_SAMAGRI,
    val samagriDetails: String = "",
    val samagriVerified: Boolean = false,
    val panditCharges: Int = 0,
    val samagriCharges: Int = 0,
    val serviceCharges: Int = 0,
    val totalAmount: Int = 0,
    val bookingDate: String = "",
    val status: BookingStatus = BookingStatus.UPCOMING,
    val panditVerificationStatus: String = "PENDING",
    val panditNote: String = ""
)




