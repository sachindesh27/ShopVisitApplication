package com.example.shopvisit.domain.usecase

import com.example.shopvisit.domain.model.ShopVisit
import com.example.shopvisit.domain.repository.ShopVisitRemoteGateway
import com.example.shopvisit.domain.repository.ShopVisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPendingShopVisitsTest {
    @Test
    fun successfulSendMarksVisitSynced() = runTest {
        val visit = shopVisit(id = 1)
        val repository = InMemoryShopVisitRepository(listOf(visit))
        val remote = RecordingFakeRemoteGateway()

        val result = SyncPendingShopVisits(repository, remote)()

        assertEquals(1, result.attemptedCount)
        assertEquals(1, result.syncedCount)
        assertEquals(0, result.failedCount)
        assertFalse(result.shouldRetry)
        assertEquals("Synced", repository.visits.single().syncStatus)
        assertEquals(listOf(visit.id), remote.sentIds)
    }

    @Test
    fun failedSendKeepsVisitPendingAndIncrementsRetryThenNextAttemptSyncs() = runTest {
        val visit = shopVisit(id = 2)
        val repository = InMemoryShopVisitRepository(listOf(visit))
        val remote = RecordingFakeRemoteGateway(failuresRemaining = 1)
        val sync = SyncPendingShopVisits(repository, remote)

        val failedAttempt = sync()

        assertEquals(1, failedAttempt.failedCount)
        assertTrue(failedAttempt.shouldRetry)
        assertEquals("Pending", repository.visits.single().syncStatus)
        assertEquals(1, repository.visits.single().retryCount)
        assertTrue(remote.sentIds.isEmpty())

        val retryAttempt = sync()

        assertEquals(1, retryAttempt.syncedCount)
        assertFalse(retryAttempt.shouldRetry)
        assertEquals("Synced", repository.visits.single().syncStatus)
        assertEquals(1, repository.visits.single().retryCount)
        assertEquals(listOf(visit.id), remote.sentIds)
    }

    private fun shopVisit(id: Long) = ShopVisit(
        id = id,
        shopName = "Sample shop",
        outcome = "Successful",
        notes = null,
        visitTimeStamp = 1_000L,
        syncStatus = "Pending",
        retryCount = 0,
    )

    private class InMemoryShopVisitRepository(initialVisits: List<ShopVisit>) : ShopVisitRepository {
        val visits = initialVisits.toMutableList()

        override fun observeVisits(): Flow<List<ShopVisit>> = emptyFlow()
        override suspend fun addVisit(shopName: String, outcome: String, notes: String?) = Unit
        override suspend fun getPendingVisits() = visits.filter { it.syncStatus == "Pending" }
        override suspend fun markVisitSynced(visitId: Long) {
            updateVisit(visitId) { it.copy(syncStatus = "Synced") }
        }
        override suspend fun incrementRetryCount(visitId: Long) {
            updateVisit(visitId) { it.copy(retryCount = it.retryCount + 1) }
        }

        private fun updateVisit(id: Long, update: (ShopVisit) -> ShopVisit) {
            val index = visits.indexOfFirst { it.id == id }
            if (index >= 0) visits[index] = update(visits[index])
        }
    }

    private class RecordingFakeRemoteGateway(
        private var failuresRemaining: Int = 0,
    ) : ShopVisitRemoteGateway {
        val sentIds = mutableListOf<Long>()

        override suspend fun sendVisit(visit: ShopVisit) {
            if (failuresRemaining > 0) {
                failuresRemaining--
                throw java.io.IOException("Simulated remote API failure")
            }
            sentIds += visit.id
        }
    }
}
