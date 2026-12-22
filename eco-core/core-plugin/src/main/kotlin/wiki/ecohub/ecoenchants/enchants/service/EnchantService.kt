package wiki.ecohub.ecoenchants.enchants.service

import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.registry.Registry
import java.util.concurrent.ConcurrentHashMap

/** The enchantments in the enchants folder, and the vanilla enchantments around them. */
class EnchantService(private val vanillaFactory: (Enchantment) -> EcoEnchantLike) {
    private val registry = Registry<EcoEnchant>()

    private val byName = Maps.synchronizedBiMap(HashBiMap.create<String?, EcoEnchant>())

    private val vanilla = ConcurrentHashMap<NamespacedKey, EcoEnchantLike>()

    fun all(): Set<EcoEnchant> = registry.values()

    fun get(id: String?): EcoEnchant? = id?.let { registry[it] }

    /** The enchantment whose plain display name is [name], ignoring case. */
    fun getByName(name: String?): EcoEnchant? = name?.let { byName[it.lowercase()] }

    /** Adds [enchant], findable by [plainName], its display name without colours. */
    fun register(enchant: EcoEnchant, plainName: String?) {
        registry.register(enchant)
        byName[plainName?.lowercase()] = enchant
    }

    /** Removes every enchantment. */
    fun clear() {
        byName.clear()
        registry.clear()
    }

    /** Forgets the vanilla wrappers, so they are rebuilt from the reloaded configs. */
    fun clearVanilla() {
        vanilla.clear()
    }

    /** The EcoEnchants view of [enchantment], custom or vanilla. */
    fun wrap(enchantment: Enchantment): EcoEnchantLike =
        enchantment.ecoEnchant
            ?: get(enchantment.key.key)
            ?: vanilla.computeIfAbsent(enchantment.key) { vanillaFactory(enchantment) }
}
