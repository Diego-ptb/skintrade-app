package com.skintrades.data.remote.dto

data class UserProfileDto(
    val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val image: String?,
    val balance: Double,
    val role: String,
    val theme: String,
    val language: String,
    val createdAt: String
)

