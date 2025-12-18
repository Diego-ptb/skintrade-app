package com.skintrades.data.remote.dto

data class CreateListingRequest(
    val userId: String,
    val inventoryItemId: String,
    val price: Double
)
