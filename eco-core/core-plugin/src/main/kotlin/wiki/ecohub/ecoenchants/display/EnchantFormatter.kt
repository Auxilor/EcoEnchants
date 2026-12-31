package wiki.ecohub.ecoenchants.display

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import net.kyori.adventure.text.Component
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent

private val resetTags = arrayOf(
    "<reset>",
    "&r",
    "§r"
)

/** Formats enchantment names and descriptions, cached until the next reload. */
class EnchantFormatter(private val settings: DisplaySettings) {
    private val nameCache = EcoCache.builder<DisplayableEnchant, String>().build()

    private val descriptionCache = EcoCache.builder<DisplayableEnchant, List<String>>().build()

    fun reload() {
        nameCache.invalidateAll()
        descriptionCache.invalidateAll()
    }

    /** The display name at [level], with the not-met format when [showNotMet] is set. */
    fun name(enchant: EcoEnchantLike, level: Int, showNotMet: Boolean = false): String =
        nameCache.get(DisplayableEnchant(enchant, level, showNotMet)) {
            buildName(enchant, level, showNotMet)
        }

    /**
     * Vanilla always builds the enchantment level numeral as an unstyled sibling appended to this
     * component, inheriting whatever color sits on its root. The legacy serializer used by
     * toComponent() wraps colored text in an empty root with the actual color on a child, so vanilla's
     * numeral inherits nothing and renders grey. Hoisting the color onto the root fixes that.
     */
    fun nameComponent(enchant: EcoEnchantLike, level: Int, showNotMet: Boolean = false): Component {
        val name = name(enchant, level, showNotMet).toComponent()

        val childColor = name.children().firstOrNull()?.color()

        return if (name.color() != null || childColor == null) name else name.color(childColor)
    }

    /** The name without colours, as players type it. */
    @Suppress("DEPRECATION")
    fun plainName(enchant: EcoEnchantLike): String? = ChatColor.stripColor(name(enchant, 0))

    fun description(enchant: EcoEnchantLike, level: Int, player: Player? = null): List<String> =
        descriptionCache.get(DisplayableEnchant(enchant, level)) {
            val descriptionFormat = settings.descriptions.format
            val wrap = settings.descriptions.wordWrap

            enchant.getRawDescription(level, player).flatMap { line ->
                val formattedLine = resetTags.fold(descriptionFormat + line) { formatted, tag ->
                    formatted.replace(oldValue = tag, newValue = tag + descriptionFormat)
                }

                StringUtils.lineWrap(formattedLine.formatEco(placeholderContext(injectable = enchant.config)), wrap)
            }
        }

    private fun buildName(enchant: EcoEnchantLike, level: Int, showNotMet: Boolean): String {
        val numerals = settings.levels.numeralsEnabled && level <= settings.levels.numeralsThreshold

        val typeFormat = enchant.type.format
        val name = enchant.rawDisplayName
        val number = if (numerals) NumberUtils.toNumeral(level) else level.toString()
        val dontShowNumber = level == 1 && enchant.maximumLevel == 1 || level < 1

        val notMetFormat = if (showNotMet) settings.notMetFormat else ""

        val formatted = when {
            settings.levels.aboveMaxEnabled && level > enchant.maximumLevel && settings.levels.aboveMaxOnlyLevel ->
                "$typeFormat$notMetFormat$name ${settings.levels.aboveMaxFormat}$number"

            settings.levels.aboveMaxEnabled && level > enchant.maximumLevel ->
                "${settings.levels.aboveMaxFormat}$notMetFormat$name $number"

            dontShowNumber -> "$typeFormat$notMetFormat$name"

            else -> "$typeFormat$notMetFormat$name $number"
        }

        return StringUtils.format(formatted)
    }
}

/** A cache key: one enchantment at one level, with or without the not-met format. */
data class DisplayableEnchant(
    val enchant: EcoEnchantLike,
    val level: Int,
    val showNotMet: Boolean = false
)
