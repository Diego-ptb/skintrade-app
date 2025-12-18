package com.skintrades.data.remote.dto

data class FriendshipDto(
    val id: String,
    val friendId: String,
    val friendUsername: String,
    val friendImage: String?,
    val status: String,
    val createdAt: String
)

