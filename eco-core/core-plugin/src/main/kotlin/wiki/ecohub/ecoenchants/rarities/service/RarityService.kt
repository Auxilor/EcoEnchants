package wiki.ecohub.ecoenchants.rarities.service

import wiki.ecohub.core.registry.Registry
import wiki.ecohub.rules.holder.get

/** The rarities in rarity.yml. */
class RarityService {
    private val registry = Registry<EnchantmentRarity>()

    fun replaceAll(rarities: List<EnchantmentRarity>) {
        registry.clear()
        rarities.forEach(registry::register)
    }

    fun all(): Set<EnchantmentRarity> = registry.values()

    fun get(id: String?): EnchantmentRarity? = id?.let { registry[it] }

    /** The rarity of an enchantment whose rarity is missing or unknown. */
    fun fallback(): EnchantmentRarity = registry.values().first()
}
