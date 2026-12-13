package com.example.data.repository

import com.example.data.local.StoreDao
import com.example.data.model.CartItemEntity
import com.example.data.model.CatalogSeed
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity
import com.example.data.model.WishlistItemEntity
import kotlinx.coroutines.flow.Flow

class StoreRepository(private val storeDao: StoreDao) {
    val products: Flow<List<ProductEntity>> = storeDao.observeAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = storeDao.observeCartItems()
    val wishlistIds: Flow<List<String>> = storeDao.observeWishlistIds()
    val orders: Flow<List<OrderEntity>> = storeDao.observeOrders()

    suspend fun ensureCatalogSeeded() {
        if (storeDao.getProductCount() == 0) {
            storeDao.insertProducts(CatalogSeed.initialProducts)
        }
    }

    suspend fun addToCart(productId: String, colorName: String, quantity: Int = 1) {
        val existing = storeDao.findCartItem(productId, colorName)
        if (existing != null) {
            storeDao.updateCartQuantity(existing.id, (existing.quantity + quantity).coerceAtMost(20))
        } else {
            storeDao.upsertCartItem(
                CartItemEntity(
                    productId = productId,
                    selectedColor = colorName,
                    quantity = quantity.coerceIn(1, 20),
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        if (quantity <= 0) {
            storeDao.deleteCartItem(cartItemId)
        } else {
            storeDao.updateCartQuantity(cartItemId, quantity.coerceAtMost(20))
        }
    }

    suspend fun removeFromCart(cartItemId: Int) {
        storeDao.deleteCartItem(cartItemId)
    }

    suspend fun toggleWishlist(productId: String): Boolean {
        val existing = storeDao.findWishlistItem(productId)
        return if (existing != null) {
            storeDao.removeFromWishlist(productId)
            false
        } else {
            storeDao.addToWishlist(WishlistItemEntity(productId = productId))
            true
        }
    }

    suspend fun placeOrder(order: OrderEntity): Long {
        return storeDao.placeOrderAndClearCart(order)
    }
}
