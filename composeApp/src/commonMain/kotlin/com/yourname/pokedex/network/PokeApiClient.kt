package com.yourname.pokedex.network

import com.yourname.pokedex.models.Pokemon
import com.yourname.pokedex.models.PokemonListResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PokeApiClient {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
        defaultRequest {
            url("https://pokeapi.co/api/v2/")
        }
    }
    
    suspend fun getPokemonList(limit: Int = 20, offset: Int = 0): PokemonListResponse {
        return client.get("pokemon") {
            url {
                parameters.append("limit", limit.toString())
                parameters.append("offset", offset.toString())
            }
        }.body()
    }
    
    suspend fun getPokemonByName(name: String): Pokemon {
        return client.get("pokemon/$name").body()
    }
    
    suspend fun getPokemonById(id: Int): Pokemon {
        return client.get("pokemon/$id").body()
    }
    
    fun close() {
        client.close()
    }
}
