package com.yourname.pokedex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.yourname.pokedex.viewmodel.PokemonViewModel

@Composable
fun PokemonListScreen(
    viewModel: PokemonViewModel,
    onPokemonSelected: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            Text(
                text = "Loading...",
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (uiState.error != null) {
            Text(
                text = uiState.error ?: "Unknown error",
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.error
            )
        } else {
            if (uiState.selectedPokemon != null) {
                // Show detail screen
                val selectedPokemon = uiState.selectedPokemon!!
                PokemonDetailScreen(
                    pokemon = selectedPokemon,
                    onBack = { viewModel.clearSelectedPokemon() }
                )
            } else {
                // Show list screen
                PokemonGrid(
                    pokemonList = uiState.pokemonList,
                    onPokemonSelected = onPokemonSelected,
                    onLoadMore = { viewModel.loadMorePokemon() },
                    isLoadingMore = uiState.isLoadingMore,
                    canLoadMore = uiState.canLoadMore
                )
            }
        }
    }
}

@Composable
fun PokemonGrid(
    pokemonList: List<com.yourname.pokedex.models.PokemonListItem>,
    onPokemonSelected: (String) -> Unit,
    onLoadMore: () -> Unit,
    isLoadingMore: Boolean = false,
    canLoadMore: Boolean = true
) {
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    
    // Calculate if we should load more items
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = gridState.layoutInfo.visibleItemsInfo.lastOrNull()
            if (lastVisibleItem == null) {
                false
            } else {
                // Load more when the last visible item is close to the end
                lastVisibleItem.index >= gridState.layoutInfo.totalItemsCount - 5 && canLoadMore && !isLoadingMore
            }
        }
    }
    
    // Trigger load more when we reach the end
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            onLoadMore()
        }
    }
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        state = gridState
    ) {
        itemsIndexed(pokemonList) { _, pokemon ->
            PokemonCard(
                pokemon = pokemon,
                onClick = { onPokemonSelected(pokemon.name) }
            )
        }
        
        if (isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Loading more Pokémon...")
                }
            }
        }
    }
}

@Composable
fun PokemonCard(
    pokemon: com.yourname.pokedex.models.PokemonListItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Extract ID from URL
        val id = pokemon.url.split("/").dropLast(1).lastOrNull()?.toIntOrNull() ?: 0
        
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
//            Text(
//                text = "?",
//                style = MaterialTheme.typography.headlineMedium,
//                fontWeight = FontWeight.Bold
//            )
            val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${id}.png"
            val imageLoader = ImageLoader.Builder(LocalPlatformContext.current).build()

            // Display the actual Pokemon image using AsyncImage
            AsyncImage(
                model = imageUrl,
                contentDescription = "Pokemon Image",
                imageLoader = imageLoader,
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray.copy(alpha = 0.3f)),
                contentScale = ContentScale.Fit
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = pokemon.name.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "#$id",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
