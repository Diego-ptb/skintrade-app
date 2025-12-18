package com.skintrades.data.remote.dto

data class AuthResponse(
    val token: String,
    val userId: String,
    val username: String
)

