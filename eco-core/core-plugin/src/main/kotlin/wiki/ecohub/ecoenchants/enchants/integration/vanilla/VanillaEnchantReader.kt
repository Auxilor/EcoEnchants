package wiki.ecohub.ecoenchants.enchants.integration.vanilla

import wiki.ecohub.ecoenchants.enchants.integration.EnchantDefinitionReader
import wiki.ecohub.ecoenchants.enchants.integration.readObtaining
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.VanillaEnchant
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
