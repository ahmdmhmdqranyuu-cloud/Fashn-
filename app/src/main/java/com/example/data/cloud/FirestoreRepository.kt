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
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusArabic(): String = when (status) {
        "PENDING" -> "تم الاستلام"
        "PREPARING" -> "قيد التجهيز"
        "DELIVERED" -> "تم التوصيل"
        "CANCELLED" -> "ملغي"
        else -> "قيد التجهيز"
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
        cartKeysToClear: List<String>
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/orders"
        return try {
            val uid = requireUserId()
            require(customerName.isNotBlank()) { "الاسم مطلوب" }
            require(customerPhone.isNotBlank()) { "رقم الهاتف مطلوب" }
            require(deliveryAddress.isNotBlank()) { "عنوان التوصيل مطلوب" }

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
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            batch.set(orderRef, payload)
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
}
