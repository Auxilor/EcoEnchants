package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.rarities.service.EnchantmentRarity
import com.willfp.ecoenchants.rarities.service.RarityService
import com.willfp.ecoenchants.targets.service.EnchantmentTarget
import com.willfp.ecoenchants.targets.service.TargetService
import com.willfp.ecoenchants.types.service.EnchantmentType
import com.willfp.ecoenchants.types.service.TypeService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class CatalogueApiTests {
    @Test
    fun raritiesComeFromService() {
        val service = mockk<RarityService>()
        val rarity = mockk<EnchantmentRarity>()
        every { service.all() } returns setOf(rarity)
        every { service.get("common") } returns rarity
        every { service.get("missing") } returns null

        val api = RaritiesApi(service)

        assertEquals(setOf(rarity), api.getRarities())
        assertSame(rarity, api.getRarity("common"))
        assertNull(api.getRarity("missing"))
    }

    @Test
    fun typesComeFromService() {
        val service = mockk<TypeService>()
        val type = mockk<EnchantmentType>()
        every { service.all() } returns setOf(type)
        every { service.get("normal") } returns type
        every { service.get("missing") } returns null

        val api = TypesApi(service)

        assertEquals(setOf(type), api.getTypes())
        assertSame(type, api.getType("normal"))
        assertNull(api.getType("missing"))
    }

    @Test
    fun targetsComeFromService() {
        val service = mockk<TargetService>()
        val target = mockk<EnchantmentTarget>()
        val item = mockk<ItemStack>()
        every { service.all() } returns setOf(target)
        every { service.get("sword") } returns target
        every { service.get("missing") } returns null
        every { service.isEnchantable(item) } returns true

        val api = TargetsApi(service)

        assertEquals(setOf(target), api.getTargets())
        assertSame(target, api.getTarget("sword"))
        assertNull(api.getTarget("missing"))
        assertTrue(api.isEnchantable(item))
    }
}
