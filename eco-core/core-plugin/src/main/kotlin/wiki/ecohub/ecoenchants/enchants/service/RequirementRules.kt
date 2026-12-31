package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.enchants.model.EnchantmentRequirement
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.rules.holder.get

/** The required enchantment, or null if it isn't registered. */
val EnchantmentRequirement.enchantment: Enchantment?
    @Suppress("DEPRECATION")
    get() = NamespacedKey.fromString(id)?.let { Enchantment.getByKey(it) }

/** Get if [enchantment] is the required enchantment. */
fun EnchantmentRequirement.matches(enchantment: Enchantment): Boolean = matches(enchantment.key.key)

/** Get if [enchants] contain the required enchantment at the required level. */
fun EnchantmentRequirement.isMetBy(enchants: Map<Enchantment, Int>): Boolean =
    enchants.any { (enchantment, level) -> matches(enchantment) && level >= this.level }

/**
 * Remove every enchantment that [added] replaces from these enchantments.
 */
fun MutableMap<Enchantment, Int>.removeReplacedBy(added: Enchantment) {
    val ecoEnchant = added.ecoEnchant ?: return
    keys.removeIf { it != added && ecoEnchant.removesOnApply(it) }
}

/**
 * Get if applying this enchantment would remove one that another of [enchants] needs to stay.
 */
fun EcoEnchant.breaksRequirementsOf(enchants: Collection<Enchantment>): Boolean {
    val replaced = enchants.filter { it != enchantment && removesOnApply(it) }

    return replaced.isNotEmpty() && enchants.any { other ->
        other != enchantment && other !in replaced && other.ecoEnchant?.requirements.orEmpty().any { requirement ->
            !requirement.remove && replaced.any(requirement::matches)
        }
    }
}

/**
 * Remove every enchantment replaced by one of the newly [added] enchantments from this item.
 *
 * Enchanted books are left as they are, so merging books never loses an enchantment.
 *
 * @return If any enchantments were removed.
 */
fun ItemStack.removeEnchantsReplacedBy(added: Collection<Enchantment>): Boolean {
    val replacing = added.replacingEnchants()
    val meta = (if (replacing.isNotEmpty()) itemMeta else null) ?: return false

    val removed = meta.removeReplaced(replacing)

    if (removed) {
        itemMeta = meta
    }

    return removed
}

/**
 * Remove every enchantment replaced by one of the newly [added] enchantments from this meta,
 * for when the meta is being written anyway. The meta of enchanted books is left as it is.
 *
 * @return If any enchantments were removed.
 */
fun ItemMeta.removeEnchantsReplacedBy(added: Collection<Enchantment>): Boolean =
    removeReplaced(added.replacingEnchants())

private fun ItemMeta.removeReplaced(replacing: List<EcoEnchant>): Boolean {
    val toRemove = if (this is EnchantmentStorageMeta) {
        emptyList()
    } else {
        enchants.keys.filter { enchantment ->
            replacing.any { it.enchantment != enchantment && it.removesOnApply(enchantment) }
        }
    }

    toRemove.forEach { removeEnchant(it) }

    return toRemove.isNotEmpty()
}

private fun Collection<Enchantment>.replacingEnchants(): List<EcoEnchant> =
    mapNotNull { it.ecoEnchant }.filter { enchant -> enchant.requirements.any { it.remove } }
