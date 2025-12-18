package com.skintrades.data.remote.dto

data class TradeRequestDto(
    val initiatorId: String,
    val targetId: String,
    val initiatorItemIds: List<String>,
    val targetItemIds: List<String>,
    val message: String?
)

