
package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY addedAt DESC")
    fun getWishlist(): Flow<List<WishlistEntity>>

    @Query("SELECT productId FROM wishlist")
    fun getWishlistIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist WHERE productId = :productId)")
    fun observeInWishlist(productId: String): Flow<Boolean>

    @Upsert
    suspend fun upsert(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE productId = :productId")
    suspend fun deleteById(productId: String)
}
