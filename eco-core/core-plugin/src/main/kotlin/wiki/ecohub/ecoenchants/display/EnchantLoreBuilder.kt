package wiki.ecohub.ecoenchants.display

import wiki.ecohub.ecoenchants.core.config.DragAndDropSettings
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.ecoEnchant
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.ui.text.toComponent

/** The lore lines an item's enchantments show, and the not-met lines of their conditions. */
class EnchantLore(
    val enchantLines: List<Component>,
    val notMetLines: List<Component>
)

/** Builds the enchantment lore of an item as the `display` options set. */
class EnchantLoreBuilder(
    private val settings: DisplaySettings,
    private val formatter: EnchantFormatter,
    private val sorter: EnchantSorter,
    private val enchants: EnchantService,
    private val descriptions: DescriptionToggle,
    private val dragAndDrop: DragAndDropSettings
) {
    fun build(itemStack: ItemStack, enchantsOnItem: Map<Enchantment, Int>, player: Player?): EnchantLore {
        val sorted = sorter.sortForDisplay(enchantsOnItem.keys).associateWith { enchantsOnItem.getValue(it) }

        val notMetLines = mutableListOf<Component>()

        val formattedNames = sorted.map { (enchant, level) ->
            val notMet = notMetLines(enchant, level, itemStack, player)
            notMetLines.addAll(notMet.lines)

            val wrapped = enchants.wrap(enchant)
            DisplayableEnchant(wrapped, level) to formatter.name(wrapped, level, showNotMet = notMet.showNotMet)
        }

        val enchantLines = if (settings.collapseEnabled && sorted.size > settings.collapseThreshold) {
            formattedNames.chunked(settings.collapsePerLine) { chunk ->
                chunk.joinToString(settings.collapseDelimiter) { it.second }.toComponent()
            }
        } else {
            formattedNames.flatMap { (displayable, name) ->
                listOf(name.toComponent()) +
                    descriptionLines(displayable, player, sorted.size) +
                    bookLines(displayable, itemStack, player)
            }
        }

        return EnchantLore(enchantLines, notMetLines)
    }

    private fun notMetLines(enchant: Enchantment, level: Int, itemStack: ItemStack, player: Player?): NotMet {
        val holder = enchant.ecoEnchant?.let { ItemProvidedHolder(it.getLevel(level), itemStack) }

        if (player == null || holder == null) {
            return NotMet(emptyList(), false)
        }

        val lines = holder.getNotMetLineComponents(player)
        return NotMet(lines, lines.isNotEmpty() || holder.isShowingAnyNotMet(player))
    }

    private fun descriptionLines(displayable: DisplayableEnchant, player: Player?, count: Int): List<Component> {
        val shouldDescribe = settings.descriptionsEnabled &&
            count <= settings.descriptionsThreshold &&
            player?.let { descriptions.seesDescriptions(it) } != false

        return if (shouldDescribe) {
            formatter.description(displayable.enchant, displayable.level, player)
                .filter { it.isNotEmpty() }
                .map { it.toComponent() }
        } else {
            emptyList()
        }
    }

    private fun bookLines(displayable: DisplayableEnchant, itemStack: ItemStack, player: Player?): List<Component> {
        val (enchant, level) = displayable

        if (itemStack.type != Material.ENCHANTED_BOOK) {
            return emptyList()
        }

        return buildList {
            if (settings.bookTargetsEnabled && enchant.targets.isNotEmpty()) {
                add(
                    settings.bookTargetsFormat
                        .replace(
                            oldValue = "%targets%",
                            newValue = enchant.targets.joinToString(", ") { it.displayName }
                        )
                        .toComponent()
                )
            }

            if (settings.bookPriceEnabled && player != null && dragAndDrop.isEnabled(enchant)) {
                add(
                    settings.bookPriceFormat
                        .replace(oldValue = "%price%", newValue = dragAndDrop.priceDisplay(enchant, player, level))
                        .toComponent()
                )
            }
        }
    }

    private class NotMet(val lines: List<Component>, val showNotMet: Boolean)
}
