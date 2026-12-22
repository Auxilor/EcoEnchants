package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.holder.get
import java.time.Duration

private const val CACHE_SECONDS = 5L

/** Which enchantments can go on which items: targets, types, conflicts, requirements and the enchant limit. */
class ApplicabilityService(
    private val enchants: EnchantService,
    private val settings: EnchantsSettings
) {
    private val applicableCache = EcoCache.builder<HashedItem, List<EcoEnchant>>()
        .expireAfterAccess(Duration.ofSeconds(CACHE_SECONDS))
        .build()

    /**
     * Get if [enchant] can be applied to [item], with [additionalEnchantments] mapped to their levels.
     *
     * Requirements are only checked when the enchantment isn't on the item yet, as enchantments
     * it replaces are gone afterwards. Enchantments this one replaces don't count towards
     * conflicts or limits, since they won't stay on the item, and it can't replace an enchantment
     * that another one on the item still needs. Enchantments replaced by [additionalEnchantments]
     * don't count towards anything, as they are going to be removed.
     */
    fun canEnchantItem(
        enchant: EcoEnchantLike,
        item: ItemStack,
        additionalEnchantments: Map<Enchantment, Int> = emptyMap()
    ): Boolean {
        val itemEnchants = item.fast().getEnchants(true)
        val enchantsWithLevels = combineEnchants(itemEnchants, additionalEnchantments)
        val ecoEnchant = enchant as? EcoEnchant

        if (ecoEnchant != null &&
            enchant.enchantment !in itemEnchants &&
            !ecoEnchant.canBeAddedTo(enchantsWithLevels)
        ) {
            return false
        }

        val staying = if (ecoEnchant != null && ecoEnchant.requirements.any { it.remove }) {
            enchantsWithLevels.keys.filterNot { ecoEnchant.removesOnApply(it) }
        } else {
            enchantsWithLevels.keys
        }

        return fitsAlongside(enchant, staying) && fitsItem(enchant, item)
    }

    /** Every custom enchantment that can be applied to [item] as it is. */
    fun applicableEnchantments(item: ItemStack): List<EcoEnchant> = applicableCache.get(HashedItem.from(item)) {
        enchants.all().filter { enchant -> enchant.canEnchantItem(item) }
    }

    /** If [enchant] can be applied to [item], using the cached list for custom enchantments. */
    fun isApplicableTo(enchant: EcoEnchantLike, item: ItemStack): Boolean =
        if (enchant is EcoEnchant) enchant in applicableEnchantments(item) else canEnchantItem(enchant, item)

    private fun fitsAlongside(enchant: EcoEnchantLike, staying: Collection<Enchantment>): Boolean =
        staying.count { enchants.wrap(it).type == enchant.type } < enchant.type.limit &&
            staying.none { it.conflictsWithDeep(enchant.enchantment) } &&
            staying.size < settings.enchantLimit

    private fun fitsItem(enchant: EcoEnchantLike, item: ItemStack): Boolean = when {
        item.type == Material.ENCHANTED_BOOK -> true
        enchant is EcoEnchant -> enchant.targets.any { it.matches(item) }
        else -> enchant.enchantment.canEnchantItem(item)
    }
}

private fun EcoEnchant.canBeAddedTo(enchants: Map<Enchantment, Int>): Boolean =
    hasRequiredEnchantments(enchants) && !breaksRequirementsOf(enchants.keys)

private fun combineEnchants(
    itemEnchants: Map<Enchantment, Int>,
    additionalEnchantments: Map<Enchantment, Int>
): Map<Enchantment, Int> {
    if (additionalEnchantments.isEmpty()) {
        return itemEnchants
    }

    val combined = itemEnchants.toMutableMap()

    for ((enchant, level) in additionalEnchantments) {
        combined.merge(enchant, level, ::maxOf)
    }

    for (enchant in additionalEnchantments.keys) {
        combined.removeReplacedBy(enchant)
    }

    return combined
}
