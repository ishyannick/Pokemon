package pl.polsl.gui.pokemonbrowser.data.model

import pl.polsl.gui.pokemonbrowser.data.local.CachedPokemonEntity
import pl.polsl.gui.pokemonbrowser.data.local.FavoritePokemonEntity
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonDetailResponse
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonListItemDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonSpeciesResponse

private const val ARTWORK_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/%d.png"

/**
 * The list endpoint does not return images, only `https://pokeapi.co/api/v2/pokemon/25/`.
 * The id is parsed from that URL and used to build the official artwork URL.
 */
fun officialArtworkUrl(id: Int): String = ARTWORK_URL.format(id)

fun parseIdFromUrl(url: String): Int? = url.trimEnd('/').substringAfterLast('/').toIntOrNull()

/** Returns null for malformed entries so a single bad row cannot break the whole list. */
fun PokemonListItemDto.toSummary(): PokemonSummary? {
    val id = parseIdFromUrl(url) ?: return null
    return PokemonSummary(id = id, name = name, imageUrl = officialArtworkUrl(id))
}

fun PokemonDetailResponse.toDomain(): PokemonDetail = PokemonDetail(
    id = id,
    name = name,
    imageUrl = sprites?.other?.officialArtwork?.frontDefault
        ?: sprites?.frontDefault
        ?: officialArtworkUrl(id),
    types = types.orEmpty().sortedBy { it.slot }.map { it.type.name },
    height = height,
    weight = weight,
    stats = stats.orEmpty().map { PokemonStat(name = it.stat.name, value = it.baseStat) },
)

fun PokemonSpeciesResponse.toDomain(language: String = "en"): PokemonSpecies = PokemonSpecies(
    genus = genera.orEmpty().firstOrNull { it.language.name == language }?.genus,
    flavorText = flavorTextEntries.orEmpty()
        .firstOrNull { it.language.name == language }
        ?.flavorText
        ?.let(::cleanFlavorText),
)

/** PokeAPI flavor texts contain hard line breaks and form-feed characters from the games. */
fun cleanFlavorText(raw: String): String =
    raw.replace(Regex("[\\n\\r\\u000c]+"), " ").replace(Regex("\\s{2,}"), " ").trim()

fun PokemonSummary.toCachedEntity(now: Long) =
    CachedPokemonEntity(id = id, name = name, imageUrl = imageUrl, updatedAt = now)

fun CachedPokemonEntity.toSummary() = PokemonSummary(id = id, name = name, imageUrl = imageUrl)

fun PokemonDetail.toFavoriteEntity(now: Long) = FavoritePokemonEntity(
    id = id,
    name = name,
    imageUrl = imageUrl,
    primaryType = primaryType,
    secondaryType = types.getOrNull(1),
    height = height,
    weight = weight,
    savedAt = now,
)

fun FavoritePokemonEntity.toDomain() = FavoritePokemon(
    id = id,
    name = name,
    imageUrl = imageUrl,
    primaryType = primaryType,
    secondaryType = secondaryType,
    height = height,
    weight = weight,
    savedAt = savedAt,
)

fun FavoritePokemon.toEntity() = FavoritePokemonEntity(
    id = id,
    name = name,
    imageUrl = imageUrl,
    primaryType = primaryType,
    secondaryType = secondaryType,
    height = height,
    weight = weight,
    savedAt = savedAt,
)

/** Offline fallback for the detail screen: stats are not stored locally. */
fun FavoritePokemonEntity.toOfflineDetail() = PokemonDetail(
    id = id,
    name = name,
    imageUrl = imageUrl,
    types = listOfNotNull(primaryType, secondaryType),
    height = height,
    weight = weight,
    stats = emptyList(),
    isOffline = true,
)
