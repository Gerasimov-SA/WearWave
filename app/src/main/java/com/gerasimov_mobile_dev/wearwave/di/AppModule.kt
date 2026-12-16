
package com.gerasimov_mobile_dev.wearwave.di

import com.gerasimov_mobile_dev.wearwave.data.repository.CartRepository
import com.gerasimov_mobile_dev.wearwave.data.repository.CartRepositoryImpl
import com.gerasimov_mobile_dev.wearwave.data.repository.ProductsRepository
import com.gerasimov_mobile_dev.wearwave.data.repository.ProductsRepositoryImpl
import com.gerasimov_mobile_dev.wearwave.data.repository.WishlistRepository
import com.gerasimov_mobile_dev.wearwave.data.repository.WishlistRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideProductsRepository(impl: ProductsRepositoryImpl): ProductsRepository = impl

    @Provides
    @Singleton
    fun provideCartRepository(impl: CartRepositoryImpl): CartRepository = impl

    @Provides
    @Singleton
    fun provideWishlistRepository(impl: WishlistRepositoryImpl): WishlistRepository = impl

}
