package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class EnchantsApiTests {
    private val enchants = mockk<EnchantService>()
    private val applicability = mockk<ApplicabilityService>()
    private val custom = mockk<EcoEnchant>()
    private val item = mockk<ItemStack>()
    private val api = EnchantsApi(enchants, applicability)

    @Test
    fun listsCustomEnchants() {
        every { enchants.all() } returns setOf(custom)

        assertEquals(setOf(EnchantInfoView(custom)), api.getEnchants())
    }

    @Test
    fun findsCustomById() {
        every { enchants.get("example") } returns custom

        assertEquals(EnchantInfoView(custom), api.getEnchant("example"))
    }

    @Test
    fun findsByName() {
        every { enchants.getByName("Example") } returns custom

        assertEquals(EnchantInfoView(custom), api.getEnchantByName("Example"))
    }

    @Test
    fun checksApplicability() {
        val wrapped = mockk<EcoEnchantLike>()
        every { applicability.canEnchantItem(wrapped, item, any()) } returnsMany listOf(true, false)

        assertTrue(api.canEnchantItem(EnchantInfoView(wrapped), item))
        assertFalse(api.canEnchantItem(EnchantInfoView(wrapped), item))
    }

    @Test
    fun listsApplicableEnchants() {
        every { applicability.applicableEnchantments(item) } returns listOf(custom)

        assertEquals(listOf(EnchantInfoView(custom)), api.getApplicableEnchants(item))
    }
}
