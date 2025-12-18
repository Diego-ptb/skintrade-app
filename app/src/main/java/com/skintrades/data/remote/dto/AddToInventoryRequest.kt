package com.skintrades.data.remote.dto

data class AddToInventoryRequest(
    val userId: String,
    val category: String,
    val itemId: String,
    val acquiredPrice: Double?
)
