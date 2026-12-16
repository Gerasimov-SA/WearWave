package com.gerasimov_mobile_dev.wearwave.data.repository

import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    fun getWishlist(): Flow<List<Product>>
    fun getWishlistIds(): Flow<Set<String>>
    fun observeInWishlist(productId: String): Flow<Boolean>
    suspend fun toggle(product: Product)
}