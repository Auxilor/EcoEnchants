package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.model.resolveByName
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import wiki.ecohub.config.Config
import wiki.ecohub.rules.holder.get

/** The enchantments the enchant GUI and `/enchantinfo` list: custom ones, then listed vanilla ones if shown. */
class GuiEnchantmentService(
    private val enchants: EnchantService,
    private val settings: EnchantsSettings,
    private val vanillaEnchantsYml: Config,
    private val plainName: (EcoEnchantLike) -> String?
) {
    @Volatile
    private var vanillaEnchants: List<EcoEnchantLike> = emptyList()

    @Volatile
    private var vanillaByName: Map<String, EcoEnchantLike> = emptyMap()

    fun reload() {
        @Suppress("DEPRECATION")
        vanillaEnchants = Registry.ENCHANTMENT
            .filter { enchantment ->
                enchantment.ecoEnchant == null &&
                    enchants.get(enchantment.key.key) == null &&
                    isListedVanilla(enchantment.key, vanillaEnchantsYml)
            }
            .map { enchants.wrap(it) }

        vanillaByName = vanillaEnchants.associateBy { plainName(it)?.lowercase().orEmpty() }
    }

    fun values(): List<EcoEnchantLike> =
        if (settings.showVanillaInGui) enchants.all().toList() + vanillaEnchants else enchants.all().toList()

    fun getByName(name: String): EcoEnchantLike? =
        resolveByName(name, enchants::getByName, vanillaByName, settings.showVanillaInGui)
}

/** If [key] is a vanilla enchantment with a section in vanillaenchants.yml. */
fun isListedVanilla(key: NamespacedKey, vanillaEnchantsYml: Config): Boolean =
    key.namespace == NamespacedKey.MINECRAFT && vanillaEnchantsYml.has(key.key)
