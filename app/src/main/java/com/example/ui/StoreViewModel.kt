package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.cloud.CloudCartItem
import com.example.data.cloud.CloudFavorite
import com.example.data.cloud.CloudOrder
import com.example.data.cloud.CloudProduct
import com.example.data.cloud.FirestoreRepository
import com.example.data.model.AppTab
import com.example.data.model.CategoryId
import com.example.data.model.OverlayScreen
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.SortOption
import com.example.data.model.StoreNotification
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartEntry(
    val cloudItem: CloudCartItem,
    val product: Product
) {
    val key: String get() = cloudItem.key
    val quantity: Int get() = cloudItem.quantity.toInt()
    val lineTotal: Double get() = product.price * quantity
}

data class StoreUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val overlayStack: List<OverlayScreen> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: CategoryId? = null,
    val selectedSizes: Set<String> = emptySet(),
    val selectedColors: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 25000f,
    val sortOption: SortOption = SortOption.DEFAULT,
    val offersOnlyFilter: Boolean = false,
    val showFilterSheet: Boolean = false,
    val darkThemeEnabled: Boolean = false,
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val promoError: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "الفشن - شارع الجيش، بجوار ميدان المحطة",
    val deliveryNotes: String = "",
    val paymentMethod: String = "الدفع عند الاستلام",
    val allProducts: List<Product> = CatalogData.products,
    val managedProducts: List<Product> = emptyList(),
    val cartEntries: List<CartEntry> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val orders: List<CloudOrder> = emptyList(),
    val notifications: List<StoreNotification> = CatalogData.initialNotifications,
    val cloudError: String? = null,
    val isSubmitting: Boolean = false
) {
    val currentOverlay: OverlayScreen? get() = overlayStack.lastOrNull()
    val cartItemCount: Int get() = cartEntries.sumOf { it.quantity }
    val cartSubtotal: Double get() = cartEntries.sumOf { it.lineTotal }
    val discountAmount: Double get() = if (promoApplied) cartSubtotal * 0.10 else 0.0
    val deliveryFee: Double
        get() = when {
            cartEntries.isEmpty() -> 0.0
            cartSubtotal >= 500.0 -> 0.0
            else -> 25.0
        }
    val cartTotal: Double get() = (cartSubtotal - discountAmount + deliveryFee).coerceAtLeast(0.0)
    val hasUnreadNotifications: Boolean get() = notifications.any { it.isUnread }

    val activeFilterCount: Int
        get() = (if (selectedCategory != null) 1 else 0) +
            (if (offersOnlyFilter) 1 else 0) +
            selectedSizes.size +
            selectedColors.size +
            (if (minPrice > 0f || maxPrice < 25000f) 1 else 0) +
            (if (sortOption != SortOption.DEFAULT) 1 else 0)

    val filteredProducts: List<Product>
        get() = filterProducts(
            source = allProducts,
            query = searchQuery,
            category = selectedCategory,
            sizes = selectedSizes,
            colors = selectedColors,
            minPrice = minPrice,
            maxPrice = maxPrice,
            offersOnly = offersOnlyFilter,
            sort = sortOption
        )

    val favoriteProducts: List<Product>
        get() = allProducts.filter { it.id in favoriteIds }

    fun productById(id: String): Product? =
        allProducts.firstOrNull { it.id == id }
}

private fun filterProducts(
    source: List<Product>,
    query: String,
    category: CategoryId?,
    sizes: Set<String>,
    colors: Set<String>,
    minPrice: Float,
    maxPrice: Float,
    offersOnly: Boolean,
    sort: SortOption
): List<Product> {
    val q = query.trim()
    val base = source.filter { product ->
        val matchesCategory = category == null || product.categoryId == category
        val matchesOffers = !offersOnly || product.discountPercent != null
        val matchesPrice = product.price >= minPrice && product.price <= maxPrice
        val matchesSize = sizes.isEmpty() || product.variants.any { it in sizes }
        val matchesColor = colors.isEmpty() || product.colors.any { it in colors }
        val matchesQuery = q.isEmpty() ||
            product.title.contains(q, ignoreCase = true) ||
            product.subtitle.contains(q, ignoreCase = true) ||
            product.merchant.contains(q, ignoreCase = true) ||
            product.colors.any { it.contains(q, ignoreCase = true) } ||
            product.variants.any { it.contains(q, ignoreCase = true) } ||
            CatalogData.categoryById(product.categoryId).title.contains(q, ignoreCase = true)
        matchesCategory && matchesOffers && matchesPrice && matchesSize && matchesColor && matchesQuery
    }
    return when (sort) {
        SortOption.DEFAULT -> base
        SortOption.PRICE_LOW -> base.sortedBy { it.price }
        SortOption.PRICE_HIGH -> base.sortedByDescending { it.price }
        SortOption.DISCOUNT -> base.sortedByDescending { it.discountPercent ?: 0 }
        SortOption.RATING -> base.sortedByDescending { it.rating }
    }
}

private data class LocalUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val overlayStack: List<OverlayScreen> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: CategoryId? = null,
    val selectedSizes: Set<String> = emptySet(),
    val selectedColors: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 25000f,
    val sortOption: SortOption = SortOption.DEFAULT,
    val offersOnlyFilter: Boolean = false,
    val showFilterSheet: Boolean = false,
    val darkThemeEnabled: Boolean = false,
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val promoError: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "الفشن - شارع الجيش، بجوار ميدان المحطة",
    val deliveryNotes: String = "",
    val paymentMethod: String = "الدفع عند الاستلام",
    val notifications: List<StoreNotification> = CatalogData.initialNotifications,
    val cloudError: String? = null,
    val isSubmitting: Boolean = false
)

class StoreViewModel(
    private val firestoreRepository: FirestoreRepository,
    private val currentUserId: String,
    initialDisplayName: String = ""
) : ViewModel() {

    private val localState = MutableStateFlow(
        LocalUiState(customerName = initialDisplayName)
    )

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastMessage = _toastMessage.asSharedFlow()

    private fun handleStreamError(error: Throwable, fallbackMessage: String) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        localState.value = localState.value.copy(
            cloudError = fsErr?.localizedMessage ?: error.localizedMessage ?: fallbackMessage
        )
    }

    private val cloudProductsFlow = firestoreRepository.observeProducts(currentUserId)
        .catch { err ->
            handleStreamError(err, "تعذر تحميل المنتجات السحابية")
            emit(emptyList())
        }

    private val cloudCartFlow = firestoreRepository.observeCart(currentUserId)
        .catch { err ->
            handleStreamError(err, "تعذر تحميل سلة التسوق")
            emit(emptyList())
        }

    private val cloudFavoritesFlow = firestoreRepository.observeFavorites(currentUserId)
        .catch { err ->
            handleStreamError(err, "تعذر تحميل المفضلة")
            emit(emptyList())
        }

    private val cloudOrdersFlow = firestoreRepository.observeOrders(currentUserId)
        .catch { err ->
            handleStreamError(err, "تعذر تحميل سجل الطلبات")
            emit(emptyList())
        }

    val uiState: StateFlow<StoreUiState> = combine(
        localState,
        cloudProductsFlow,
        cloudCartFlow,
        cloudFavoritesFlow,
        cloudOrdersFlow
    ) { local, cloudProds, cloudCart, cloudFavs, cloudOrders ->
        val managed = cloudProds.map(CloudProduct::toDomain)
        val merged = managed + CatalogData.products
        val prodMap = merged.associateBy { it.id }

        val cartEntries = cloudCart.mapNotNull { item ->
            prodMap[item.productId]?.let { prod -> CartEntry(item, prod) }
        }

        StoreUiState(
            selectedTab = local.selectedTab,
            overlayStack = local.overlayStack,
            searchQuery = local.searchQuery,
            selectedCategory = local.selectedCategory,
            selectedSizes = local.selectedSizes,
            selectedColors = local.selectedColors,
            minPrice = local.minPrice,
            maxPrice = local.maxPrice,
            sortOption = local.sortOption,
            offersOnlyFilter = local.offersOnlyFilter,
            showFilterSheet = local.showFilterSheet,
            darkThemeEnabled = local.darkThemeEnabled,
            promoCode = local.promoCode,
            promoApplied = local.promoApplied,
            promoError = local.promoError,
            customerName = local.customerName,
            customerPhone = local.customerPhone,
            deliveryAddress = local.deliveryAddress,
            deliveryNotes = local.deliveryNotes,
            paymentMethod = local.paymentMethod,
            allProducts = merged,
            managedProducts = managed,
            cartEntries = cartEntries,
            favoriteIds = cloudFavs.map(CloudFavorite::productId).toSet(),
            orders = cloudOrders,
            notifications = local.notifications,
            cloudError = local.cloudError,
            isSubmitting = local.isSubmitting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StoreUiState(customerName = initialDisplayName)
    )

    fun selectTab(tab: AppTab) {
        localState.value = localState.value.copy(selectedTab = tab, overlayStack = emptyList())
    }

    fun openCategory(categoryId: CategoryId?) {
        localState.value = localState.value.copy(
            selectedTab = AppTab.CATEGORIES,
            selectedCategory = categoryId,
            offersOnlyFilter = false,
            overlayStack = emptyList()
        )
    }

    fun selectCategoryFilter(categoryId: CategoryId?) {
        localState.value = localState.value.copy(selectedCategory = categoryId)
    }

    fun openProductDetail(productId: String) {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.ProductDetail(productId)
        )
    }

    fun openOffersList() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.OffersList
        )
    }

    fun openNotifications() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.Notifications
        )
    }

    fun openCheckout() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.Checkout
        )
    }

    fun openProductManagement() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.ProductManagement
        )
    }

    fun popOverlay() {
        val stack = localState.value.overlayStack
        if (stack.isNotEmpty()) {
            localState.value = localState.value.copy(overlayStack = stack.dropLast(1))
        }
    }

    fun markAllNotificationsRead() {
        localState.value = localState.value.copy(
            notifications = localState.value.notifications.map { it.copy(isUnread = false) }
        )
        _toastMessage.tryEmit("تم تحديد جميع الإشعارات كمقروءة")
    }

    fun updateSearchQuery(query: String) {
        localState.value = localState.value.copy(searchQuery = query)
    }

    fun toggleSizeFilter(size: String) {
        val cur = localState.value.selectedSizes
        localState.value = localState.value.copy(
            selectedSizes = if (size in cur) cur - size else cur + size
        )
    }

    fun toggleColorFilter(color: String) {
        val cur = localState.value.selectedColors
        localState.value = localState.value.copy(
            selectedColors = if (color in cur) cur - color else cur + color
        )
    }

    fun updatePriceRange(min: Float, max: Float) {
        localState.value = localState.value.copy(minPrice = min, maxPrice = max)
    }

    fun setSortOption(option: SortOption) {
        localState.value = localState.value.copy(sortOption = option)
    }

    fun setOffersOnlyFilter(enabled: Boolean) {
        localState.value = localState.value.copy(offersOnlyFilter = enabled)
    }

    fun resetAllFilters() {
        localState.value = localState.value.copy(
            selectedCategory = null,
            selectedSizes = emptySet(),
            selectedColors = emptySet(),
            minPrice = 0f,
            maxPrice = 25000f,
            sortOption = SortOption.DEFAULT,
            offersOnlyFilter = false
        )
    }

    fun toggleFilterSheet(show: Boolean) {
        localState.value = localState.value.copy(showFilterSheet = show)
    }

    fun toggleDarkTheme(enabled: Boolean) {
        localState.value = localState.value.copy(darkThemeEnabled = enabled)
    }

    fun addToCart(product: Product, variant: String? = null, color: String? = null, qty: Int = 1) {
        val chosenVariant = variant ?: product.variants.firstOrNull() ?: "قياسي"
        val chosenColor = color ?: product.colors.firstOrNull() ?: ""
        viewModelScope.launch {
            val result = firestoreRepository.addToCart(product.id, chosenVariant, chosenColor, qty)
            result.onSuccess {
                _toastMessage.tryEmit("تمت إضافة \"${product.title}\" إلى السلة")
            }.onFailure { err ->
                _toastMessage.tryEmit("فشلت الإضافة: ${err.localizedMessage ?: "خطأ غير متوقع"}")
            }
        }
    }

    fun updateCartQuantity(key: String, newQty: Int) {
        viewModelScope.launch {
            firestoreRepository.updateCartQuantity(key, newQty).onFailure { err ->
                _toastMessage.tryEmit("تعذر تحديث الكمية: ${err.localizedMessage}")
            }
        }
    }

    fun removeFromCart(key: String) {
        viewModelScope.launch {
            firestoreRepository.updateCartQuantity(key, 0).onSuccess {
                _toastMessage.tryEmit("تم حذف المنتج من السلة")
            }.onFailure { err ->
                _toastMessage.tryEmit("تعذر الحذف: ${err.localizedMessage}")
            }
        }
    }

    fun toggleFavorite(productId: String) {
        val wasFav = productId in uiState.value.favoriteIds
        viewModelScope.launch {
            firestoreRepository.toggleFavorite(productId, wasFav).onSuccess {
                _toastMessage.tryEmit(if (wasFav) "تمت الإزالة من المفضلة" else "تم الحفظ في المفضلة")
            }.onFailure { err ->
                _toastMessage.tryEmit("تعذر تحديث المفضلة: ${err.localizedMessage}")
            }
        }
    }

    fun updatePromoCode(code: String) {
        localState.value = localState.value.copy(promoCode = code, promoError = null)
    }

    fun applyPromoCode() {
        val cleaned = localState.value.promoCode.trim().uppercase()
        if (cleaned == "FASHN10" || cleaned == "ALFASHN") {
            localState.value = localState.value.copy(promoApplied = true, promoError = null)
            _toastMessage.tryEmit("تم تطبيق خصم 10% بنجاح!")
        } else {
            localState.value = localState.value.copy(
                promoApplied = false,
                promoError = "كود غير صحيح — جرّب FASHN10"
            )
        }
    }

    fun clearPromoCode() {
        localState.value = localState.value.copy(promoCode = "", promoApplied = false, promoError = null)
    }

    fun updateCustomerName(value: String) {
        localState.value = localState.value.copy(customerName = value)
    }

    fun updateCustomerPhone(value: String) {
        localState.value = localState.value.copy(customerPhone = value)
    }

    fun updateDeliveryAddress(value: String) {
        localState.value = localState.value.copy(deliveryAddress = value)
    }

    fun updateDeliveryNotes(value: String) {
        localState.value = localState.value.copy(deliveryNotes = value)
    }

    fun updatePaymentMethod(method: String) {
        localState.value = localState.value.copy(paymentMethod = method)
    }

    fun submitOrder(onSuccess: (String) -> Unit) {
        val current = uiState.value
        if (current.cartEntries.isEmpty() || current.isSubmitting) return
        val name = current.customerName.trim()
        val phone = current.customerPhone.trim()
        val address = current.deliveryAddress.trim()
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            _toastMessage.tryEmit("يرجى استكمال الاسم ورقم الهاتف وعنوان التوصيل")
            return
        }

        val orderNo = "FSN-${(1000..9999).random()}"
        val summary = current.cartEntries.joinToString("، ") {
            val extra = if (it.cloudItem.selectedColor.isNotBlank()) " (${it.cloudItem.selectedVariant}/${it.cloudItem.selectedColor})" else " (${it.cloudItem.selectedVariant})"
            "${it.product.title}$extra ×${it.quantity}"
        }
        val keys = current.cartEntries.map { it.key }

        localState.value = localState.value.copy(isSubmitting = true)
        viewModelScope.launch {
            val res = firestoreRepository.submitOrder(
                orderNumber = orderNo,
                customerName = name,
                customerPhone = phone,
                deliveryAddress = address,
                deliveryNotes = current.deliveryNotes,
                paymentMethod = current.paymentMethod,
                promoCode = if (current.promoApplied) current.promoCode.trim().uppercase() else "",
                subtotal = current.cartSubtotal,
                discountAmount = current.discountAmount,
                deliveryFee = current.deliveryFee,
                totalAmount = current.cartTotal,
                itemCount = current.cartItemCount,
                itemsSummary = summary,
                cartKeysToClear = keys
            )
            localState.value = localState.value.copy(isSubmitting = false)
            res.onSuccess {
                localState.value = localState.value.copy(
                    promoApplied = false,
                    promoCode = "",
                    promoError = null,
                    deliveryNotes = ""
                )
                _toastMessage.tryEmit("تم تأكيد طلبك بنجاح! رقم الطلب $orderNo")
                onSuccess(orderNo)
            }.onFailure { err ->
                _toastMessage.tryEmit("فشل إرسال الطلب: ${err.localizedMessage ?: "حاول مرة أخرى"}")
            }
        }
    }

    fun advanceOrderStatus(order: CloudOrder) {
        val next = when (order.status) {
            "PENDING" -> "PREPARING"
            "PREPARING" -> "DELIVERED"
            else -> return
        }
        viewModelScope.launch {
            firestoreRepository.updateOrderStatus(order.id, next).onSuccess {
                _toastMessage.tryEmit("تم تحديث حالة الطلب #${order.orderNumber}")
            }.onFailure { err ->
                _toastMessage.tryEmit("تعذر التحديث: ${err.localizedMessage}")
            }
        }
    }

    fun saveProduct(
        productId: String?,
        categoryId: CategoryId,
        title: String,
        subtitle: String,
        description: String,
        merchant: String,
        price: Double,
        oldPrice: Double?,
        stockQty: Int,
        artType: ProductArtType,
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            localState.value = localState.value.copy(isSubmitting = true)
            val res = firestoreRepository.upsertProduct(
                productId = productId,
                categoryId = categoryId,
                title = title,
                subtitle = subtitle,
                description = description,
                merchant = merchant,
                price = price,
                oldPrice = oldPrice,
                stockQty = stockQty,
                artType = artType,
                variants = variants,
                colors = colors,
                featuredOffer = featuredOffer,
                bestSeller = bestSeller
            )
            localState.value = localState.value.copy(isSubmitting = false)
            res.onSuccess {
                _toastMessage.tryEmit(if (productId == null) "تم إضافة المنتج وحفظه في السحابة" else "تم تحديث بيانات المنتج")
                onSaved()
            }.onFailure { err ->
                _toastMessage.tryEmit("فشل حفظ المنتج: ${err.localizedMessage}")
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteProduct(productId).onSuccess {
                _toastMessage.tryEmit("تم حذف المنتج نهائياً")
            }.onFailure { err ->
                _toastMessage.tryEmit("تعذر حذف المنتج: ${err.localizedMessage}")
            }
        }
    }
}
