package com.example.shopvisit.domain.model

data class ShopVisit(
    val id: Long = 0,
    val shopName: String,
    val outcome: String,
    val notes: String?,
    val visitTimeStamp: Long,
    val syncStatus: String,
    val retryCount: Int,
)
