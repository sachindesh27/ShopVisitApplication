package com.example.shopvisit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopVisitDao {
    @Query("SELECT * FROM shop_visits ORDER BY visitTimeStamp DESC")
    fun observeAll(): Flow<List<ShopVisitEntity>>

    @Insert
    suspend fun insert(visit: ShopVisitEntity): Long

    @Query("SELECT * FROM shop_visits WHERE syncStatus = 'Pending' ORDER BY visitTimeStamp ASC")
    suspend fun getPendingVisits(): List<ShopVisitEntity>

    @Query("UPDATE shop_visits SET syncStatus = :status WHERE id = :visitId")
    suspend fun updateSyncStatus(visitId: Long, status: String)

    @Query("UPDATE shop_visits SET retryCount = retryCount + 1 WHERE id = :visitId")
    suspend fun incrementRetryCount(visitId: Long)
}
