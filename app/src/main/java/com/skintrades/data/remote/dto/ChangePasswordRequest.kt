package com.skintrades.data.remote.dto

data class ChangePasswordRequest(
    val userId: String,
    val newPassword: String,
    val currentPassword: String
)

