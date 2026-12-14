
package com.gerasimov_mobile_dev.wearwave.domain.model

data class Product(
    val id: String,
    val title: String,
    val price: Int,
    val oldPrice: Int?,
    val discountPercent: Int,
    val categoryId: String,
    val subcategoryIds: List<String>,
    val gender: String,               // "women" | "men"
    val sizes: List<String>,
    val colors: List<String>,
    val imageUrls: List<String>,
    val description: String?,
    val composition: String?,
    val isNew: Boolean,
    val isSale: Boolean,
    val isPopular: Boolean,
    val popularityScore: Int,
    val createdAt: Long?
)

data class Category(
    val id: String,
    val title: String,
    val gender: String,
    val sortOrder: Int,
    val imageUrl: String?
)

data class Subcategory(
    val id: String,
    val title: String,
    val categoryId: String,
    val sortOrder: Int
)
