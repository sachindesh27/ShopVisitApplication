package com.example.shopvisit.domain.usecase

import com.example.shopvisit.domain.repository.ShopVisitRemoteGateway
import com.example.shopvisit.domain.repository.ShopVisitRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

data class ShopVisitSyncResult(
    val attemptedCount: Int,
    val syncedCount: Int,
    val failedCount: Int,
) {
    val shouldRetry: Boolean get() = failedCount > 0
}

class SyncPendingShopVisits @Inject constructor(
    private val repository: ShopVisitRepository,
    private val remoteGateway: ShopVisitRemoteGateway,
) {
    suspend operator fun invoke(): ShopVisitSyncResult {
        val pending = repository.getPendingVisits()
        var syncedCount = 0
        var failedCount = 0

        pending.forEach { visit ->
            try {
                remoteGateway.sendVisit(visit)
                repository.markVisitSynced(visit.id)
                syncedCount++
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the local row pending so a later WorkManager attempt can send it again.
                repository.incrementRetryCount(visit.id)
                failedCount++
            }
        }

        return ShopVisitSyncResult(
            attemptedCount = pending.size,
            syncedCount = syncedCount,
            failedCount = failedCount,
        )
    }
}
