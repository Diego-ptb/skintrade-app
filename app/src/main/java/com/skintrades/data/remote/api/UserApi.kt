package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface UserApi {
    @GET("api/users/me")
    fun getCurrentUser(): Call<UserProfileDto>

    @PUT("api/users/me")
    fun updateProfile(@Body request: UpdateUserProfileRequest): Call<UserProfileDto>

    @Multipart
    @POST("api/users/me/image")
    fun uploadProfileImage(@Part file: MultipartBody.Part): Call<UserProfileDto>

    @POST("api/users/me/balance/recharge")
    fun rechargeBalance(@Body request: BalanceRechargeRequest): Call<UserProfileDto>

    @GET("api/users/{userId}")
    fun getUserById(@Path("userId") userId: String): Call<UserProfileDto>

    @GET("api/users/available-for-trade")
    fun getAvailableTraders(
        @Query("search") search: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageUserProfileDto>
}


