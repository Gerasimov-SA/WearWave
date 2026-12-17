package com.gerasimov_mobile_dev.wearwave.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_products ORDER BY documentId")
    fun getAll(): Flow<List<CatalogProductEntity>>

    @Query("DELETE FROM catalog_products")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<CatalogProductEntity>)

    @Query("SELECT COUNT(*) FROM catalog_products")
    suspend fun getCount(): Int
}
