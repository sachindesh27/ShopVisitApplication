package com.example.shopvisit.data.local

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ShopVisitEntity::class], version = 2, exportSchema = false)
abstract class ShopVisitDatabase : RoomDatabase() {
    abstract fun shopVisitDao(): ShopVisitDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shop_visits RENAME COLUMN visitedAt TO visitTimeStamp")
                db.execSQL("ALTER TABLE shop_visits ADD COLUMN outcome TEXT NOT NULL DEFAULT 'Other'")
                db.execSQL("ALTER TABLE shop_visits ADD COLUMN notes TEXT")
                db.execSQL("ALTER TABLE shop_visits ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'Pending'")
                db.execSQL("ALTER TABLE shop_visits ADD COLUMN retryCount INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
