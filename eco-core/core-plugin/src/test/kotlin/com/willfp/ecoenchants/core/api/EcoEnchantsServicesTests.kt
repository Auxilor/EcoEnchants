package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.description.DescriptionsManager
import com.willfp.ecoenchants.api.enchant.EnchantsManager
import com.willfp.ecoenchants.api.menu.MenusManager
import com.willfp.ecoenchants.api.rarity.RaritiesManager
import com.willfp.ecoenchants.api.target.TargetsManager
import com.willfp.ecoenchants.api.type.TypesManager
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

internal class EcoEnchantsServicesTests {
    @Test
    fun handsOutEachManager() {
        val enchants = mockk<EnchantsManager>()
        val rarities = mockk<RaritiesManager>()
        val types = mockk<TypesManager>()
        val targets = mockk<TargetsManager>()
        val menus = mockk<MenusManager>()
        val descriptions = mockk<DescriptionsManager>()

        val api = EcoEnchantsServices(enchants, rarities, types, targets, menus, descriptions)

        assertSame(enchants, api.enchants)
        assertSame(rarities, api.rarities)
        assertSame(types, api.types)
        assertSame(targets, api.targets)
        assertSame(menus, api.menus)
        assertSame(descriptions, api.descriptions)
    }
}
