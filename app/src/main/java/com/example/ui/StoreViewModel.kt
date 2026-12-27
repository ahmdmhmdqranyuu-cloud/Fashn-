package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.cloud.CloudCartItem
import com.example.data.cloud.CloudCatalogRepository
import com.example.data.cloud.CloudNotification
import com.example.data.cloud.CloudOrder
import com.example.data.cloud.CloudProductReview
import com.example.data.local.LocalStoreRepository
import com.example.data.local.LocalUserProfileEntity
import com.example.data.model.ActiveDiscountBanner
import com.example.data.model.AdminAuthState
import com.example.data.model.AdminRole
import com.example.data.model.AdminSession
import com.example.data.model.AppTab
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.CloudSyncStatus
import com.example.data.model.CustomerSummary
import com.example.data.model.DiscountBannerItem
import com.example.data.model.MerchantSummary
import com.example.data.model.OverlayScreen
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.SortOption
import com.example.data.model.StoreNotification
import com.example.data.model.StoreSubcategory
import com.example.data.model.TransportService
import com.example.data.model.computeActiveDiscountBanners
import com.example.data.model.isApprovedSuperAdminEmail
import com.example.BuildConfig
import com.example.util.AdminAuthHelper
import com.example.util.STORE_WHATSAPP_NUMBER
import com.example.util.StoreNotificationHelper
import com.example.util.TelegramImageStorageHelper
import com.example.util.buildOrderWhatsAppMessage
import com.example.util.normalizeWhatsAppNumber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class InstantAlertEvent(
    val channelId: String,
    val title: String,
    val body: String
)

data class BackNavigationState(
    val showAdminPasswordDialog: Boolean,
    val showFilterSheet: Boolean,
    val overlayCount: Int,
    val currentOverlay: OverlayScreen?,
    val selectedTab: AppTab,
    val selectedCategory: CategoryId?,
    val selectedSubcategoryId: String?,
    val offersOnlyFilter: Boolean,
    val searchQuery: String
)

private data class StoreDataSnapshot(
    val allManagedProducts: List<Product>,
    val cart: List<CloudCartItem>,
    val favorites: Set<String>,
    val orders: List<CloudOrder>,
    val reviews: List<CloudProductReview>
)

private data class EngagementSnapshot(
    val notifications: List<CloudNotification>,
    val profile: LocalUserProfileEntity?
)

private data class Phase1Snapshot(
    val subcategories: List<StoreSubcategory>,
    val discountBanners: List<DiscountBannerItem>,
    val transportServices: List<TransportService>,
    val categoryManagers: List<CategoryManager>,
    val defaultWhatsAppNumber: String,
    val telegramProxyUrl: String
)

private data class DerivedStoreData(
    val visibleProducts: List<Product>,
    val managedProducts: List<Product>,
    val cartEntries: List<CartEntry>,
    val favoriteIds: Set<String>,
    val orders: List<CloudOrder>,
    val reviewsByProduct: Map<String, List<CloudProductReview>>,
    val profile: LocalUserProfileEntity?,
    val cloudNotifications: List<CloudNotification>,
    val subcategories: List<StoreSubcategory>,
    val discountBanners: List<DiscountBannerItem>,
    val activeDiscountBanners: List<ActiveDiscountBanner>,
    val transportServices: List<TransportService>,
    val categoryManagers: List<CategoryManager>,
    val defaultWhatsAppNumber: String,
    val telegramProxyUrl: String,
    val merchantSummaries: List<MerchantSummary>,
    val customerSummaries: List<CustomerSummary>
)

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
    val selectedSubcategoryId: String? = null,
    val selectedSizes: Set<String> = emptySet(),
    val selectedColors: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 25000f,
    val sortOption: SortOption = SortOption.DEFAULT,
    val offersOnlyFilter: Boolean = false,
    val showFilterSheet: Boolean = false,
    val showAdminPasswordDialog: Boolean = false,
    val adminPasscodeUnlocked: Boolean = false,
    val adminPasswordError: String? = null,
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
    val managedProducts: List<Product> = CatalogData.products,
    val cartEntries: List<CartEntry> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val orders: List<CloudOrder> = emptyList(),
    val reviewsByProduct: Map<String, List<CloudProductReview>> = emptyMap(),
    val currentUserId: String = LocalStoreRepository.LOCAL_USER_ID,
    val profileLoaded: Boolean = false,
    val profile: LocalUserProfileEntity? = null,
    val cloudNotifications: List<CloudNotification> = emptyList(),
    val notifications: List<StoreNotification> = CatalogData.initialNotifications,
    val isSubmitting: Boolean = false,
    val subcategories: List<StoreSubcategory> = emptyList(),
    val discountBanners: List<DiscountBannerItem> = emptyList(),
    val activeDiscountBanners: List<ActiveDiscountBanner> = emptyList(),
    val transportServices: List<TransportService> = emptyList(),
    val categoryManagers: List<CategoryManager> = emptyList(),
    val adminSession: AdminSession? = null,
    val adminAuthState: AdminAuthState = AdminAuthState.Locked,
    val defaultWhatsAppNumber: String = STORE_WHATSAPP_NUMBER,
    val telegramProxyUrl: String = BuildConfig.TELEGRAM_PROXY_URL.trim().trimEnd('/'),
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.Offline,
    val merchantSummaries: List<MerchantSummary> = emptyList(),
    val customerSummaries: List<CustomerSummary> = emptyList()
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
    val cartTotal: Double
        get() = (cartSubtotal - discountAmount + deliveryFee).coerceAtLeast(0.0)
    val hasUnreadNotifications: Boolean get() = cloudNotifications.any { !it.read }
    val unreadNotificationsCount: Int get() = cloudNotifications.count { !it.read }

    val activeFilterCount: Int
        get() = (if (selectedCategory != null) 1 else 0) +
            (if (selectedSubcategoryId != null) 1 else 0) +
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
            subcategoryId = selectedSubcategoryId,
            sizes = selectedSizes,
            colors = selectedColors,
            minPrice = minPrice,
            maxPrice = maxPrice,
            offersOnly = offersOnlyFilter,
            sort = sortOption
        )

    fun subcategoriesFor(categoryId: CategoryId): List<StoreSubcategory> =
        subcategories.filter { it.categoryId == categoryId }.sortedBy { it.sortOrder }

    fun subcategoryById(id: String?): StoreSubcategory? =
        id?.let { target -> subcategories.firstOrNull { it.id == target } }

    fun maxActualDiscountFor(categoryId: CategoryId): Int =
        allProducts
            .filter { it.categoryId == categoryId }
            .mapNotNull { it.discountPercent }
            .filter { it > 0 }
            .maxOrNull() ?: 0

    val favoriteProducts: List<Product>
        get() = allProducts.filter { it.id in favoriteIds }

    fun productById(id: String): Product? =
        allProducts.firstOrNull { it.id == id } ?: managedProducts.firstOrNull { it.id == id }

    fun reviewsForProduct(productId: String): List<CloudProductReview> =
        reviewsByProduct[productId].orEmpty()
}

private fun filterProducts(
    source: List<Product>,
    query: String,
    category: CategoryId?,
    subcategoryId: String?,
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
        val matchesSubcategory = subcategoryId == null || product.subcategoryId == subcategoryId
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
        matchesCategory && matchesSubcategory && matchesOffers && matchesPrice && matchesSize && matchesColor && matchesQuery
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
    val selectedSubcategoryId: String? = null,
    val selectedSizes: Set<String> = emptySet(),
    val selectedColors: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 25000f,
    val sortOption: SortOption = SortOption.DEFAULT,
    val offersOnlyFilter: Boolean = false,
    val showFilterSheet: Boolean = false,
    val showAdminPasswordDialog: Boolean = false,
    val adminPasscodeUnlocked: Boolean = false,
    val adminPasswordError: String? = null,
    val darkThemeEnabled: Boolean = false,
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val promoError: String? = null,
    val customerNameOverride: String? = null,
    val customerPhoneOverride: String? = null,
    val deliveryAddressOverride: String? = null,
    val deliveryNotes: String = "",
    val paymentMethod: String = "الدفع عند الاستلام",
    val notifications: List<StoreNotification> = CatalogData.initialNotifications,
    val isSubmitting: Boolean = false,
    val adminSession: AdminSession? = null,
    val adminAuthState: AdminAuthState = AdminAuthState.Locked,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.Offline
)

class StoreViewModel(
    private val repository: LocalStoreRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalUiState())

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _instantAlert = MutableSharedFlow<InstantAlertEvent>(extraBufferCapacity = 6)
    val instantAlert = _instantAlert.asSharedFlow()

    private val storeDataFlow = combine(
        repository.observeAllManagedAndCatalogProducts(),
        repository.observeCart(),
        repository.observeFavorites(),
        repository.observeOrders(),
        repository.observeReviews()
    ) { managed, cart, favs, orders, reviews ->
        StoreDataSnapshot(managed, cart, favs, orders, reviews)
    }

    private val engagementFlow = combine(
        repository.observeNotifications(),
        repository.observeProfile()
    ) { notifs, profile ->
        EngagementSnapshot(notifs, profile)
    }

    private val settingsFlow = combine(
        repository.observeDefaultWhatsAppNumber(),
        repository.observeTelegramProxyUrl()
    ) { defaultWa, storedProxyUrl ->
        val effectiveProxy = storedProxyUrl.ifBlank {
            BuildConfig.TELEGRAM_PROXY_URL.trim().trimEnd('/')
        }
        defaultWa to effectiveProxy
    }

    private val phase1Flow = combine(
        repository.observeSubcategories(),
        repository.observeDiscountBanners(),
        repository.observeTransportServices(),
        repository.observeCategoryManagers(),
        settingsFlow
    ) { subcategories, banners, transport, managers, settings ->
        Phase1Snapshot(subcategories, banners, transport, managers, settings.first, settings.second)
    }

    private val derivedDataFlow = combine(
        storeDataFlow,
        engagementFlow,
        phase1Flow
    ) { snap, eng, p1 ->
        val reviewsByProduct = snap.reviews.groupBy { it.productId }
        val applyLiveRatingAndImage: (Product) -> Product = { product ->
            val resolvedUrl = TelegramImageStorageHelper.resolveEffectiveImageUrl(
                imageUrl = product.imageUrl,
                telegramFileId = product.telegramFileId,
                proxyBaseUrl = p1.telegramProxyUrl
            )
            val withImage = if (resolvedUrl != product.imageUrl && !resolvedUrl.isNullOrBlank()) {
                product.copy(imageUrl = resolvedUrl)
            } else {
                product
            }
            val productReviews = reviewsByProduct[product.id]
            if (!productReviews.isNullOrEmpty()) {
                val avg = ((productReviews.map { it.rating }.average()) * 10.0).roundToInt() / 10.0
                withImage.copy(rating = avg, reviewCount = productReviews.size)
            } else {
                withImage
            }
        }
        val managedWithRatings = snap.allManagedProducts.map(applyLiveRatingAndImage)
        val visibleOnly = managedWithRatings.filter { it.isVisible }
        val prodMap = visibleOnly.associateBy { it.id }

        val cartEntries = snap.cart.mapNotNull { item ->
            prodMap[item.productId]?.let { prod -> CartEntry(item, prod) }
        }

        val activeBanners = computeActiveDiscountBanners(
            banners = p1.discountBanners,
            categories = CatalogData.categories,
            visibleProducts = visibleOnly
        )

        val merchantSummaries = computeMerchantSummaries(managedWithRatings)
        val customerSummaries = computeCustomerSummaries(orders = snap.orders)

        DerivedStoreData(
            visibleProducts = visibleOnly,
            managedProducts = managedWithRatings,
            cartEntries = cartEntries,
            favoriteIds = snap.favorites,
            orders = snap.orders,
            reviewsByProduct = reviewsByProduct,
            profile = eng.profile,
            cloudNotifications = eng.notifications,
            subcategories = p1.subcategories,
            discountBanners = p1.discountBanners,
            activeDiscountBanners = activeBanners,
            transportServices = p1.transportServices,
            categoryManagers = p1.categoryManagers,
            defaultWhatsAppNumber = p1.defaultWhatsAppNumber,
            telegramProxyUrl = p1.telegramProxyUrl,
            merchantSummaries = merchantSummaries,
            customerSummaries = customerSummaries
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<StoreUiState> = combine(
        localState,
        derivedDataFlow
    ) { local, data ->
        val profile = data.profile
        val effectiveName = local.customerNameOverride ?: profile?.name.orEmpty()
        val effectivePhone = local.customerPhoneOverride ?: profile?.phone.orEmpty()
        val effectiveAddress = local.deliveryAddressOverride ?: profile?.address.orEmpty()
            .ifBlank { "الفشن - شارع الجيش، بجوار ميدان المحطة" }

        StoreUiState(
            selectedTab = local.selectedTab,
            overlayStack = local.overlayStack,
            searchQuery = local.searchQuery,
            selectedCategory = local.selectedCategory,
            selectedSubcategoryId = local.selectedSubcategoryId,
            selectedSizes = local.selectedSizes,
            selectedColors = local.selectedColors,
            minPrice = local.minPrice,
            maxPrice = local.maxPrice,
            sortOption = local.sortOption,
            offersOnlyFilter = local.offersOnlyFilter,
            showFilterSheet = local.showFilterSheet,
            showAdminPasswordDialog = local.showAdminPasswordDialog,
            adminPasscodeUnlocked = local.adminPasscodeUnlocked,
            adminPasswordError = local.adminPasswordError,
            darkThemeEnabled = local.darkThemeEnabled,
            promoCode = local.promoCode,
            promoApplied = local.promoApplied,
            promoError = local.promoError,
            customerName = effectiveName,
            customerPhone = effectivePhone,
            deliveryAddress = effectiveAddress,
            deliveryNotes = local.deliveryNotes,
            paymentMethod = local.paymentMethod,
            allProducts = data.visibleProducts,
            managedProducts = data.managedProducts,
            cartEntries = data.cartEntries,
            favoriteIds = data.favoriteIds,
            orders = data.orders,
            reviewsByProduct = data.reviewsByProduct,
            currentUserId = LocalStoreRepository.LOCAL_USER_ID,
            profileLoaded = true,
            profile = profile,
            cloudNotifications = data.cloudNotifications,
            notifications = local.notifications,
            isSubmitting = local.isSubmitting,
            subcategories = data.subcategories,
            discountBanners = data.discountBanners,
            activeDiscountBanners = data.activeDiscountBanners,
            transportServices = data.transportServices,
            categoryManagers = data.categoryManagers,
            adminSession = local.adminSession,
            adminAuthState = local.adminAuthState,
            defaultWhatsAppNumber = data.defaultWhatsAppNumber,
            telegramProxyUrl = data.telegramProxyUrl,
            cloudSyncStatus = local.cloudSyncStatus,
            merchantSummaries = data.merchantSummaries,
            customerSummaries = data.customerSummaries
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StoreUiState(profileLoaded = false)
    )

    // Simple Local Registration with explicit policy consent record
    fun createAccount(name: String, age: Int, address: String, policyVersion: String) {
        viewModelScope.launch {
            repository.saveProfile(
                name = name,
                age = age,
                address = address,
                phone = "",
                consentAcceptedAt = System.currentTimeMillis(),
                policyVersion = policyVersion
            )
            localState.value = localState.value.copy(
                customerNameOverride = null,
                deliveryAddressOverride = null,
                customerPhoneOverride = null
            )
            _toastMessage.tryEmit("مرحباً بك يا $name في متجر الفشن!")
        }
    }

    fun acceptUpdatedPolicy(policyVersion: String) {
        val existing = uiState.value.profile ?: return
        viewModelScope.launch {
            repository.saveProfile(
                name = existing.name,
                age = existing.age,
                address = existing.address,
                phone = existing.phone,
                consentAcceptedAt = System.currentTimeMillis(),
                policyVersion = policyVersion
            )
            _toastMessage.tryEmit("تم حفظ موافقتك على الإصدار المحدّث للسياسة")
        }
    }

    fun updateProfile(name: String, age: Int, address: String, phone: String) {
        viewModelScope.launch {
            repository.saveProfile(name = name, age = age, address = address, phone = phone)
            localState.value = localState.value.copy(
                customerNameOverride = null,
                deliveryAddressOverride = null,
                customerPhoneOverride = null
            )
            _toastMessage.tryEmit("تم حفظ بيانات ملفك الشخصي")
        }
    }

    fun signOutLocal() {
        viewModelScope.launch {
            repository.clearProfile()
            localState.value = LocalUiState()
            _toastMessage.tryEmit("تم مسح بيانات التوصيل المحلية بنجاح")
        }
    }

    fun deleteAllAccountData() {
        viewModelScope.launch {
            repository.deleteAllAccountData()
            localState.value = LocalUiState()
            _toastMessage.tryEmit("تم حذف حسابك وجميع بياناتك المحلية")
        }
    }

    // Hidden Admin Shield & Mandatory Google Auth + Cloud Sync Gate
    private var lastVerifiedIdentity: Triple<String, String?, Boolean>? = null
    private var lastVerifiedDisplayName: String? = null

    fun openAdminPasswordDialog() {
        localState.value = localState.value.copy(
            showAdminPasswordDialog = true,
            adminPasscodeUnlocked = false,
            adminPasswordError = null,
            adminAuthState = if (localState.value.adminSession != null) {
                AdminAuthState.Unlocked(localState.value.adminSession!!, System.currentTimeMillis())
            } else {
                AdminAuthState.Locked
            }
        )
    }

    fun submitAdminGatePasscode(input: String): Boolean {
        val trimmed = input.trim()
        return if (AdminAuthHelper.verifyPassword(trimmed)) {
            localState.value = localState.value.copy(
                adminPasscodeUnlocked = true,
                adminPasswordError = null
            )
            true
        } else {
            localState.value = localState.value.copy(
                adminPasscodeUnlocked = false,
                adminPasswordError = "كلمة المرور غير صحيحة"
            )
            false
        }
    }

    fun dismissAdminPasswordDialog() {
        localState.value = localState.value.copy(
            showAdminPasswordDialog = false,
            adminPasscodeUnlocked = false,
            adminPasswordError = null
        )
    }

    fun setAdminAuthError(message: String) {
        localState.value = localState.value.copy(
            adminSession = null,
            adminAuthState = AdminAuthState.AuthError(message),
            adminPasswordError = message
        )
    }

    fun setAdminAuthenticating() {
        localState.value = localState.value.copy(
            adminSession = null,
            adminAuthState = AdminAuthState.Authenticating,
            adminPasswordError = null
        )
    }

    fun resetAdminAuthToLocked() {
        localState.value = localState.value.copy(
            adminSession = null,
            adminAuthState = AdminAuthState.Locked,
            adminPasswordError = null
        )
    }

    /**
     * Mandatory server-verified Admin Login + Cloud Sync Gate.
     * The Admin Panel NEVER opens until the user is verified as the approved Super Admin
     * email (or an active Firestore /admins/{uid} doc) AND cloud sync completes successfully.
     */
    fun authenticateAndSyncAdmin(
        cloudRepository: CloudCatalogRepository,
        uid: String,
        email: String?,
        emailVerified: Boolean,
        displayName: String?,
        onUnauthorized: () -> Unit = {}
    ) {
        lastVerifiedIdentity = Triple(uid, email, emailVerified)
        lastVerifiedDisplayName = displayName
        viewModelScope.launch {
            localState.value = localState.value.copy(
                adminSession = null,
                adminAuthState = AdminAuthState.Authenticating,
                adminPasswordError = null
            )

            val session: AdminSession = if (isApprovedSuperAdminEmail(email, emailVerified)) {
                AdminSession(
                    role = AdminRole.SUPER_ADMIN,
                    managerId = uid,
                    displayName = displayName?.takeIf { it.isNotBlank() } ?: "المدير العام",
                    assignedCategories = CategoryId.entries.toSet(),
                    canManageDiscounts = true,
                    canManageSubcategories = true,
                    canManageOrders = true,
                    canManageAdmins = true,
                    canManageSystemData = true,
                    isCloudAuthenticated = true
                )
            } else {
                val acctResult = cloudRepository.fetchMyAdminAccount()
                val acct = acctResult.getOrNull()
                if (acct != null && acct.isActive) {
                    AdminSession.fromManager(acct).copy(isCloudAuthenticated = true)
                } else if (acctResult.isFailure) {
                    val err = acctResult.exceptionOrNull()?.localizedMessage
                        ?: "تعذر التحقق من صلاحيات الحساب مع السحابة"
                    localState.value = localState.value.copy(
                        adminSession = null,
                        adminAuthState = AdminAuthState.SyncFailed(err),
                        adminPasswordError = err
                    )
                    return@launch
                } else {
                    val err = "هذا الحساب غير مصرح له بالدخول."
                    localState.value = localState.value.copy(
                        adminSession = null,
                        adminAuthState = AdminAuthState.AuthError(err),
                        adminPasswordError = err
                    )
                    onUnauthorized()
                    return@launch
                }
            }

            // Mandatory Cloud Sync BEFORE unlocking Admin Panel
            localState.value = localState.value.copy(
                adminAuthState = AdminAuthState.Syncing("جارٍ مزامنة حساب المدير وبيانات المتجر من السحابة...")
            )

            val productsRes = cloudRepository.fetchAllCatalogProducts()
            val subsRes = cloudRepository.fetchAllSubcategories()
            val bannersRes = cloudRepository.fetchAllDiscountBanners()
            val transportRes = cloudRepository.fetchAllTransportServices()
            val waRes = cloudRepository.fetchDefaultWhatsAppNumber()
            val telegramProxyRes = cloudRepository.fetchTelegramProxyUrl()
            val adminsRes = if (session.canManageAdmins) {
                cloudRepository.fetchAllAdminAccounts()
            } else {
                Result.success(emptyList())
            }

            val firstFailure = listOf(productsRes, subsRes, bannersRes, transportRes, waRes, adminsRes)
                .firstOrNull { it.isFailure }
            if (firstFailure != null) {
                val msg = firstFailure.exceptionOrNull()?.localizedMessage
                    ?: "فشلت مزامنة بيانات الإدارة مع السحابة. تحقق من اتصال الإنترنت وأعد المحاولة."
                localState.value = localState.value.copy(
                    adminSession = null,
                    adminAuthState = AdminAuthState.SyncFailed("فشلت المزامنة: $msg"),
                    adminPasswordError = msg,
                    cloudSyncStatus = CloudSyncStatus.Error(msg)
                )
                return@launch
            }

            repository.mergeSyncedCatalogProducts(productsRes.getOrThrow())
            repository.mergeSyncedSubcategories(subsRes.getOrThrow())
            repository.mergeSyncedDiscountBanners(bannersRes.getOrThrow())
            repository.mergeSyncedTransportServices(transportRes.getOrThrow())
            waRes.getOrThrow()?.let { remoteWa ->
                repository.saveDefaultWhatsAppNumber(remoteWa)
            }
            telegramProxyRes.getOrNull()?.let { remoteProxy ->
                if (remoteProxy.startsWith("https://")) {
                    repository.saveTelegramProxyUrl(remoteProxy)
                }
            }
            if (session.canManageAdmins) {
                repository.mergeSyncedManagers(adminsRes.getOrThrow())
            }

            val now = System.currentTimeMillis()
            val currentStack = localState.value.overlayStack
            val nextStack = if (currentStack.contains(OverlayScreen.ProductManagement)) {
                currentStack
            } else {
                currentStack + OverlayScreen.ProductManagement
            }
            localState.value = localState.value.copy(
                showAdminPasswordDialog = false,
                adminPasscodeUnlocked = false,
                adminPasswordError = null,
                adminSession = session,
                adminAuthState = AdminAuthState.Unlocked(session, now),
                cloudSyncStatus = CloudSyncStatus.Synced(now, "تمت مزامنة الحساب وبيانات المتجر بنجاح"),
                overlayStack = nextStack
            )
            _toastMessage.tryEmit("تم تسجيل الدخول والمزامنة بنجاح")
        }
    }

    fun retryAdminSync(
        cloudRepository: CloudCatalogRepository,
        onUnauthorized: () -> Unit = {}
    ) {
        val id = lastVerifiedIdentity
        val uid = id?.first ?: cloudRepository.currentUserUid()
        val email = id?.second ?: cloudRepository.currentUserEmail()
        val verified = id?.third ?: cloudRepository.isCurrentUserEmailVerified()
        if (uid.isNullOrBlank()) {
            resetAdminAuthToLocked()
            return
        }
        authenticateAndSyncAdmin(
            cloudRepository = cloudRepository,
            uid = uid,
            email = email,
            emailVerified = verified,
            displayName = lastVerifiedDisplayName,
            onUnauthorized = onUnauthorized
        )
    }

    /**
     * Best-effort startup sync so customers on all devices see synced cloud product images,
     * prices, visibility, and the store's global WhatsApp order receiver number.
     */
    fun syncPublicCatalogOnStartup(cloudRepository: CloudCatalogRepository) {
        viewModelScope.launch {
            cloudRepository.fetchAllCatalogProducts().onSuccess { products ->
                if (products.isNotEmpty()) repository.mergeSyncedCatalogProducts(products)
            }
            cloudRepository.fetchAllSubcategories().onSuccess { subs ->
                if (subs.isNotEmpty()) repository.mergeSyncedSubcategories(subs)
            }
            cloudRepository.fetchAllDiscountBanners().onSuccess { banners ->
                if (banners.isNotEmpty()) repository.mergeSyncedDiscountBanners(banners)
            }
            cloudRepository.fetchAllTransportServices().onSuccess { services ->
                if (services.isNotEmpty()) repository.mergeSyncedTransportServices(services)
            }
            cloudRepository.fetchDefaultWhatsAppNumber().onSuccess { remoteWa ->
                if (!remoteWa.isNullOrBlank()) repository.saveDefaultWhatsAppNumber(remoteWa)
            }
            cloudRepository.fetchTelegramProxyUrl().onSuccess { remoteProxy ->
                if (!remoteProxy.isNullOrBlank()) repository.saveTelegramProxyUrl(remoteProxy)
            }
        }
    }

    fun saveTelegramProxyUrl(
        rawUrl: String,
        cloudRepository: CloudCatalogRepository?,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.isSuperAdmin) {
            val msg = "تعديل رابط وسيط صور تيليجرام متاح للمدير العام فقط"
            _toastMessage.tryEmit(msg)
            onResult(false, msg)
            return
        }
        val normalized = TelegramImageStorageHelper.normalizeProxyBaseUrl(rawUrl)
        if (normalized.isEmpty()) {
            val msg = "أدخل رابط Cloudflare Worker صالحاً يبدأ بـ https://"
            _toastMessage.tryEmit(msg)
            onResult(false, msg)
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isSubmitting = true)
            if (cloudRepository != null && cloudRepository.currentUserUid() != null) {
                val cloudRes = cloudRepository.upsertTelegramProxyUrl(normalized)
                if (cloudRes.isFailure) {
                    val err = cloudRes.exceptionOrNull()?.localizedMessage
                        ?: "تعذر مزامنة رابط وسيط تيليجرام مع السحابة"
                    localState.value = localState.value.copy(isSubmitting = false)
                    _toastMessage.tryEmit(err)
                    onResult(false, err)
                    return@launch
                }
            }
            repository.saveTelegramProxyUrl(normalized)
            localState.value = localState.value.copy(isSubmitting = false)
            val msg = "تم حفظ ومزامنة رابط وسيط صور تيليجرام بنجاح"
            _toastMessage.tryEmit(msg)
            onResult(true, msg)
        }
    }

    fun saveDefaultWhatsAppNumber(
        rawNumber: String,
        cloudRepository: CloudCatalogRepository?,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.isSuperAdmin) {
            val msg = "تعديل رقم واتساب العام متاح للمدير العام فقط"
            _toastMessage.tryEmit(msg)
            onResult(false, msg)
            return
        }
        val normalized = normalizeWhatsAppNumber(rawNumber, fallback = "")
        if (normalized.isEmpty()) {
            val msg = "أدخل رقم واتساب دولياً صحيحاً (مثال: 201554867720 أو 01554867720)"
            _toastMessage.tryEmit(msg)
            onResult(false, msg)
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isSubmitting = true)
            if (cloudRepository != null && cloudRepository.currentUserUid() != null) {
                val cloudRes = cloudRepository.upsertDefaultWhatsAppNumber(normalized)
                if (cloudRes.isFailure) {
                    val err = cloudRes.exceptionOrNull()?.localizedMessage
                        ?: "تعذر مزامنة رقم واتساب مع السحابة"
                    localState.value = localState.value.copy(isSubmitting = false)
                    _toastMessage.tryEmit(err)
                    onResult(false, err)
                    return@launch
                }
            }
            repository.saveDefaultWhatsAppNumber(normalized)
            localState.value = localState.value.copy(isSubmitting = false)
            val msg = "تم حفظ ومزامنة رقم واتساب العام: +$normalized"
            _toastMessage.tryEmit(msg)
            onResult(true, msg)
        }
    }

    fun submitAdminPassword(input: String): Boolean {
        return if (AdminAuthHelper.verifyPassword(input)) {
            localState.value = localState.value.copy(
                showAdminPasswordDialog = false,
                adminPasswordError = null,
                adminSession = AdminSession.superAdmin(),
                adminAuthState = AdminAuthState.Unlocked(AdminSession.superAdmin(), System.currentTimeMillis()),
                overlayStack = localState.value.overlayStack + OverlayScreen.ProductManagement
            )
            true
        } else {
            localState.value = localState.value.copy(
                adminPasswordError = "كلمة المرور أو رمز المدير غير صحيح"
            )
            false
        }
    }

    /**
     * Checks Super Admin password hash first, then active Category Manager hashed access codes.
     * Supports RBAC login without exposing any plaintext passwords in source or UI.
     */
    fun submitAdminOrManagerPassword(input: String, onResult: (Boolean) -> Unit = {}) {
        val trimmed = input.trim()
        if (AdminAuthHelper.verifyPassword(trimmed)) {
            localState.value = localState.value.copy(
                showAdminPasswordDialog = false,
                adminPasswordError = null,
                adminSession = AdminSession.superAdmin(),
                adminAuthState = AdminAuthState.Unlocked(AdminSession.superAdmin(), System.currentTimeMillis()),
                overlayStack = localState.value.overlayStack + OverlayScreen.ProductManagement
            )
            _toastMessage.tryEmit("مرحباً بك — دخول بصلاحية المدير العام")
            onResult(true)
            return
        }
        viewModelScope.launch {
            val matchedManager = repository.findActiveManagerByAccessCode(trimmed)
            if (matchedManager != null) {
                val session = AdminSession.fromManager(matchedManager)
                localState.value = localState.value.copy(
                    showAdminPasswordDialog = false,
                    adminPasswordError = null,
                    adminSession = session,
                    adminAuthState = AdminAuthState.Unlocked(session, System.currentTimeMillis()),
                    overlayStack = localState.value.overlayStack + OverlayScreen.ProductManagement
                )
                _toastMessage.tryEmit("مرحباً ${matchedManager.displayName} (${matchedManager.role.labelAr})")
                onResult(true)
            } else {
                localState.value = localState.value.copy(
                    adminPasswordError = "كلمة المرور غير صحيحة أو الحساب معطّل"
                )
                onResult(false)
            }
        }
    }

    fun logoutAdminSession() {
        val stack = localState.value.overlayStack.filterNot { it == OverlayScreen.ProductManagement }
        lastVerifiedIdentity = null
        lastVerifiedDisplayName = null
        localState.value = localState.value.copy(
            adminSession = null,
            adminAuthState = AdminAuthState.Locked,
            overlayStack = stack
        )
        _toastMessage.tryEmit("تم تسجيل الخروج من لوحة الإدارة")
    }

    // Navigation
    fun selectTab(tab: AppTab) {
        localState.value = localState.value.copy(selectedTab = tab, overlayStack = emptyList())
    }

    fun openCategory(categoryId: CategoryId?) {
        localState.value = localState.value.copy(
            selectedTab = AppTab.CATEGORIES,
            selectedCategory = categoryId,
            selectedSubcategoryId = null,
            offersOnlyFilter = false,
            overlayStack = emptyList()
        )
    }

    fun selectCategoryFilter(categoryId: CategoryId?) {
        localState.value = localState.value.copy(
            selectedCategory = categoryId,
            selectedSubcategoryId = null
        )
    }

    fun selectSubcategoryFilter(subcategoryId: String?) {
        localState.value = localState.value.copy(selectedSubcategoryId = subcategoryId)
    }

    fun openProductDetail(productId: String) {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.ProductDetail(productId)
        )
    }

    fun openDirectWhatsAppOrder(productId: String, variant: String = "", color: String = "", qty: Int = 1) {
        val product = uiState.value.productById(productId)
        val safeColor = if (product?.categoryId?.supportsColorSelection == true) color else ""
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.DirectWhatsAppOrder(
                productId = productId,
                variant = variant,
                color = safeColor,
                qty = qty
            )
        )
    }

    fun openAiAssistant() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.AiAssistant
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

    fun openOrderTracking() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.OrderTracking
        )
    }

    fun openPrivacyPolicy() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.PrivacyPolicy
        )
    }

    fun openTermsOfUse() {
        localState.value = localState.value.copy(
            overlayStack = localState.value.overlayStack + OverlayScreen.TermsOfUse
        )
    }

    fun popOverlay() {
        val stack = localState.value.overlayStack
        if (stack.isNotEmpty()) {
            val popped = stack.last()
            localState.value = localState.value.copy(
                overlayStack = stack.dropLast(1),
                adminSession = if (popped == OverlayScreen.ProductManagement) null else localState.value.adminSession
            )
        }
    }

    fun currentBackState(): BackNavigationState {
        val cur = localState.value
        return BackNavigationState(
            showAdminPasswordDialog = cur.showAdminPasswordDialog,
            showFilterSheet = cur.showFilterSheet,
            overlayCount = cur.overlayStack.size,
            currentOverlay = cur.overlayStack.lastOrNull(),
            selectedTab = cur.selectedTab,
            selectedCategory = cur.selectedCategory,
            selectedSubcategoryId = cur.selectedSubcategoryId,
            offersOnlyFilter = cur.offersOnlyFilter,
            searchQuery = cur.searchQuery
        )
    }

    /**
     * Deterministic Android Back button navigation hierarchy.
     * Returns true if the event was consumed inside the app, false if the system should exit.
     */
    fun handleSystemBack(): Boolean {
        val cur = localState.value
        return when {
            cur.showAdminPasswordDialog -> {
                dismissAdminPasswordDialog()
                true
            }
            cur.showFilterSheet -> {
                toggleFilterSheet(false)
                true
            }
            cur.overlayStack.isNotEmpty() -> {
                popOverlay()
                true
            }
            cur.selectedTab == AppTab.CATEGORIES && cur.selectedSubcategoryId != null -> {
                localState.value = cur.copy(selectedSubcategoryId = null)
                true
            }
            cur.selectedTab == AppTab.CATEGORIES && cur.selectedCategory != null -> {
                localState.value = cur.copy(selectedCategory = null)
                true
            }
            cur.selectedTab == AppTab.CATEGORIES && (cur.offersOnlyFilter || cur.searchQuery.isNotBlank()) -> {
                localState.value = cur.copy(offersOnlyFilter = false, searchQuery = "")
                true
            }
            cur.selectedTab != AppTab.HOME -> {
                localState.value = cur.copy(selectedTab = AppTab.HOME)
                true
            }
            cur.searchQuery.isNotBlank() || cur.offersOnlyFilter -> {
                localState.value = cur.copy(searchQuery = "", offersOnlyFilter = false)
                true
            }
            else -> false
        }
    }

    // Notifications
    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            localState.value = localState.value.copy(
                notifications = localState.value.notifications.map { it.copy(isUnread = false) }
            )
            _toastMessage.tryEmit("تم تحديد جميع الإشعارات كمقروءة")
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun sendDailyOfferAlertNow() {
        val topDeal = uiState.value.allProducts
            .filter { it.discountPercent != null }
            .maxByOrNull { it.discountPercent ?: 0 }
        val title = if (topDeal != null) {
            "عرض اليوم: خصم ${topDeal.discountPercent}% على ${topDeal.title}"
        } else {
            "عروض اليوم الجديدة في متجر الفشن!"
        }
        val body = if (topDeal != null) {
            "اطلب الآن بسعر ${topDeal.price.toInt()} ج.م فقط مع توصيل سريع داخل الفشن."
        } else {
            "تصفح أحدث خصومات الملابس والعطور والأجهزة في الفشن."
        }
        viewModelScope.launch {
            repository.addNotification(type = "OFFER", title = title, body = body)
            _instantAlert.tryEmit(
                InstantAlertEvent(
                    channelId = StoreNotificationHelper.CHANNEL_DAILY_OFFERS,
                    title = title,
                    body = body
                )
            )
            _toastMessage.tryEmit("تم إرسال تنبيه العرض اليومي الفوري")
        }
    }

    // Filters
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
            selectedSubcategoryId = null,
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

    // Cart & Favorites
    fun addToCart(product: Product, variant: String? = null, color: String? = null, qty: Int = 1) {
        val chosenVariant = variant ?: product.variants.firstOrNull() ?: "قياسي"
        val chosenColor = if (product.categoryId.supportsColorSelection) {
            color ?: product.colors.firstOrNull() ?: ""
        } else {
            ""
        }
        viewModelScope.launch {
            repository.addToCart(product.id, chosenVariant, chosenColor, qty)
            _toastMessage.tryEmit("تمت إضافة \"${product.title}\" إلى السلة")
        }
    }

    fun updateCartQuantity(key: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(key, newQty)
        }
    }

    fun removeFromCart(key: String) {
        viewModelScope.launch {
            repository.updateCartQuantity(key, 0)
            _toastMessage.tryEmit("تم حذف المنتج من السلة")
        }
    }

    fun toggleFavorite(productId: String) {
        val wasFav = productId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavorite(productId, wasFav)
            _toastMessage.tryEmit(if (wasFav) "تمت الإزالة من المفضلة" else "تم الحفظ في المفضلة")
        }
    }

    // Promo & Checkout inputs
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
        localState.value = localState.value.copy(customerNameOverride = value)
    }

    fun updateCustomerPhone(value: String) {
        localState.value = localState.value.copy(customerPhoneOverride = value)
    }

    fun updateDeliveryAddress(value: String) {
        localState.value = localState.value.copy(deliveryAddressOverride = value)
    }

    fun updateDeliveryNotes(value: String) {
        localState.value = localState.value.copy(deliveryNotes = value)
    }

    fun updatePaymentMethod(method: String) {
        localState.value = localState.value.copy(paymentMethod = method)
    }

    // Direct Single-Product WhatsApp Order (saved as AWAITING_WHATSAPP — never confirmed automatically!)
    fun createPendingDirectWhatsAppOrder(
        productTitle: String,
        productDetails: String,
        customerName: String,
        customerAddress: String,
        customerPhone: String,
        quantity: Int,
        totalPrice: Double,
        notes: String,
        onCreated: (orderId: String) -> Unit
    ) {
        val orderNo = "WA-${(1000..9999).random()}"
        viewModelScope.launch {
            val profile = uiState.value.profile
            if (profile != null && customerPhone.isNotBlank() && profile.phone != customerPhone) {
                repository.saveProfile(profile.name, profile.age, profile.address, customerPhone)
            }
            val orderId = repository.createOrder(
                orderNumber = orderNo,
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = customerAddress,
                deliveryNotes = notes,
                paymentMethod = "طلب مباشر عبر واتساب",
                promoCode = "",
                subtotal = totalPrice,
                discountAmount = 0.0,
                deliveryFee = 0.0,
                totalAmount = totalPrice,
                itemCount = quantity,
                itemsSummary = "• $productTitle ($productDetails) ×$quantity",
                status = "AWAITING_WHATSAPP",
                clearCartAfter = false
            )
            onCreated(orderId)
        }
    }

    fun confirmDirectOrderSent(orderId: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, "PENDING")
            _toastMessage.tryEmit("تم تحديث حالة الطلب إلى قيد المعالجة")
        }
    }

    fun submitOrder(onSuccess: (orderNo: String, whatsAppMessage: String) -> Unit) {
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
        val promoAppliedCode = if (current.promoApplied) current.promoCode.trim().uppercase() else ""
        val totalDiscount = current.discountAmount
        val summary = current.cartEntries.joinToString("\n") {
            val extra = if (it.cloudItem.selectedColor.isNotBlank() && it.product.categoryId.supportsColorSelection) {
                " (${it.cloudItem.selectedVariant}/${it.cloudItem.selectedColor})"
            } else {
                " (${it.cloudItem.selectedVariant})"
            }
            "• ${it.product.title}$extra ×${it.quantity}"
        }
        val whatsAppMessage = buildOrderWhatsAppMessage(
            orderNumber = orderNo,
            customerName = name,
            customerPhone = phone,
            deliveryAddress = address,
            deliveryNotes = current.deliveryNotes,
            paymentMethod = current.paymentMethod,
            promoCode = promoAppliedCode,
            itemsSummary = summary,
            subtotal = current.cartSubtotal,
            discountAmount = totalDiscount,
            deliveryFee = current.deliveryFee,
            totalAmount = current.cartTotal
        )

        localState.value = localState.value.copy(isSubmitting = true)
        viewModelScope.launch {
            repository.createOrder(
                orderNumber = orderNo,
                customerName = name,
                customerPhone = phone,
                deliveryAddress = address,
                deliveryNotes = current.deliveryNotes,
                paymentMethod = current.paymentMethod,
                promoCode = promoAppliedCode,
                subtotal = current.cartSubtotal,
                discountAmount = totalDiscount,
                deliveryFee = current.deliveryFee,
                totalAmount = current.cartTotal,
                itemCount = current.cartItemCount,
                itemsSummary = summary,
                status = "PENDING",
                clearCartAfter = true
            )
            localState.value = localState.value.copy(
                isSubmitting = false,
                promoApplied = false,
                promoCode = "",
                promoError = null,
                deliveryNotes = ""
            )
            _instantAlert.tryEmit(
                InstantAlertEvent(
                    channelId = StoreNotificationHelper.CHANNEL_ORDER_UPDATES,
                    title = "تم تأكيد طلبك #$orderNo",
                    body = "حالة الطلب: قيد المعالجة وسيتم تجهيزه للتوصيل سريعاً."
                )
            )
            _toastMessage.tryEmit("تم تأكيد طلبك بنجاح!")
            onSuccess(orderNo, whatsAppMessage)
        }
    }

    fun advanceOrderStatus(order: CloudOrder) {
        val next = when (order.status) {
            "AWAITING_WHATSAPP" -> "PENDING"
            "PENDING", "PREPARING" -> "ON_THE_WAY"
            "ON_THE_WAY" -> "DELIVERED"
            else -> return
        }
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, next)
            val label = when (next) {
                "PENDING" -> "قيد المعالجة"
                "ON_THE_WAY" -> "في الطريق"
                else -> "تم التوصيل"
            }
            val title = "تحديث حالة الطلب #${order.orderNumber}"
            val body = when (next) {
                "PENDING" -> "تم تسجيل إرسال رسالتك، وطلبك #${order.orderNumber} الآن قيد المعالجة."
                "ON_THE_WAY" -> "مندوب متجر الفشن في الطريق إليك الآن بالطلب #${order.orderNumber}."
                else -> "تم توصيل طلبك #${order.orderNumber} بنجاح. نتمنى لك تجربة رائعة!"
            }
            repository.addNotification(type = "ORDER", title = title, body = body, orderNumber = order.orderNumber)
            _instantAlert.tryEmit(
                InstantAlertEvent(
                    channelId = StoreNotificationHelper.CHANNEL_ORDER_UPDATES,
                    title = title,
                    body = body
                )
            )
            _toastMessage.tryEmit("تم تحديث الطلب #${order.orderNumber} إلى: $label")
        }
    }

    // Reviews
    fun submitProductReview(
        productId: String,
        rating: Int,
        comment: String,
        authorNameFallback: String,
        onDone: () -> Unit
    ) {
        val displayAuthor = uiState.value.customerName.trim().ifEmpty {
            authorNameFallback.trim().ifEmpty { "عميل متجر الفشن" }
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isSubmitting = true)
            repository.submitReview(
                productId = productId,
                authorName = displayAuthor,
                rating = rating,
                comment = comment
            )
            localState.value = localState.value.copy(isSubmitting = false)
            _toastMessage.tryEmit("شكراً لك! تم حفظ تقييمك بنجاح")
            onDone()
        }
    }

    fun deleteProductReview(reviewId: String) {
        viewModelScope.launch {
            repository.deleteReview(reviewId)
            _toastMessage.tryEmit("تم حذف تعليقك")
        }
    }

    // Hidden Admin Product CRUD (RBAC-guarded, persisted in Room, updates storefront live!)
    private fun currentSessionOrError(): AdminSession? {
        val session = localState.value.adminSession
        if (session == null) {
            _toastMessage.tryEmit("يرجى تسجيل الدخول إلى لوحة الإدارة أولاً")
        }
        return session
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
        imagePath: String?,
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean,
        isVisible: Boolean,
        subcategoryId: String? = null,
        requiresPrescription: Boolean = false,
        imageUrl: String? = null,
        whatsappNumber: String? = null,
        clearImageUrl: Boolean = false,
        clearWhatsappNumber: Boolean = false,
        cloudRepository: CloudCatalogRepository? = null,
        telegramFileId: String? = null,
        onSaved: () -> Unit
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.canAccessCategory(categoryId)) {
            _toastMessage.tryEmit("ليست لديك صلاحية إدارة هذا القسم")
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isSubmitting = true)
            val existingOverride = productId?.let { repository.getProductOverride(it) }
            val oldImageUrl = existingOverride?.imageUrl
            val oldTelegramFileId = existingOverride?.telegramFileId
            val normalizedProductWhatsapp = whatsappNumber?.trim()?.takeIf { it.isNotEmpty() }
                ?.let { normalizeWhatsAppNumber(it, fallback = "") }
                ?.takeIf { it.isNotEmpty() }
            val savedId = repository.upsertProduct(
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
                imagePath = imagePath,
                variants = variants,
                colors = if (categoryId.supportsColorSelection) colors else emptyList(),
                featuredOffer = featuredOffer,
                bestSeller = bestSeller,
                isVisible = isVisible,
                subcategoryId = subcategoryId,
                requiresPrescription = requiresPrescription,
                imageUrl = imageUrl,
                whatsappNumber = normalizedProductWhatsapp ?: if (whatsappNumber != null) "" else null,
                clearImageUrl = clearImageUrl,
                clearWhatsappNumber = clearWhatsappNumber,
                telegramFileId = telegramFileId
            )

            // Push to Firestore (Spark free tier) so all customer devices see updated Telegram file_id, URL & WhatsApp number
            if (cloudRepository != null && cloudRepository.currentUserUid() != null) {
                val latest = repository.getAllManagedProductsOnce().firstOrNull { it.id == savedId }
                if (latest != null) {
                    val cloudRes = cloudRepository.upsertCatalogProduct(latest)
                    if (cloudRes.isFailure) {
                        val err = cloudRes.exceptionOrNull()?.localizedMessage ?: "تعذر مزامنة المنتج مع السحابة"
                        localState.value = localState.value.copy(isSubmitting = false)
                        _toastMessage.tryEmit("تم الحفظ محلياً لكن فشلت المزامنة السحابية: $err")
                        return@launch
                    }
                }
            }

            // Safely check references before any Telegram image cleanup so shared images are never broken
            val newImageUrl = if (clearImageUrl) null else (imageUrl ?: oldImageUrl)
            val newTelegramFileId = if (clearImageUrl) null else (telegramFileId ?: oldTelegramFileId)
            val imageChanged = (!oldImageUrl.isNullOrBlank() && oldImageUrl != newImageUrl) ||
                (!oldTelegramFileId.isNullOrBlank() && oldTelegramFileId != newTelegramFileId)
            if (imageChanged) {
                val otherUrls = repository.getAllReferencedCloudImageUrls(excludingProductId = savedId)
                val otherFileIds = repository.getAllReferencedTelegramFileIds(excludingProductId = savedId)
                TelegramImageStorageHelper.deleteProductImageIfUnused(
                    fileId = oldTelegramFileId,
                    imageUrl = oldImageUrl,
                    allRemainingFileIds = otherFileIds,
                    allRemainingImageUrls = otherUrls
                )
            }

            localState.value = localState.value.copy(isSubmitting = false)
            _toastMessage.tryEmit(if (productId == null) "تم إضافة المنتج ومزامنته مع المتجر" else "تم حفظ تعديلات المنتج ومزامنتها بنجاح")
            onSaved()
        }
    }

    fun toggleProductVisibility(
        product: Product,
        visible: Boolean,
        cloudRepository: CloudCatalogRepository? = null
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.canAccessCategory(product.categoryId)) {
            _toastMessage.tryEmit("ليست لديك صلاحية تعديل هذا القسم")
            return
        }
        viewModelScope.launch {
            repository.toggleProductVisibility(product, visible)
            if (cloudRepository != null && cloudRepository.currentUserUid() != null) {
                val latest = repository.getAllManagedProductsOnce().firstOrNull { it.id == product.id }
                    ?: product.copy(isVisible = visible)
                val cloudRes = cloudRepository.upsertCatalogProduct(latest)
                if (cloudRes.isFailure) {
                    val err = cloudRes.exceptionOrNull()?.localizedMessage ?: "تعذر مزامنة الحالة مع السحابة"
                    _toastMessage.tryEmit("تم تحديث الظهور محلياً لكن فشلت المزامنة السحابية: $err")
                    return@launch
                }
            }
            _toastMessage.tryEmit(if (visible) "تم إظهار \"${product.title}\" للعملاء ومزامنته" else "تم إخفاء \"${product.title}\" عن العملاء ومزامنته")
        }
    }

    fun deleteProduct(productId: String, cloudRepository: CloudCatalogRepository? = null) {
        val session = currentSessionOrError() ?: return
        val target = uiState.value.managedProducts.firstOrNull { it.id == productId }
        if (target != null && !session.canAccessCategory(target.categoryId)) {
            _toastMessage.tryEmit("ليست لديك صلاحية حذف منتجات هذا القسم")
            return
        }
        viewModelScope.launch {
            val existingOverride = repository.getProductOverride(productId)
            val oldImageUrl = existingOverride?.imageUrl ?: target?.imageUrl
            val oldTelegramFileId = existingOverride?.telegramFileId ?: target?.telegramFileId
            if (cloudRepository != null && cloudRepository.currentUserUid() != null) {
                val cloudRes = cloudRepository.deleteCatalogProduct(productId)
                if (cloudRes.isFailure) {
                    val err = cloudRes.exceptionOrNull()?.localizedMessage ?: "تعذر حذف المنتج من السحابة"
                    _toastMessage.tryEmit("فشل حذف المنتج من السحابة ولم يتم حذفه: $err")
                    return@launch
                }
            }
            repository.deleteProduct(productId)
            if (!oldImageUrl.isNullOrBlank() || !oldTelegramFileId.isNullOrBlank()) {
                val otherUrls = repository.getAllReferencedCloudImageUrls(excludingProductId = productId)
                val otherFileIds = repository.getAllReferencedTelegramFileIds(excludingProductId = productId)
                TelegramImageStorageHelper.deleteProductImageIfUnused(
                    fileId = oldTelegramFileId,
                    imageUrl = oldImageUrl,
                    allRemainingFileIds = otherFileIds,
                    allRemainingImageUrls = otherUrls
                )
            }
            _toastMessage.tryEmit("تم حذف المنتج نهائياً من المتجر")
        }
    }

    // Admin Subcategories CRUD
    fun saveSubcategory(
        id: String?,
        categoryId: CategoryId,
        title: String,
        sortOrder: Int,
        onSaved: () -> Unit = {}
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageSubcategories || !session.canAccessCategory(categoryId)) {
            _toastMessage.tryEmit("ليست لديك صلاحية تعديل الأقسام الفرعية لهذا القسم")
            return
        }
        viewModelScope.launch {
            repository.upsertSubcategory(id, categoryId, title, sortOrder)
            _toastMessage.tryEmit(if (id == null) "تمت إضافة القسم الفرعي بنجاح" else "تم تحديث القسم الفرعي")
            onSaved()
        }
    }

    fun deleteSubcategory(id: String) {
        val session = currentSessionOrError() ?: return
        val target = uiState.value.subcategories.firstOrNull { it.id == id }
        if (!session.canManageSubcategories || (target != null && !session.canAccessCategory(target.categoryId))) {
            _toastMessage.tryEmit("ليست لديك صلاحية حذف هذا القسم الفرعي")
            return
        }
        viewModelScope.launch {
            repository.deleteSubcategory(id)
            if (localState.value.selectedSubcategoryId == id) {
                localState.value = localState.value.copy(selectedSubcategoryId = null)
            }
            _toastMessage.tryEmit("تم حذف القسم الفرعي")
        }
    }

    // Admin Discount Banners CRUD
    fun saveDiscountBanner(banner: DiscountBannerItem, onSaved: () -> Unit = {}) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageDiscounts || !session.canAccessCategory(banner.categoryId)) {
            _toastMessage.tryEmit("ليست لديك صلاحية إدارة خصومات هذا القسم")
            return
        }
        viewModelScope.launch {
            repository.upsertDiscountBanner(banner)
            _toastMessage.tryEmit("تم حفظ بطاقة الخصم وتحديث البنر الرئيسي")
            onSaved()
        }
    }

    fun deleteDiscountBanner(id: String) {
        val session = currentSessionOrError() ?: return
        val target = uiState.value.discountBanners.firstOrNull { it.id == id }
        if (!session.canManageDiscounts || (target != null && !session.canAccessCategory(target.categoryId))) {
            _toastMessage.tryEmit("ليست لديك صلاحية حذف بطاقة الخصم")
            return
        }
        viewModelScope.launch {
            repository.deleteDiscountBanner(id)
            _toastMessage.tryEmit("تم حذف بطاقة الخصم")
        }
    }

    fun reorderDiscountBanners(first: DiscountBannerItem, second: DiscountBannerItem) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageDiscounts) {
            _toastMessage.tryEmit("ليست لديك صلاحية إعادة ترتيب الخصومات")
            return
        }
        viewModelScope.launch {
            repository.swapDiscountBannerOrders(first, second)
        }
    }

    // Admin Transport Services CRUD
    fun saveTransportService(service: TransportService, onSaved: () -> Unit = {}) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageTransport()) {
            _toastMessage.tryEmit("ليست لديك صلاحية إدارة خدمات المواصلات")
            return
        }
        viewModelScope.launch {
            repository.upsertTransportService(service)
            _toastMessage.tryEmit("تم حفظ خدمة المواصلات وتحديث القسم")
            onSaved()
        }
    }

    fun deleteTransportService(id: String) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageTransport()) {
            _toastMessage.tryEmit("ليست لديك صلاحية حذف خدمات المواصلات")
            return
        }
        viewModelScope.launch {
            repository.deleteTransportService(id)
            _toastMessage.tryEmit("تم حذف خدمة المواصلات")
        }
    }

    // Category Managers RBAC CRUD (Super Admin only)
    fun saveCategoryManager(
        manager: CategoryManager,
        rawAccessCode: String? = null,
        onSaved: () -> Unit = {}
    ) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageAdmins) {
            _toastMessage.tryEmit("إدارة المديرين متاحة للمدير العام فقط")
            return
        }
        viewModelScope.launch {
            repository.upsertCategoryManager(manager, rawAccessCode)
            _toastMessage.tryEmit("تم حفظ صلاحيات المدير بنجاح")
            onSaved()
        }
    }

    fun deleteCategoryManager(id: String) {
        val session = currentSessionOrError() ?: return
        if (!session.canManageAdmins) {
            _toastMessage.tryEmit("حذف المديرين متاح للمدير العام فقط")
            return
        }
        viewModelScope.launch {
            repository.deleteCategoryManager(id)
            _toastMessage.tryEmit("تم حذف المدير من النظام")
        }
    }

    fun markCloudAdminAuthenticated(authenticated: Boolean) {
        val session = localState.value.adminSession ?: return
        localState.value = localState.value.copy(
            adminSession = session.copy(isCloudAuthenticated = authenticated),
            cloudSyncStatus = if (authenticated) {
                CloudSyncStatus.Synced(System.currentTimeMillis(), "متصل بالسحابة وجاهز للمزامنة")
            } else {
                CloudSyncStatus.Offline
            }
        )
    }

    /**
     * Pushes the local Room catalog snapshot (scoped to current AdminSession RBAC)
     * up to the shared Firestore catalog collections.
     */
    fun syncWithCloud(cloudRepository: CloudCatalogRepository) {
        val session = currentSessionOrError() ?: return
        if (cloudRepository.currentUserUid() == null) {
            val msg = "يرجى تسجيل الدخول بحساب Google داخل تبويب المديرين والمزامنة أولاً"
            localState.value = localState.value.copy(cloudSyncStatus = CloudSyncStatus.Error(msg))
            _toastMessage.tryEmit(msg)
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(
                cloudSyncStatus = CloudSyncStatus.Syncing("جارٍ مزامنة بيانات المتجر مع السحابة...")
            )
            var okCount = 0
            var failCount = 0

            val products = repository.getAllManagedProductsOnce().filter { session.canAccessCategory(it.categoryId) }
            products.forEach { prod ->
                if (cloudRepository.upsertCatalogProduct(prod).isSuccess) okCount++ else failCount++
            }
            if (session.canManageSubcategories) {
                repository.getAllSubcategoriesOnce()
                    .filter { session.canAccessCategory(it.categoryId) }
                    .forEach { sub ->
                        if (cloudRepository.upsertSubcategory(sub).isSuccess) okCount++ else failCount++
                    }
            }
            if (session.canManageDiscounts) {
                repository.getAllDiscountBannersOnce()
                    .filter { session.canAccessCategory(it.categoryId) }
                    .forEach { banner ->
                        if (cloudRepository.upsertDiscountBanner(banner).isSuccess) okCount++ else failCount++
                    }
            }
            if (session.canManageTransport()) {
                repository.getAllTransportServicesOnce().forEach { svc ->
                    if (cloudRepository.upsertTransportService(svc).isSuccess) okCount++ else failCount++
                }
            }
            if (session.canManageAdmins) {
                repository.getAllManagersOnce()
                    .filter { it.cloudLinked && it.id.isNotBlank() }
                    .forEach { mgr ->
                        if (cloudRepository.upsertAdminAccount(mgr).isSuccess) okCount++ else failCount++
                    }
            }
            if (session.isSuperAdmin) {
                val proxy = repository.getTelegramProxyUrl()
                if (proxy.startsWith("https://")) {
                    if (cloudRepository.upsertTelegramProxyUrl(proxy).isSuccess) okCount++ else failCount++
                }
            }

            if (failCount == 0) {
                val msg = "تمت مزامنة $okCount عنصراً مع Firestore بنجاح"
                localState.value = localState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.Synced(System.currentTimeMillis(), msg)
                )
                _toastMessage.tryEmit(msg)
            } else {
                val msg = "تمت مزامنة $okCount عنصراً وتعذّر رفع $failCount (تحقق من صلاحيات حساب Google)"
                localState.value = localState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.Error(msg)
                )
                _toastMessage.tryEmit(msg)
            }
        }
    }
}

fun computeMerchantSummaries(products: List<Product>): List<MerchantSummary> =
    products
        .groupBy { it.merchant.trim().ifEmpty { "متجر الفشن" } }
        .map { (name, items) ->
            MerchantSummary(
                name = name,
                productCount = items.size,
                visibleCount = items.count { it.isVisible },
                hiddenCount = items.count { !it.isVisible },
                categories = items.map { it.categoryId }.distinct(),
                avgRating = if (items.isNotEmpty()) {
                    ((items.map { it.rating }.average()) * 10.0).roundToInt() / 10.0
                } else 0.0,
                totalStock = items.sumOf { it.stockQty }
            )
        }
        .sortedByDescending { it.productCount }

fun computeCustomerSummaries(
    orders: List<CloudOrder>
): List<CustomerSummary> =
    orders
        .groupBy { order ->
            val phone = order.customerPhone.trim()
            if (phone.isNotBlank()) phone else order.customerName.trim().ifEmpty { "عميل" }
        }
        .map { (_, group) ->
            val latest = group.maxByOrNull { it.createdAt?.toDate()?.time ?: 0L } ?: group.first()
            CustomerSummary(
                name = latest.customerName.ifBlank { "عميل متجر الفشن" },
                phone = latest.customerPhone,
                address = latest.deliveryAddress,
                orderCount = group.size,
                totalSpent = group.sumOf { it.totalAmount },
                lastOrderAtMillis = latest.createdAt?.toDate()?.time ?: 0L
            )
        }
        .sortedByDescending { it.totalSpent }
