package wiki.ecohub.ecoenchants.display

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.get

/** The `display` options in config.yml, read on access so a reload takes effect at once. */
class DisplaySettings(private val plugin: EcoPlugin) {
    val collapse = CollapseSettings(plugin)
    val descriptions = DescriptionSettings(plugin)
    val books = BookSettings(plugin)
    val levels = LevelSettings(plugin)
    val sorting = SortSettings(plugin)

    val enabled: Boolean
        get() = plugin.configYml.getBool("display.enabled")

    val requireEnchantable: Boolean
        get() = plugin.configYml.getBool("display.require-enchantable")

    val enchantmentsBelowLore: Boolean
        get() = plugin.configYml.getBool("display.enchantments-below-lore")

    val notMetFormat: String
        get() = plugin.configYml.getString("display.not-met.format")
}

/** How many enchantments share one lore line. */
class CollapseSettings(private val plugin: EcoPlugin) {
    val enabled: Boolean
        get() = plugin.configYml.getBool("display.collapse.enabled")

    val threshold: Int
        get() = plugin.configYml.getInt("display.collapse.threshold")

    val perLine: Int
        get() = plugin.configYml.getInt("display.collapse.per-line")

    val delimiter: String
        get() = plugin.configYml.getFormattedString("display.collapse.delimiter")
}

/** The description under each enchantment. */
class DescriptionSettings(private val plugin: EcoPlugin) {
    val enabled: Boolean
        get() = plugin.configYml.getBool("display.descriptions.enabled")

    val threshold: Int
        get() = plugin.configYml.getInt("display.descriptions.threshold")

    val format: String
        get() = plugin.configYml.getString("display.descriptions.format")

    val wordWrap: Int
        get() = plugin.configYml.getInt("display.descriptions.word-wrap")
}

/** What enchanted books show on top of their enchantments. */
class BookSettings(private val plugin: EcoPlugin) {
    val targetsEnabled: Boolean
        get() = plugin.configYml.getBool("display.book-targets.enabled")

    val targetsFormat: String
        get() = plugin.configYml.getFormattedString("display.book-targets.format")

    val priceEnabled: Boolean
        get() = plugin.configYml.getBool("display.book-drag-and-drop-price.enabled")

    val priceFormat: String
        get() = plugin.configYml.getFormattedString("display.book-drag-and-drop-price.format")

    /** If an enchanted book takes its look from its rarity before its type. */
    val prefersRarity: Boolean
        get() = plugin.configYml.getString("display.book-item.priority").equals("rarity", ignoreCase = true)
}

/** How the level after an enchantment's name is written. */
class LevelSettings(private val plugin: EcoPlugin) {
    val numeralsEnabled: Boolean
        get() = plugin.configYml.getBool("display.numerals.enabled")

    val numeralsThreshold: Int
        get() = plugin.configYml.getInt("display.numerals.threshold")

    val aboveMaxEnabled: Boolean
        get() = plugin.configYml.getBool("display.above-max-level.enabled")

    val aboveMaxFormat: String
        get() = plugin.configYml.getString("display.above-max-level.format")

    val aboveMaxOnlyLevel: Boolean
        get() = plugin.configYml.getBool("display.above-max-level.level-only")
}

/** The order enchantments are listed in. */
class SortSettings(private val plugin: EcoPlugin) {
    val byRarity: Boolean
        get() = plugin.configYml.getBool("display.sort.rarity")

    val byType: Boolean
        get() = plugin.configYml.getBool("display.sort.type")

    val byLength: Boolean
        get() = plugin.configYml.getBool("display.sort.length")

    val typeOrder: List<String>
        get() = plugin.configYml.getStrings("display.sort.type-order")

    val rarityOrder: List<String>
        get() = plugin.configYml.getStrings("display.sort.rarity-order")
}
