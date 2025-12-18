package com.skintrades.data.remote.dto

data class InventoryItemDto(
    val id: String,
    val catalogItemId: String,
    val itemType: String,
    val itemName: String,
    val category: String,
    val status: String,
    val wearValue: Double?,
    val minFloat: Double?,
    val maxFloat: Double?,
    val wearCategory: String?,
    val stattrak: Boolean?,
    val souvenir: Boolean?,
    val canHaveStattrak: Boolean?,
    val canHaveSouvenir: Boolean?,
    val image: String?,
    val rarityColor: String?,
    val rarityName: String?,
    val description: String?
)

