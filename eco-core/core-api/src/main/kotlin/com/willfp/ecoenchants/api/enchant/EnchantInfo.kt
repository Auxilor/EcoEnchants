package com.willfp.ecoenchants.api.enchant

import com.willfp.ecoenchants.api.rarity.EnchantRarity
import com.willfp.ecoenchants.api.target.EnchantTarget
import com.willfp.ecoenchants.api.type.EnchantType
import org.bukkit.enchantments.Enchantment

/** An enchantment as EcoEnchants sees it: one from `enchants/`, or a vanilla one read from `vanillaenchants.yml`. */
interface EnchantInfo {
    /** The key of [enchantment], without its namespace. */
    val id: String

    val enchantment: Enchantment

    val maximumLevel: Int

    val rarity: EnchantRarity

    val type: EnchantType

    /** The items this enchantment can go on. */
    val targets: Set<EnchantTarget>

    val isObtainableThroughEnchanting: Boolean

    val isObtainableThroughTrading: Boolean

    val isObtainableThroughDiscovery: Boolean
}
