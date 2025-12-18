package com.skintrades.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.google.gson.GsonBuilder

object ApiClient {

    fun <T> createService(serviceClass: Class<T>, token: String? = null): T {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(AuthInterceptor(token))

        val client = clientBuilder.build()

        val gson = GsonBuilder()
            .setLenient()
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        return retrofit.create(serviceClass)
    }

    // Helper method for BoredApi (without authentication)
    private fun createPokemonService(): com.skintrades.data.remote.api.PokemonApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val gson = GsonBuilder()
            .setLenient()
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        return retrofit.create(com.skintrades.data.remote.api.PokemonApi::class.java)
    }

    // Helper methods for specific services
    fun createAuthService(): com.skintrades.data.remote.api.AuthApi {
        return createService(com.skintrades.data.remote.api.AuthApi::class.java)
    }

    fun createUserService(token: String): com.skintrades.data.remote.api.UserApi {
        return createService(com.skintrades.data.remote.api.UserApi::class.java, token)
    }

    fun createInventoryService(token: String): com.skintrades.data.remote.api.InventoryApi {
        return createService(com.skintrades.data.remote.api.InventoryApi::class.java, token)
    }

    fun createMarketplaceService(token: String): com.skintrades.data.remote.api.MarketplaceApi {
        return createService(com.skintrades.data.remote.api.MarketplaceApi::class.java, token)
    }

    fun createTradeService(token: String): com.skintrades.data.remote.api.TradeApi {
        return createService(com.skintrades.data.remote.api.TradeApi::class.java, token)
    }

    fun createFriendshipService(token: String): com.skintrades.data.remote.api.FriendshipApi {
        return createService(com.skintrades.data.remote.api.FriendshipApi::class.java, token)
    }

    fun createCatalogService(): com.skintrades.data.remote.api.CatalogApi {
        return createService(com.skintrades.data.remote.api.CatalogApi::class.java)
    }

    fun createFilterService(): com.skintrades.data.remote.api.FilterApi {
        return createService(com.skintrades.data.remote.api.FilterApi::class.java)
    }

    // New method for BoredApi
    fun createPokemonApiService(): com.skintrades.data.remote.api.PokemonApi {
        return createPokemonService()
    }
}