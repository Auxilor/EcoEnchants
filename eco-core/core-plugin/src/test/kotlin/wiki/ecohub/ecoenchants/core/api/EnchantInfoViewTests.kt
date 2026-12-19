package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class EnchantInfoViewTests {
    @Test
    fun exposesTheEnchant() {
        val rarity = mockk<EnchantmentRarity>()
        val type = mockk<EnchantmentType>()
        val target = mockk<EnchantmentTarget>()
        val enchant = mockk<EcoEnchant>()
        every { enchant.id } returns "example"
        every { enchant.maximumLevel } returns 4
        every { enchant.enchantmentRarity } returns rarity
        every { enchant.type } returns type
        every { enchant.targets } returns setOf(target)
        every { enchant.isObtainableThroughEnchanting } returns true
        every { enchant.isObtainableThroughTrading } returns false
        every { enchant.isObtainableThroughDiscovery } returns true

        val view = EnchantInfoView(enchant)

        assertEquals("example", view.id)
        assertEquals(4, view.maximumLevel)
        assertSame(rarity, view.rarity)
        assertSame(type, view.type)
        assertEquals(setOf(target), view.targets)
        assertTrue(view.isObtainableThroughEnchanting)
        assertFalse(view.isObtainableThroughTrading)
        assertTrue(view.isObtainableThroughDiscovery)
    }
}
