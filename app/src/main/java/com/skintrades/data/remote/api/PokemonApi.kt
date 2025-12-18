package com.skintrades.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Path

interface PokemonApi {

    @GET("api/v2/pokemon/{id}")
    suspend fun getPokemon(
        @Path("id") id: Int
    ): PokemonResponse
}

data class PokemonResponse(
    val name: String,
    val id: Int,
    val sprites: Sprites
)

data class Sprites(
    val front_default: String?
)