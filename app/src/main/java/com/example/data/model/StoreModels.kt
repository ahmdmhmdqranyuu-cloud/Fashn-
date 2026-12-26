package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class CategoryId(
    val key: String,
    val isServiceCategory: Boolean = false,
    val supportsColorSelection: Boolean = false
) {
    PHARMACY("pharmacy", supportsColorSelection = false),
    FOOD("food", supportsColorSelection = false),
    CLOTHES("clothes", supportsColorSelection = true),
    MOBILE_ACCESSORIES("mobile_accessories", supportsColorSelection = true),
    HOME_APPLIANCES("home_appliances", supportsColorSelection = true),
    PERFUMES("perfumes", supportsColorSelection = true),
    DETERGENTS("detergents", supportsColorSelection = false),
    COSMETICS("cosmetics", supportsColorSelection = true),
    HERBS_SPICES("herbs_spices", supportsColorSelection = false),
    FRUITS_VEG("fruits_veg", supportsColorSelection = false),
    MEAT_POULTRY("meat_poultry", supportsColorSelection = false),
    BAKERY_SWEETS("bakery_sweets", supportsColorSelection = false),
    TOYS_GIFTS("toys_gifts", supportsColorSelection = true),
    STATIONERY("stationery", supportsColorSelection = true),
    BABY_SUPPLIES("baby_supplies", supportsColorSelection = true),
    PLUMBING_ELECTRICAL("plumbing_electrical", supportsColorSelection = false),
    AGRICULTURE("agriculture", supportsColorSelection = false),
    TRANSPORT("transport", isServiceCategory = true, supportsColorSelection = false),
    DELIVERY_SHIPPING("delivery_shipping", isServiceCategory = true, supportsColorSelection = false),
    REAL_ESTATE("real_estate", isServiceCategory = true, supportsColorSelection = false),
    MAINTENANCE("maintenance", isServiceCategory = true, supportsColorSelection = false)
}

enum class ProductArtType {
    PHARMACY_BOTTLE,
    PHARMACY_VITAMINS,
    PHARMACY_CREAM,
    FOOD_BURGER,
    FOOD_PIZZA,
    FOOD_JUICE,
    CLOTHES_TSHIRT,
    CLOTHES_JEANS,
    CLOTHES_SNEAKER,
    MOBILE_EARBUDS,
    MOBILE_CHARGER,
    MOBILE_PHONE_CASE,
    APPLIANCE_FRIDGE,
    APPLIANCE_WASHER,
    APPLIANCE_MICROWAVE,
    PERFUME_AMBER,
    PERFUME_JEWELRY,
    PERFUME_WATCH,
    DETERGENT_LIQUID,
    DETERGENT_POWDER,
    DETERGENT_SPRAY,
    COSMETICS_SKINCARE,
    COSMETICS_MAKEUP,
    COSMETICS_HAIRCARE,
    HERBS_SPICES_JAR,
    HERBS_TEA,
    HERBS_OIL,
    HERBS_BEANS,
    TRANSPORT_TAXI,
    TRANSPORT_MICROBUS,
    TRANSPORT_DELIVERY,
    FRUITS_VEG_ART,
    MEAT_POULTRY_ART,
    BAKERY_SWEETS_ART,
    TOYS_GIFTS_ART,
    STATIONERY_ART,
    BABY_SUPPLIES_ART,
    PLUMBING_ELECTRICAL_ART,
    AGRICULTURE_ART,
    DELIVERY_SHIPPING_ART,
    REAL_ESTATE_ART,
    MAINTENANCE_ART
}

data class StoreCategory(
    val id: CategoryId,
    val title: String,
    val subtitle: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentCircleColor: Color,
    val accentTextColor: Color
)

data class StoreSubcategory(
    val id: String,
    val categoryId: CategoryId,
    val title: String,
    val sortOrder: Int = 0,
    val isCustom: Boolean = false
)

data class Product(
    val id: String,
    val categoryId: CategoryId,
    val title: String,
    val subtitle: String,
    val description: String,
    val merchant: String,
    val price: Double,
    val oldPrice: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val artType: ProductArtType,
    val variants: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val stockQty: Int = 25,
    val isFeaturedOffer: Boolean = false,
    val isBestSeller: Boolean = false,
    val managedInCloud: Boolean = false,
    val imagePath: String? = null,
    val imageUrl: String? = null,
    val telegramFileId: String? = null,
    val whatsappNumber: String? = null,
    val isVisible: Boolean = true,
    val isCustom: Boolean = false,
    val subcategoryId: String? = null,
    val requiresPrescription: Boolean = false
) {
    val effectiveImageSource: String?
        get() = imageUrl?.takeIf { it.startsWith("https://") } ?: imagePath?.takeIf { it.isNotBlank() }

    val discountPercent: Int?
        get() = oldPrice?.takeIf { it > price }?.let {
            (((it - price) / it) * 100.0).toInt()
        }
}

enum class BannerColorPreset(
    val key: String,
    val label: String,
    val start: Color,
    val end: Color
) {
    ORANGE("orange", "برتقالي متجر الفشن", Color(0xFFFF5900), Color(0xFFFF9A1F)),
    CRIMSON("crimson", "أحمر العروض", Color(0xFFD81B60), Color(0xFFFF6B95)),
    EMERALD("emerald", "أخضر طبيعي", Color(0xFF15803D), Color(0xFF34D399)),
    AMBER("amber", "ذهبي العطارة", Color(0xFFB45309), Color(0xFFF59E0B)),
    INDIGO("indigo", "بنفسجي عصري", Color(0xFF4338CA), Color(0xFF818CF8)),
    TEAL("teal", "فيروزي نظافة", Color(0xFF0F766E), Color(0xFF2DD4BF)),
    BLUE("blue", "أزرق أجهزة", Color(0xFF0369A1), Color(0xFF38BDF8)),
    PURPLE("purple", "أرجواني تجميل", Color(0xFF7E22CE), Color(0xFFC084FC));

    companion object {
        fun fromKey(key: String): BannerColorPreset =
            entries.firstOrNull { it.key == key } ?: ORANGE
    }
}

data class DiscountBannerItem(
    val id: String,
    val categoryId: CategoryId,
    val title: String,
    val description: String,
    val configuredDiscountPercent: Int,
    val imagePath: String? = null,
    val colorPreset: String = BannerColorPreset.ORANGE.key,
    val startDateMillis: Long,
    val endDateMillis: Long,
    val isEnabled: Boolean = true,
    val showInMainBanner: Boolean = true,
    val sortOrder: Int = 0
)

data class ActiveDiscountBanner(
    val item: DiscountBannerItem,
    val category: StoreCategory,
    val effectiveDiscountPercent: Int,
    val maxActualCategoryDiscount: Int,
    val discountedProductsCount: Int
)

data class TransportService(
    val id: String,
    val subcategoryId: String,
    val providerName: String,
    val vehicleType: String,
    val route: String,
    val phone: String,
    val tripPrice: Double,
    val scheduleNote: String = "",
    val isAvailable: Boolean = true
)

/**
 * Computes active main-banner discount cards strictly grounded in REAL product discounts.
 * - Expired, disabled, or hidden cards are excluded automatically.
 * - Cards whose category has zero actual discounted products are excluded (no fake discounts!).
 * - Displayed discount % is capped at the real maximum product discount in that category.
 */
fun computeActiveDiscountBanners(
    banners: List<DiscountBannerItem>,
    categories: List<StoreCategory>,
    visibleProducts: List<Product>,
    nowMillis: Long = System.currentTimeMillis()
): List<ActiveDiscountBanner> {
    val categoryMap = categories.associateBy { it.id }
    val productsByCat = visibleProducts.groupBy { it.categoryId }

    return banners
        .asSequence()
        .filter { it.isEnabled && it.showInMainBanner }
        .filter { nowMillis in it.startDateMillis..it.endDateMillis }
        .sortedBy { it.sortOrder }
        .mapNotNull { banner ->
            val category = categoryMap[banner.categoryId] ?: return@mapNotNull null
            val catProducts = productsByCat[banner.categoryId].orEmpty()
            val realDiscounts = catProducts.mapNotNull { it.discountPercent }.filter { it > 0 }
            val maxReal = realDiscounts.maxOrNull() ?: return@mapNotNull null
            val effectivePercent = if (banner.configuredDiscountPercent > 0) {
                minOf(banner.configuredDiscountPercent, maxReal)
            } else {
                maxReal
            }
            if (effectivePercent <= 0) return@mapNotNull null
            ActiveDiscountBanner(
                item = banner,
                category = category,
                effectiveDiscountPercent = effectivePercent,
                maxActualCategoryDiscount = maxReal,
                discountedProductsCount = realDiscounts.size
            )
        }
        .toList()
}

data class PromoBanner(
    val id: String,
    val headlineTop: String,
    val highlightValue: String,
    val headlineBottom: String,
    val ctaText: String,
    val targetCategory: CategoryId?,
    val gradientStart: Color,
    val gradientEnd: Color,
    val useHeroPhoto: Boolean
)

data class StoreNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean
)

enum class AppTab {
    HOME,
    CATEGORIES,
    CART,
    FAVORITES,
    ACCOUNT
}

enum class SortOption(val label: String) {
    DEFAULT("الأكثر صلة"),
    PRICE_LOW("الأقل سعراً"),
    PRICE_HIGH("الأعلى سعراً"),
    DISCOUNT("أعلى خصم"),
    RATING("الأعلى تقييماً")
}

sealed interface OverlayScreen {
    data class ProductDetail(val productId: String) : OverlayScreen
    data object OffersList : OverlayScreen
    data object Notifications : OverlayScreen
    data object Checkout : OverlayScreen
    data object ProductManagement : OverlayScreen
    data object OrderTracking : OverlayScreen
    data class DirectWhatsAppOrder(
        val productId: String,
        val variant: String = "",
        val color: String = "",
        val qty: Int = 1
    ) : OverlayScreen
    data object AiAssistant : OverlayScreen
    data object PrivacyPolicy : OverlayScreen
    data object TermsOfUse : OverlayScreen
}

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}
