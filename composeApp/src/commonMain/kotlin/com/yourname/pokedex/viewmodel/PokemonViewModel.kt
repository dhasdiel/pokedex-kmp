package com.yourname.pokedex.viewmodel

import com.yourname.pokedex.models.Pokemon
import com.yourname.pokedex.models.PokemonListItem
import com.yourname.pokedex.repository.PokemonRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonViewModel {
    private val repository = PokemonRepository()
    private val viewModelScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private val _uiState = MutableStateFlow(PokemonUiState())
    val uiState: StateFlow<PokemonUiState> = _uiState.asStateFlow()
    
    private val pageSize = 20
    
    init {
        loadPokemonList()
    }
    
    fun loadPokemonList() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, currentPage = 0)
            repository.getPokemonList(limit = pageSize, offset = 0).fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        pokemonList = response.results,
                        canLoadMore = response.next != null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            )
        }
    }
    
    fun loadMorePokemon() {
        val currentState = _uiState.value
        
        // Don't load more if we're already loading or there's no more data
        if (currentState.isLoading || currentState.isLoadingMore || !currentState.canLoadMore) {
            return
        }
        
        val nextPage = currentState.currentPage + 1
        val offset = nextPage * pageSize
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            
            repository.getPokemonList(limit = pageSize, offset = offset).fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingMore = false,
                        pokemonList = _uiState.value.pokemonList + response.results,
                        canLoadMore = response.next != null,
                        currentPage = nextPage
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingMore = false,
                        error = error.message
                    )
                }
            )
        }
    }
    
    fun searchPokemon(query: String) {
        if (query.isBlank()) {
            loadPokemonList()
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getPokemonByName(query.lowercase()).fold(
                onSuccess = { pokemon ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedPokemon = pokemon
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            )
        }
    }
    
    fun selectPokemon(name: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getPokemonByName(name).fold(
                onSuccess = { pokemon ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedPokemon = pokemon
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            )
        }
    }
    
    fun clearSelectedPokemon() {
        _uiState.value = _uiState.value.copy(selectedPokemon = null)
    }
    
    fun toggleFavorite(pokemonName: String) {
        val currentFavorites = _uiState.value.favorites.toMutableSet()
        if (pokemonName in currentFavorites) {
            currentFavorites.remove(pokemonName)
        } else {
            currentFavorites.add(pokemonName)
        }
        _uiState.value = _uiState.value.copy(favorites = currentFavorites)
        
        // Also update in repository
        viewModelScope.launch {
            _uiState.value.selectedPokemon?.let { pokemon ->
                repository.toggleFavoritePokemon(pokemon.id, pokemonName)
            }
        }
    }
    
    fun close() {
        repository.close()
    }
}

data class PokemonUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val pokemonList: List<PokemonListItem> = emptyList(),
    val selectedPokemon: Pokemon? = null,
    val favorites: Set<String> = emptySet(),
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val currentPage: Int = 0
)
