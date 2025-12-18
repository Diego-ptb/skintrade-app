package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    fun register(@Body request: RegisterRequest): Call<AuthResponse>


    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>


    @POST("api/auth/change-password")
    fun changePassword(@Body request: ChangePasswordRequest): Call<Map<String, Any>>
}


