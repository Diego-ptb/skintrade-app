package com.skintrades.data.remote.dto

data class TrackViewRequest(
    val itemType: String,
    val itemId: String,
    val userId: String?
)

