package com.skintrades.data.remote.dto

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val fullName: String
)

