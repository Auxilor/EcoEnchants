package wiki.ecohub.ecoenchants.core.config

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.ui.placeholder.placeholderContext

/** The `drag-and-drop` section of each enchantment config, read on access. */
class DragAndDropSettings {
    fun isEnabled(enchant: EcoEnchantLike): Boolean = enchant.config.getBool("drag-and-drop.enabled")

    fun price(enchant: EcoEnchantLike): ConfiguredPrice =
        ConfiguredPrice.createOrFree(enchant.config.getSubsection("drag-and-drop.price"))

    fun priceMultiplier(enchant: EcoEnchantLike, level: Int): Double {
        val expression = enchant.config.getStringOrNull("drag-and-drop.price-level-multiplier") ?: return 1.0

        return evaluateExpressionOrNull(
            expression.replace(oldValue = "%level%", newValue = level.toString()),
            placeholderContext()
        ) ?: 1.0
    }

    fun priceDisplay(enchant: EcoEnchantLike, player: Player, level: Int): String =
        price(enchant).getDisplay(player, priceMultiplier(enchant, level))
}
