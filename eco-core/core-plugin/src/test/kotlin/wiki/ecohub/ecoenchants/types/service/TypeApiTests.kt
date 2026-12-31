package wiki.ecohub.ecoenchants.types.service

import wiki.ecohub.ecoenchants.types.model.TypeRolls
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class TypeApiTests {
    @Test
    fun exposesRolls() {
        val type = EnchantmentType(
            id = "curse",
            format = "&c",
            limit = 3,
            rolls = TypeRolls(highLevelBias = 0.5, maxLootLevel = 2),
            noGrindstone = true,
            bookItem = null
        )

        assertEquals("curse", type.id)
        assertEquals("&c", type.format)
        assertEquals(3, type.limit)
        assertEquals(0.5, type.highLevelBias)
        assertEquals(2, type.maxLootLevel)
        assertTrue(type.noGrindstone)
    }
}
