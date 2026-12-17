package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_products")
data class CatalogProductEntity(
    @PrimaryKey val documentId: String, // id документа в Firestore
    val title: String,
    val price: Int,
    val oldPrice: Int?,
    val discountPercent: Int,
    val categoryId: String,
    val subcategoryIds: String,
    val gender: String,
    val sizes: String,
    val colors: String,
    val imageUrls: String,
    val description: String?,
    val composition: String?,
    val isNew: Boolean,
    val isSale: Boolean,
    val isPopular: Boolean,
    val popularityScore: Int,
    val createdAt: Long?,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

