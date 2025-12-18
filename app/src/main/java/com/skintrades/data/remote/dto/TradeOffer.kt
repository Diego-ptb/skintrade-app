package com.skintrades.data.remote.dto

data class TradeOffer(
    val id: String,
    val trade: Trade?,
    val user: User,
    val inventoryItem: UserInventory?,
    val offeredMoney: Double?,
    val currency: String?,
    val offerType: String,
    val createdAt: String
)

