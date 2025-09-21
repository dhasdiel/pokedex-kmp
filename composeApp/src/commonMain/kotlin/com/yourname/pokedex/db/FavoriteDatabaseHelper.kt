package com.yourname.pokedex.db

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Simple in-memory implementation of favorite Pokemon storage
 */
class FavoriteDatabaseHelper {
    
    // Data class to represent a favorite Pokemon
    data class FavoritePokemon(val id: Int, val name: String)
    
    // In-memory storage for favorite Pokemon
    private val favorites = mutableSetOf<FavoritePokemon>()
    
    // StateFlow to observe changes to favorites
    private val _favoritesFlow = MutableStateFlow<List<FavoritePokemon>>(emptyList())
    
    // Public flow of favorites
    fun getAllFavoritePokemon(): Flow<List<FavoritePokemon>> {
        return _favoritesFlow.asStateFlow()
    }
    
    // Update the flow with current favorites
    private fun updateFlow() {
        _favoritesFlow.value = favorites.toList()
    }
    
    // Check if a Pokemon is marked as favorite
    suspend fun isPokemonFavorite(name: String): Boolean {
        return withContext(Dispatchers.IO) {
            favorites.any { it.name == name }
        }
    }
    
    // Add a Pokemon to favorites
    suspend fun addFavoritePokemon(id: Int, name: String) {
        withContext(Dispatchers.IO) {
            favorites.add(FavoritePokemon(id, name))
            updateFlow()
        }
    }
    
    // Remove a Pokemon from favorites
    suspend fun removeFavoritePokemon(name: String) {
        withContext(Dispatchers.IO) {
            favorites.removeIf { it.name == name }
            updateFlow()
        }
    }
    
    // Toggle favorite status for a Pokemon
    suspend fun toggleFavoritePokemon(id: Int, name: String): Boolean {
        return withContext(Dispatchers.IO) {
            val isFavorite = favorites.any { it.name == name }
            
            if (isFavorite) {
                favorites.removeIf { it.name == name }
            } else {
                favorites.add(FavoritePokemon(id, name))
            }
            
            updateFlow()
            !isFavorite
        }
    }
}
