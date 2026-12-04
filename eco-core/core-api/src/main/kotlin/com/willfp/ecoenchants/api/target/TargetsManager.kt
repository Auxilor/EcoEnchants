package com.willfp.ecoenchants.api.target

import org.bukkit.inventory.ItemStack

interface TargetsManager {
    fun getTargets(): Set<EnchantTarget>

    fun getTarget(id: String): EnchantTarget?

    /** If [item] matches any target, or is listed in `extra-enchantable-items`. */
    fun isEnchantable(item: ItemStack): Boolean
}
