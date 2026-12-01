package pl.polsl.gui.pokemonbrowser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.polsl.gui.pokemonbrowser.data.model.PokemonDetail
import pl.polsl.gui.pokemonbrowser.data.model.PokemonSpecies
import pl.polsl.gui.pokemonbrowser.data.model.PokemonStat
import pl.polsl.gui.pokemonbrowser.data.model.officialArtworkUrl
import pl.polsl.gui.pokemonbrowser.ui.components.ErrorView
import pl.polsl.gui.pokemonbrowser.ui.components.LoadingView
import pl.polsl.gui.pokemonbrowser.ui.components.OfflineBanner
import pl.polsl.gui.pokemonbrowser.ui.components.PokemonImage
import pl.polsl.gui.pokemonbrowser.ui.components.StatRow
import pl.polsl.gui.pokemonbrowser.ui.components.TypeChipRow
import pl.polsl.gui.pokemonbrowser.ui.formatDecimal
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonId
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonName
import pl.polsl.gui.pokemonbrowser.ui.theme.PokemonBrowserTheme
import pl.polsl.gui.pokemonbrowser.ui.theme.pokemonTypeColor
import pl.polsl.gui.pokemonbrowser.viewmodel.AppViewModelFactory
import pl.polsl.gui.pokemonbrowser.viewmodel.PokemonDetailUiState
import pl.polsl.gui.pokemonbrowser.viewmodel.PokemonDetailViewModel

@Composable
fun PokemonDetailScreen(
    onBack: () -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = AppViewModelFactory.pokemonDetail),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    PokemonDetailContent(
        pokemonId = viewModel.pokemonId,
        uiState = uiState,
        isFavorite = isFavorite,
        isSaving = isSaving,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::load,
        onToggleFavorite = viewModel::toggleFavorite,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    pokemonId: Int,
    uiState: PokemonDetailUiState,
    isFavorite: Boolean,
    isSaving: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val success = uiState as? PokemonDetailUiState.Success
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(success?.detail?.let { formatPokemonName(it.name) } ?: formatPokemonId(pokemonId))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (success != null) {
                        IconButton(onClick = onToggleFavorite, enabled = !isSaving) {
                            Icon(
                                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.Unspecified,
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            PokemonDetailUiState.Loading -> LoadingView("Loading ${formatPokemonId(pokemonId)}…", modifier)
            is PokemonDetailUiState.Error -> ErrorView(
                message = uiState.message,
                onRetry = onRetry,
                modifier = modifier,
                title = "Couldn't load this Pokémon",
            )
            is PokemonDetailUiState.Success -> DetailBody(
                state = uiState,
                isFavorite = isFavorite,
                isSaving = isSaving,
                onToggleFavorite = onToggleFavorite,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun DetailBody(
    state: PokemonDetailUiState.Success,
    isFavorite: Boolean,
    isSaving: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = state.detail
    val typeColor = pokemonTypeColor(detail.primaryType)

    Column(modifier.verticalScroll(rememberScrollState())) {
        if (detail.isOffline) {
            OfflineBanner("Offline – showing your saved copy. Stats need a connection.")
        }

        // Header with artwork on a type-colored gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Brush.verticalGradient(listOf(typeColor.copy(alpha = 0.55f), typeColor.copy(alpha = 0.05f))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            PokemonImage(
                imageUrl = detail.imageUrl,
                contentDescription = formatPokemonName(detail.name),
                modifier = Modifier.size(210.dp),
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    formatPokemonId(detail.id),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    formatPokemonName(detail.name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                state.species?.genus?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            TypeChipRow(detail.types)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoCard("Height", "${formatDecimal(detail.heightMeters)} m", Modifier.weight(1f))
                InfoCard("Weight", "${formatDecimal(detail.weightKg)} kg", Modifier.weight(1f))
            }

            when {
                state.isSpeciesLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading Pokédex entry…", style = MaterialTheme.typography.bodySmall)
                }
                state.species?.flavorText != null -> Text(
                    "“${state.species.flavorText}”",
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                )
            }

            if (detail.stats.isNotEmpty()) {
                Text("Base stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    detail.stats.forEach { StatRow(it.name, it.value) }
                }
            }

            FavoriteButton(isFavorite = isFavorite, isSaving = isSaving, onClick = onToggleFavorite)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, isSaving: Boolean, onClick: () -> Unit) {
    val content: @Composable () -> Unit = {
        if (isSaving) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null)
        }
        Spacer(Modifier.width(8.dp))
        Text(if (isFavorite) "Remove from favorites" else "Save to favorites")
    }
    val modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
    if (isFavorite) {
        OutlinedButton(onClick = onClick, enabled = !isSaving, modifier = modifier) { content() }
    } else {
        Button(
            onClick = onClick,
            enabled = !isSaving,
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(),
        ) { content() }
    }
}

@Composable
private fun InfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PokemonDetailPreview() {
    PokemonBrowserTheme {
        PokemonDetailContent(
            pokemonId = 25,
            uiState = PokemonDetailUiState.Success(
                detail = PokemonDetail(
                    id = 25,
                    name = "pikachu",
                    imageUrl = officialArtworkUrl(25),
                    types = listOf("electric"),
                    height = 4,
                    weight = 60,
                    stats = listOf(
                        PokemonStat("hp", 35), PokemonStat("attack", 55), PokemonStat("defense", 40),
                        PokemonStat("special-attack", 50), PokemonStat("special-defense", 50), PokemonStat("speed", 90),
                    ),
                ),
                species = PokemonSpecies(
                    genus = "Mouse Pokémon",
                    flavorText = "When several of these Pokémon gather, their electricity could build and cause lightning storms.",
                ),
            ),
            isFavorite = false,
            isSaving = false,
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
        )
    }
}
