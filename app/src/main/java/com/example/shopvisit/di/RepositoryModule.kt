package com.example.shopvisit.di

import com.example.shopvisit.data.repository.ShopVisitRepositoryImpl
import com.example.shopvisit.domain.repository.ShopVisitRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindShopVisitRepository(implementation: ShopVisitRepositoryImpl): ShopVisitRepository
}
