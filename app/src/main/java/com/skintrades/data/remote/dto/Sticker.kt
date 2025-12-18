package com.skintrades.data.remote.dto

data class Sticker(
    val id: String,
    val name: String,
    val description: String?,
    val image: String?,
    val price: Double?,
    val available: Boolean?,
    val defIndex: String?,
    val rarity: Rarity?,
    val type: String?,
    val effect: String?,
    val collection: String?,
    val tier: Int?,
    val tournament: String?
)

