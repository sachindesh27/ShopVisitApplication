package com.example.shopvisit.domain.repository

import com.example.shopvisit.domain.model.ShopVisit
import kotlinx.coroutines.flow.Flow

interface ShopVisitRepository {
    fun observeVisits(): Flow<List<ShopVisit>>
    suspend fun addVisit(shopName: String, outcome: String, notes: String?)
    suspend fun getPendingVisits(): List<ShopVisit>
    suspend fun markVisitSynced(visitId: Long)
    suspend fun incrementRetryCount(visitId: Long)
}
