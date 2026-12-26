package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_user_profile")
data class LocalUserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val address: String,
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val consentAcceptedAt: Long = 0L,
    val policyVersion: String = ""
)

@Entity(tableName = "product_overrides")
data class ProductOverrideEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val merchant: String,
    val price: Double,
    val oldPrice: Double?,
    val stockQty: Int,
    val artType: String,
    val imagePath: String?,
    val variantsCsv: String,
    val colorsCsv: String,
    val featuredOffer: Boolean,
    val bestSeller: Boolean,
    val isVisible: Boolean = true,
    val isDeleted: Boolean = false,
    val isCustom: Boolean = false,
    val rating: Double = 4.9,
    val reviewCount: Int = 1,
    val updatedAt: Long = System.currentTimeMillis(),
    val subcategoryId: String? = null,
    val requiresPrescription: Boolean = false,
    val imageUrl: String? = null,
    val whatsappNumber: String? = null,
    val telegramFileId: String? = null
)

@Entity(tableName = "store_settings")
data class StoreSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subcategories")
data class SubcategoryEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val title: String,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val isCustom: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "discount_banners")
data class DiscountBannerEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val title: String,
    val description: String,
    val configuredDiscountPercent: Int,
    val imagePath: String? = null,
    val colorPreset: String = "orange",
    val startDateMillis: Long,
    val endDateMillis: Long,
    val isEnabled: Boolean = true,
    val showInMainBanner: Boolean = true,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transport_services")
data class TransportServiceEntity(
    @PrimaryKey val id: String,
    val subcategoryId: String,
    val providerName: String,
    val vehicleType: String,
    val route: String,
    val phone: String,
    val tripPrice: Double,
    val scheduleNote: String = "",
    val isAvailable: Boolean = true,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_managers")
data class CategoryManagerEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val email: String = "",
    val role: String = "CATEGORY_MANAGER",
    val assignedCategoriesCsv: String = "",
    val canManageDiscounts: Boolean = false,
    val canManageSubcategories: Boolean = true,
    val canManageOrders: Boolean = false,
    val isActive: Boolean = true,
    val accessCodeHash: String = "",
    val cloudLinked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_cart_items")
data class LocalCartItemEntity(
    @PrimaryKey val key: String,
    val productId: String,
    val selectedVariant: String,
    val selectedColor: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_favorites")
data class LocalFavoriteEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_orders")
data class LocalOrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryNotes: String,
    val paymentMethod: String,
    val promoCode: String,
    val subtotal: Double,
    val discountAmount: Double,
    val deliveryFee: Double,
    val totalAmount: Double,
    val itemCount: Int,
    val itemsSummary: String,
    val loyaltyPointsRedeemed: Int,
    val loyaltyDiscountAmount: Double,
    val loyaltyPointsEarned: Int,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_notifications")
data class LocalNotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val body: String,
    val orderNumber: String,
    val read: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_loyalty_summary")
data class LocalLoyaltySummaryEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Long = 0L,
    val totalEarned: Long = 0L,
    val totalRedeemed: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_loyalty_tx")
data class LocalLoyaltyTxEntity(
    @PrimaryKey val id: String,
    val type: String,
    val points: Long,
    val title: String,
    val orderNumber: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_reviews")
data class LocalReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface LocalStoreDao {
    // Profile
    @Query("SELECT * FROM local_user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<LocalUserProfileEntity?>

    @Query("SELECT * FROM local_user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): LocalUserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: LocalUserProfileEntity)

    @Query("DELETE FROM local_user_profile")
    suspend fun clearProfile()

    // Product Overrides & Custom Products
    @Query("SELECT * FROM product_overrides ORDER BY updatedAt DESC")
    fun observeProductOverrides(): Flow<List<ProductOverrideEntity>>

    @Query("SELECT * FROM product_overrides")
    suspend fun getAllProductOverridesOnce(): List<ProductOverrideEntity>

    @Query("SELECT * FROM product_overrides WHERE id = :id LIMIT 1")
    suspend fun getProductOverride(id: String): ProductOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProductOverride(entity: ProductOverrideEntity)

    @Query("UPDATE product_overrides SET isVisible = :visible, updatedAt = :now WHERE id = :id")
    suspend fun updateProductVisibility(id: String, visible: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE product_overrides SET isDeleted = 1, isVisible = 0, updatedAt = :now WHERE id = :id")
    suspend fun markProductDeleted(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM product_overrides WHERE id = :id")
    suspend fun hardDeleteProductOverride(id: String)

    // Cart
    @Query("SELECT * FROM local_cart_items ORDER BY addedAt DESC")
    fun observeCart(): Flow<List<LocalCartItemEntity>>

    @Query("SELECT * FROM local_cart_items WHERE `key` = :key LIMIT 1")
    suspend fun getCartItem(key: String): LocalCartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: LocalCartItemEntity)

    @Query("UPDATE local_cart_items SET quantity = :quantity WHERE `key` = :key")
    suspend fun updateCartQuantity(key: String, quantity: Int)

    @Query("DELETE FROM local_cart_items WHERE `key` = :key")
    suspend fun deleteCartItem(key: String)

    @Query("DELETE FROM local_cart_items")
    suspend fun clearCart()

    // Favorites
    @Query("SELECT * FROM local_favorites ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<LocalFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(entity: LocalFavoriteEntity)

    @Query("DELETE FROM local_favorites WHERE productId = :productId")
    suspend fun deleteFavorite(productId: String)

    // Orders
    @Query("SELECT * FROM local_orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<LocalOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: LocalOrderEntity)

    @Query("UPDATE local_orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)

    // Notifications
    @Query("SELECT * FROM local_notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<LocalNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(entity: LocalNotificationEntity)

    @Query("UPDATE local_notifications SET read = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE local_notifications SET read = 1")
    suspend fun markAllNotificationsRead()

    // Loyalty
    @Query("SELECT * FROM local_loyalty_summary WHERE id = 1 LIMIT 1")
    fun observeLoyaltySummary(): Flow<LocalLoyaltySummaryEntity?>

    @Query("SELECT * FROM local_loyalty_summary WHERE id = 1 LIMIT 1")
    suspend fun getLoyaltySummary(): LocalLoyaltySummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLoyaltySummary(entity: LocalLoyaltySummaryEntity)

    @Query("SELECT * FROM local_loyalty_tx ORDER BY createdAt DESC")
    fun observeLoyaltyTransactions(): Flow<List<LocalLoyaltyTxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoyaltyTx(entity: LocalLoyaltyTxEntity)

    // Reviews
    @Query("SELECT * FROM local_reviews ORDER BY createdAt DESC")
    fun observeReviews(): Flow<List<LocalReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(entity: LocalReviewEntity)

    @Query("DELETE FROM local_reviews WHERE id = :reviewId")
    suspend fun deleteReview(reviewId: String)

    // Full account/data deletion helpers
    @Query("DELETE FROM local_favorites")
    suspend fun clearFavorites()

    @Query("DELETE FROM local_orders")
    suspend fun clearOrders()

    @Query("DELETE FROM local_notifications")
    suspend fun clearNotifications()

    @Query("DELETE FROM local_loyalty_summary")
    suspend fun clearLoyaltySummary()

    @Query("DELETE FROM local_loyalty_tx")
    suspend fun clearLoyaltyTransactions()

    @Query("DELETE FROM local_reviews")
    suspend fun clearReviews()

    // Subcategories
    @Query("SELECT * FROM subcategories ORDER BY sortOrder ASC, updatedAt ASC")
    fun observeSubcategoryOverrides(): Flow<List<SubcategoryEntity>>

    @Query("SELECT * FROM subcategories WHERE id = :id LIMIT 1")
    suspend fun getSubcategoryOverride(id: String): SubcategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubcategory(entity: SubcategoryEntity)

    @Query("DELETE FROM subcategories WHERE id = :id")
    suspend fun hardDeleteSubcategory(id: String)

    // Discount Banners
    @Query("SELECT * FROM discount_banners ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeDiscountBannerOverrides(): Flow<List<DiscountBannerEntity>>

    @Query("SELECT * FROM discount_banners WHERE id = :id LIMIT 1")
    suspend fun getDiscountBannerOverride(id: String): DiscountBannerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscountBanner(entity: DiscountBannerEntity)

    @Query("DELETE FROM discount_banners WHERE id = :id")
    suspend fun hardDeleteDiscountBanner(id: String)

    // Transport Services
    @Query("SELECT * FROM transport_services ORDER BY updatedAt DESC")
    fun observeTransportOverrides(): Flow<List<TransportServiceEntity>>

    @Query("SELECT * FROM transport_services WHERE id = :id LIMIT 1")
    suspend fun getTransportOverride(id: String): TransportServiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransportService(entity: TransportServiceEntity)

    @Query("DELETE FROM transport_services WHERE id = :id")
    suspend fun hardDeleteTransportService(id: String)

    // Category Managers (RBAC)
    @Query("SELECT * FROM category_managers ORDER BY updatedAt DESC")
    fun observeCategoryManagers(): Flow<List<CategoryManagerEntity>>

    @Query("SELECT * FROM category_managers WHERE id = :id LIMIT 1")
    suspend fun getCategoryManager(id: String): CategoryManagerEntity?

    @Query("SELECT * FROM category_managers")
    suspend fun getAllCategoryManagersOnce(): List<CategoryManagerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategoryManager(entity: CategoryManagerEntity)

    @Query("DELETE FROM category_managers WHERE id = :id")
    suspend fun deleteCategoryManager(id: String)

    // Store Settings (e.g., global WhatsApp order receiver number)
    @Query("SELECT * FROM store_settings WHERE `key` = :key LIMIT 1")
    fun observeSetting(key: String): Flow<StoreSettingEntity?>

    @Query("SELECT * FROM store_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): StoreSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(entity: StoreSettingEntity)
}

@Database(
    entities = [
        LocalUserProfileEntity::class,
        ProductOverrideEntity::class,
        LocalCartItemEntity::class,
        LocalFavoriteEntity::class,
        LocalOrderEntity::class,
        LocalNotificationEntity::class,
        LocalLoyaltySummaryEntity::class,
        LocalLoyaltyTxEntity::class,
        LocalReviewEntity::class,
        SubcategoryEntity::class,
        DiscountBannerEntity::class,
        TransportServiceEntity::class,
        CategoryManagerEntity::class,
        StoreSettingEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class LocalStoreDatabase : RoomDatabase() {
    abstract fun dao(): LocalStoreDao

    companion object {
        @Volatile
        private var INSTANCE: LocalStoreDatabase? = null

        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE local_user_profile ADD COLUMN consentAcceptedAt INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE local_user_profile ADD COLUMN policyVersion TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_overrides ADD COLUMN subcategoryId TEXT")
                db.execSQL("ALTER TABLE product_overrides ADD COLUMN requiresPrescription INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS subcategories (
                        id TEXT NOT NULL PRIMARY KEY,
                        categoryId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        isCustom INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS discount_banners (
                        id TEXT NOT NULL PRIMARY KEY,
                        categoryId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        configuredDiscountPercent INTEGER NOT NULL,
                        imagePath TEXT,
                        colorPreset TEXT NOT NULL DEFAULT 'orange',
                        startDateMillis INTEGER NOT NULL,
                        endDateMillis INTEGER NOT NULL,
                        isEnabled INTEGER NOT NULL DEFAULT 1,
                        showInMainBanner INTEGER NOT NULL DEFAULT 1,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS transport_services (
                        id TEXT NOT NULL PRIMARY KEY,
                        subcategoryId TEXT NOT NULL,
                        providerName TEXT NOT NULL,
                        vehicleType TEXT NOT NULL,
                        route TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        tripPrice REAL NOT NULL,
                        scheduleNote TEXT NOT NULL DEFAULT '',
                        isAvailable INTEGER NOT NULL DEFAULT 1,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS category_managers (
                        id TEXT NOT NULL PRIMARY KEY,
                        displayName TEXT NOT NULL,
                        email TEXT NOT NULL DEFAULT '',
                        role TEXT NOT NULL DEFAULT 'CATEGORY_MANAGER',
                        assignedCategoriesCsv TEXT NOT NULL DEFAULT '',
                        canManageDiscounts INTEGER NOT NULL DEFAULT 0,
                        canManageSubcategories INTEGER NOT NULL DEFAULT 1,
                        canManageOrders INTEGER NOT NULL DEFAULT 0,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        accessCodeHash TEXT NOT NULL DEFAULT '',
                        cloudLinked INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_overrides ADD COLUMN imageUrl TEXT")
                db.execSQL("ALTER TABLE product_overrides ADD COLUMN whatsappNumber TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS store_settings (
                        `key` TEXT NOT NULL PRIMARY KEY,
                        value TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_overrides ADD COLUMN telegramFileId TEXT")
            }
        }

        fun getInstance(context: Context): LocalStoreDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalStoreDatabase::class.java,
                    "alfashn_local_v2.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
