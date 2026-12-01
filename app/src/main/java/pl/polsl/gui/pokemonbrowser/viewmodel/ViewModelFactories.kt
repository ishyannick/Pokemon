package pl.polsl.gui.pokemonbrowser.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import pl.polsl.gui.pokemonbrowser.PokemonApplication
import pl.polsl.gui.pokemonbrowser.repository.PokemonRepository

private fun CreationExtras.repository(): PokemonRepository =
    (checkNotNull(this[APPLICATION_KEY]) as PokemonApplication).container.pokemonRepository

/** Factories that inject the shared repository from [PokemonApplication]. */
object AppViewModelFactory {

    val pokemonList = viewModelFactory {
        initializer { PokemonListViewModel(repository()) }
    }

    /** The detail ViewModel reads the navigation argument from [androidx.lifecycle.SavedStateHandle]. */
    val pokemonDetail = viewModelFactory {
        initializer { PokemonDetailViewModel(createSavedStateHandle(), repository()) }
    }

    val favorites = viewModelFactory {
        initializer { FavoritesViewModel(repository()) }
    }
}
