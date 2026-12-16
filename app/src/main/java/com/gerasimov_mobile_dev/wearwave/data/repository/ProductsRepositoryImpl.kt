// data/repository/ProductsRepositoryImpl.kt
package com.gerasimov_mobile_dev.wearwave.data.repository

import androidx.paging.PagingSource
import com.google.firebase.firestore.FirebaseFirestore
import com.gerasimov_mobile_dev.wearwave.domain.model.Category
import com.gerasimov_mobile_dev.wearwave.domain.model.Product
import com.gerasimov_mobile_dev.wearwave.domain.model.Subcategory
import com.gerasimov_mobile_dev.wearwave.ui.state.CatalogFilters
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ProductsRepository {

    override fun catalogPagingSource(filters: CatalogFilters): PagingSource<String, Product> {
        // Paging требует стабильный тип ключа: оборачиваем DocumentSnapshot через хранилище последнего курсора
        return FirestoreProductPagingSource(firestore, filters)
    }

    override fun searchPagingSource(query: String, filters: CatalogFilters): PagingSource<String, Product> {
        return FirestoreProductPagingSource(firestore, filters, searchQuery = query)
    }

    override fun getCategories(gender: String): Flow<List<Category>> = callbackFlow {
        firestore.collection("categories")
            .whereEqualTo("gender", gender)
            .orderBy("sortOrder")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                trySend(snapshot?.documents?.mapNotNull { it.toCategory() } ?: emptyList())
            }
        awaitClose { }
    }

    override fun getSubcategories(categoryId: String): Flow<List<Subcategory>> = callbackFlow {
        firestore.collection("subcategories")
            .whereEqualTo("categoryId", categoryId)
            .orderBy("sortOrder")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                trySend(snapshot?.documents?.mapNotNull { it.toSubcategory() } ?: emptyList())
            }
        awaitClose { }
    }

    override fun observeProduct(productId: String): Flow<Product?> = callbackFlow {
        firestore.collection("products").document(productId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                trySend(snapshot?.toProduct())
            }
        awaitClose { }
    }
}
