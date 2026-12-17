
package com.gerasimov_mobile_dev.wearwave.ui.state

import com.google.firebase.firestore.Query

enum class ProductSort(val field: String, val direction: Query.Direction) {
    POPULARITY("popularityScore", Query.Direction.DESCENDING),
    NEWEST("createdAt", Query.Direction.DESCENDING),
    PRICE_ASC("price", Query.Direction.ASCENDING),
    PRICE_DESC("price", Query.Direction.DESCENDING),
    DISCOUNT("discountPercent", Query.Direction.DESCENDING)
}

data class CatalogFilters(
    val gender: String? = null,
    val categoryId: String? = null,
    val subcategoryId: String? = null,
    val sizes: Set<String> = emptySet(),
    val colors: Set<String> = emptySet(),
    val minPrice: Int? = null,
    val maxPrice: Int? = null,
    val onlySale: Boolean = false,
    val onlyNew: Boolean = false,
    val sort: ProductSort = ProductSort.POPULARITY
) {
    fun hasActiveFilters(): Boolean =
        sizes.isNotEmpty() || colors.isNotEmpty() || minPrice != null || maxPrice != null ||
                onlySale || onlyNew || sort != ProductSort.POPULARITY ||
                categoryId != null || subcategoryId != null

    fun toggleSize(size: String) = copy(sizes = if (size in sizes) sizes - size else sizes + size)
    fun toggleColor(color: String) = copy(colors = if (color in colors) colors - color else colors + color)
}