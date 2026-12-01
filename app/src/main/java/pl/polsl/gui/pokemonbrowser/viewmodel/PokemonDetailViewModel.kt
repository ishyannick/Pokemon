package pl.polsl.gui.pokemonbrowser.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.polsl.gui.pokemonbrowser.data.model.PokemonDetail
import pl.polsl.gui.pokemonbrowser.data.model.PokemonSpecies
import pl.polsl.gui.pokemonbrowser.repository.PokemonRepository
import pl.polsl.gui.pokemonbrowser.repository.resultOf
import pl.polsl.gui.pokemonbrowser.repository.toUserMessage
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonName
import pl.polsl.gui.pokemonbrowser.ui.navigation.Routes

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState

    data class Error(val message: String) : PokemonDetailUiState

    data class Success(
        val detail: PokemonDetail,
        val species: PokemonSpecies? = null,
        val isSpeciesLoading: Boolean = false,
    ) : PokemonDetailUiState
}

class PokemonDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PokemonRepository,
) : ViewModel() {

    /** Navigation argument from the route `pokemon/{pokemonId}`. */
    val pokemonId: Int = checkNotNull(savedStateHandle[Routes.ARG_POKEMON_ID]) {
        "Missing ${Routes.ARG_POKEMON_ID} navigation argument"
    }

    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    /** Live from Room, so the button updates automatically, also after deleting from Favorites. */
    val isFavorite: StateFlow<Boolean> = repository.observeIsFavorite(pokemonId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading
            val result = repository.fetchPokemonDetail(pokemonId)
            val detail = result.getOrElse { error ->
                _uiState.value = PokemonDetailUiState.Error(error.toUserMessage())
                return@launch
            }
            if (detail.isOffline) {
                _uiState.value = PokemonDetailUiState.Success(detail)
                return@launch
            }

            _uiState.value = PokemonDetailUiState.Success(detail, isSpeciesLoading = true)
            // Species info is optional: if it fails, the screen simply doesn't show it.
            val species = repository.fetchPokemonSpecies(pokemonId).getOrNull()
            _uiState.update { current ->
                (current as? PokemonDetailUiState.Success)
                    ?.copy(species = species, isSpeciesLoading = false)
                    ?: current
            }
        }
    }

    /** Saves the Pokémon to Room, or removes it if it's already a favorite. */
    fun toggleFavorite() {
        val detail = (_uiState.value as? PokemonDetailUiState.Success)?.detail ?: return
        if (_isSaving.value) return // ignore double taps while the DB operation runs

        viewModelScope.launch {
            _isSaving.value = true
            val name = formatPokemonName(detail.name)
            val message = resultOf {
                if (repository.isFavorite(detail.id)) {
                    repository.removeFavorite(detail.id)
                    "$name removed from favorites"
                } else if (repository.saveFavorite(detail)) {
                    "$name saved to favorites"
                } else {
                    "$name is already in your favorites"
                }
            }.getOrElse { "Could not update favorites: ${it.message}" }
            _isSaving.value = false
            _messages.send(message)
        }
    }
}
