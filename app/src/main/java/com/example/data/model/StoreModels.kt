package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class CategoryId(val key: String) {
    PHARMACY("pharmacy"),
    FOOD("food"),
    CLOTHES("clothes"),
    MOBILE_ACCESSORIES("mobile_accessories"),
    HOME_APPLIANCES("home_appliances"),
    PERFUMES("perfumes"),
    DETERGENTS("detergents"),
    COSMETICS("cosmetics")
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
    COSMETICS_HAIRCARE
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
    val isVisible: Boolean = true,
    val isCustom: Boolean = false
) {
    val discountPercent: Int?
        get() = oldPrice?.takeIf { it > price }?.let {
            (((it - price) / it) * 100.0).toInt()
        }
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
    data object Loyalty : OverlayScreen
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
