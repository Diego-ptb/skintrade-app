package com.skintrades.data.remote.dto

data class Agent(
    val id: String,
    val name: String,
    val description: String?,
    val image: String?,
    val price: Double?,
    val available: Boolean?,
    val defIndex: String?,
    val rarity: Rarity?,
    val team: Team?,
    val abilities: String?,
    val role: String?
)

