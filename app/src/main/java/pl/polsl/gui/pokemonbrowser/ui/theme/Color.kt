package pl.polsl.gui.pokemonbrowser.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette (Poké Ball red + deep blue)
val PokeRed = Color(0xFFD32F2F)
val PokeRedLight = Color(0xFFFFB4AB)
val PokeBlue = Color(0xFF3B5BA7)
val PokeBlueLight = Color(0xFFB1C5FF)
val PokeYellow = Color(0xFFFFCB05)
val PokeYellowDark = Color(0xFFE0B000)

/** Classic per-type colors used for chips and detail headers. */
fun pokemonTypeColor(type: String): Color = when (type.lowercase()) {
    "normal" -> Color(0xFFA8A77A)
    "fire" -> Color(0xFFEE8130)
    "water" -> Color(0xFF6390F0)
    "electric" -> Color(0xFFF7D02C)
    "grass" -> Color(0xFF7AC74C)
    "ice" -> Color(0xFF96D9D6)
    "fighting" -> Color(0xFFC22E28)
    "poison" -> Color(0xFFA33EA1)
    "ground" -> Color(0xFFE2BF65)
    "flying" -> Color(0xFFA98FF3)
    "psychic" -> Color(0xFFF95587)
    "bug" -> Color(0xFFA6B91A)
    "rock" -> Color(0xFFB6A136)
    "ghost" -> Color(0xFF735797)
    "dragon" -> Color(0xFF6F35FC)
    "dark" -> Color(0xFF705746)
    "steel" -> Color(0xFFB7B7CE)
    "fairy" -> Color(0xFFD685AD)
    else -> Color(0xFF9E9E9E)
}
