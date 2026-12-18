package com.example.shopvisit.domain.repository

import com.example.shopvisit.domain.model.ShopVisit

/** Sends one locally stored visit to the remote service. */
interface ShopVisitRemoteGateway {
    suspend fun sendVisit(visit: ShopVisit)
}
