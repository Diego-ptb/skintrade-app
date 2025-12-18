package com.skintrades.data.remote.dto

data class Trade(
    val id: String,
    val initiator: User,
    val target: User,
    val status: String,
    val message: String?,
    val createdAt: String,
    val updatedAt: String?,
    val completedAt: String?,
    val offers: List<TradeOffer>?
)

