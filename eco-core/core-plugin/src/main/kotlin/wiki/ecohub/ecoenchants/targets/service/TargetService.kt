package wiki.ecohub.ecoenchants.targets.service

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.rules.holder.get
import java.time.Duration

private const val CACHE_SECONDS = 5L

/** The targets in targets.yml, plus the built-in `all` target. */
class TargetService(allDisplayName: () -> String) {
    private val allTarget = AllEnchantmentTarget(allDisplayName)

    private val registry = Registry<EnchantmentTarget>().apply { register(allTarget) }

    private val enchantableCache = EcoCache.builder<HashedItem, Boolean>()
        .expireAfterAccess(Duration.ofSeconds(CACHE_SECONDS))
        .build()

    /** Updates targets in place, so enchantments holding one see the new items. */
    fun update(definitions: Map<String, TargetDefinition>) {
        for (target in registry.values()) {
            if (target !is AllEnchantmentTarget && target.id !in definitions) {
                registry.remove(target)
            }
        }

        for ((id, definition) in definitions) {
            (registry[id] as? ConfiguredEnchantmentTarget)?.reload(definition)
                ?: registry.register(ConfiguredEnchantmentTarget(id, definition))
        }

        allTarget.updateItems(registry.values())
    }

    fun all(): Set<EnchantmentTarget> = registry.values()

    fun get(id: String?): EnchantmentTarget? = id?.let { registry[it] }

    /** If [item] is a book or any target matches it. */
    fun isEnchantable(item: ItemStack): Boolean = enchantableCache.get(HashedItem.from(item)) {
        targetsFor(item).isNotEmpty() || item.type == Material.BOOK || item.type == Material.ENCHANTED_BOOK
    }

    private fun targetsFor(item: ItemStack): List<EnchantmentTarget> =
        registry.values()
            .filter { !it.id.equals("all", ignoreCase = true) }
            .filter { it.matches(item) }
}
