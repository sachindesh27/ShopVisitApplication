package com.example.shopvisit.domain.usecase

import com.example.shopvisit.domain.repository.ShopVisitRepository
import javax.inject.Inject

class AddShopVisit @Inject constructor(private val repository: ShopVisitRepository) {
    suspend operator fun invoke(shopName: String, outcome: String, notes: String?) =
        repository.addVisit(shopName, outcome, notes)
}
