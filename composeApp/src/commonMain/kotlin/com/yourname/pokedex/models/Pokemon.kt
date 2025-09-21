package com.yourname.pokedex.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pokemon(
    val id: Int = 0,
    val name: String = "",
    val height: Int = 0,
    val weight: Int = 0,
    val sprites: Sprites,
    val types: List<TypeSlot> = emptyList(),
    val stats: List<Stat> = emptyList(),
    val abilities: List<Ability> = emptyList()
)

@Serializable
data class Sprites(
    @SerialName("front_default")
    val frontDefault: String?,
    @SerialName("front_shiny")
    val frontShiny: String?,
    @SerialName("back_default")
    val backDefault: String?,
    @SerialName("back_shiny")
    val backShiny: String?
)

@Serializable
data class TypeSlot(
    val slot: Int = 0,
    val type: Type
)

@Serializable
data class Type(
    val name: String = "",
    val url: String = ""
)

@Serializable
data class Stat(
    val baseStat: Int = 0,
    val effort: Int = 0,
    val stat: StatDetail
)

@Serializable
data class StatDetail(
    val name: String = "",
    val url: String = ""
)

@Serializable
data class Ability(
    val ability: AbilityDetail,
    val isHidden: Boolean = false,
    val slot: Int
)

@Serializable
data class AbilityDetail(
    val name: String = "",
    val url: String = ""
)

@Serializable
data class PokemonListResponse(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<PokemonListItem> = emptyList()
)

@Serializable
data class PokemonListItem(
    val name: String = "",
    val url: String = ""
)
