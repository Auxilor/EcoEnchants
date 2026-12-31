package wiki.ecohub.ecoenchants.rarities.service

import wiki.ecohub.ecoenchants.rarities.model.RarityChances
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class RarityApiTests {
    @Test
    fun exposesChances() {
        val rarity = EnchantmentRarity(
            id = "rare",
            displayName = "Rare",
            chances = RarityChances(table = 30.0, villager = 10.5, loot = 12.0),
            minimumLevel = 15,
            bookItem = null
        )

        assertEquals("rare", rarity.id)
        assertEquals("Rare", rarity.displayName)
        assertEquals(30.0, rarity.tableChance)
        assertEquals(10.5, rarity.villagerChance)
        assertEquals(12.0, rarity.lootChance)
        assertEquals(15, rarity.minimumLevel)
    }
}
