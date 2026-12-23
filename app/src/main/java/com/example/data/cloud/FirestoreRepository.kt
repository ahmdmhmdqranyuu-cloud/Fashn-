package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

@Keep
@IgnoreExtraProperties
data class CloudProduct(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryId: String = CategoryId.CLOTHES.name,
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val merchant: String = "متجر الفشن",
    val price: Double = 0.0,
    val oldPrice: Double? = null,
    val stockQty: Long = 10L,
    val artType: String = ProductArtType.CLOTHES_TSHIRT.name,
    val variants: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val featuredOffer: Boolean = false,
    val bestSeller: Boolean = false,
    val rating: Double = 4.8,
    val reviewCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): Product {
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
            reviewCount = reviewCount.toInt(),
            artType = art,
            variants = variants,
            colors = colors,
            stockQty = stockQty.toInt(),
            isFeaturedOffer = featuredOffer,
            isBestSeller = bestSeller,
            managedInCloud = true
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudCartItem(
    @DocumentId val key: String = "",
    val userId: String = "",
    val productId: String = "",
    val selectedVariant: String = "",
    val selectedColor: String = "",
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFavorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val deliveryNotes: String = "",
    val paymentMethod: String = "",
    val promoCode: String = "",
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val totalAmount: Double = 0.0,
    val itemCount: Long = 1L,
    val itemsSummary: String = "",
    val loyaltyPointsRedeemed: Long = 0L,
    val loyaltyDiscountAmount: Double = 0.0,
    val loyaltyPointsEarned: Long = 0L,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun trackingStageIndex(): Int = when (status) {
        "AWAITING_WHATSAPP", "PENDING", "PREPARING" -> 0
        "ON_THE_WAY" -> 1
        "DELIVERED" -> 2
        else -> -1
    }

    fun statusArabic(): String = when (status) {
        "AWAITING_WHATSAPP" -> "بانتظار إرسال واتساب"
        "PENDING", "PREPARING" -> "قيد المعالجة"
        "ON_THE_WAY" -> "في الطريق"
        "DELIVERED" -> "تم التوصيل"
        "CANCELLED" -> "ملغي"
        else -> "قيد المعالجة"
    }
}

@Keep
@IgnoreExtraProperties
data class CloudProductReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "OFFER", // OFFER | ORDER | LOYALTY
    val title: String = "",
    val body: String = "",
    val orderNumber: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLoyaltySummary(
    @DocumentId val id: String = "summary",
    val userId: String = "",
    val balance: Long = 0L,
    val totalEarned: Long = 0L,
    val totalRedeemed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun tierName(): String = when {
        totalEarned >= 1000 -> "ماسي"
        totalEarned >= 500 -> "ذهبي"
        totalEarned >= 200 -> "فضي"
        else -> "برونزي"
    }

    fun nextTierTarget(): Long = when {
        totalEarned >= 1000 -> 1000L
        totalEarned >= 500 -> 1000L
        totalEarned >= 200 -> 500L
        else -> 200L
    }

    fun nextTierName(): String = when {
        totalEarned >= 1000 -> "أعلى مستوى"
        totalEarned >= 500 -> "ماسي"
        totalEarned >= 200 -> "ذهبي"
        else -> "فضي"
    }
}

@Keep
@IgnoreExtraProperties
data class CloudLoyaltyTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "EARN", // EARN | REDEEM
    val points: Long = 0L,
    val title: String = "",
    val orderNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class LoyaltyRewardOption(
    val pointsRequired: Int,
    val discountEgp: Double,
    val label: String
)

object LoyaltyRules {
    const val EGP_PER_POINT = 10.0
    const val MIN_POINTS_PER_ORDER = 10
    val rewardOptions = listOf(
        LoyaltyRewardOption(100, 25.0, "خصم 25 ج.م"),
        LoyaltyRewardOption(200, 50.0, "خصم 50 ج.م"),
        LoyaltyRewardOption(400, 100.0, "خصم 100 ج.م"),
        LoyaltyRewardOption(600, 150.0, "خصم 150 ج.م")
    )

    fun pointsEarnedForOrder(subtotalAfterDiscounts: Double): Int {
        return (subtotalAfterDiscounts / EGP_PER_POINT).toInt().coerceAtLeast(MIN_POINTS_PER_ORDER)
    }
}

fun safeDocId(raw: String): String {
    val sanitized = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    if (sanitized.isNotEmpty() && sanitized.length <= 100 && sanitized == raw) {
        return sanitized
    }
    val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
    val hex = digest.joinToString("") { "%02x".format(it) }.take(24)
    return "k_$hex"
}

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProducts(userId: String): Flow<List<CloudProduct>> = flow {
        val path = "users/$userId/products"
        emitAll(
            userDoc(userId).collection("products")
                .snapshots()
                .map { snap -> snap.toObjects(CloudProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCart(userId: String): Flow<List<CloudCartItem>> = flow {
        val path = "users/$userId/cart"
        emitAll(
            userDoc(userId).collection("cart")
                .snapshots()
                .map { snap -> snap.toObjects(CloudCartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<CloudFavorite>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            userDoc(userId).collection("favorites")
                .snapshots()
                .map { snap -> snap.toObjects(CloudFavorite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOrders(userId: String): Flow<List<CloudOrder>> = flow {
        val path = "users/$userId/orders"
        emitAll(
            userDoc(userId).collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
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
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/products"
        return try {
            val uid = requireUserId()
            require(title.trim().isNotEmpty()) { "اسم المنتج مطلوب" }
            require(price > 0 && price <= 1000000) { "السعر يجب أن يكون أكبر من صفر" }

            val col = userDoc(uid).collection("products")
            val docRef = if (productId.isNullOrBlank()) col.document() else col.document(safeDocId(productId))
            docPath = docRef.path

            val safeVariants = variants.map { it.trim() }.filter { it.isNotEmpty() }.take(20)
            val safeColors = colors.map { it.trim() }.filter { it.isNotEmpty() }.take(15)

            if (productId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "categoryId" to categoryId.name,
                    "title" to title.trim().take(120),
                    "subtitle" to subtitle.trim().take(180),
                    "description" to description.trim().take(1200),
                    "merchant" to merchant.trim().ifEmpty { "متجر الفشن" }.take(120),
                    "price" to price,
                    "oldPrice" to oldPrice?.takeIf { it > 0 && it <= 1000000 },
                    "stockQty" to stockQty.coerceIn(0, 100000).toLong(),
                    "artType" to artType.name,
                    "variants" to safeVariants,
                    "colors" to safeColors,
                    "featuredOffer" to featuredOffer,
                    "bestSeller" to bestSeller,
                    "rating" to 4.9,
                    "reviewCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "categoryId" to categoryId.name,
                    "title" to title.trim().take(120),
                    "subtitle" to subtitle.trim().take(180),
                    "description" to description.trim().take(1200),
                    "merchant" to merchant.trim().ifEmpty { "متجر الفشن" }.take(120),
                    "price" to price,
                    "stockQty" to stockQty.coerceIn(0, 100000).toLong(),
                    "artType" to artType.name,
                    "variants" to safeVariants,
                    "colors" to safeColors,
                    "featuredOffer" to featuredOffer,
                    "bestSeller" to bestSeller,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (oldPrice != null && oldPrice > 0 && oldPrice <= 1000000) {
                    updates["oldPrice"] = oldPrice
                }
                docRef.update(updates.filterValues { it != null }).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (productId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/products/$productId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("products").document(safeDocId(productId))
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addToCart(
        productId: String,
        selectedVariant: String,
        selectedColor: String,
        quantityToAdd: Int
    ): Result<Unit> {
        val rawKey = "${productId}_${selectedVariant}_${selectedColor}"
        val cartKey = safeDocId(rawKey)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart/$cartKey"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("cart").document(cartKey)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val oldQty = (existing.getLong("quantity") ?: 0L).toInt()
                val newQty = (oldQty + quantityToAdd).coerceIn(1, 99).toLong()
                docRef.update(
                    mapOf(
                        "quantity" to newQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "productId" to productId.take(128),
                    "selectedVariant" to selectedVariant.ifBlank { "قياسي" }.take(60),
                    "selectedColor" to selectedColor.takeIf { it.isNotBlank() }?.take(40),
                    "quantity" to quantityToAdd.coerceIn(1, 99).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartKey: String, newQty: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart/$cartKey"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("cart").document(safeDocId(cartKey))
            docPath = docRef.path
            if (newQty <= 0) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQty.coerceIn(1, 99).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearCart(cartKeys: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val col = userDoc(uid).collection("cart")
            cartKeys.forEach { key ->
                batch.delete(col.document(safeDocId(key)))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean): Result<Unit> {
        val docId = safeDocId(productId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/favorites/$docId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("favorites").document(docId)
            docPath = docRef.path
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to productId.take(128),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitOrder(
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
        cartKeysToClear: List<String>,
        loyaltyPointsRedeemed: Int = 0,
        loyaltyDiscountAmount: Double = 0.0,
        loyaltyPointsEarned: Int = 0
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/orders"
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank()) { "الاسم مطلوب" }
            require(customerPhone.isNotBlank()) { "رقم الهاتف مطلوب" }
            require(deliveryAddress.isNotBlank()) { "عنوان التوصيل مطلوب" }

            val loyaltyRef = userDoc(uid).collection("loyalty").document("summary")
            val existingLoyaltySnap = loyaltyRef.get().await()
            val curBalance = existingLoyaltySnap.getLong("balance") ?: 0L
            val curEarned = existingLoyaltySnap.getLong("totalEarned") ?: 0L
            val curRedeemed = existingLoyaltySnap.getLong("totalRedeemed") ?: 0L
            val safeRedeemed = loyaltyPointsRedeemed.toLong().coerceIn(0L, curBalance)
            val safeEarned = loyaltyPointsEarned.toLong().coerceAtLeast(0L)
            val newBalance = (curBalance - safeRedeemed + safeEarned).coerceAtLeast(0L)
            val newEarned = (curEarned + safeEarned).coerceAtLeast(0L)
            val newRedeemed = (curRedeemed + safeRedeemed).coerceAtLeast(0L)

            val orderRef = userDoc(uid).collection("orders").document()
            docPath = orderRef.path
            val batch = db.batch()
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "orderNumber" to orderNumber.take(40),
                "customerName" to customerName.trim().take(100),
                "customerPhone" to customerPhone.trim().take(30),
                "deliveryAddress" to deliveryAddress.trim().take(250),
                "deliveryNotes" to deliveryNotes.trim().takeIf { it.isNotBlank() }?.take(300),
                "paymentMethod" to paymentMethod.take(60),
                "promoCode" to promoCode.trim().takeIf { it.isNotBlank() }?.take(30),
                "subtotal" to subtotal.coerceAtLeast(0.0),
                "discountAmount" to discountAmount.coerceAtLeast(0.0),
                "deliveryFee" to deliveryFee.coerceIn(0.0, 1000.0),
                "totalAmount" to totalAmount.coerceAtLeast(0.0),
                "itemCount" to itemCount.coerceIn(1, 999).toLong(),
                "itemsSummary" to itemsSummary.take(2000),
                "loyaltyPointsRedeemed" to safeRedeemed,
                "loyaltyDiscountAmount" to loyaltyDiscountAmount.coerceAtLeast(0.0),
                "loyaltyPointsEarned" to safeEarned,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            batch.set(orderRef, payload)

            // Atomic Loyalty Summary update
            if (existingLoyaltySnap.exists()) {
                batch.update(
                    loyaltyRef,
                    mapOf(
                        "balance" to newBalance,
                        "totalEarned" to newEarned,
                        "totalRedeemed" to newRedeemed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    loyaltyRef,
                    mapOf(
                        "userId" to uid,
                        "balance" to newBalance,
                        "totalEarned" to newEarned,
                        "totalRedeemed" to newRedeemed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Atomic Loyalty Ledger entries
            val txCol = userDoc(uid).collection("loyaltyTransactions")
            if (safeRedeemed > 0L) {
                batch.set(
                    txCol.document(),
                    mapOf(
                        "userId" to uid,
                        "type" to "REDEEM",
                        "points" to safeRedeemed,
                        "title" to "استبدال خصم في طلب #$orderNumber",
                        "orderNumber" to orderNumber.take(40),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (safeEarned > 0L) {
                batch.set(
                    txCol.document(),
                    mapOf(
                        "userId" to uid,
                        "type" to "EARN",
                        "points" to safeEarned,
                        "title" to "مكافأة طلب #$orderNumber",
                        "orderNumber" to orderNumber.take(40),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Atomic Order Confirmation Notification
            val notifRef = userDoc(uid).collection("notifications").document()
            val loyaltyNote = if (safeEarned > 0L) " وتم إضافة $safeEarned نقطة ولاء لحسابك!" else ""
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "type" to "ORDER",
                    "title" to "تم استلام طلبك #$orderNumber",
                    "body" to "طلبك الآن قيد المعالجة وسيتم تجهيزه للتوصيل سريعاً.$loyaltyNote",
                    "orderNumber" to orderNumber.take(40),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val cartCol = userDoc(uid).collection("cart")
            cartKeysToClear.forEach { key ->
                batch.delete(cartCol.document(safeDocId(key)))
            }
            batch.commit().await()
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/orders/$orderId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("orders").document(safeDocId(orderId))
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllReviews(currentUserId: String): Flow<List<CloudProductReview>> = flow {
        val path = "productReviews"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitProductReview(
        productId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(
            IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً")
        )
        val reviewId = safeDocId("rev_${productId}_${uid}")
        val docRef = db.collection("productReviews").document(reviewId)
        val docPath = docRef.path
        return try {
            val cleanAuthor = authorName.trim().ifEmpty { "عميل متجر الفشن" }.take(80)
            val cleanComment = comment.trim().take(600)
            require(cleanComment.isNotEmpty()) { "يرجى كتابة تعليقك على المنتج" }
            val safeRating = rating.coerceIn(1, 5).toLong()

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "authorName" to cleanAuthor,
                        "rating" to safeRating,
                        "comment" to cleanComment,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to productId.take(128),
                        "authorName" to cleanAuthor,
                        "rating" to safeRating,
                        "comment" to cleanComment,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProductReview(reviewId: String): Result<Unit> {
        val docRef = db.collection("productReviews").document(safeDocId(reviewId))
        val docPath = docRef.path
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeNotifications(userId: String): Flow<List<CloudNotification>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            userDoc(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addNotification(
        type: String,
        title: String,
        body: String,
        orderNumber: String = "",
        customDocId: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/notifications"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("notifications")
            val docRef = if (customDocId != null) col.document(safeDocId(customDocId)) else col.document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "type" to if (type in listOf("OFFER", "ORDER", "LOYALTY")) type else "OFFER",
                "title" to title.trim().take(140),
                "body" to body.trim().take(500),
                "orderNumber" to orderNumber.trim().takeIf { it.isNotBlank() }?.take(40),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("notifications").document(safeDocId(notificationId))
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        if (unreadIds.isEmpty()) return Result.success(Unit)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/notifications"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("notifications")
            val batch = db.batch()
            unreadIds.forEach { id ->
                batch.update(
                    col.document(safeDocId(id)),
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeLoyaltySummary(userId: String): Flow<CloudLoyaltySummary> = flow {
        val path = "users/$userId/loyalty/summary"
        emitAll(
            userDoc(userId).collection("loyalty").document("summary")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CloudLoyaltySummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: CloudLoyaltySummary(userId = userId)
                    } else {
                        CloudLoyaltySummary(userId = userId)
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLoyaltyTransactions(userId: String): Flow<List<CloudLoyaltyTransaction>> = flow {
        val path = "users/$userId/loyaltyTransactions"
        emitAll(
            userDoc(userId).collection("loyaltyTransactions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLoyaltyTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }
}
