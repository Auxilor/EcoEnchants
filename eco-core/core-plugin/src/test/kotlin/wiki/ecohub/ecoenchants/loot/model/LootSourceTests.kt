package wiki.ecohub.ecoenchants.loot.model

import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class LootSourceTests {
    @Test
    fun raidRewardsFirst() {
        assertEquals(DiscoveryType.RAIDS, discoveryTypeOf("gameplay/hero_of_the_village/cleric_gift", true))
    }

    @Test
    fun entityLootIsMobDrops() {
        assertEquals(DiscoveryType.MOB_DROPS, discoveryTypeOf("entities/zombie", true))
    }

    @Test
    fun otherLootIsChests() {
        assertEquals(DiscoveryType.CHESTS, discoveryTypeOf("chests/simple_dungeon", false))
    }
}
