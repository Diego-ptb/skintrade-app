package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogApi {
    @GET("api/catalog")
    fun getCategories(): Call<List<CatalogCategoryDto>>

    @GET("api/catalog/{category}")
    fun getItemsByCategory(
        @Path("category") category: String,
        @Query("search") search: String?,
        @Query("weapon") weapon: String?,
        @Query("rarity") rarity: String?,
        @Query("type") type: String?,
        @Query("effect") effect: String?,
        @Query("team") team: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageCatalogItemSummaryDto>

    @GET("api/catalog/{category}/{id}")
    fun getItemDetail(
        @Path("category") category: String,
        @Path("id") id: String
    ): Call<Any> // Returns OneOf schema, using Any for now or specific DTO if possible
}


