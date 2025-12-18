package com.skintrades.data.remote.dto

data class BalanceRechargeRequest(
    val amount: Double,
    val cardNumber: String,
    val cardHolderName: String,
    val expiryDate: String,
    val cvv: String
)

