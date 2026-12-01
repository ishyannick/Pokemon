package pl.polsl.gui.pokemonbrowser.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface CachedPokemonDao {

    @Upsert
    suspend fun upsertAll(items: List<CachedPokemonEntity>)

    @Query("SELECT * FROM cached_pokemon ORDER BY id ASC")
    suspend fun getAll(): List<CachedPokemonEntity>
}
