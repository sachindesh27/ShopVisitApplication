package com.example.shopvisit.di

import com.example.shopvisit.data.remote.FakeShopVisitRemoteGateway
import com.example.shopvisit.domain.repository.ShopVisitRemoteGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {
    @Binds
    abstract fun bindShopVisitRemoteGateway(fake: FakeShopVisitRemoteGateway): ShopVisitRemoteGateway
}
