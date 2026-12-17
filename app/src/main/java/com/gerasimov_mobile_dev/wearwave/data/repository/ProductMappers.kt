package com.gerasimov_mobile_dev.wearwave.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.gerasimov_mobile_dev.wearwave.domain.model.Category
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import com.gerasimov_mobile_dev.wearwave.domain.model.Subcategory

private fun DocumentSnapshot.safeStringList(field: String): List<String> =
    (get(field) as? List<*>)?.filterIsInstance<String>()?.filter { it.isNotBlank() } ?: emptyList()

fun DocumentSnapshot.toProduct(): Product? {
    val title = getString("title") ?: return null
    val price = getLong("price")?.toInt() ?: 0
    return Product(
        id = id,
        title = title,
        price = price,
        oldPrice = getLong("oldPrice")?.toInt()?.takeIf { it > price },
        discountPercent = getLong("discountPercent")?.toInt()?.coerceIn(0, 100) ?: 0,
        categoryId = getString("categoryId") ?: "",
        subcategoryIds = safeStringList("subcategoryIds"),
        gender = getString("gender") ?: "",
        sizes = safeStringList("sizes"),
        colors = safeStringList("colors"),
        imageUrls = safeStringList("imageUrls"),
        description = getString("description"),
        composition = getString("composition"),
        isNew = getBoolean("isNew") ?: false,
        isSale = getBoolean("isSale") ?: false,
        isPopular = getBoolean("isPopular") ?: false,
        popularityScore = getLong("popularityScore")?.toInt()?.coerceAtLeast(0) ?: 0,
        createdAt = getLong("createdAt")?.takeIf { it > 0 }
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
