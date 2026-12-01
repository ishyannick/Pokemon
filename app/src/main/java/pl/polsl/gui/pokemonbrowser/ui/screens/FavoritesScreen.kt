package pl.polsl.gui.pokemonbrowser.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import pl.polsl.gui.pokemonbrowser.data.model.FavoritePokemon
import pl.polsl.gui.pokemonbrowser.ui.components.EmptyView
import pl.polsl.gui.pokemonbrowser.ui.components.ErrorView
import pl.polsl.gui.pokemonbrowser.ui.components.LoadingView
import pl.polsl.gui.pokemonbrowser.ui.components.PokemonCard
import pl.polsl.gui.pokemonbrowser.ui.components.TypeChip
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonName
import pl.polsl.gui.pokemonbrowser.viewmodel.AppViewModelFactory
import pl.polsl.gui.pokemonbrowser.viewmodel.FavoritesSort
import pl.polsl.gui.pokemonbrowser.viewmodel.FavoritesUiState
import pl.polsl.gui.pokemonbrowser.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = AppViewModelFactory.favorites),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val onDelete: (FavoritePokemon) -> Unit = { favorite ->
        viewModel.remove(favorite)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "${formatPokemonName(favorite.name)} removed",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoRemove(favorite)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (val state = uiState) {
            FavoritesUiState.Loading -> LoadingView("Loading favorites…", modifier)
            is FavoritesUiState.Error -> ErrorView(state.message, onRetry = {}, modifier = modifier)
            is FavoritesUiState.Success -> Column(modifier) {
                SortChips(selected = state.sort, onSelect = viewModel::setSort)
                if (state.favorites.isEmpty()) {
                    EmptyView(
                        title = "No favorites yet",
                        message = "Open any Pokémon and tap \"Save to favorites\". " +
                            "Saved Pokémon stay available offline and after restarting the app.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.favorites, key = { it.id }) { favorite ->
                            PokemonCard(
                                id = favorite.id,
                                name = favorite.name,
                                imageUrl = favorite.imageUrl,
                                onClick = { onPokemonClick(favorite.id) },
                                modifier = Modifier.animateItem(),
                                supportingContent = { TypeChip(favorite.primaryType) },
                                trailingContent = {
                                    IconButton(onClick = { onDelete(favorite) }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Remove ${formatPokemonName(favorite.name)}",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortChips(selected: FavoritesSort, onSelect: (FavoritesSort) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FavoritesSort.entries.forEach { sort ->
            FilterChip(
                selected = sort == selected,
                onClick = { onSelect(sort) },
                label = { Text(sort.label) },
            )
        }
    }
}
