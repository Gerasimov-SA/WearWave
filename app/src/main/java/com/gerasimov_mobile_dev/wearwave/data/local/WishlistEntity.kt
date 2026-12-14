
package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val title: String,
    val price: Int,
    val imageUrl: String?,
    val addedAt: Long = System.currentTimeMillis()
)
