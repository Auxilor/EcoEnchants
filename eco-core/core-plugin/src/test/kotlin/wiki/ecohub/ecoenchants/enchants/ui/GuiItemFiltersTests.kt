package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.api.menu.EnchantGuiFilter
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.function.Predicate

internal class GuiItemFiltersTests {
    private val dust = mockk<ItemStack>()

    private val sword = mockk<ItemStack>()

    private val rare = enchant("rare")

    private val common = enchant("common")

    private val filters = GuiItemFilters()

    private fun enchant(rarity: String) = mockk<EcoEnchantLike> {
        every { enchantmentRarity.id } returns rarity
    }

    private fun dustFilter(rarity: String) = EnchantGuiFilter { item ->
        if (item === dust) Predicate { it.rarity.id == rarity } else null
    }

    @Test
    fun filterPicksEnchants() {
        filters.add(dustFilter("rare"))

        assertEquals(listOf(rare), filters.pick(dust, listOf(rare, common)))
    }

    @Test
    fun otherItemsAreLeftAlone() {
        filters.add(dustFilter("rare"))

        assertNull(filters.pick(sword, listOf(rare, common)))
    }

    @Test
    fun firstMatchingFilterWins() {
        filters.add { null }
        filters.add(dustFilter("rare"))
        filters.add(dustFilter("common"))

        assertEquals(listOf(rare), filters.pick(dust, listOf(rare, common)))
    }

    @Test
    fun removedFilterStops() {
        val filter = dustFilter("rare")
        filters.add(filter)

        filters.remove(filter)

        assertNull(filters.pick(dust, listOf(rare, common)))
    }
}
