package com.example.shopvisit.data.repository

import com.example.shopvisit.data.local.ShopVisitDao
import com.example.shopvisit.data.local.ShopVisitEntity
import com.example.shopvisit.domain.model.ShopVisit
import com.example.shopvisit.domain.repository.ShopVisitRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShopVisitRepositoryImpl @Inject constructor(
    private val dao: ShopVisitDao,
) : ShopVisitRepository {
    override fun observeVisits(): Flow<List<ShopVisit>> = dao.observeAll().map { visits ->
        visits.map {
            ShopVisit(
                id = it.id,
                shopName = it.shopName,
                outcome = it.outcome,
                notes = it.notes,
                visitTimeStamp = it.visitTimeStamp,
                syncStatus = it.syncStatus,
                retryCount = it.retryCount,
            )
        }
    }

    override suspend fun addVisit(shopName: String, outcome: String, notes: String?) {
        dao.insert(
            ShopVisitEntity(
                shopName = shopName,
                outcome = outcome,
                notes = notes?.trim()?.takeIf(String::isNotEmpty),
                visitTimeStamp = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun getPendingVisits(): List<ShopVisit> = dao.getPendingVisits().map {
        ShopVisit(
            id = it.id,
            shopName = it.shopName,
            outcome = it.outcome,
            notes = it.notes,
            visitTimeStamp = it.visitTimeStamp,
            syncStatus = it.syncStatus,
            retryCount = it.retryCount,
        )
    }

    override suspend fun markVisitSynced(visitId: Long) = dao.updateSyncStatus(visitId, "Synced")

    override suspend fun incrementRetryCount(visitId: Long) = dao.incrementRetryCount(visitId)
}
