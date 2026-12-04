package com.willfp.ecoenchants.api.target

import org.bukkit.inventory.ItemStack

/** A target from `targets.yml`: the items an enchantment can go on. */
interface EnchantTarget {
    val id: String

    val displayName: String

    fun matches(itemStack: ItemStack): Boolean
}
