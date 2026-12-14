
package com.gerasimov_mobile_dev.wearwave.ui.state

enum class ProductSort(val field: String) {
    POPULARITY("popularityScore"),
    NEWEST("createdAt"),
    PRICE_ASC("price"),
    PRICE_DESC("price"),
    DISCOUNT("discountPercent")
}

data class CatalogFilters(
    val gender: String? = null,
    val categoryId: String? = null,
    val subcategoryId: String? = null,
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val minPrice: Int? = null,
    val maxPrice: Int? = null,
    val onlySale: Boolean = false,
    val onlyNew: Boolean = false,
    val sort: ProductSort = ProductSort.POPULARITY
) {
    fun hasActiveFilters(): Boolean =
        sizes.isNotEmpty() || colors.isNotEmpty() || minPrice != null || maxPrice != null ||
                onlySale || onlyNew
}
