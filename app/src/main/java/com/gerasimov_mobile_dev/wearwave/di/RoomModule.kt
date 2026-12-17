package com.gerasimov_mobile_dev.wearwave.di

import android.content.Context
import androidx.room.Room
import com.gerasimov_mobile_dev.wearwave.data.local.CartDao
import com.gerasimov_mobile_dev.wearwave.data.local.CatalogDao
import com.gerasimov_mobile_dev.wearwave.data.local.ShopDatabase
import com.gerasimov_mobile_dev.wearwave.data.local.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoomModule {

    @Provides
    @Singleton
    fun provideShopDatabase(@ApplicationContext context: Context): ShopDatabase =
        Room.databaseBuilder(context, ShopDatabase::class.java, "wearwave.db").build()

    @Provides
    fun provideCartDao(db: ShopDatabase): CartDao = db.cartDao()

    @Provides
    fun provideWishlistDao(db: ShopDatabase): WishlistDao = db.wishlistDao()

    @Provides
    fun provideCatalogDao(db: ShopDatabase): CatalogDao = db.catalogDao()
}
