package com.example.shopvisit.data.local

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "shop_visits")
data class ShopVisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String,
    @ColumnInfo(defaultValue = "'Other'")
    val outcome: String,
    val notes: String?,
    val visitTimeStamp: Long,
    @ColumnInfo(defaultValue = "'Pending'") val syncStatus: String = "Pending",
    @ColumnInfo(defaultValue = "0") val retryCount: Int = 0,
)
