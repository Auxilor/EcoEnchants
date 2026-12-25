package wiki.ecohub.ecoenchants.enchants.service

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.enchant.customEnchantment
import wiki.ecohub.rules.holder.get

/** The EcoEnchants enchantment behind this bukkit enchantment, if it is one. */
val Enchantment.ecoEnchant: EcoEnchant?
    get() = this.customEnchantment as? EcoEnchant

/**
 * Get if either enchantment conflicts with the other.
 *
 * Custom enchantments are asked directly: Spigot doesn't know their conflicts, and says that every
 * enchantment conflicts with itself.
 */
fun Enchantment.conflictsWithDeep(other: Enchantment): Boolean =
    this.conflictsOneWayWith(other) || other.conflictsOneWayWith(this)

private fun Enchantment.conflictsOneWayWith(other: Enchantment): Boolean =
    ecoEnchant?.conflictsWith(other) ?: this.conflictsWith(other)
