package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.*

interface TradeApi {
    @POST("api/trades")
    fun createTrade(@Body request: TradeRequestDto): Call<Trade>

    @GET("api/trades/users/{userId}")
    fun getUserTrades(
        @Path("userId") userId: String,
        @Query("status") status: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageTrade>

    @POST("api/trades/{tradeId}/accept")
    fun acceptTrade(
        @Path("tradeId") tradeId: String,
        @Query("userId") userId: String
    ): Call<Trade>

    @POST("api/trades/{tradeId}/decline")
    fun declineTrade(
        @Path("tradeId") tradeId: String,
        @Query("userId") userId: String
    ): Call<Trade>
}


