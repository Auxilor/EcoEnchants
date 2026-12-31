package wiki.ecohub.ecoenchants.api.target

import org.bukkit.inventory.ItemStack

/** The targets loaded from `targets.yml`. */
interface TargetsManager {
    /** Every loaded target. */
    fun getTargets(): Set<EnchantTarget>

    /** The target with this [id]; null when there is none. */
    fun getTarget(id: String): EnchantTarget?

    /** If [item] matches any target, or is listed in `extra-enchantable-items`. */
    fun isEnchantable(item: ItemStack): Boolean
}
