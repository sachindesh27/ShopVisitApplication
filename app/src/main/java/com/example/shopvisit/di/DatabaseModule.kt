package com.example.shopvisit.di

import android.content.Context
import androidx.room.Room
import com.example.shopvisit.data.local.ShopVisitDao
import com.example.shopvisit.data.local.ShopVisitDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShopVisitDatabase =
        Room.databaseBuilder(context, ShopVisitDatabase::class.java, "shop_visits.db")
            .addMigrations(ShopVisitDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideShopVisitDao(database: ShopVisitDatabase): ShopVisitDao = database.shopVisitDao()
}
