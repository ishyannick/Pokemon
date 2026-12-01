package pl.polsl.gui.pokemonbrowser.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.polsl.gui.pokemonbrowser.data.model.PokemonSummary
import pl.polsl.gui.pokemonbrowser.repository.PokemonRepository
import pl.polsl.gui.pokemonbrowser.repository.toUserMessage

sealed interface PokemonListUiState {
    data object Loading : PokemonListUiState

    data class Error(val message: String) : PokemonListUiState

    data class Success(
        /** Items after applying the search query. */
        val pokemon: List<PokemonSummary>,
        val totalLoaded: Int,
        val isFromCache: Boolean,
        val isRefreshing: Boolean,
        val isLoadingMore: Boolean,
        val canLoadMore: Boolean,
        val loadMoreError: String?,
    ) : PokemonListUiState
}

class PokemonListViewModel(
    private val repository: PokemonRepository,
) : ViewModel() {

    /** Raw, unfiltered state owned by this ViewModel. */
    private data class ListState(
        val items: List<PokemonSummary> = emptyList(),
        val isInitialLoading: Boolean = true,
        val error: String? = null,
        val isFromCache: Boolean = false,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val canLoadMore: Boolean = false,
        val loadMoreError: String? = null,
    )

    private val state = MutableStateFlow(ListState())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** One-off messages (e.g. snackbar) that must not be replayed after rotation. */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    val uiState: StateFlow<PokemonListUiState> = combine(state, _query, ::toUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PokemonListUiState.Loading)

    /** Only one load runs at a time, so rapid refresh taps can't race or crash. */
    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    /** Reloads the first page. Keeps current items visible while refreshing. */
    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val hadData = state.value.items.isNotEmpty()
            state.update {
                it.copy(
                    isInitialLoading = !hadData,
                    isRefreshing = hadData,
                    error = null,
                    isLoadingMore = false,
                    loadMoreError = null,
                )
            }
            repository.fetchPokemonList(limit = PAGE_SIZE, offset = 0)
                .onSuccess { page ->
                    state.update {
                        it.copy(
                            items = page.items,
                            isFromCache = page.isFromCache,
                            canLoadMore = page.hasMore,
                            isInitialLoading = false,
                            isRefreshing = false,
                        )
                    }
                    if (page.isFromCache) _messages.send("You're offline – showing cached Pokémon.")
                }
                .onFailure { error ->
                    val message = error.toUserMessage()
                    state.update { it.copy(isInitialLoading = false, isRefreshing = false) }
                    if (hadData) {
                        _messages.send("Refresh failed. $message")
                    } else {
                        state.update { it.copy(error = message) }
                    }
                }
        }
    }

    /** Loads the next page using limit/offset pagination. */
    fun loadMore() {
        val current = state.value
        if (loadJob?.isActive == true || !current.canLoadMore || current.isFromCache) return

        loadJob = viewModelScope.launch {
            state.update { it.copy(isLoadingMore = true, loadMoreError = null) }
            repository.fetchPokemonList(limit = PAGE_SIZE, offset = current.items.size)
                .onSuccess { page ->
                    state.update {
                        it.copy(
                            items = (it.items + page.items).distinctBy { p -> p.id },
                            canLoadMore = page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { error ->
                    state.update { it.copy(isLoadingMore = false, loadMoreError = error.toUserMessage()) }
                }
        }
    }

    private fun toUiState(state: ListState, query: String): PokemonListUiState = when {
        state.isInitialLoading -> PokemonListUiState.Loading
        state.error != null -> PokemonListUiState.Error(state.error)
        else -> {
            val q = query.trim().lowercase()
            val filtered = if (q.isEmpty()) {
                state.items
            } else {
                state.items.filter { it.name.contains(q) || it.id.toString() == q }
            }
            PokemonListUiState.Success(
                pokemon = filtered,
                totalLoaded = state.items.size,
                isFromCache = state.isFromCache,
                isRefreshing = state.isRefreshing,
                isLoadingMore = state.isLoadingMore,
                canLoadMore = state.canLoadMore && !state.isFromCache && q.isEmpty(),
                loadMoreError = state.loadMoreError,
            )
        }
    }

    companion object {
        const val PAGE_SIZE = 30
    }
}
