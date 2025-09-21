package com.yourname.pokedex.repository

import com.yourname.pokedex.db.FavoriteDatabaseHelper
import com.yourname.pokedex.models.Pokemon
import com.yourname.pokedex.models.PokemonListResponse
import com.yourname.pokedex.network.PokeApiClient

class PokemonRepository {
    private val apiClient = PokeApiClient()
    private val databaseHelper: FavoriteDatabaseHelper? = null // Will be initialized platform-specifically
    
    suspend fun getPokemonList(limit: Int = 20, offset: Int = 0): Result<PokemonListResponse> {
        return try {
            val response = apiClient.getPokemonList(limit, offset)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPokemonByName(name: String): Result<Pokemon> {
        return try {
            val pokemon = apiClient.getPokemonByName(name)
            Result.success(pokemon)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPokemonById(id: Int): Result<Pokemon> {
        return try {
            val pokemon = apiClient.getPokemonById(id)
            Result.success(pokemon)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun isPokemonFavorite(name: String): Boolean {
        return databaseHelper?.isPokemonFavorite(name) ?: false
    }
    
    suspend fun toggleFavoritePokemon(id: Int, name: String): Boolean {
        return databaseHelper?.toggleFavoritePokemon(id, name) ?: false
    }
    
    fun close() {
        apiClient.close()
    }
}
