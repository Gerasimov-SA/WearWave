
package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    // уникальность позиции = товар + размер
    @PrimaryKey val cartItemId: String, // "prod_1_M"
    val productId: String,
    val title: String,
    val price: Int,
    val imageUrl: String?,
    val size: String,
    val qty: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)
