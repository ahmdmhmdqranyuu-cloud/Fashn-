package com.example.data.local

import com.example.data.CatalogData
import com.example.data.Phase1SeedData
import com.example.data.cloud.CloudCartItem
import com.example.data.cloud.CloudLoyaltySummary
import com.example.data.cloud.CloudLoyaltyTransaction
import com.example.data.cloud.CloudNotification
import com.example.data.cloud.CloudOrder
import com.example.data.cloud.CloudProductReview
import com.example.data.model.AdminRole
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.DiscountBannerItem
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.StoreSubcategory
import com.example.data.model.TransportService
import com.example.util.AdminAuthHelper
import com.example.util.STORE_WHATSAPP_NUMBER
import com.example.util.normalizeWhatsAppNumber
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID

class LocalStoreRepository(private val dao: LocalStoreDao) {

    fun observeProfile(): Flow<LocalUserProfileEntity?> = dao.observeProfile()

    suspend fun saveProfile(
        name: String,
        age: Int,
        address: String,
        phone: String = "",
        consentAcceptedAt: Long? = null,
        policyVersion: String? = null
    ) {
        val existing = dao.getProfile()
        dao.saveProfile(
            LocalUserProfileEntity(
                id = 1,
                name = name.trim(),
                age = age,
                address = address.trim(),
                phone = phone.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                consentAcceptedAt = consentAcceptedAt ?: existing?.consentAcceptedAt ?: 0L,
                policyVersion = policyVersion ?: existing?.policyVersion.orEmpty()
            )
        )
    }

    suspend fun clearProfile() {
        dao.clearProfile()
    }

    suspend fun deleteAllAccountData() {
        dao.clearProfile()
        dao.clearCart()
        dao.clearFavorites()
        dao.clearOrders()
        dao.clearNotifications()
        dao.clearLoyaltySummary()
        dao.clearLoyaltyTransactions()
        dao.clearReviews()
    }

    fun observeProductOverrides(): Flow<List<ProductOverrideEntity>> = dao.observeProductOverrides()

    fun observeAllManagedAndCatalogProducts(): Flow<List<Product>> =
        dao.observeProductOverrides().map { overrides ->
            mergeCatalogWithOverrides(CatalogData.products, overrides)
        }

    suspend fun upsertProduct(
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
        telegramFileId: String? = null
    ): String {
        val cleanId = productId?.takeIf { it.isNotBlank() } ?: "custom_${UUID.randomUUID().toString().take(8)}"
        val existingOverride = dao.getProductOverride(cleanId)
        val isBundled = CatalogData.productById(cleanId) != null
        val resolvedImageUrl = when {
            clearImageUrl -> null
            !imageUrl.isNullOrBlank() -> imageUrl.trim()
            else -> existingOverride?.imageUrl
        }
        val resolvedTelegramFileId = when {
            clearImageUrl -> null
            !telegramFileId.isNullOrBlank() -> telegramFileId.trim()
            !imageUrl.isNullOrBlank() && imageUrl.trim() != existingOverride?.imageUrl -> null
            else -> existingOverride?.telegramFileId
        }
        val resolvedWhatsapp = when {
            clearWhatsappNumber -> null
            whatsappNumber != null -> {
                val trimmed = whatsappNumber.trim()
                if (trimmed.isEmpty()) null else normalizeWhatsAppNumber(trimmed, fallback = "")
                    .takeIf { it.isNotEmpty() }
            }
            else -> existingOverride?.whatsappNumber
        }
        val entity = ProductOverrideEntity(
            id = cleanId,
            categoryId = categoryId.name,
            title = title.trim(),
            subtitle = subtitle.trim(),
            description = description.trim(),
            merchant = merchant.trim().ifEmpty { "متجر الفشن" },
            price = price,
            oldPrice = oldPrice?.takeIf { it > 0.0 },
            stockQty = stockQty.coerceAtLeast(0),
            artType = artType.name,
            imagePath = if (!resolvedImageUrl.isNullOrBlank()) null else (imagePath ?: existingOverride?.imagePath),
            variantsCsv = variants.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
            colorsCsv = colors.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
            featuredOffer = featuredOffer,
            bestSeller = bestSeller,
            isVisible = isVisible,
            isDeleted = false,
            isCustom = existingOverride?.isCustom ?: !isBundled,
            rating = existingOverride?.rating ?: CatalogData.productById(cleanId)?.rating ?: 4.9,
            reviewCount = existingOverride?.reviewCount ?: CatalogData.productById(cleanId)?.reviewCount ?: 1,
            updatedAt = System.currentTimeMillis(),
            subcategoryId = subcategoryId ?: existingOverride?.subcategoryId ?: Phase1SeedData.defaultSubcategoryByProductId[cleanId],
            requiresPrescription = requiresPrescription,
            imageUrl = resolvedImageUrl,
            whatsappNumber = resolvedWhatsapp,
            telegramFileId = resolvedTelegramFileId
        )
        dao.upsertProductOverride(entity)
        return cleanId
    }

    suspend fun getProductOverride(productId: String): ProductOverrideEntity? =
        dao.getProductOverride(productId)

    suspend fun getAllReferencedCloudImageUrls(excludingProductId: String? = null): Set<String> =
        dao.getAllProductOverridesOnce()
            .filter { !it.isDeleted && it.id != excludingProductId }
            .mapNotNull { it.imageUrl?.trim()?.takeIf { url -> url.isNotEmpty() } }
            .toSet()

    suspend fun getAllReferencedTelegramFileIds(excludingProductId: String? = null): Set<String> =
        dao.getAllProductOverridesOnce()
            .filter { !it.isDeleted && it.id != excludingProductId }
            .mapNotNull { it.telegramFileId?.trim()?.takeIf { fid -> fid.isNotEmpty() } }
            .toSet()

    // Store-wide WhatsApp order receiver number
    fun observeDefaultWhatsAppNumber(): Flow<String> =
        dao.observeSetting(KEY_DEFAULT_WHATSAPP).map { entity ->
            val raw = entity?.value.orEmpty()
            normalizeWhatsAppNumber(raw, fallback = STORE_WHATSAPP_NUMBER)
        }

    suspend fun getDefaultWhatsAppNumber(): String {
        val raw = dao.getSetting(KEY_DEFAULT_WHATSAPP)?.value.orEmpty()
        return normalizeWhatsAppNumber(raw, fallback = STORE_WHATSAPP_NUMBER)
    }

    suspend fun saveDefaultWhatsAppNumber(rawNumber: String): String {
        val normalized = normalizeWhatsAppNumber(rawNumber, fallback = STORE_WHATSAPP_NUMBER)
        dao.upsertSetting(
            StoreSettingEntity(
                key = KEY_DEFAULT_WHATSAPP,
                value = normalized,
                updatedAt = System.currentTimeMillis()
            )
        )
        return normalized
    }

    // Store-wide public Cloudflare Worker URL for Telegram image proxy (NOT the bot token)
    fun observeTelegramProxyUrl(): Flow<String> =
        dao.observeSetting(KEY_TELEGRAM_PROXY_URL).map { entity ->
            entity?.value?.trim().orEmpty()
        }

    suspend fun getTelegramProxyUrl(): String =
        dao.getSetting(KEY_TELEGRAM_PROXY_URL)?.value?.trim().orEmpty()

    suspend fun saveTelegramProxyUrl(cleanUrl: String): String {
        val normalized = cleanUrl.trim().trimEnd('/')
        dao.upsertSetting(
            StoreSettingEntity(
                key = KEY_TELEGRAM_PROXY_URL,
                value = normalized,
                updatedAt = System.currentTimeMillis()
            )
        )
        return normalized
    }

    // Cloud Sync Merge Helpers
    suspend fun mergeSyncedCatalogProducts(cloudProducts: List<Product>) {
        cloudProducts.forEach { product ->
            val existing = dao.getProductOverride(product.id)
            val isBundled = CatalogData.productById(product.id) != null
            val mergedImageUrl = product.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            val mergedTelegramFileId = product.telegramFileId?.trim()?.takeIf { it.isNotEmpty() }
            val mergedWhatsapp = product.whatsappNumber?.trim()?.takeIf { it.isNotEmpty() }
            dao.upsertProductOverride(
                ProductOverrideEntity(
                    id = product.id,
                    categoryId = product.categoryId.name,
                    title = product.title.trim(),
                    subtitle = product.subtitle.trim(),
                    description = product.description.trim(),
                    merchant = product.merchant.trim().ifEmpty { "متجر الفشن" },
                    price = product.price,
                    oldPrice = product.oldPrice?.takeIf { it > 0.0 },
                    stockQty = product.stockQty.coerceAtLeast(0),
                    artType = product.artType.name,
                    imagePath = if (!mergedImageUrl.isNullOrBlank() || !mergedTelegramFileId.isNullOrBlank()) null else existing?.imagePath,
                    variantsCsv = product.variants.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
                    colorsCsv = product.colors.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
                    featuredOffer = product.isFeaturedOffer,
                    bestSeller = product.isBestSeller,
                    isVisible = product.isVisible,
                    isDeleted = false,
                    isCustom = !isBundled,
                    rating = product.rating,
                    reviewCount = product.reviewCount,
                    updatedAt = System.currentTimeMillis(),
                    subcategoryId = product.subcategoryId ?: existing?.subcategoryId ?: Phase1SeedData.defaultSubcategoryByProductId[product.id],
                    requiresPrescription = product.requiresPrescription,
                    imageUrl = mergedImageUrl,
                    whatsappNumber = mergedWhatsapp,
                    telegramFileId = mergedTelegramFileId
                )
            )
        }
    }

    suspend fun mergeSyncedSubcategories(subs: List<StoreSubcategory>) {
        subs.forEach { sub ->
            val isBundled = Phase1SeedData.defaultSubcategories.any { it.id == sub.id }
            dao.upsertSubcategory(
                SubcategoryEntity(
                    id = sub.id,
                    categoryId = sub.categoryId.name,
                    title = sub.title.trim(),
                    sortOrder = sub.sortOrder,
                    isDeleted = false,
                    isCustom = !isBundled,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun mergeSyncedDiscountBanners(banners: List<DiscountBannerItem>) {
        banners.forEach { banner ->
            val existing = dao.getDiscountBannerOverride(banner.id)
            dao.upsertDiscountBanner(
                DiscountBannerEntity(
                    id = banner.id,
                    categoryId = banner.categoryId.name,
                    title = banner.title.trim(),
                    description = banner.description.trim(),
                    configuredDiscountPercent = banner.configuredDiscountPercent.coerceIn(0, 95),
                    imagePath = banner.imagePath ?: existing?.imagePath,
                    colorPreset = banner.colorPreset,
                    startDateMillis = banner.startDateMillis,
                    endDateMillis = banner.endDateMillis,
                    isEnabled = banner.isEnabled,
                    showInMainBanner = banner.showInMainBanner,
                    sortOrder = banner.sortOrder,
                    isDeleted = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun mergeSyncedTransportServices(services: List<TransportService>) {
        services.forEach { service ->
            dao.upsertTransportService(
                TransportServiceEntity(
                    id = service.id,
                    subcategoryId = service.subcategoryId,
                    providerName = service.providerName.trim(),
                    vehicleType = service.vehicleType.trim(),
                    route = service.route.trim(),
                    phone = service.phone.trim(),
                    tripPrice = service.tripPrice.coerceAtLeast(0.0),
                    scheduleNote = service.scheduleNote.trim(),
                    isAvailable = service.isAvailable,
                    isDeleted = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun mergeSyncedManagers(managers: List<CategoryManager>) {
        managers.forEach { manager ->
            val existing = dao.getCategoryManager(manager.id)
            dao.upsertCategoryManager(
                CategoryManagerEntity(
                    id = manager.id,
                    displayName = manager.displayName.trim(),
                    email = manager.email.trim().lowercase(),
                    role = manager.role.name,
                    assignedCategoriesCsv = manager.assignedCategories.joinToString(CSV_SEP) { it.name },
                    canManageDiscounts = manager.canManageDiscounts,
                    canManageSubcategories = manager.canManageSubcategories,
                    canManageOrders = manager.canManageOrders,
                    isActive = manager.isActive,
                    accessCodeHash = existing?.accessCodeHash.orEmpty(),
                    cloudLinked = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleProductVisibility(product: Product, visible: Boolean) {
        val existing = dao.getProductOverride(product.id)
        if (existing != null) {
            dao.updateProductVisibility(product.id, visible)
        } else {
            dao.upsertProductOverride(
                product.toOverrideEntity(isVisible = visible, isDeleted = false)
            )
        }
    }

    suspend fun deleteProduct(productId: String) {
        val isBundled = CatalogData.productById(productId) != null
        if (isBundled) {
            val base = CatalogData.productById(productId)!!
            dao.upsertProductOverride(base.toOverrideEntity(isVisible = false, isDeleted = true))
        } else {
            dao.hardDeleteProductOverride(productId)
        }
    }

    // Cart
    fun observeCart(): Flow<List<CloudCartItem>> = dao.observeCart().map { list ->
        list.map {
            CloudCartItem(
                key = it.key,
                userId = LOCAL_USER_ID,
                productId = it.productId,
                selectedVariant = it.selectedVariant,
                selectedColor = it.selectedColor,
                quantity = it.quantity.toLong()
            )
        }
    }

    suspend fun addToCart(productId: String, variant: String, color: String, qty: Int) {
        val key = "${productId}_${variant}_${color}"
        val existing = dao.getCartItem(key)
        if (existing != null) {
            dao.updateCartQuantity(key, (existing.quantity + qty).coerceIn(1, 99))
        } else {
            dao.upsertCartItem(
                LocalCartItemEntity(
                    key = key,
                    productId = productId,
                    selectedVariant = variant.ifBlank { "قياسي" },
                    selectedColor = color,
                    quantity = qty.coerceIn(1, 99)
                )
            )
        }
    }

    suspend fun updateCartQuantity(key: String, newQty: Int) {
        if (newQty <= 0) dao.deleteCartItem(key)
        else dao.updateCartQuantity(key, newQty.coerceIn(1, 99))
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    // Favorites
    fun observeFavorites(): Flow<Set<String>> = dao.observeFavorites().map { list ->
        list.map { it.productId }.toSet()
    }

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.deleteFavorite(productId)
        else dao.insertFavorite(LocalFavoriteEntity(productId = productId))
    }

    // Orders
    fun observeOrders(): Flow<List<CloudOrder>> = dao.observeOrders().map { list ->
        list.map { it.toCloudOrder() }
    }

    suspend fun createOrder(
        orderNumber: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        deliveryNotes: String,
        paymentMethod: String,
        promoCode: String,
        subtotal: Double,
        discountAmount: Double,
        deliveryFee: Double,
        totalAmount: Double,
        itemCount: Int,
        itemsSummary: String,
        status: String = "PENDING",
        clearCartAfter: Boolean = false,
        loyaltyPointsRedeemed: Int = 0,
        loyaltyDiscountAmount: Double = 0.0,
        loyaltyPointsEarned: Int = 0
    ): String {
        val orderId = "ord_${UUID.randomUUID().toString().take(12)}"
        dao.upsertOrder(
            LocalOrderEntity(
                id = orderId,
                orderNumber = orderNumber,
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                deliveryAddress = deliveryAddress.trim(),
                deliveryNotes = deliveryNotes.trim(),
                paymentMethod = paymentMethod,
                promoCode = promoCode,
                subtotal = subtotal,
                discountAmount = discountAmount,
                deliveryFee = deliveryFee,
                totalAmount = totalAmount,
                itemCount = itemCount.coerceAtLeast(1),
                itemsSummary = itemsSummary,
                loyaltyPointsRedeemed = loyaltyPointsRedeemed.coerceAtLeast(0),
                loyaltyDiscountAmount = loyaltyDiscountAmount.coerceAtLeast(0.0),
                loyaltyPointsEarned = loyaltyPointsEarned.coerceAtLeast(0),
                status = status,
                createdAt = System.currentTimeMillis()
            )
        )

        if (clearCartAfter) {
            dao.clearCart()
        }

        // Update loyalty only for confirmed cart orders (not awaiting WhatsApp message)
        if (status != "AWAITING_WHATSAPP" && (loyaltyPointsEarned > 0 || loyaltyPointsRedeemed > 0)) {
            val current = dao.getLoyaltySummary() ?: LocalLoyaltySummaryEntity()
            val safeRedeemed = loyaltyPointsRedeemed.toLong().coerceIn(0L, current.balance)
            val safeEarned = loyaltyPointsEarned.toLong().coerceAtLeast(0L)
            dao.saveLoyaltySummary(
                current.copy(
                    balance = (current.balance - safeRedeemed + safeEarned).coerceAtLeast(0L),
                    totalEarned = current.totalEarned + safeEarned,
                    totalRedeemed = current.totalRedeemed + safeRedeemed,
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (safeRedeemed > 0L) {
                dao.insertLoyaltyTx(
                    LocalLoyaltyTxEntity(
                        id = "tx_${UUID.randomUUID().toString().take(10)}",
                        type = "REDEEM",
                        points = safeRedeemed,
                        title = "استبدال خصم في طلب #$orderNumber",
                        orderNumber = orderNumber
                    )
                )
            }
            if (safeEarned > 0L) {
                dao.insertLoyaltyTx(
                    LocalLoyaltyTxEntity(
                        id = "tx_${UUID.randomUUID().toString().take(10)}",
                        type = "EARN",
                        points = safeEarned,
                        title = "مكافأة طلب #$orderNumber",
                        orderNumber = orderNumber
                    )
                )
            }
        }

        val notifTitle = if (status == "AWAITING_WHATSAPP") {
            "طلب #$orderNumber بانتظار إرسال واتساب"
        } else {
            "تم استلام طلبك #$orderNumber"
        }
        val notifBody = if (status == "AWAITING_WHATSAPP") {
            "لن يُؤكد الطلب حتى ترسل رسالة واتساب لمتجر الفشن فعلياً."
        } else {
            "طلبك قيد المعالجة وسيتم تجهيزه للتوصيل سريعاً."
        }
        addNotification(type = "ORDER", title = notifTitle, body = notifBody, orderNumber = orderNumber)
        return orderId
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        dao.updateOrderStatus(orderId, newStatus)
    }

    // Notifications
    fun observeNotifications(): Flow<List<CloudNotification>> = dao.observeNotifications().map { list ->
        list.map {
            CloudNotification(
                id = it.id,
                userId = LOCAL_USER_ID,
                type = it.type,
                title = it.title,
                body = it.body,
                orderNumber = it.orderNumber,
                read = it.read,
                createdAt = Timestamp(Date(it.createdAt))
            )
        }
    }

    suspend fun addNotification(type: String, title: String, body: String, orderNumber: String = "") {
        dao.insertNotification(
            LocalNotificationEntity(
                id = "n_${UUID.randomUUID().toString().take(10)}",
                type = type,
                title = title,
                body = body,
                orderNumber = orderNumber,
                read = false
            )
        )
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    // Loyalty
    fun observeLoyaltySummary(): Flow<CloudLoyaltySummary> = dao.observeLoyaltySummary().map { entity ->
        CloudLoyaltySummary(
            id = "summary",
            userId = LOCAL_USER_ID,
            balance = entity?.balance ?: 0L,
            totalEarned = entity?.totalEarned ?: 0L,
            totalRedeemed = entity?.totalRedeemed ?: 0L
        )
    }

    fun observeLoyaltyTransactions(): Flow<List<CloudLoyaltyTransaction>> =
        dao.observeLoyaltyTransactions().map { list ->
            list.map {
                CloudLoyaltyTransaction(
                    id = it.id,
                    userId = LOCAL_USER_ID,
                    type = it.type,
                    points = it.points,
                    title = it.title,
                    orderNumber = it.orderNumber,
                    createdAt = Timestamp(Date(it.createdAt))
                )
            }
        }

    // Reviews
    fun observeReviews(): Flow<List<CloudProductReview>> = dao.observeReviews().map { list ->
        list.map {
            CloudProductReview(
                id = it.id,
                userId = it.userId,
                productId = it.productId,
                authorName = it.authorName,
                rating = it.rating.toLong(),
                comment = it.comment,
                createdAt = Timestamp(Date(it.createdAt))
            )
        }
    }

    suspend fun submitReview(productId: String, authorName: String, rating: Int, comment: String) {
        val reviewId = "rev_${productId}_$LOCAL_USER_ID"
        dao.upsertReview(
            LocalReviewEntity(
                id = reviewId,
                productId = productId,
                authorName = authorName.trim().ifEmpty { "عميل متجر الفشن" },
                rating = rating.coerceIn(1, 5),
                comment = comment.trim(),
                userId = LOCAL_USER_ID,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteReview(reviewId: String) {
        dao.deleteReview(reviewId)
    }

    // Subcategories (Dynamic CRUD merged with default seed)
    fun observeSubcategories(): Flow<List<StoreSubcategory>> =
        dao.observeSubcategoryOverrides().map { overrides ->
            mergeSubcategories(Phase1SeedData.defaultSubcategories, overrides)
        }

    suspend fun upsertSubcategory(
        id: String?,
        categoryId: CategoryId,
        title: String,
        sortOrder: Int
    ): String {
        val cleanId = id?.takeIf { it.isNotBlank() } ?: "sub_${UUID.randomUUID().toString().take(8)}"
        val isBundled = Phase1SeedData.defaultSubcategories.any { it.id == cleanId }
        dao.upsertSubcategory(
            SubcategoryEntity(
                id = cleanId,
                categoryId = categoryId.name,
                title = title.trim(),
                sortOrder = sortOrder,
                isDeleted = false,
                isCustom = !isBundled,
                updatedAt = System.currentTimeMillis()
            )
        )
        return cleanId
    }

    suspend fun deleteSubcategory(id: String) {
        val base = Phase1SeedData.defaultSubcategories.firstOrNull { it.id == id }
        if (base != null) {
            dao.upsertSubcategory(
                SubcategoryEntity(
                    id = base.id,
                    categoryId = base.categoryId.name,
                    title = base.title,
                    sortOrder = base.sortOrder,
                    isDeleted = true,
                    isCustom = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.hardDeleteSubcategory(id)
        }
    }

    // Discount Banners (Dynamic CRUD merged with default seed)
    private val initialBannerSeed: List<DiscountBannerItem> by lazy {
        Phase1SeedData.defaultDiscountBanners()
    }

    fun observeDiscountBanners(): Flow<List<DiscountBannerItem>> =
        dao.observeDiscountBannerOverrides().map { overrides ->
            mergeDiscountBanners(initialBannerSeed, overrides)
        }

    suspend fun upsertDiscountBanner(banner: DiscountBannerItem): String {
        val cleanId = banner.id.takeIf { it.isNotBlank() } ?: "bn_${UUID.randomUUID().toString().take(8)}"
        val existing = dao.getDiscountBannerOverride(cleanId)
        dao.upsertDiscountBanner(
            DiscountBannerEntity(
                id = cleanId,
                categoryId = banner.categoryId.name,
                title = banner.title.trim(),
                description = banner.description.trim(),
                configuredDiscountPercent = banner.configuredDiscountPercent.coerceIn(0, 95),
                imagePath = banner.imagePath ?: existing?.imagePath,
                colorPreset = banner.colorPreset,
                startDateMillis = banner.startDateMillis,
                endDateMillis = banner.endDateMillis,
                isEnabled = banner.isEnabled,
                showInMainBanner = banner.showInMainBanner,
                sortOrder = banner.sortOrder,
                isDeleted = false,
                updatedAt = System.currentTimeMillis()
            )
        )
        return cleanId
    }

    suspend fun deleteDiscountBanner(id: String) {
        val base = initialBannerSeed.firstOrNull { it.id == id }
        if (base != null) {
            dao.upsertDiscountBanner(
                DiscountBannerEntity(
                    id = base.id,
                    categoryId = base.categoryId.name,
                    title = base.title,
                    description = base.description,
                    configuredDiscountPercent = base.configuredDiscountPercent,
                    imagePath = base.imagePath,
                    colorPreset = base.colorPreset,
                    startDateMillis = base.startDateMillis,
                    endDateMillis = base.endDateMillis,
                    isEnabled = false,
                    showInMainBanner = false,
                    sortOrder = base.sortOrder,
                    isDeleted = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.hardDeleteDiscountBanner(id)
        }
    }

    suspend fun swapDiscountBannerOrders(first: DiscountBannerItem, second: DiscountBannerItem) {
        upsertDiscountBanner(first.copy(sortOrder = second.sortOrder))
        upsertDiscountBanner(second.copy(sortOrder = first.sortOrder))
    }

    // Transport Services (Dedicated service records — NOT traditional products)
    fun observeTransportServices(): Flow<List<TransportService>> =
        dao.observeTransportOverrides().map { overrides ->
            mergeTransportServices(Phase1SeedData.defaultTransportServices, overrides)
        }

    suspend fun upsertTransportService(service: TransportService): String {
        val cleanId = service.id.takeIf { it.isNotBlank() } ?: "tr_${UUID.randomUUID().toString().take(8)}"
        dao.upsertTransportService(
            TransportServiceEntity(
                id = cleanId,
                subcategoryId = service.subcategoryId,
                providerName = service.providerName.trim(),
                vehicleType = service.vehicleType.trim(),
                route = service.route.trim(),
                phone = service.phone.trim(),
                tripPrice = service.tripPrice.coerceAtLeast(0.0),
                scheduleNote = service.scheduleNote.trim(),
                isAvailable = service.isAvailable,
                isDeleted = false,
                updatedAt = System.currentTimeMillis()
            )
        )
        return cleanId
    }

    suspend fun deleteTransportService(id: String) {
        val base = Phase1SeedData.defaultTransportServices.firstOrNull { it.id == id }
        if (base != null) {
            dao.upsertTransportService(
                TransportServiceEntity(
                    id = base.id,
                    subcategoryId = base.subcategoryId,
                    providerName = base.providerName,
                    vehicleType = base.vehicleType,
                    route = base.route,
                    phone = base.phone,
                    tripPrice = base.tripPrice,
                    scheduleNote = base.scheduleNote,
                    isAvailable = false,
                    isDeleted = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.hardDeleteTransportService(id)
        }
    }

    // Category Managers (RBAC)
    fun observeCategoryManagers(): Flow<List<CategoryManager>> =
        dao.observeCategoryManagers().map { list -> list.map { it.toDomain() } }

    suspend fun upsertCategoryManager(
        manager: CategoryManager,
        rawAccessCode: String? = null
    ): String {
        val cleanId = manager.id.takeIf { it.isNotBlank() } ?: "mgr_${UUID.randomUUID().toString().take(8)}"
        val existing = dao.getCategoryManager(cleanId)
        val computedHash = when {
            !rawAccessCode.isNullOrBlank() -> AdminAuthHelper.hashSecret(rawAccessCode)
            manager.accessCodeHash.isNotBlank() -> manager.accessCodeHash
            else -> existing?.accessCodeHash.orEmpty()
        }
        dao.upsertCategoryManager(
            CategoryManagerEntity(
                id = cleanId,
                displayName = manager.displayName.trim(),
                email = manager.email.trim().lowercase(),
                role = manager.role.name,
                assignedCategoriesCsv = manager.assignedCategories.joinToString(CSV_SEP) { it.name },
                canManageDiscounts = manager.canManageDiscounts,
                canManageSubcategories = manager.canManageSubcategories,
                canManageOrders = manager.canManageOrders,
                isActive = manager.isActive,
                accessCodeHash = computedHash,
                cloudLinked = manager.cloudLinked,
                updatedAt = System.currentTimeMillis()
            )
        )
        return cleanId
    }

    suspend fun deleteCategoryManager(id: String) {
        dao.deleteCategoryManager(id)
    }

    suspend fun findActiveManagerByAccessCode(input: String): CategoryManager? {
        if (input.isBlank()) return null
        return dao.getAllCategoryManagersOnce()
            .firstOrNull { it.isActive && AdminAuthHelper.verifyHash(input, it.accessCodeHash) }
            ?.toDomain()
    }

    suspend fun getAllManagedProductsOnce(): List<Product> =
        observeAllManagedAndCatalogProducts().first()

    suspend fun getAllSubcategoriesOnce(): List<StoreSubcategory> =
        observeSubcategories().first()

    suspend fun getAllDiscountBannersOnce(): List<DiscountBannerItem> =
        observeDiscountBanners().first()

    suspend fun getAllTransportServicesOnce(): List<TransportService> =
        observeTransportServices().first()

    suspend fun getAllManagersOnce(): List<CategoryManager> =
        observeCategoryManagers().first()

    private fun CategoryManagerEntity.toDomain(): CategoryManager {
        val cats = assignedCategoriesCsv
            .split(CSV_SEP)
            .mapNotNull { raw -> CategoryId.entries.firstOrNull { it.name == raw.trim() } }
            .toSet()
        return CategoryManager(
            id = id,
            displayName = displayName,
            email = email,
            role = AdminRole.fromKey(role),
            assignedCategories = cats,
            canManageDiscounts = canManageDiscounts,
            canManageSubcategories = canManageSubcategories,
            canManageOrders = canManageOrders,
            isActive = isActive,
            accessCodeHash = accessCodeHash,
            cloudLinked = cloudLinked,
            updatedAt = updatedAt
        )
    }

    companion object {
        const val LOCAL_USER_ID = "local_customer"
        const val KEY_DEFAULT_WHATSAPP = "default_whatsapp_number"
        const val KEY_TELEGRAM_PROXY_URL = "telegram_proxy_url"
        private const val CSV_SEP = "||"

        fun mergeCatalogWithOverrides(
            baseCatalog: List<Product>,
            overrides: List<ProductOverrideEntity>
        ): List<Product> {
            val overrideMap = overrides.associateBy { it.id }
            val customProducts = overrides
                .filter { !it.isDeleted && baseCatalog.none { base -> base.id == it.id } }
                .map { it.toDomain() }

            val mergedBase = baseCatalog.mapNotNull { base ->
                val override = overrideMap[base.id]
                when {
                    override == null -> base
                    override.isDeleted -> null
                    else -> override.toDomain()
                }
            }
            return customProducts + mergedBase
        }

        private fun ProductOverrideEntity.toDomain(): Product {
            val cat = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES
            val art = ProductArtType.entries.firstOrNull { it.name == artType } ?: ProductArtType.CLOTHES_TSHIRT
            return Product(
                id = id,
                categoryId = cat,
                title = title,
                subtitle = subtitle,
                description = description,
                merchant = merchant,
                price = price,
                oldPrice = oldPrice,
                rating = rating,
                reviewCount = reviewCount,
                artType = art,
                variants = variantsCsv.split(CSV_SEP).map { it.trim() }.filter { it.isNotEmpty() },
                colors = colorsCsv.split(CSV_SEP).map { it.trim() }.filter { it.isNotEmpty() },
                stockQty = stockQty,
                isFeaturedOffer = featuredOffer,
                isBestSeller = bestSeller,
                managedInCloud = !imageUrl.isNullOrBlank() || !telegramFileId.isNullOrBlank(),
                imagePath = imagePath,
                isVisible = isVisible,
                isCustom = isCustom,
                subcategoryId = subcategoryId ?: Phase1SeedData.defaultSubcategoryByProductId[id],
                requiresPrescription = requiresPrescription,
                imageUrl = imageUrl,
                telegramFileId = telegramFileId,
                whatsappNumber = whatsappNumber
            )
        }

        private fun mergeSubcategories(
            base: List<StoreSubcategory>,
            overrides: List<SubcategoryEntity>
        ): List<StoreSubcategory> {
            val map = overrides.associateBy { it.id }
            val mergedBase = base.mapNotNull { item ->
                val ov = map[item.id]
                when {
                    ov == null -> item
                    ov.isDeleted -> null
                    else -> ov.toDomain()
                }
            }
            val custom = overrides
                .filter { !it.isDeleted && base.none { b -> b.id == it.id } }
                .map { it.toDomain() }
            return (mergedBase + custom).sortedWith(compareBy({ it.categoryId.ordinal }, { it.sortOrder }, { it.title }))
        }

        private fun SubcategoryEntity.toDomain(): StoreSubcategory = StoreSubcategory(
            id = id,
            categoryId = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES,
            title = title,
            sortOrder = sortOrder,
            isCustom = isCustom
        )

        private fun mergeDiscountBanners(
            base: List<DiscountBannerItem>,
            overrides: List<DiscountBannerEntity>
        ): List<DiscountBannerItem> {
            val map = overrides.associateBy { it.id }
            val mergedBase = base.mapNotNull { item ->
                val ov = map[item.id]
                when {
                    ov == null -> item
                    ov.isDeleted -> null
                    else -> ov.toDomain()
                }
            }
            val custom = overrides
                .filter { !it.isDeleted && base.none { b -> b.id == it.id } }
                .map { it.toDomain() }
            return (mergedBase + custom).sortedBy { it.sortOrder }
        }

        private fun DiscountBannerEntity.toDomain(): DiscountBannerItem = DiscountBannerItem(
            id = id,
            categoryId = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES,
            title = title,
            description = description,
            configuredDiscountPercent = configuredDiscountPercent,
            imagePath = imagePath,
            colorPreset = colorPreset,
            startDateMillis = startDateMillis,
            endDateMillis = endDateMillis,
            isEnabled = isEnabled,
            showInMainBanner = showInMainBanner,
            sortOrder = sortOrder
        )

        private fun mergeTransportServices(
            base: List<TransportService>,
            overrides: List<TransportServiceEntity>
        ): List<TransportService> {
            val map = overrides.associateBy { it.id }
            val mergedBase = base.mapNotNull { item ->
                val ov = map[item.id]
                when {
                    ov == null -> item
                    ov.isDeleted -> null
                    else -> ov.toDomain()
                }
            }
            val custom = overrides
                .filter { !it.isDeleted && base.none { b -> b.id == it.id } }
                .map { it.toDomain() }
            return custom + mergedBase
        }

        private fun TransportServiceEntity.toDomain(): TransportService = TransportService(
            id = id,
            subcategoryId = subcategoryId,
            providerName = providerName,
            vehicleType = vehicleType,
            route = route,
            phone = phone,
            tripPrice = tripPrice,
            scheduleNote = scheduleNote,
            isAvailable = isAvailable
        )

        private fun Product.toOverrideEntity(isVisible: Boolean, isDeleted: Boolean): ProductOverrideEntity =
            ProductOverrideEntity(
                id = id,
                categoryId = categoryId.name,
                title = title,
                subtitle = subtitle,
                description = description,
                merchant = merchant,
                price = price,
                oldPrice = oldPrice,
                stockQty = stockQty,
                artType = artType.name,
                imagePath = imagePath,
                variantsCsv = variants.joinToString(CSV_SEP),
                colorsCsv = colors.joinToString(CSV_SEP),
                featuredOffer = isFeaturedOffer,
                bestSeller = isBestSeller,
                isVisible = isVisible,
                isDeleted = isDeleted,
                isCustom = isCustom,
                rating = rating,
                reviewCount = reviewCount,
                updatedAt = System.currentTimeMillis(),
                subcategoryId = subcategoryId,
                requiresPrescription = requiresPrescription,
                imageUrl = imageUrl,
                whatsappNumber = whatsappNumber,
                telegramFileId = telegramFileId
            )

        private fun LocalOrderEntity.toCloudOrder(): CloudOrder = CloudOrder(
            id = id,
            userId = LOCAL_USER_ID,
            orderNumber = orderNumber,
            customerName = customerName,
            customerPhone = customerPhone,
            deliveryAddress = deliveryAddress,
            deliveryNotes = deliveryNotes,
            paymentMethod = paymentMethod,
            promoCode = promoCode,
            subtotal = subtotal,
            discountAmount = discountAmount,
            deliveryFee = deliveryFee,
            totalAmount = totalAmount,
            itemCount = itemCount.toLong(),
            itemsSummary = itemsSummary,
            loyaltyPointsRedeemed = loyaltyPointsRedeemed.toLong(),
            loyaltyDiscountAmount = loyaltyDiscountAmount,
            loyaltyPointsEarned = loyaltyPointsEarned.toLong(),
            status = status,
            createdAt = Timestamp(Date(createdAt)),
            updatedAt = Timestamp(Date(createdAt))
        )
    }
}
