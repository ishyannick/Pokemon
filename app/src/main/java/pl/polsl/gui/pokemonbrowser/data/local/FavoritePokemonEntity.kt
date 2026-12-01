package pl.polsl.gui.pokemonbrowser.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A Pokémon the user saved as a favorite.
 *
 * The PokeAPI id is the primary key, so the same Pokémon can never be stored twice.
 */
@Entity(tableName = "favorites")
data class FavoritePokemonEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String,
    val primaryType: String,
    val secondaryType: String?,
    /** Height in decimetres, as returned by the API. */
    val height: Int,
    /** Weight in hectograms, as returned by the API. */
    val weight: Int,
    /** Epoch millis of when the user saved it. */
    val savedAt: Long,
)
