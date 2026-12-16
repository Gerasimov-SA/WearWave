// data/repository/FirestoreProductPagingSource.kt
package com.gerasimov_mobile_dev.wearwave.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.firebase.firestore.FirebaseFirestore
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import com.gerasimov_mobile_dev.wearwave.ui.state.CatalogFilters
import com.gerasimov_mobile_dev.wearwave.ui.state.ProductSort
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class FirestoreProductPagingSource(
    private val firestore: FirebaseFirestore,
    private val filters: CatalogFilters,
    private val searchQuery: String? = null
) : PagingSource<String, Product>() {

    override suspend fun load(params: LoadParams<String>): LoadResult<String, Product> {
        return try {
            val base = (searchQuery?.takeIf { it.isNotBlank() })?.let { q ->
                firestore.collection("products")
                    .whereGreaterThanOrEqualTo("titleLower", q.lowercase())
                    .whereLessThanOrEqualTo("titleLower", q.lowercase() + "\uf8ff")
            } ?: firestore.collection("products").let { col ->
                var q = col.whereEqualTo("isActive", true)
                filters.gender?.let { q = q.whereEqualTo("gender", it) }
                filters.categoryId?.let { q = q.whereEqualTo("categoryId", it) }
                if (filters.onlySale) q = q.whereEqualTo("isSale", true)
                if (filters.onlyNew) q = q.whereEqualTo("isNew", true)
                filters.minPrice?.let { q = q.whereGreaterThanOrEqualTo("price", it) }
                filters.maxPrice?.let { q = q.whereLessThanOrEqualTo("price", it) }
                if (filters.sizes.isNotEmpty()) q = q.whereArrayContainsAny("sizes", filters.sizes)
                if (filters.colors.isNotEmpty()) q =
                    q.whereArrayContainsAny("colors", filters.colors)
                q
            }

            val desc = filters.sort == ProductSort.PRICE_DESC
            val direction = if (desc) Query.Direction.DESCENDING
            else Query.Direction.ASCENDING
            var query = base.orderBy(filters.sort.field, direction)

            if (params.key != null) {
                val cursorDoc =
                    firestore.collection("products").document(params.key!!).get().await()
                query = query.startAfter(cursorDoc)
            }

            val page = query.limit(params.loadSize.toLong()).get().await()
            val items = page.documents.mapNotNull { it.toProduct() }
            val nextKey = if (items.size == params.loadSize) page.documents.last().id else null

            LoadResult.Page(
                data = items,
                prevKey = null,
                nextKey = nextKey
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<String, Product>): String? = null
}
