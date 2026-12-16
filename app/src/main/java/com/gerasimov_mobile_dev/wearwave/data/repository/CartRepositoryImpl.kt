
package com.gerasimov_mobile_dev.wearwave.data.repository

import com.gerasimov_mobile_dev.wearwave.data.local.CartDao
import com.gerasimov_mobile_dev.wearwave.data.local.CartItemEntity
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun getCart(): Flow<List<CartLine>> =
        cartDao.getCart().map { entities -> entities.map { it.toDomain() } }

    override fun observeCartTotal(): Flow<Int> =
        cartDao.observeCartTotal().map { it ?: 0 }

    override fun observeInCart(productId: String, size: String): Flow<Boolean> =
        cartDao.observeInCart(cartItemId(productId, size))

    override suspend fun add(product: Product, size: String, qty: Int) {
        val id = cartItemId(product.id, size)
        val existing = cartDao.observeInCart(id).first()
        if (existing) {
            // позиция уже есть — увеличиваем количество
            cartDao.incrementQty(id, qty)
        } else {
            cartDao.upsert(
                CartItemEntity(
                    cartItemId = id,
                    productId = product.id,
                    title = product.title,
                    price = product.price,
                    imageUrl = product.imageUrls.firstOrNull(),
                    size = size,
                    qty = qty
                )
            )
        }
    }

    override suspend fun setQty(cartItemId: String, qty: Int) {
        if (qty <= 0) {
            cartDao.deleteById(cartItemId)
        } else {
            cartDao.updateQty(cartItemId, qty)
        }
    }

    override suspend fun remove(cartItemId: String) = cartDao.deleteById(cartItemId)

    override suspend fun clear() = cartDao.clear()

    private fun cartItemId(productId: String, size: String) = "${productId}_$size"

    private fun CartItemEntity.toDomain() = CartLine(
        cartItemId = cartItemId,
        productId = productId,
        title = title,
        price = price,
        imageUrl = imageUrl,
        size = size,
        qty = qty
    )
}
