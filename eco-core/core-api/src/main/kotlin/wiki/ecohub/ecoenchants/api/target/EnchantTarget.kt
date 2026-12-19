package wiki.ecohub.ecoenchants.api.target

import org.bukkit.inventory.ItemStack

/** A target from `targets.yml`: the items an enchantment can go on. */
interface EnchantTarget {
    /** The target's id: its key in `targets.yml`. */
    val id: String

    /** The name shown for this target. */
    val displayName: String

    /** If [itemStack] is one of this target's items. */
    fun matches(itemStack: ItemStack): Boolean
}
