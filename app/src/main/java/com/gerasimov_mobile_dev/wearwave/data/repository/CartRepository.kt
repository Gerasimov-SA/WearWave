package com.gerasimov_mobile_dev.wearwave.data.repository

import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCart(): Flow<List<CartLine>>
    fun observeCartTotal(): Flow<Int>
    fun observeInCart(productId: String, size: String): Flow<Boolean>
    suspend fun add(product: Product, size: String, qty: Int = 1)
    suspend fun setQty(cartItemId: String, qty: Int)
    suspend fun remove(cartItemId: String)
    suspend fun clear()
}
data class CartLine(
    val cartItemId: String,
    val productId: String,
    val title: String,
    val price: Int,
    val imageUrl: String?,
    val size: String,
    val qty: Int
)