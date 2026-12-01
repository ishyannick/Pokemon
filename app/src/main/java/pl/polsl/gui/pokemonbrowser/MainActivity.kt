package pl.polsl.gui.pokemonbrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pl.polsl.gui.pokemonbrowser.ui.navigation.PokemonNavGraph
import pl.polsl.gui.pokemonbrowser.ui.theme.PokemonBrowserTheme

/** Single activity; all screens are composables inside [PokemonNavGraph]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokemonBrowserTheme {
                PokemonNavGraph()
            }
        }
    }
}
