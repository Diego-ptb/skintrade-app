package com.skintrades.data.remote

import retrofit2.http.GET

interface BoredApi {
    @GET("api/activity")
    suspend fun getActivity(): BoredActivityResponse
}

data class BoredActivityResponse(
    val activity: String,
    val type: String?,
    val participants: Int?,
    val price: Double?,
    val link: String?,
    val key: String?,
    val accessibility: Double?
)