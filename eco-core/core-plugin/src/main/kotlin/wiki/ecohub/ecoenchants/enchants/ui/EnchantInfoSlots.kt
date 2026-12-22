package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.core.config.DragAndDropSettings
import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.display.EnchantFormatter
import wiki.ecohub.ecoenchants.display.hideStoredEnchants
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.conflictsWithDeep
import wiki.ecohub.ecoenchants.enchants.service.ecoEnchant
import wiki.ecohub.ecoenchants.enchants.service.enchantment
import wiki.ecohub.ecoenchants.enchants.service.isListedVanilla
import org.bukkit.Registry
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.builder.EnchantedBookBuilder
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.lineWrap

private const val DEFAULT_WORD_WRAP = 32

/** The enchanted book slot that shows an enchantment in the enchant GUI and `/enchantinfo`. */
class EnchantInfoSlots(
    private val plugin: EcoPlugin,
    private val formatter: EnchantFormatter,
    private val enchants: EnchantService,
    private val settings: EnchantsSettings,
    private val dragAndDrop: DragAndDropSettings,
    private val vanillaEnchantsYml: Config
) {
    private val slots = EcoCache.builder<Pair<EcoEnchantLike, Int>, Slot>().build()

    fun reload() {
        slots.invalidateAll()
    }

    fun slotFor(enchant: EcoEnchantLike, player: Player, level: Int): Slot = slots.get(enchant to level) {
        slot(
            EnchantedBookBuilder()
                .addStoredEnchantment(enchant.enchantment, level)
                .addItemFlag(ItemFlag.HIDE_ENCHANTS)
                .setDisplayName(formatter.name(enchant, level))
                .addLoreLines(formatter.description(enchant, level, player))
                .addLoreLines { infoLore(enchant, player, level) }
                .build()
                .fast()
                .apply { hideStoredEnchants() }
                .unwrap()
        )
    }

    private fun infoLore(enchant: EcoEnchantLike, player: Player, level: Int): List<String> {
        val lines = plugin.configYml.getStrings("enchantinfo.item.lore")
            .map { line ->
                line.replace(oldValue = "%max_level%", newValue = enchant.enchantment.maxLevel.toString())
                    .replace(oldValue = "%rarity%", newValue = enchant.enchantmentRarity.displayName)
                    .replace(oldValue = "%targets%", newValue = enchant.targets.joinToString(", ") { it.displayName })
                    .replace(oldValue = "%conflicts%", newValue = conflictsDisplay(enchant))
                    .replace(oldValue = "%required%", newValue = requiredDisplay(enchant))
                    .let { obtainingPlaceholders(it, enchant) }
                    .replace(
                        oldValue = "%drag_and_drop%",
                        newValue = langOption(dragAndDrop.isEnabled(enchant), "drag-and-drop")
                    )
                    .replace(
                        oldValue = "%drag_and_drop_price%",
                        newValue = dragAndDropPriceOrDisabled(enchant, player, level)
                    )
            }
            .formatEco()

        val wrap = plugin.configYml.getIntOrNull("enchantinfo.item.word-wrap") ?: DEFAULT_WORD_WRAP
        return if (wrap > 0) lines.lineWrap(wrap, true) else lines
    }

    private fun obtainingPlaceholders(line: String, enchant: EcoEnchantLike): String {
        val lootEnabled = isObtainableWhenEnabled(enchant, settings.lootEnabled)
        val tradeable = isObtainableWhenEnabled(enchant, settings.villagersEnabled) &&
            enchant.isObtainableThroughTrading
        val enchantable = isObtainableWhenEnabled(enchant, settings.tableEnabled) &&
            enchant.isObtainableThroughEnchanting

        return line
            .replace(oldValue = "%tradeable%", newValue = langOption(tradeable, "tradeable"))
            .replace(
                oldValue = "%discoverable%",
                newValue = langOption(lootEnabled && enchant.isObtainableThroughDiscovery, "discoverable")
            )
            .let { replaced ->
                DiscoveryType.entries.fold(replaced) { current, type ->
                    current.replace(
                        oldValue = "%discoverable_${type.name.lowercase()}%",
                        newValue = langOption(
                            lootEnabled && enchant.isObtainableThrough(type),
                            "discoverable.${type.configKey}"
                        )
                    )
                }
            }
            .replace(oldValue = "%enchantable%", newValue = langOption(enchantable, "enchantable"))
    }

    private fun conflictsDisplay(enchant: EcoEnchantLike): String =
        if (enchant is EcoEnchant && enchant.conflictsWithEverything) {
            plugin.langYml.getFormattedString("all-conflicts")
        } else {
            displayedConflicts(enchant).joinToString(", ") { conflict ->
                formatter.name(enchants.wrap(conflict), 0)
            }.ifEmpty { plugin.langYml.getFormattedString("no-conflicts") }
        }

    private fun requiredDisplay(enchant: EcoEnchantLike): String =
        (enchant as? EcoEnchant)?.requirements.orEmpty()
            .mapNotNull { requirement -> requirement.enchantment?.to(requirement.level) }
            .joinToString(", ") { (required, requiredLevel) ->
                formatter.name(enchants.wrap(required), if (requiredLevel > 1) requiredLevel else 0)
            }
            .ifEmpty { plugin.langYml.getFormattedString("no-required") }

    private fun dragAndDropPriceOrDisabled(enchant: EcoEnchantLike, player: Player, level: Int): String =
        if (dragAndDrop.isEnabled(enchant)) {
            dragAndDrop.priceDisplay(enchant, player, level)
        } else {
            langOption(false, "drag-and-drop")
        }

    private fun displayedConflicts(enchant: EcoEnchantLike): Collection<Enchantment> =
        if (enchant is EcoEnchant) {
            enchant.conflicts
        } else {
            @Suppress("DEPRECATION")
            Registry.ENCHANTMENT.filter { other ->
                other != enchant.enchantment &&
                    (other.ecoEnchant != null || isListedVanilla(other.key, vanillaEnchantsYml)) &&
                    (enchant.enchantment.conflictsWithDeep(other) || other.ecoEnchant?.conflictsWithEverything == true)
            }
        }

    private fun isObtainableWhenEnabled(enchant: EcoEnchantLike, enabled: Boolean): Boolean =
        enchant !is EcoEnchant || enabled

    private fun langOption(value: Boolean, path: String): String =
        plugin.langYml.getFormattedString("$path.$value")
}
