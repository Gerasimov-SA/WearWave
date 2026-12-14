
package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun getCart(): Flow<List<CartItemEntity>>

    @Query("SELECT SUM(price * qty) FROM cart_items")
    fun observeCartTotal(): Flow<Int?>

    @Query("SELECT EXISTS(SELECT 1 FROM cart_items WHERE cartItemId = :cartItemId)")
    fun observeInCart(cartItemId: String): Flow<Boolean>

    @Upsert
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE cartItemId = :cartItemId")
    suspend fun deleteById(cartItemId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clear()
}
