package pl.polsl.gui.pokemonbrowser.repository

import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching], but rethrows [CancellationException] so cancelled coroutines
 * (e.g. a refresh that replaced an older refresh) stop instead of reporting an error.
 */
inline fun <T> resultOf(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

/** Converts technical exceptions into messages that can be shown to the user. */
fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "No internet connection. Check your network and try again."
    is HttpException -> when (code()) {
        404 -> "Pokémon not found."
        in 500..599 -> "PokeAPI is having problems right now (HTTP ${code()})."
        else -> "Request failed (HTTP ${code()})."
    }
    else -> "Something went wrong: ${message ?: this::class.simpleName}"
}
