package com.yourname.pokedex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.yourname.pokedex.theme.PokedexTheme
import com.yourname.pokedex.ui.PokemonListScreen
import com.yourname.pokedex.ui.SearchBar
import com.yourname.pokedex.viewmodel.PokemonViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    PokedexTheme {
        val viewModel = remember { PokemonViewModel() }
        
        Column(modifier = Modifier.fillMaxSize()) {
            SearchBar(
                onSearch = { query ->
                    viewModel.searchPokemon(query)
                }
            )
            
            PokemonListScreen(
                viewModel = viewModel,
                onPokemonSelected = { name ->
                    viewModel.selectPokemon(name)
                }
            )
        }
    }
}