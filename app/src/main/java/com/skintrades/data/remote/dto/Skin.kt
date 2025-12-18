package com.skintrades.data.remote.dto

data class Skin(
    val id: String,
    val name: String,
    val description: String?,
    val image: String?,
    val price: Double?,
    val weapon: Weapon?,
    val rarity: Rarity?,
    val pattern: Pattern?,
    val team: Team?,
    val paintIndex: String?,
    val minFloat: Float?,
    val maxFloat: Float?,
    val stattrak: Boolean?,
    val souvenir: Boolean?,
    val floatValue: Double?
)

