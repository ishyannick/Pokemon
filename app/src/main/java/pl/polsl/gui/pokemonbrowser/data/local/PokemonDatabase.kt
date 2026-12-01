package pl.polsl.gui.pokemonbrowser.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoritePokemonEntity::class, CachedPokemonEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class PokemonDatabase : RoomDatabase() {

    abstract fun favoritePokemonDao(): FavoritePokemonDao

    abstract fun cachedPokemonDao(): CachedPokemonDao

    companion object {
        private const val DATABASE_NAME = "pokemon_browser.db"

        fun create(context: Context): PokemonDatabase =
            Room.databaseBuilder(context.applicationContext, PokemonDatabase::class.java, DATABASE_NAME)
                .build()
    }
}
