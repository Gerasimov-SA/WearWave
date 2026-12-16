
package com.gerasimov_mobile_dev.wearwave.data.repository

import androidx.paging.PagingSource
import com.gerasimov_mobile_dev.wearwave.domain.model.Category
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import com.gerasimov_mobile_dev.wearwave.domain.model.Subcategory
import com.gerasimov_mobile_dev.wearwave.ui.state.CatalogFilters
import kotlinx.coroutines.flow.Flow

interface ProductsRepository {
    fun catalogPagingSource(filters: CatalogFilters): PagingSource<String, Product>
    fun searchPagingSource(query: String, filters: CatalogFilters): PagingSource<String, Product>

    fun getCategories(gender: String): Flow<List<Category>>
    fun getSubcategories(categoryId: String): Flow<List<Subcategory>>
    fun observeProduct(productId: String): Flow<Product?>
}
