package com.skintrades.data.remote.api

import com.skintrades.data.remote.dto.*
import retrofit2.Call
import retrofit2.http.*

interface MarketplaceApi {
    @GET("api/marketplace/listings")
    fun getListings(
        @Query("search") search: String?,
        @Query("weapon") weapon: String?,
        @Query("rarity") rarity: String?,
        @Query("type") type: String?,
        @Query("team") team: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageListingDto>

    @POST("api/marketplace/listings")
    fun createListing(@Body request: CreateListingRequest): Call<ListingDto>

    @GET("api/marketplace/listings/{listingId}")
    fun getListingDetails(@Path("listingId") listingId: String): Call<ListingDto>

    @POST("api/marketplace/listings/{listingId}/buy")
    fun buyListing(
        @Path("listingId") listingId: String,
        @Query("buyerId") buyerId: String
    ): Call<ApiResponse>

    @POST("api/marketplace/listings/{listingId}/cancel")
    fun cancelListing(
        @Path("listingId") listingId: String,
        @Query("userId") userId: String
    ): Call<ApiResponse>

    @GET("api/marketplace/users/{userId}/listings")
    fun getUserListings(
        @Path("userId") userId: String,
        @Query("status") status: String?,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<PageListingDto>

    @POST("api/marketplace/views")
    fun trackView(@Body request: TrackViewRequest): Call<ApiResponse>

    @GET("api/marketplace/most-viewed")
    fun getMostViewed(@Query("limit") limit: Int = 10): Call<List<MostViewedItemDto>>

    @GET("api/marketplace/price-history/{itemType}/{itemId}")
    fun getPriceHistory(
        @Path("itemType") itemType: String,
        @Path("itemId") itemId: String,
        @Query("limit") limit: Int = 30
    ): Call<List<PriceHistoryDto>>

    @GET("api/marketplace/suggested-price/{itemType}/{itemId}")
    fun getSuggestedPrice(
        @Path("itemType") itemType: String,
        @Path("itemId") itemId: String
    ): Call<Double>
}
