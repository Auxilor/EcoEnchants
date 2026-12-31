package wiki.ecohub.ecoenchants.enchants.integration.vanilla

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides

/** The `max-level` and `conflicts` vanillaenchants.yml sets for vanilla enchantments. */
class VanillaOverrides(private val vanillaEnchantsYml: Config) : VanillaEnchantmentOverrides {
    override fun getMaxLevel(key: NamespacedKey): Int? =
        vanillaEnchantsYml.getSubsectionOrNull(key.key)?.getIntOrNull("max-level")

    override fun getConflicts(key: NamespacedKey): Collection<NamespacedKey>? =
        vanillaEnchantsYml.getSubsectionOrNull(key.key)
            ?.getStringsOrNull("conflicts")
            ?.map { NamespacedKey.minecraft(it) }
}
