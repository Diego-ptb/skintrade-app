package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.*

interface InventoryApi {
    @GET("api/inventory/{userId}")
    fun getUserInventory(
        @Path("userId") userId: String,
        @Query("search") search: String?,
        @Query("weapon") weapon: String?,
        @Query("rarity") rarity: String?,
        @Query("type") type: String?,
        @Query("status") status: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageInventoryItemDto>

    @PUT("api/inventory/{itemId}")
    fun updateItem(
        @Path("itemId") itemId: String,
        @Body request: UpdateInventoryItemRequest
    ): Call<InventoryItemDto>

    @POST("api/inventory")
    fun addToInventory(@Body request: AddToInventoryRequest): Call<InventoryItemDto>
}


