package com.willfp.ecoenchants.enchants.integration.vanilla

import com.willfp.ecoenchants.enchants.integration.EnchantDefinitionReader
import com.willfp.ecoenchants.enchants.integration.readObtaining
import com.willfp.ecoenchants.enchants.service.EcoEnchantLike
import com.willfp.ecoenchants.enchants.service.VanillaEnchant
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.config.Config

/** Reads a vanilla enchantment's section of vanillaenchants.yml. */
class VanillaEnchantReader(
    private val vanillaEnchantsYml: Config,
    private val definitions: EnchantDefinitionReader
) {
    fun read(enchantment: Enchantment): EcoEnchantLike {
        val config = vanillaEnchantsYml.getSubsection(enchantment.key.key)

        return VanillaEnchant(
            enchantment,
            config,
            definitions.name(config, "name"),
            definitions.grouping(config),
            readObtaining(config, isCustom = false)
        )
    }
}
