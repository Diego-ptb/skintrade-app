package com.skintrades.data.remote.dto

data class Soundtrack(
    val id: String,
    val name: String,
    val description: String?,
    val image: String?,
    val price: Double?,
    val artist: String?,
    val duration: Int?,
    val genre: String?,
    val available: Boolean?
)

