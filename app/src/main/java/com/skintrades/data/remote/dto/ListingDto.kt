package com.skintrades.data.remote.dto

data class ListingDto(
    val id: String,
    val sellerName: String,
    val itemName: String,
    val itemImage: String?,
    val price: Double,
    val createdAt: String,
    val status: String,
    val wearValue: Double?,
    val minFloat: Double?,
    val maxFloat: Double?,
    val wearCategory: String?,
    val rarityColor: String?,
    val rarityName: String?,
    val itemType: String,
    val catalogItemId: String
)
