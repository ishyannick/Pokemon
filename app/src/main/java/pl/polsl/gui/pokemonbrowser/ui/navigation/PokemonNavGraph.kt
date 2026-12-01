package pl.polsl.gui.pokemonbrowser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pl.polsl.gui.pokemonbrowser.ui.screens.FavoritesScreen
import pl.polsl.gui.pokemonbrowser.ui.screens.PokemonDetailScreen
import pl.polsl.gui.pokemonbrowser.ui.screens.PokemonListScreen

/** Simple string routes – easy to read in logs and to debug. */
object Routes {
    const val ARG_POKEMON_ID = "pokemonId"

    const val LIST = "pokemon"
    const val DETAIL = "pokemon/{$ARG_POKEMON_ID}"
    const val FAVORITES = "favorites"

    fun detail(id: Int) = "pokemon/$id"
}

@Composable
fun PokemonNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Routes.LIST, modifier = modifier) {

        composable(Routes.LIST) { entry ->
            PokemonListScreen(
                onPokemonClick = { id -> entry.ifResumed { navController.navigate(Routes.detail(id)) } },
                onFavoritesClick = {
                    entry.ifResumed { navController.navigate(Routes.FAVORITES) { launchSingleTop = true } }
                },
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_POKEMON_ID) { type = NavType.IntType }),
        ) { entry ->
            // The argument is read by PokemonDetailViewModel through its SavedStateHandle.
            PokemonDetailScreen(onBack = { entry.ifResumed { navController.navigateUp() } })
        }

        composable(Routes.FAVORITES) { entry ->
            FavoritesScreen(
                onBack = { entry.ifResumed { navController.navigateUp() } },
                onPokemonClick = { id -> entry.ifResumed { navController.navigate(Routes.detail(id)) } },
            )
        }
    }
}

/**
 * Ignores clicks while a transition is running. Prevents opening the same screen twice
 * (double tap) or popping past the start destination (double back tap).
 */
private inline fun NavBackStackEntry.ifResumed(action: () -> Unit) {
    if (lifecycle.currentState == Lifecycle.State.RESUMED) action()
}
