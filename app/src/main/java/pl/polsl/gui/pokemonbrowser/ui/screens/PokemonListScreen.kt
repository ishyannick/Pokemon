package pl.polsl.gui.pokemonbrowser.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.polsl.gui.pokemonbrowser.data.model.PokemonSummary
import pl.polsl.gui.pokemonbrowser.data.model.officialArtworkUrl
import pl.polsl.gui.pokemonbrowser.ui.components.EmptyView
import pl.polsl.gui.pokemonbrowser.ui.components.ErrorView
import pl.polsl.gui.pokemonbrowser.ui.components.LoadingView
import pl.polsl.gui.pokemonbrowser.ui.components.OfflineBanner
import pl.polsl.gui.pokemonbrowser.ui.components.PokemonCard
import pl.polsl.gui.pokemonbrowser.ui.theme.PokemonBrowserTheme
import pl.polsl.gui.pokemonbrowser.viewmodel.AppViewModelFactory
import pl.polsl.gui.pokemonbrowser.viewmodel.PokemonListUiState
import pl.polsl.gui.pokemonbrowser.viewmodel.PokemonListViewModel

/** Stateful entry point: wires the ViewModel to the stateless [PokemonListContent]. */
@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: PokemonListViewModel = viewModel(factory = AppViewModelFactory.pokemonList),
) {
    // Lifecycle-aware: collection stops while the screen is in the background.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    PokemonListContent(
        uiState = uiState,
        query = query,
        snackbarHostState = snackbarHostState,
        onQueryChange = viewModel::onQueryChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onPokemonClick = onPokemonClick,
        onFavoritesClick = onFavoritesClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    query: String,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pokémon Browser") },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = uiState !is PokemonListUiState.Loading,
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh list")
                    }
                    IconButton(onClick = onFavoritesClick) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Favorites")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (uiState) {
            PokemonListUiState.Loading -> LoadingView("Loading Pokémon…", contentModifier)

            is PokemonListUiState.Error -> ErrorView(
                message = uiState.message,
                onRetry = onRefresh,
                modifier = contentModifier,
            )

            is PokemonListUiState.Success -> Column(contentModifier) {
                if (uiState.isFromCache) {
                    OfflineBanner("Offline – showing ${uiState.totalLoaded} cached Pokémon. Pull to retry.")
                }
                SearchField(query = query, onQueryChange = onQueryChange)
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (uiState.pokemon.isEmpty()) {
                        EmptyView(
                            title = if (query.isBlank()) "No Pokémon" else "No matches",
                            message = if (query.isBlank()) {
                                "The list is empty. Try refreshing."
                            } else {
                                "No loaded Pokémon matches \"$query\"."
                            },
                        )
                    } else {
                        PokemonLazyList(
                            state = uiState,
                            isSearching = query.isNotBlank(),
                            onPokemonClick = onPokemonClick,
                            onLoadMore = onLoadMore,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Search by name or number") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

@Composable
private fun PokemonLazyList(
    state: PokemonListUiState.Success,
    isSearching: Boolean,
    onPokemonClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(state.pokemon, key = { it.id }) { pokemon ->
            PokemonCard(
                id = pokemon.id,
                name = pokemon.name,
                imageUrl = pokemon.imageUrl,
                onClick = { onPokemonClick(pokemon.id) },
            )
        }
        item(key = "footer") {
            ListFooter(state = state, isSearching = isSearching, onLoadMore = onLoadMore)
        }
    }
}

@Composable
private fun ListFooter(
    state: PokemonListUiState.Success,
    isSearching: Boolean,
    onLoadMore: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.isLoadingMore -> CircularProgressIndicator()

            state.loadMoreError != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    state.loadMoreError,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onLoadMore) { Text("Retry") }
            }

            state.canLoadMore -> OutlinedButton(onClick = onLoadMore) {
                Text("Load more (${state.totalLoaded} loaded)")
            }

            isSearching -> Text(
                "Searching among ${state.totalLoaded} loaded Pokémon",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            else -> Text(
                "${state.totalLoaded} Pokémon",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonListContentPreview() {
    val sample = listOf(
        PokemonSummary(1, "bulbasaur", officialArtworkUrl(1)),
        PokemonSummary(4, "charmander", officialArtworkUrl(4)),
        PokemonSummary(7, "squirtle", officialArtworkUrl(7)),
    )
    PokemonBrowserTheme {
        PokemonListContent(
            uiState = PokemonListUiState.Success(
                pokemon = sample,
                totalLoaded = sample.size,
                isFromCache = true,
                isRefreshing = false,
                isLoadingMore = false,
                canLoadMore = true,
                loadMoreError = null,
            ),
            query = "",
            snackbarHostState = remember { SnackbarHostState() },
            onQueryChange = {},
            onRefresh = {},
            onLoadMore = {},
            onPokemonClick = {},
            onFavoritesClick = {},
        )
    }
}
