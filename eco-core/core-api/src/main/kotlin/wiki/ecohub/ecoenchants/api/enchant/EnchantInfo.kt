package wiki.ecohub.ecoenchants.api.enchant

import wiki.ecohub.ecoenchants.api.rarity.EnchantRarity
import wiki.ecohub.ecoenchants.api.target.EnchantTarget
import wiki.ecohub.ecoenchants.api.type.EnchantType
import org.bukkit.enchantments.Enchantment

/** An enchantment as EcoEnchants sees it: one from `enchants/`, or a vanilla one read from `vanillaenchants.yml`. */
interface EnchantInfo {
    /** The key of [enchantment], without its namespace. */
    val id: String

    /** The Bukkit enchantment. */
    val enchantment: Enchantment

    /** The highest level this enchantment goes to. */
    val maximumLevel: Int

    /** The rarity of this enchantment. */
    val rarity: EnchantRarity

    /** The type of this enchantment. */
    val type: EnchantType

    /** The items this enchantment can go on. */
    val targets: Set<EnchantTarget>

    /** If enchanting tables can offer this enchantment. */
    val isObtainableThroughEnchanting: Boolean

    /** If villagers can trade this enchantment. */
    val isObtainableThroughTrading: Boolean

    /** If loot and other discovery can give this enchantment. */
    val isObtainableThroughDiscovery: Boolean
}
