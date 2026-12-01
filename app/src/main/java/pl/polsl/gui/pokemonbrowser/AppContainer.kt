package pl.polsl.gui.pokemonbrowser

import android.content.Context
import pl.polsl.gui.pokemonbrowser.data.local.PokemonDatabase
import pl.polsl.gui.pokemonbrowser.data.remote.RetrofitClient
import pl.polsl.gui.pokemonbrowser.repository.PokemonRepository

/**
 * Minimal manual dependency injection: one instance of each dependency for the whole app.
 * (Hilt would be the production choice; this keeps the lab small and explicit.)
 */
class AppContainer(context: Context) {

    private val database by lazy { PokemonDatabase.create(context) }

    private val api by lazy { RetrofitClient.createService() }

    val pokemonRepository: PokemonRepository by lazy {
        PokemonRepository(
            api = api,
            favoriteDao = database.favoritePokemonDao(),
            cacheDao = database.cachedPokemonDao(),
        )
    }
}
