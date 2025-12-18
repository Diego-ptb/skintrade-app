package com.skintrades.data.remote.dto

data class Crate(
    val id: String,
    val name: String,
    val description: String?,
    val image: String?,
    val defIndex: String?,
    val type: String?,
    val firstSaleDate: String?,
    val rarity: Rarity?
)

