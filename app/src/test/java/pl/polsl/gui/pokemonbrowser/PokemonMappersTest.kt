package pl.polsl.gui.pokemonbrowser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pl.polsl.gui.pokemonbrowser.data.model.cleanFlavorText
import pl.polsl.gui.pokemonbrowser.data.model.officialArtworkUrl
import pl.polsl.gui.pokemonbrowser.data.model.parseIdFromUrl
import pl.polsl.gui.pokemonbrowser.data.model.toDomain
import pl.polsl.gui.pokemonbrowser.data.model.toSummary
import pl.polsl.gui.pokemonbrowser.data.remote.dto.ArtworkDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.NamedResourceDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.OtherSpritesDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonDetailResponse
import pl.polsl.gui.pokemonbrowser.data.remote.dto.PokemonListItemDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.SpritesDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.StatSlotDto
import pl.polsl.gui.pokemonbrowser.data.remote.dto.TypeSlotDto
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonId
import pl.polsl.gui.pokemonbrowser.ui.formatPokemonName

class PokemonMappersTest {

    @Test
    fun parseIdFromUrl_handlesTrailingSlash() {
        assertEquals(25, parseIdFromUrl("https://pokeapi.co/api/v2/pokemon/25/"))
        assertEquals(10001, parseIdFromUrl("https://pokeapi.co/api/v2/pokemon/10001"))
        assertNull(parseIdFromUrl("https://pokeapi.co/api/v2/pokemon/"))
    }

    @Test
    fun listItem_mapsToSummaryWithArtwork() {
        val summary = PokemonListItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/25/").toSummary()
        assertEquals(25, summary?.id)
        assertEquals(officialArtworkUrl(25), summary?.imageUrl)
    }

    @Test
    fun detail_sortsTypesBySlotAndPrefersOfficialArtwork() {
        val dto = PokemonDetailResponse(
            id = 6,
            name = "charizard",
            height = 17,
            weight = 905,
            types = listOf(
                TypeSlotDto(2, NamedResourceDto("flying")),
                TypeSlotDto(1, NamedResourceDto("fire")),
            ),
            stats = listOf(StatSlotDto(78, NamedResourceDto("hp"))),
            sprites = SpritesDto("front.png", OtherSpritesDto(ArtworkDto("artwork.png"))),
        )
        val detail = dto.toDomain()
        assertEquals(listOf("fire", "flying"), detail.types)
        assertEquals("artwork.png", detail.imageUrl)
        assertEquals(1.7, detail.heightMeters, 0.0001)
        assertEquals(90.5, detail.weightKg, 0.0001)
    }

    @Test
    fun cleanFlavorText_removesGameLineBreaks() {
        assertEquals("A strange seed was planted.", cleanFlavorText("A strange seed\nwas\u000cplanted."))
    }

    @Test
    fun formatters() {
        assertEquals("#025", formatPokemonId(25))
        assertEquals("Mr Mime", formatPokemonName("mr-mime"))
    }
}
