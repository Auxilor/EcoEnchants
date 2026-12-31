package wiki.ecohub.ecoenchants.types.service

import wiki.ecohub.core.registry.Registry
import wiki.ecohub.rules.holder.get

/** The types in types.yml. */
class TypeService {
    private val registry = Registry<EnchantmentType>()

    fun replaceAll(types: List<EnchantmentType>) {
        registry.clear()
        types.forEach(registry::register)
    }

    fun all(): Set<EnchantmentType> = registry.values()

    fun get(id: String?): EnchantmentType? = id?.let { registry[it] }

    /** The type of an enchantment whose type is missing or unknown. */
    fun fallback(): EnchantmentType = registry.values().first()
}
