package com.example.shopvisit.presentation.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopvisit.domain.model.ShopVisit
import com.example.shopvisit.domain.usecase.AddShopVisit
import com.example.shopvisit.domain.usecase.ObserveShopVisits
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class VisitsViewModel @Inject constructor(
    observeShopVisits: ObserveShopVisits,
    private val addShopVisit: AddShopVisit,
) : ViewModel() {
    val visits: StateFlow<List<ShopVisit>> = observeShopVisits().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun addVisit(shopName: String, outcome: String, notes: String?) {
        viewModelScope.launch { addShopVisit(shopName.trim(), outcome, notes) }
    }
}
