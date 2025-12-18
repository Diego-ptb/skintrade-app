package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.*

interface FriendshipApi {
    @GET("api/friendships")
    fun getFriends(@Query("userId") userId: String): Call<List<FriendshipDto>>

    @GET("api/friendships/pending")
    fun getPendingRequests(@Query("userId") userId: String): Call<List<FriendshipDto>>

    @POST("api/friendships")
    fun sendFriendRequest(@Body request: SendFriendRequestDto): Call<FriendshipDto>

    @POST("api/friendships/{id}/accept")
    fun acceptFriendRequest(
        @Path("id") id: String,
        @Query("userId") userId: String
    ): Call<FriendshipDto>

    @POST("api/friendships/{id}/decline")
    fun declineFriendRequest(
        @Path("id") id: String,
        @Query("userId") userId: String
    ): Call<ApiResponse>
}


