package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.FilterOptionsDto
import retrofit2.Call
import retrofit2.http.GET

interface FilterApi {
    @GET("api/filters")
    fun getFilterOptions(): Call<FilterOptionsDto>
}


