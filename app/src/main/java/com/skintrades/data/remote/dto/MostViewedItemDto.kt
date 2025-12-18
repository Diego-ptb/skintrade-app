package com.skintrades.data.remote.dto

data class MostViewedItemDto(
    val itemType: String,
    val itemId: String,
    val itemName: String,
    val image: String?,
    val viewCount: Long,
    val rarityName: String?,
    val rarityColor: String?
)

