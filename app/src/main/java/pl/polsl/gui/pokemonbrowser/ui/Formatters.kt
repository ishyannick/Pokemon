package pl.polsl.gui.pokemonbrowser.ui

import java.util.Locale

/** "mr-mime" -> "Mr Mime" */
fun formatPokemonName(name: String): String =
    name.split('-').joinToString(" ") { part ->
        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }

/** 25 -> "#025" */
fun formatPokemonId(id: Int): String = "#%03d".format(Locale.ROOT, id)

fun formatStatName(name: String): String = when (name) {
    "hp" -> "HP"
    "attack" -> "Attack"
    "defense" -> "Defense"
    "special-attack" -> "Sp. Atk"
    "special-defense" -> "Sp. Def"
    "speed" -> "Speed"
    else -> formatPokemonName(name)
}

fun formatDecimal(value: Double): String = "%.1f".format(Locale.getDefault(), value)
