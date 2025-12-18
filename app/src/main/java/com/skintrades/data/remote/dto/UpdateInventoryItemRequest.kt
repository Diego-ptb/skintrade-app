package com.skintrades.data.remote.dto

data class UpdateInventoryItemRequest(
    val stattrak: Boolean?,
    val souvenir: Boolean?,
    val wearValue: Double?
)
