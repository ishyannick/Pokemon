package pl.polsl.gui.pokemonbrowser.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonId
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonName
import pl.polsl.gui.pokemonbrowser.ui.formatStatName
import pl.polsl.gui.pokemonbrowser.ui.theme.PokemonBrowserTheme
import pl.polsl.gui.pokemonbrowser.ui.theme.pokemonTypeColor

/** Sprite loaded asynchronously by Coil (network + memory/disk cache). */
@Composable
fun PokemonImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
        error = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier,
    )
}

/**
 * Reusable row card for one Pokémon, used by the list and favorites screens.
 */
@Composable
fun PokemonCard(
    id: Int,
    name: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                PokemonImage(
                    imageUrl = imageUrl,
                    contentDescription = formatPokemonName(name),
                    modifier = Modifier.size(56.dp),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatPokemonId(id),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatPokemonName(name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (supportingContent != null) {
                    Spacer(Modifier.height(4.dp))
                    supportingContent()
                }
            }
            trailingContent?.invoke()
        }
    }
}

@Composable
fun TypeChip(type: String, modifier: Modifier = Modifier) {
    Text(
        text = formatPokemonName(type),
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(pokemonTypeColor(type))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
fun TypeChipRow(types: List<String>, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { TypeChip(it) }
    }
}

/** One base stat as a labelled bar. 255 is the highest possible base stat. */
@Composable
fun StatRow(name: String, value: Int, modifier: Modifier = Modifier, maxValue: Int = 255) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = formatStatName(name),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(72.dp),
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(40.dp),
        )
        LinearProgressIndicator(
            progress = { (value.toFloat() / maxValue).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = statColor(value),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
        )
    }
}

private fun statColor(value: Int): Color = when {
    value < 50 -> Color(0xFFE57373)
    value < 80 -> Color(0xFFFFB74D)
    value < 110 -> Color(0xFFAED581)
    else -> Color(0xFF4CAF50)
}

@Preview(showBackground = true)
@Composable
private fun PokemonCardPreview() {
    PokemonBrowserTheme {
        PokemonCard(
            id = 25,
            name = "pikachu",
            imageUrl = "",
            onClick = {},
            modifier = Modifier.padding(16.dp),
            supportingContent = { TypeChip("electric") },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatRowPreview() {
    PokemonBrowserTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StatRow("hp", 35)
            StatRow("special-attack", 120)
        }
    }
}
