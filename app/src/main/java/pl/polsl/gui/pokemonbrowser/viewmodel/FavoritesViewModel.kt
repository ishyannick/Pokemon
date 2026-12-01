package pl.polsl.gui.pokemonbrowser.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.polsl.gui.pokemonbrowser.data.model.FavoritePokemon
import pl.polsl.gui.pokemonbrowser.repository.PokemonRepository

enum class FavoritesSort(val label: String) {
    RECENT("Recently saved"),
    NAME("Name A–Z"),
}

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState

    data class Error(val message: String) : FavoritesUiState

    data class Success(
        val favorites: List<FavoritePokemon>,
        val sort: FavoritesSort,
    ) : FavoritesUiState
}

class FavoritesViewModel(
    private val repository: PokemonRepository,
) : ViewModel() {

    private val sort = MutableStateFlow(FavoritesSort.RECENT)

    /** Room emits a new list on every insert/delete, so the UI always reflects the database. */
    val uiState: StateFlow<FavoritesUiState> =
        combine(repository.observeFavorites(), sort) { favorites, sort ->
            val sorted = when (sort) {
                FavoritesSort.RECENT -> favorites.sortedByDescending { it.savedAt }
                FavoritesSort.NAME -> favorites.sortedBy { it.name }
            }
            FavoritesUiState.Success(sorted, sort) as FavoritesUiState
        }
            .catch { emit(FavoritesUiState.Error("Could not read favorites: ${it.message}")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState.Loading)

    fun setSort(newSort: FavoritesSort) {
        sort.value = newSort
    }

    fun remove(favorite: FavoritePokemon) {
        viewModelScope.launch { repository.removeFavorite(favorite.id) }
    }

    fun undoRemove(favorite: FavoritePokemon) {
        viewModelScope.launch { repository.restoreFavorite(favorite) }
    }
}
