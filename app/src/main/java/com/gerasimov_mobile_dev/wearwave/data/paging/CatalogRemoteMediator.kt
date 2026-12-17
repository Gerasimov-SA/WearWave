package com.gerasimov_mobile_dev.wearwave.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.gerasimov_mobile_dev.wearwave.data.local.CatalogDao
import com.gerasimov_mobile_dev.wearwave.data.local.CatalogProductEntity
import com.gerasimov_mobile_dev.wearwave.ui.state.CatalogFilters
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalPagingApi::class)
class CatalogRemoteMediator(
    private val firestore: FirebaseFirestore,
    private val catalogDao: CatalogDao,
    private val filters: CatalogFilters,
    private val pageSize: Int = 20
) : RemoteMediator<Int, CatalogProductEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, CatalogProductEntity>
    ): MediatorResult {
        return try {
            //  Определяем курсор
            // Ключ пагинации - documentId последнего загруженного товара.
            val cursorDocumentId: String? = when (loadType) {
                LoadType.REFRESH -> null
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> state.lastItemOrNull()?.documentId
            }

            //  Формируем запрос к Firestore
            var query: Query = firestore.collection("products")
                .whereEqualTo("isActive", true)

            filters.gender?.let { query = query.whereEqualTo("gender", it) }
            filters.categoryId?.let { query = query.whereEqualTo("categoryId", it) }
            if (filters.onlySale) query = query.whereEqualTo("isSale", true)
            if (filters.onlyNew) query = query.whereEqualTo("isNew", true)
            filters.minPrice?.let { query = query.whereGreaterThanOrEqualTo("price", it) }
            filters.maxPrice?.let { query = query.whereLessThanOrEqualTo("price", it) }
            if (filters.sizes.isNotEmpty()) query =
                query.whereArrayContainsAny("sizes", filters.sizes.toList())

            //  Сортировка
            // Firestore требует orderBy по тому же полю, по которому делаем startAfter
            query = query.orderBy(filters.sort.field, filters.sort.direction)

            //  Курсор: берём сам документ по его id
            if (cursorDocumentId != null) {
                val cursorDoc = firestore
                    .collection("products")
                    .document(cursorDocumentId)
                    .get()
                    .await()
                if (cursorDoc.exists()) {
                    query = query.startAfter(cursorDoc)
                }
            }

            query = query.limit(pageSize.toLong())

            // Загружаем данные
            val snapshot = query.get().await()
            val products = snapshot.documents.mapNotNull { it.toCatalogEntity() }

            //  Сохраняем в Room
            if (loadType == LoadType.REFRESH) {
                catalogDao.clearAll()
            }
            if (products.isNotEmpty()) {
                catalogDao.insertAll(products)
            }

            val endOfPaginationReached = products.size < pageSize

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }

    private fun DocumentSnapshot.toCatalogEntity(): CatalogProductEntity? {

        val title = getString("title") ?: return null

        val priceRaw = getLong("price")
        val price = if (priceRaw != null && priceRaw > 0) priceRaw.toInt() else 0

        val oldPriceRaw = getLong("oldPrice")
        val oldPrice = if (oldPriceRaw != null && oldPriceRaw > price) oldPriceRaw.toInt() else null

        val discountPercentRaw = getLong("discountPercent")
        val discountPercent =
            if (discountPercentRaw != null && discountPercentRaw in 0..100) discountPercentRaw.toInt() else 0

        val popularityScoreRaw = getLong("popularityScore")
        val popularityScore =
            if (popularityScoreRaw != null && popularityScoreRaw >= 0) popularityScoreRaw.toInt() else 0

        val sizesRaw = get("sizes") as? List<*>
        val sizes = sizesRaw?.filterIsInstance<String>()?.filter { it.isNotBlank() } ?: emptyList()

        val colorsRaw = get("colors") as? List<*>
        val colors =
            colorsRaw?.filterIsInstance<String>()?.filter { it.isNotBlank() } ?: emptyList()

        val subcategoryIdsRaw = get("subcategoryIds") as? List<*>
        val subcategoryIds =
            subcategoryIdsRaw?.filterIsInstance<String>()?.filter { it.isNotBlank() } ?: emptyList()

        val imageUrlsRaw = get("imageUrls") as? List<*>
        val imageUrls =
            imageUrlsRaw?.filterIsInstance<String>()?.filter { it.isNotBlank() } ?: emptyList()


        val categoryId = getString("categoryId") ?: ""
        val gender = getString("gender") ?: "unknown"
        val description = getString("description")
        val composition = getString("composition")
        val isNew = getBoolean("isNew") ?: false
        val isSale = getBoolean("isSale") ?: false
        val isPopular = getBoolean("isPopular") ?: false

        val createdAtRaw = getLong("createdAt")
        val createdAt = if (createdAtRaw != null && createdAtRaw > 0) createdAtRaw else null

        return CatalogProductEntity(
            documentId = id,
            title = title,
            price = price,
            oldPrice = oldPrice,
            discountPercent = discountPercent,
            categoryId = categoryId,
            subcategoryIds = subcategoryIds.joinToString(","),
            gender = gender,
            sizes = sizes.joinToString(","),
            colors = colors.joinToString(","),
            imageUrls = imageUrls.joinToString(","),
            description = description,
            composition = composition,
            isNew = isNew,
            isSale = isSale,
            isPopular = isPopular,
            popularityScore = popularityScore,
            createdAt = createdAt,
            lastSyncedAt = System.currentTimeMillis()
        )
    }
}
