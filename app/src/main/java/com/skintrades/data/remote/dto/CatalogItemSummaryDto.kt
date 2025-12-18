package com.skintrades.data.remote.dto

data class CatalogItemSummaryDto(
    val id: String,
    val name: String,
    val image: String?,
    val price: Double?,
    val rarityColor: String?,
    val rarityName: String?,
    val metadata: Map<String, Any>?,
    val itemType: String
) {
}

