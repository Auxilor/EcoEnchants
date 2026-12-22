package wiki.ecohub.ecoenchants.enchants.service

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.enchant.customEnchantment
import wiki.ecohub.rules.holder.get

/** The EcoEnchants enchantment behind this bukkit enchantment, if it is one. */
val Enchantment.ecoEnchant: EcoEnchant?
    get() = this.customEnchantment as? EcoEnchant

/** Get if either enchantment conflicts with the other. */
fun Enchantment.conflictsWithDeep(other: Enchantment): Boolean =
    this.conflictsWith(other) || other.conflictsWith(this)
