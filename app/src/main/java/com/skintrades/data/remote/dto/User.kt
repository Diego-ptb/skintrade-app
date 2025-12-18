package com.skintrades.data.remote.dto

data class User(
    val id: String,
    val username: String,
    val email: String?,
    val password: String?,
    val fullName: String?,
    val image: String?,
    val balance: Double?,
    val enabled: Boolean?,
    val tradeEnabled: Boolean?,
    val theme: String?,
    val language: String?,
    val role: Role?,
    val createdAt: String?,
    val updatedAt: String?
)

