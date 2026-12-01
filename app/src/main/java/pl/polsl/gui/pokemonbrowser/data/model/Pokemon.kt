package pl.polsl.gui.pokemonbrowser.data.model

/*
 * UI-facing models. The UI never sees Retrofit DTOs or Room entities directly,
 * so either side can change without touching composables.
 */

/** One row of the Pokémon list. */
data class PokemonSummary(
    val id: Int,
    val name: String,
    val imageUrl: String,
)

/** A page of the list, plus where it came from. */
data class PokemonPage(
    val items: List<PokemonSummary>,
    val hasMore: Boolean,
    /** True when the network failed and the items come from the Room cache. */
    val isFromCache: Boolean,
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val types: List<String>,
    /** Height in decimetres (PokeAPI unit). */
    val height: Int,
    /** Weight in hectograms (PokeAPI unit). */
    val weight: Int,
    val stats: List<PokemonStat>,
    /** True when built from the local favorites table because the network was unavailable. */
    val isOffline: Boolean = false,
) {
    val heightMeters: Double get() = height / 10.0
    val weightKg: Double get() = weight / 10.0
    val primaryType: String get() = types.firstOrNull() ?: "unknown"
}

data class PokemonStat(
    val name: String,
    val value: Int,
)

/** Extra data from the optional `/pokemon-species/{id}` endpoint. */
data class PokemonSpecies(
    val genus: String?,
    val flavorText: String?,
)

data class FavoritePokemon(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val primaryType: String,
    val secondaryType: String?,
    val height: Int,
    val weight: Int,
    val savedAt: Long,
)
