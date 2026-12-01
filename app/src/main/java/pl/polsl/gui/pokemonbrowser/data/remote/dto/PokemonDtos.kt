package pl.polsl.gui.pokemonbrowser.data.remote.dto

import com.google.gson.annotations.SerializedName

/*
 * Remote models for PokeAPI (https://pokeapi.co/docs/v2).
 *
 * Only the fields actually used by the UI are modelled; Gson silently ignores the rest.
 * Collections are nullable because Gson bypasses Kotlin null-safety: a missing field
 * would otherwise turn into a surprise NullPointerException far away from the parser.
 */

/** Response of `GET /pokemon?limit=&offset=`. */
data class PokemonListResponse(
    @SerializedName("count") val count: Int,
    @SerializedName("next") val next: String?,
    @SerializedName("results") val results: List<PokemonListItemDto>?,
)

/** One entry of the list endpoint. The list endpoint only returns a name and a detail URL. */
data class PokemonListItemDto(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String,
)

/** Response of `GET /pokemon/{id or name}`. */
data class PokemonDetailResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    /** Height in decimetres. */
    @SerializedName("height") val height: Int,
    /** Weight in hectograms. */
    @SerializedName("weight") val weight: Int,
    @SerializedName("types") val types: List<TypeSlotDto>?,
    @SerializedName("stats") val stats: List<StatSlotDto>?,
    @SerializedName("sprites") val sprites: SpritesDto?,
)

data class TypeSlotDto(
    @SerializedName("slot") val slot: Int,
    @SerializedName("type") val type: NamedResourceDto,
)

data class StatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    @SerializedName("stat") val stat: NamedResourceDto,
)

data class SpritesDto(
    @SerializedName("front_default") val frontDefault: String?,
    @SerializedName("other") val other: OtherSpritesDto?,
)

data class OtherSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: ArtworkDto?,
)

data class ArtworkDto(
    @SerializedName("front_default") val frontDefault: String?,
)

data class NamedResourceDto(
    @SerializedName("name") val name: String,
)

/** Response of the optional second endpoint `GET /pokemon-species/{id}`. */
data class PokemonSpeciesResponse(
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextDto>?,
    @SerializedName("genera") val genera: List<GenusDto>?,
)

data class FlavorTextDto(
    @SerializedName("flavor_text") val flavorText: String,
    @SerializedName("language") val language: NamedResourceDto,
)

data class GenusDto(
    @SerializedName("genus") val genus: String,
    @SerializedName("language") val language: NamedResourceDto,
)
