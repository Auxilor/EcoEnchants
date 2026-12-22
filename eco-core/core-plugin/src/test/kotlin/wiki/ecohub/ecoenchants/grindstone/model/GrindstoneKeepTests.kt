package wiki.ecohub.ecoenchants.grindstone.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class GrindstoneKeepTests {
    private val keeps = { enchant: String -> enchant.startsWith("curse") }

    @Test
    fun keepsOnlyAcceptedEnchants() {
        val kept = enchantsKeptByGrindstone(
            top = mapOf("curse_a" to 1, "sharpness" to 5),
            bottom = emptyMap(),
            keeps = keeps
        )

        assertEquals(mapOf("curse_a" to 1), kept)
    }

    @Test
    fun higherLevelWins() {
        val kept = enchantsKeptByGrindstone(
            top = mapOf("curse_a" to 1),
            bottom = mapOf("curse_a" to 3, "curse_b" to 2),
            keeps = keeps
        )

        assertEquals(mapOf("curse_a" to 3, "curse_b" to 2), kept)
    }

    @Test
    fun nothingKeptWhenEmpty() {
        val kept = enchantsKeptByGrindstone(top = emptyMap<String, Int>(), bottom = emptyMap(), keeps = keeps)

        assertEquals(emptyMap<String, Int>(), kept)
    }
}
