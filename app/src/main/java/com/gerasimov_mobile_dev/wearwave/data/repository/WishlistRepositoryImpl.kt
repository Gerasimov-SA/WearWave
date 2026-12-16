// data/repository/WishlistRepositoryImpl.kt
package com.gerasimov_mobile_dev.wearwave.data.repository

import com.gerasimov_mobile_dev.wearwave.data.local.WishlistDao
import com.gerasimov_mobile_dev.wearwave.data.local.WishlistEntity
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao
) : WishlistRepository {

    override fun getWishlist(): Flow<List<Product>> =
        wishlistDao.getWishlist().map { entities -> entities.map { it.toDomain() } }

    override fun getWishlistIds(): Flow<Set<String>> =
        wishlistDao.getWishlistIds().map { it.toSet() }

    override fun observeInWishlist(productId: String): Flow<Boolean> =
        wishlistDao.observeInWishlist(productId)

    override suspend fun toggle(product: Product) {
        val inWishlist = wishlistDao.observeInWishlist(product.id).first()
        if (inWishlist) {
            wishlistDao.deleteById(product.id)
        } else {
            wishlistDao.upsert(product.toEntity())
        }
    }

    private fun WishlistEntity.toDomain() = Product(
        id = productId,
        title = title,
        price = price,
        oldPrice = null,
        discountPercent = 0,
        categoryId = "",
        subcategoryIds = emptyList(),
        gender = "",
        sizes = emptyList(),
        colors = emptyList(),
        imageUrls = listOfNotNull(imageUrl),
        description = null,
        composition = null,
        isNew = false,
        isSale = false,
        isPopular = false,
        popularityScore = 0,
        createdAt = null
    )

    private fun Product.toEntity() = WishlistEntity(
        productId = id,
        title = title,
        price = price,
        imageUrl = imageUrls.firstOrNull()
    )
}
