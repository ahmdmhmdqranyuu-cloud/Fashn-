package com.example.data.local

import com.example.data.CatalogData
import com.example.data.cloud.CloudCartItem
import com.example.data.cloud.CloudLoyaltySummary
import com.example.data.cloud.CloudLoyaltyTransaction
import com.example.data.cloud.CloudNotification
import com.example.data.cloud.CloudOrder
import com.example.data.cloud.CloudProductReview
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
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
        isVisible: Boolean
    ): String {
        val cleanId = productId?.takeIf { it.isNotBlank() } ?: "custom_${UUID.randomUUID().toString().take(8)}"
        val existingOverride = dao.getProductOverride(cleanId)
        val isBundled = CatalogData.productById(cleanId) != null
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
            imagePath = imagePath ?: existingOverride?.imagePath,
            variantsCsv = variants.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
            colorsCsv = colors.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(CSV_SEP),
            featuredOffer = featuredOffer,
            bestSeller = bestSeller,
            isVisible = isVisible,
            isDeleted = false,
            isCustom = existingOverride?.isCustom ?: !isBundled,
            rating = existingOverride?.rating ?: CatalogData.productById(cleanId)?.rating ?: 4.9,
            reviewCount = existingOverride?.reviewCount ?: CatalogData.productById(cleanId)?.reviewCount ?: 1,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertProductOverride(entity)
        return cleanId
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

    companion object {
        const val LOCAL_USER_ID = "local_customer"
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
                managedInCloud = false,
                imagePath = imagePath,
                isVisible = isVisible,
                isCustom = isCustom
            )
        }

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
                updatedAt = System.currentTimeMillis()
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
