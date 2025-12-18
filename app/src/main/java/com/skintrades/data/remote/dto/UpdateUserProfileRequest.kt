package com.skintrades.data.remote.dto

data class UpdateUserProfileRequest(
    val image: String?,
    val theme: String?,
    val language: String?,
    val tradeEnabled: Boolean?
)

