package wiki.ecohub.ecoenchants.display

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.get

/** The `display` options in config.yml, read on access so a reload takes effect at once. */
@Suppress("TooManyFunctions")
class DisplaySettings(private val plugin: EcoPlugin) {
    private val config: Config
        get() = plugin.configYml

    val enabled: Boolean
        get() = config.getBool("display.enabled")

    val requireEnchantable: Boolean
        get() = config.getBool("display.require-enchantable")

    val collapseEnabled: Boolean
        get() = config.getBool("display.collapse.enabled")

    val collapseThreshold: Int
        get() = config.getInt("display.collapse.threshold")

    val collapsePerLine: Int
        get() = config.getInt("display.collapse.per-line")

    val collapseDelimiter: String
        get() = config.getFormattedString("display.collapse.delimiter")

    val descriptionsEnabled: Boolean
        get() = config.getBool("display.descriptions.enabled")

    val descriptionsThreshold: Int
        get() = config.getInt("display.descriptions.threshold")

    val descriptionFormat: String
        get() = config.getString("display.descriptions.format")

    val descriptionWordWrap: Int
        get() = config.getInt("display.descriptions.word-wrap")

    val bookTargetsEnabled: Boolean
        get() = config.getBool("display.book-targets.enabled")

    val bookTargetsFormat: String
        get() = config.getFormattedString("display.book-targets.format")

    val bookPriceEnabled: Boolean
        get() = config.getBool("display.book-drag-and-drop-price.enabled")

    val bookPriceFormat: String
        get() = config.getFormattedString("display.book-drag-and-drop-price.format")

    val enchantmentsBelowLore: Boolean
        get() = config.getBool("display.enchantments-below-lore")

    val numeralsEnabled: Boolean
        get() = config.getBool("display.numerals.enabled")

    val numeralsThreshold: Int
        get() = config.getInt("display.numerals.threshold")

    val notMetFormat: String
        get() = config.getString("display.not-met.format")

    val aboveMaxLevelEnabled: Boolean
        get() = config.getBool("display.above-max-level.enabled")

    val aboveMaxLevelFormat: String
        get() = config.getString("display.above-max-level.format")

    val aboveMaxLevelOnlyLevel: Boolean
        get() = config.getBool("display.above-max-level.level-only")

    val sortByRarity: Boolean
        get() = config.getBool("display.sort.rarity")

    val sortByType: Boolean
        get() = config.getBool("display.sort.type")

    val sortByLength: Boolean
        get() = config.getBool("display.sort.length")

    val typeOrder: List<String>
        get() = config.getStrings("display.sort.type-order")

    val rarityOrder: List<String>
        get() = config.getStrings("display.sort.rarity-order")

    /** If an enchanted book takes its look from its rarity before its type. */
    val bookItemPrefersRarity: Boolean
        get() = config.getString("display.book-item.priority").equals("rarity", ignoreCase = true)
}
