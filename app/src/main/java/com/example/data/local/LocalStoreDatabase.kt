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
        LocalReviewEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): LocalStoreDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalStoreDatabase::class.java,
                    "alfashn_local_v2.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
