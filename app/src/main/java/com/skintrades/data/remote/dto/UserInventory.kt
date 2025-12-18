package com.skintrades.data.remote.dto

data class UserInventory(
    val id: String,
    val user: User?,
    val itemType: ItemType?,
    val skin: Skin?,
    val soundtrack: Soundtrack?,
    val crateItem: Crate?,
    val agent: Agent?,
    val sticker: Sticker?,
    val quantity: Int?,
    val status: String?,
    val acquiredAt: String?,
    val acquiredPrice: Double?,
    val wearValue: Double?,
    val stattrak: Boolean?,
    val souvenir: Boolean?,
    val transferredAt: String?,
    val available: Boolean?
)

