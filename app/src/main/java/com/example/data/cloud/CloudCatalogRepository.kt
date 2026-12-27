package com.example.data.cloud

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.AdminRole
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.DiscountBannerItem
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.StoreSubcategory
import com.example.data.model.TransportService
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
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

@Keep
@IgnoreExtraProperties
data class CloudAdminAccount(
    @DocumentId val id: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = AdminRole.CATEGORY_MANAGER.name,
    val assignedCategories: List<String> = emptyList(),
    val canManageDiscounts: Boolean = false,
    val canManageSubcategories: Boolean = true,
    val canManageOrders: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): CategoryManager = CategoryManager(
        id = id,
        displayName = displayName,
        email = email,
        role = AdminRole.fromKey(role),
        assignedCategories = assignedCategories
            .mapNotNull { raw -> CategoryId.entries.firstOrNull { it.name == raw } }
            .toSet(),
        canManageDiscounts = canManageDiscounts,
        canManageSubcategories = canManageSubcategories,
        canManageOrders = canManageOrders,
        isActive = active,
        cloudLinked = true
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCatalogProduct(
    @DocumentId val id: String = "",
    val categoryId: String = CategoryId.CLOTHES.name,
    val subcategoryId: String? = null,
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
    val rating: Double = 4.9,
    val reviewCount: Long = 1L,
    val requiresPrescription: Boolean = false,
    val visible: Boolean = true,
    val imageUrl: String? = null,
    val telegramFileId: String? = null,
    val whatsappNumber: String? = null,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): Product = Product(
        id = id,
        categoryId = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES,
        title = title,
        subtitle = subtitle,
        description = description,
        merchant = merchant,
        price = price,
        oldPrice = oldPrice,
        rating = rating,
        reviewCount = reviewCount.toInt(),
        artType = ProductArtType.entries.firstOrNull { it.name == artType } ?: ProductArtType.CLOTHES_TSHIRT,
        variants = variants,
        colors = colors,
        stockQty = stockQty.toInt(),
        isFeaturedOffer = featuredOffer,
        isBestSeller = bestSeller,
        managedInCloud = true,
        isVisible = visible,
        subcategoryId = subcategoryId,
        requiresPrescription = requiresPrescription,
        imageUrl = imageUrl?.takeIf { it.isNotBlank() },
        telegramFileId = telegramFileId?.takeIf { it.isNotBlank() },
        whatsappNumber = whatsappNumber?.takeIf { it.isNotBlank() }
    )
}

@Keep
@IgnoreExtraProperties
data class CloudStoreWhatsAppSettings(
    val defaultNumber: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCatalogSubcategory(
    @DocumentId val id: String = "",
    val categoryId: String = CategoryId.CLOTHES.name,
    val title: String = "",
    val sortOrder: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): StoreSubcategory = StoreSubcategory(
        id = id,
        categoryId = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES,
        title = title,
        sortOrder = sortOrder.toInt(),
        isCustom = true
    )
}

@Keep
@IgnoreExtraProperties
data class CloudDiscountBanner(
    @DocumentId val id: String = "",
    val categoryId: String = CategoryId.CLOTHES.name,
    val title: String = "",
    val description: String = "",
    val configuredDiscountPercent: Long = 0L,
    val colorPreset: String = "orange",
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    val enabled: Boolean = true,
    val showInMainBanner: Boolean = true,
    val sortOrder: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): DiscountBannerItem = DiscountBannerItem(
        id = id,
        categoryId = CategoryId.entries.firstOrNull { it.name == categoryId } ?: CategoryId.CLOTHES,
        title = title,
        description = description,
        configuredDiscountPercent = configuredDiscountPercent.toInt(),
        imagePath = null,
        colorPreset = colorPreset,
        startDateMillis = startDateMillis,
        endDateMillis = endDateMillis,
        isEnabled = enabled,
        showInMainBanner = showInMainBanner,
        sortOrder = sortOrder.toInt()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudTransportService(
    @DocumentId val id: String = "",
    val subcategoryId: String = "",
    val providerName: String = "",
    val vehicleType: String = "",
    val route: String = "",
    val phone: String = "",
    val tripPrice: Double = 0.0,
    val scheduleNote: String = "",
    val available: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): TransportService = TransportService(
        id = id,
        subcategoryId = subcategoryId,
        providerName = providerName,
        vehicleType = vehicleType,
        route = route,
        phone = phone,
        tripPrice = tripPrice,
        scheduleNote = scheduleNote,
        isAvailable = available
    )
}

/**
 * Multi-user shared catalog and RBAC repository backed by the named Firestore database.
 * Customers continue browsing seamlessly offline via Room cache; authenticated admins
 * and category managers sync changes to Firestore under server-enforced RBAC rules.
 */
class CloudCatalogRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        initFirestoreSafely(context.applicationContext)
    )

    companion object {
        private const val TAG = "CloudCatalogRepo"

        private fun ensureFirebaseInitialized(appContext: Context) {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                val app = FirebaseApp.initializeApp(appContext)
                if (app == null) {
                    val hasAppId = appContext.resources.getIdentifier(
                        "google_app_id",
                        "string",
                        appContext.packageName
                    ) != 0
                    val msg = if (!hasAppId) {
                        "ملف إعدادات Firebase (google-services.json) غير مدمج في نسخة الـ APK هذه."
                    } else {
                        "تعذر تهيئة Firebase على هذا الجهاز."
                    }
                    throw IllegalStateException(msg)
                }
            }
        }

        private fun initFirestoreSafely(appContext: Context): FirebaseFirestore {
            ensureFirebaseInitialized(appContext)
            val dbId = appContext.getString(R.string.firestore_database_id)
            if (dbId.isBlank()) {
                throw IllegalStateException("معرّف قاعدة البيانات السحابية غير موجود في إعدادات التطبيق.")
            }
            return FirebaseFirestore.getInstance(dbId)
        }

        fun createSafely(context: Context): Pair<CloudCatalogRepository?, String?> {
            return try {
                CloudCatalogRepository(context) to null
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize CloudCatalogRepository", e)
                null to (e.message ?: "تعذر تهيئة الخدمات السحابية في هذه النسخة.")
            }
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً للمزامنة السحابية")

    fun currentUserUid(): String? = auth.currentUser?.uid
    fun currentUserEmail(): String? = auth.currentUser?.email
    fun isCurrentUserEmailVerified(): Boolean = auth.currentUser?.isEmailVerified == true

    suspend fun getFreshIdToken(forceRefresh: Boolean = false): String? = try {
        auth.currentUser?.getIdToken(forceRefresh)?.await()?.token
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Failed to retrieve Firebase ID token", e)
        null
    }

    fun observeCatalogProducts(): Flow<List<Product>> = observeCollection(
        path = "catalogProducts",
        mapper = { snap ->
            snap.toObjects(CloudCatalogProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    fun observeCatalogSubcategories(): Flow<List<StoreSubcategory>> = observeCollection(
        path = "catalogSubcategories",
        mapper = { snap ->
            snap.toObjects(CloudCatalogSubcategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    fun observeDiscountBanners(): Flow<List<DiscountBannerItem>> = observeCollection(
        path = "discountBanners",
        mapper = { snap ->
            snap.toObjects(CloudDiscountBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    fun observeTransportServices(): Flow<List<TransportService>> = observeCollection(
        path = "transportServices",
        mapper = { snap ->
            snap.toObjects(CloudTransportService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchMyAdminAccount(): Result<CategoryManager?> {
        val uid = auth.currentUser?.uid ?: return Result.success(null)
        val path = "admins/$uid"
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            val acct = snap.toObject(CloudAdminAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(acct?.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllCatalogProducts(): Result<List<Product>> = fetchCollection(
        path = "catalogProducts",
        mapper = { snap ->
            snap.toObjects(CloudCatalogProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchAllSubcategories(): Result<List<StoreSubcategory>> = fetchCollection(
        path = "catalogSubcategories",
        mapper = { snap ->
            snap.toObjects(CloudCatalogSubcategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchAllDiscountBanners(): Result<List<DiscountBannerItem>> = fetchCollection(
        path = "discountBanners",
        mapper = { snap ->
            snap.toObjects(CloudDiscountBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchAllTransportServices(): Result<List<TransportService>> = fetchCollection(
        path = "transportServices",
        mapper = { snap ->
            snap.toObjects(CloudTransportService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchAllAdminAccounts(): Result<List<CategoryManager>> = fetchCollection(
        path = "admins",
        mapper = { snap ->
            snap.toObjects(CloudAdminAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toDomain() }
        }
    )

    suspend fun fetchDefaultWhatsAppNumber(): Result<String?> {
        val path = "storeSettings/whatsapp"
        return try {
            val snap = db.collection("storeSettings").document("whatsapp").get().await()
            val number = snap.getString("defaultNumber")?.trim()?.takeIf { it.isNotEmpty() }
            Result.success(number)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeDefaultWhatsAppNumber(): Flow<String?> = flow {
        emitAll(
            db.collection("storeSettings").document("whatsapp")
                .snapshots()
                .map { snap -> snap.getString("defaultNumber")?.trim()?.takeIf { it.isNotEmpty() } }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(null)
                }
        )
    }

    suspend fun upsertDefaultWhatsAppNumber(normalizedNumber: String): Result<Unit> {
        val path = "storeSettings/whatsapp"
        return try {
            val uid = requireUserId()
            val clean = normalizedNumber.filter { it in '0'..'9' }
            require(clean.length in 8..20) { "رقم واتساب غير صالح" }
            val ref = db.collection("storeSettings").document("whatsapp")
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any>(
                "defaultNumber" to clean,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchTelegramProxyUrl(): Result<String?> {
        val path = "storeSettings/telegram"
        return try {
            val snap = db.collection("storeSettings").document("telegram").get().await()
            val url = snap.getString("proxyUrl")?.trim()?.trimEnd('/')?.takeIf { it.startsWith("https://") }
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeTelegramProxyUrl(): Flow<String?> = flow {
        emitAll(
            db.collection("storeSettings").document("telegram")
                .snapshots()
                .map { snap -> snap.getString("proxyUrl")?.trim()?.trimEnd('/')?.takeIf { it.startsWith("https://") } }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(null)
                }
        )
    }

    suspend fun upsertTelegramProxyUrl(cleanHttpsUrl: String): Result<Unit> {
        val path = "storeSettings/telegram"
        return try {
            val uid = requireUserId()
            val normalized = cleanHttpsUrl.trim().trimEnd('/')
            require(normalized.startsWith("https://") && normalized.length <= 500) {
                "رابط وسيط تيليجرام يجب أن يبدأ بـ https://"
            }
            val ref = db.collection("storeSettings").document("telegram")
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any>(
                "proxyUrl" to normalized,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCatalogProduct(product: Product): Result<Unit> {
        val docId = safeDocId(product.id)
        val path = "catalogProducts/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("catalogProducts").document(docId)
            val existing = ref.get().await()
            val base = mutableMapOf<String, Any?>(
                "categoryId" to product.categoryId.name,
                "subcategoryId" to product.subcategoryId?.takeIf { it.isNotBlank() }?.take(128),
                "title" to product.title.trim().take(120),
                "subtitle" to product.subtitle.trim().take(180),
                "description" to product.description.trim().take(1200),
                "merchant" to product.merchant.trim().ifEmpty { "متجر الفشن" }.take(120),
                "price" to product.price.coerceIn(0.01, 1000000.0),
                "oldPrice" to product.oldPrice?.takeIf { it > 0 && it <= 1000000 },
                "stockQty" to product.stockQty.coerceIn(0, 100000).toLong(),
                "artType" to product.artType.name,
                "variants" to product.variants.map { it.trim() }.filter { it.isNotEmpty() }.take(20),
                "colors" to product.colors.map { it.trim() }.filter { it.isNotEmpty() }.take(15),
                "featuredOffer" to product.isFeaturedOffer,
                "bestSeller" to product.isBestSeller,
                "requiresPrescription" to product.requiresPrescription,
                "visible" to product.isVisible,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanImageUrl = product.imageUrl?.trim()?.takeIf { it.startsWith("https://") }?.take(1000)
            if (cleanImageUrl != null) {
                base["imageUrl"] = cleanImageUrl
            } else if (existing.exists()) {
                base["imageUrl"] = FieldValue.delete()
            }
            val cleanTelegramFileId = product.telegramFileId?.trim()
                ?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{1,256}$")) }
            if (cleanTelegramFileId != null) {
                base["telegramFileId"] = cleanTelegramFileId
            } else if (existing.exists()) {
                base["telegramFileId"] = FieldValue.delete()
            }
            val cleanWhatsapp = product.whatsappNumber?.filter { it in '0'..'9' }?.take(25).orEmpty()
            if (cleanWhatsapp.isNotEmpty()) {
                base["whatsappNumber"] = cleanWhatsapp
            } else if (existing.exists()) {
                base["whatsappNumber"] = ""
            }
            if (existing.exists()) {
                ref.update(base.filterValues { it != null }).await()
            } else {
                base["rating"] = product.rating.coerceIn(0.0, 5.0)
                base["reviewCount"] = product.reviewCount.coerceAtLeast(0).toLong()
                base["createdAt"] = FieldValue.serverTimestamp()
                ref.set(base.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogProduct(productId: String): Result<Unit> {
        val docId = safeDocId(productId)
        val path = "catalogProducts/$docId"
        return try {
            requireUserId()
            db.collection("catalogProducts").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertSubcategory(sub: StoreSubcategory): Result<Unit> {
        val docId = safeDocId(sub.id)
        val path = "catalogSubcategories/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("catalogSubcategories").document(docId)
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any>(
                "categoryId" to sub.categoryId.name,
                "title" to sub.title.trim().take(100),
                "sortOrder" to sub.sortOrder.coerceIn(0, 10000).toLong(),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertDiscountBanner(banner: DiscountBannerItem): Result<Unit> {
        val docId = safeDocId(banner.id)
        val path = "discountBanners/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("discountBanners").document(docId)
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any?>(
                "categoryId" to banner.categoryId.name,
                "title" to banner.title.trim().take(120),
                "description" to banner.description.trim().take(240),
                "configuredDiscountPercent" to banner.configuredDiscountPercent.coerceIn(0, 95).toLong(),
                "colorPreset" to banner.colorPreset.take(40),
                "startDateMillis" to banner.startDateMillis,
                "endDateMillis" to banner.endDateMillis.coerceAtLeast(banner.startDateMillis),
                "enabled" to banner.isEnabled,
                "showInMainBanner" to banner.showInMainBanner,
                "sortOrder" to banner.sortOrder.coerceIn(0, 10000).toLong(),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload.filterValues { it != null }).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTransportService(service: TransportService): Result<Unit> {
        val docId = safeDocId(service.id)
        val path = "transportServices/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("transportServices").document(docId)
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any?>(
                "subcategoryId" to service.subcategoryId.take(128),
                "providerName" to service.providerName.trim().take(120),
                "vehicleType" to service.vehicleType.trim().take(80),
                "route" to service.route.trim().take(200),
                "phone" to service.phone.trim().take(30),
                "tripPrice" to service.tripPrice.coerceIn(0.0, 100000.0),
                "scheduleNote" to service.scheduleNote.trim().take(200),
                "available" to service.isAvailable,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload.filterValues { it != null }).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAdminAccount(manager: CategoryManager): Result<Unit> {
        val docId = safeDocId(manager.id)
        val path = "admins/$docId"
        return try {
            requireUserId()
            val ref = db.collection("admins").document(docId)
            val existing = ref.get().await()
            val payload = mutableMapOf<String, Any?>(
                "displayName" to manager.displayName.trim().take(100),
                "email" to manager.email.trim().lowercase().takeIf { it.isNotBlank() }?.take(160),
                "role" to manager.role.name,
                "assignedCategories" to manager.assignedCategories.map { it.name }.take(21),
                "canManageDiscounts" to manager.canManageDiscounts,
                "canManageSubcategories" to manager.canManageSubcategories,
                "canManageOrders" to manager.canManageOrders,
                "active" to manager.isActive,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(payload.filterValues { it != null }).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun <T> observeCollection(
        path: String,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>
    ): Flow<List<T>> = flow {
        val expectedUid = auth.currentUser?.uid
        if (expectedUid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(path)
                .snapshots()
                .map(mapper)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    private suspend fun <T> fetchCollection(
        path: String,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>
    ): Result<List<T>> = try {
        val snap = db.collection(path).get().await()
        Result.success(mapper(snap))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, path)
        Result.failure(e)
    }
}
