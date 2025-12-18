package com.skintrades.data.remote

import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("endpoint")
    fun getData(): Call<Any> // Replace Any with your data model

}

