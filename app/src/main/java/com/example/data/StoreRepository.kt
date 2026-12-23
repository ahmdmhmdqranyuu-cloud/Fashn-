package com.example.data

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import kotlinx.coroutines.flow.Flow

class StoreRepository(
    private val cartDao: CartDao,
    private val favoriteDao: FavoriteDao,
    private val orderDao: OrderDao
) {
    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCart()
    val favorites: Flow<List<FavoriteEntity>> = favoriteDao.observeFavorites()
    val orders: Flow<List<OrderEntity>> = orderDao.observeOrders()

    suspend fun addToCart(productId: String, variant: String, quantityToAdd: Int = 1) {
        val key = "${productId}__${variant}"
        val existing = cartDao.getCartItem(key)
        if (existing != null) {
            cartDao.updateQuantity(key, (existing.quantity + quantityToAdd).coerceAtMost(99))
        } else {
            cartDao.upsert(
                CartItemEntity(
                    key = key,
                    productId = productId,
                    selectedVariant = variant,
                    quantity = quantityToAdd.coerceIn(1, 99)
                )
            )
        }
    }

    suspend fun setCartQuantity(key: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteByKey(key)
        } else {
            cartDao.updateQuantity(key, newQuantity.coerceAtMost(99))
        }
    }

    suspend fun removeFromCart(key: String) {
        cartDao.deleteByKey(key)
    }

    suspend fun clearCart() {
        cartDao.clearAll()
    }

    suspend fun toggleFavorite(productId: String) {
        if (favoriteDao.countFavorite(productId) > 0) {
            favoriteDao.delete(productId)
        } else {
            favoriteDao.insert(FavoriteEntity(productId = productId))
        }
    }

    suspend fun placeOrder(
        orderNumber: String,
        itemCount: Int,
        itemsSummary: String,
        totalAmount: Double,
        deliveryAddress: String,
        paymentMethod: String
    ) {
        orderDao.insert(
            OrderEntity(
                orderNumber = orderNumber,
                itemCount = itemCount,
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                deliveryAddress = deliveryAddress,
                paymentMethod = paymentMethod,
                status = "قيد التجهيز"
            )
        )
        cartDao.clearAll()
    }
}
