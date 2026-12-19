package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoenchants_<id>_name%` for every enchantment, and `%ecoenchants_descriptions_enabled%`. */
class EnchantPlaceholders(
    private val enchants: EnchantService,
    private val name: (EcoEnchant) -> String,
    private val seesDescriptions: (Player) -> Boolean
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        enchants.all().map { enchant ->
            PlayerlessPlaceholder(plugin, "${enchant.id}_name") { name(enchant) }
        } + PlayerPlaceholder(plugin, "descriptions_enabled") { seesDescriptions(it).toString() }
}
