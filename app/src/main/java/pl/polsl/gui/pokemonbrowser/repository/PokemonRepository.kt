package pl.polsl.gui.pokemonbrowser.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.polsl.gui.pokemonbrowser.data.local.CachedPokemonDao
import pl.polsl.gui.pokemonbrowser.data.local.FavoritePokemonDao
import pl.polsl.gui.pokemonbrowser.data.model.FavoritePokemon
import pl.polsl.gui.pokemonbrowser.data.model.PokemonDetail
import pl.polsl.gui.pokemonbrowser.data.model.PokemonPage
import pl.polsl.gui.pokemonbrowser.data.model.PokemonSpecies
import pl.polsl.gui.pokemonbrowser.data.model.toCachedEntity
import pl.polsl.gui.pokemonbrowser.data.model.toDomain
import pl.polsl.gui.pokemonbrowser.data.model.toEntity
import pl.polsl.gui.pokemonbrowser.data.model.toFavoriteEntity
import pl.polsl.gui.pokemonbrowser.data.model.toOfflineDetail
import pl.polsl.gui.pokemonbrowser.data.model.toSummary
import pl.polsl.gui.pokemonbrowser.data.remote.PokeApiService
import java.io.IOException

/**
 * Single source of Pokémon data for the ViewModels. Coordinates Retrofit (remote)
 * and Room (favorites + offline list cache).
 *
 * Retrofit and Room suspend functions are main-safe, so no explicit dispatcher switching is needed.
 */
class PokemonRepository(
    private val api: PokeApiService,
    private val favoriteDao: FavoritePokemonDao,
    private val cacheDao: CachedPokemonDao,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    /**
     * Loads one page of the list. Successful pages are written to the Room cache.
     * If the first page fails to load, cached entries are returned instead (flagged with
     * [PokemonPage.isFromCache]) so the app stays usable offline.
     */
    suspend fun fetchPokemonList(limit: Int, offset: Int): Result<PokemonPage> {
        val remote = resultOf {
            val response = api.getPokemonList(limit = limit, offset = offset)
            val items = response.results.orEmpty().mapNotNull { it.toSummary() }
            val now = clock()
            cacheDao.upsertAll(items.map { it.toCachedEntity(now) })
            PokemonPage(items = items, hasMore = response.next != null, isFromCache = false)
        }
        if (remote.isSuccess || offset != 0) return remote

        val cached = resultOf { cacheDao.getAll() }.getOrDefault(emptyList())
        return if (cached.isNotEmpty()) {
            Result.success(PokemonPage(cached.map { it.toSummary() }, hasMore = false, isFromCache = true))
        } else {
            remote
        }
    }

    /**
     * Loads one Pokémon. When offline, falls back to the favorites table so saved
     * Pokémon can still be opened without network.
     */
    suspend fun fetchPokemonDetail(id: Int): Result<PokemonDetail> {
        val remote = resultOf { api.getPokemonDetail(id.toString()).toDomain() }
        if (remote.isSuccess || remote.exceptionOrNull() !is IOException) return remote

        val saved = resultOf { favoriteDao.getById(id) }.getOrNull()
        return saved?.let { Result.success(it.toOfflineDetail()) } ?: remote
    }

    /** Optional second endpoint: genus and flavor text. */
    suspend fun fetchPokemonSpecies(id: Int): Result<PokemonSpecies> =
        resultOf { api.getPokemonSpecies(id).toDomain() }

    fun observeFavorites(): Flow<List<FavoritePokemon>> =
        favoriteDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeIsFavorite(id: Int): Flow<Boolean> = favoriteDao.observeIsFavorite(id)

    suspend fun isFavorite(id: Int): Boolean = favoriteDao.isFavorite(id)

    /** @return true if inserted, false if it was already saved (duplicates are ignored). */
    suspend fun saveFavorite(detail: PokemonDetail): Boolean =
        favoriteDao.insert(detail.toFavoriteEntity(clock())) != -1L

    /** Re-inserts a previously removed favorite, keeping its original save time (used for "Undo"). */
    suspend fun restoreFavorite(favorite: FavoritePokemon) {
        favoriteDao.insert(favorite.toEntity())
    }

    suspend fun removeFavorite(id: Int) = favoriteDao.deleteById(id)
}
