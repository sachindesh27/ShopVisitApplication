package com.example.shopvisit.data.remote

import com.example.shopvisit.domain.model.ShopVisit
import com.example.shopvisit.domain.repository.ShopVisitRemoteGateway
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** In-memory stand-in for a backend API. Replace this binding with a network client later. */
@Singleton
class FakeShopVisitRemoteGateway @Inject constructor() : ShopVisitRemoteGateway {
    private val mutex = Mutex()
    private val acceptedVisits = mutableMapOf<Long, ShopVisit>()

    override suspend fun sendVisit(visit: ShopVisit) {
        // Use the local ID as an idempotency key, so retrying a request cannot duplicate it.
        mutex.withLock { acceptedVisits[visit.id] = visit }
    }
}
