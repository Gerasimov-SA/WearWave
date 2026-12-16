package com.gerasimov_mobile_dev.wearwave.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.gerasimov_mobile_dev.wearwave.domain.model.Category
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import com.gerasimov_mobile_dev.wearwave.domain.model.Subcategory

fun DocumentSnapshot.toProduct(): Product? {
    val title = getString("title") ?: return null
    return Product(
        id = id,
        title = title,
        price = getLong("price")?.toInt() ?: 0,
        oldPrice = getLong("oldPrice")?.toInt(),
        discountPercent = getLong("discountPercent")?.toInt() ?: 0,
        categoryId = getString("categoryId") ?: "",
        subcategoryIds = get("subcategoryIds") as? List<String> ?: emptyList(),
        gender = getString("gender") ?: "",
        sizes = get("sizes") as? List<String> ?: emptyList(),
        colors = get("colors") as? List<String> ?: emptyList(),
        imageUrls = get("imageUrls") as? List<String> ?: emptyList(),
        description = getString("description"),
        composition = getString("composition"),
        isNew = getBoolean("isNew") ?: false,
        isSale = getBoolean("isSale") ?: false,
        isPopular = getBoolean("isPopular") ?: false,
        popularityScore = getLong("popularityScore")?.toInt() ?: 0,
        createdAt = getLong("createdAt")
    )
}

fun DocumentSnapshot.toCategory() = Category(
    id = id,
    title = getString("title") ?: "",
    gender = getString("gender") ?: "",
    sortOrder = getLong("sortOrder")?.toInt() ?: 0,
    imageUrl = getString("imageUrl")
)

fun DocumentSnapshot.toSubcategory() = Subcategory(
    id = id,
    title = getString("title") ?: "",
    categoryId = getString("categoryId") ?: "",
    sortOrder = getLong("sortOrder")?.toInt() ?: 0
)
