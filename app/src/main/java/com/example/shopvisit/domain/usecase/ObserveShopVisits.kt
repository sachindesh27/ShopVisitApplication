package com.example.shopvisit.domain.usecase

import com.example.shopvisit.domain.repository.ShopVisitRepository
import javax.inject.Inject

class ObserveShopVisits @Inject constructor(private val repository: ShopVisitRepository) {
    operator fun invoke() = repository.observeVisits()
}
