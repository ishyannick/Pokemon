package pl.polsl.gui.pokemonbrowser.data.remote

import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonDetailResponse
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonListResponse
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonSpeciesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit definition of the PokeAPI endpoints used by the app.
 *
 * All functions are `suspend`, so Retrofit runs them off the main thread and they can be
 * called directly from `viewModelScope`.
 */
interface PokeApiService {

    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
    ): PokemonListResponse

    @GET("pokemon/{idOrName}")
    suspend fun getPokemonDetail(@Path("idOrName") idOrName: String): PokemonDetailResponse

    @GET("pokemon-species/{id}")
    suspend fun getPokemonSpecies(@Path("id") id: Int): PokemonSpeciesResponse
}
