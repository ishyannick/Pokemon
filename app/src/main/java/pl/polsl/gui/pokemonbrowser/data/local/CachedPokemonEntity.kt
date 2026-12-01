package pl.polsl.gui.pokemonbrowser.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A list entry downloaded from `/pokemon`, cached so the list can still be shown offline.
 */
@Entity(tableName = "cached_pokemon")
data class CachedPokemonEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String,
    val updatedAt: Long,
)
