package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.display.EnchantSorter
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.GuiEnchantmentService
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.fast
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.Page
import kotlin.math.ceil

const val ENCHANTS_STATE = "enchants"

const val GROUP_STATE = "groupId"

private const val HAS_ITEM_STATE = "hasItem"

/** Picks the enchantments the enchant GUI lists for a player, from the item they put in and the group they opened. */
class EnchantListRender(
    private val config: Config,
    private val guiEnchantments: GuiEnchantmentService,
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService,
    private val sorter: EnchantSorter
) {
    fun render(player: Player, menu: Menu, captiveRow: Int, captiveColumn: Int) {
        val atCaptive = menu.getCaptiveItem(player, row = captiveRow, column = captiveColumn)
        val item = atCaptive?.takeIf { !it.isEcoEmpty && it.type != Material.BOOK }

        val groupId = menu.getState<String>(player, GROUP_STATE)
        val listed = listedEnchants(player, item)
        val filteredEnchants = if (groupId != null) inGroup(listed, groupId) else listed

        menu.setState(player, ENCHANTS_STATE, filteredEnchants.map { enchants.wrap(it) })

        val hasItem = item != null
        if (hasItem != (menu.getState<Boolean>(player, HAS_ITEM_STATE) == true)) {
            menu.setState(player, Page.PAGE_KEY, 1)
        }
        menu.setState(player, HAS_ITEM_STATE, hasItem)

        val perPage = config.getInt("enchant-gui.enchant-area.width") * config.getInt("enchant-gui.enchant-area.height")
        val maxPage = if (filteredEnchants.isEmpty()) 0 else ceil(filteredEnchants.size.toDouble() / perPage).toInt()

        if (menu.getPage(player) > maxPage) {
            menu.setState(player, Page.PAGE_KEY, 1)
        }
    }

    private fun listedEnchants(player: Player, item: ItemStack?): List<Enchantment> {
        val canSeeHidden = player.hasPermission("ecoenchants.seehidden")
        val visible = guiEnchantments.values().filter { !it.isHiddenFromGui || canSeeHidden }

        return if (item == null) {
            sorter.sortForDisplay(visible.map { it.enchantment })
        } else {
            sorter.sortForDisplay(visible.filter { applicability.isApplicableTo(it, item) }.map { it.enchantment })
                .subtract(item.fast().getEnchants().keys)
                .toList()
        }
    }

    private fun inGroup(enchantments: List<Enchantment>, groupId: String): List<Enchantment> {
        val groupBy = config.getString("enchant-gui.group-by")

        return enchantments.filter { enchantment ->
            val wrapped = enchants.wrap(enchantment)
            when (groupBy) {
                "type" -> wrapped.type.id == groupId
                "rarity" -> wrapped.enchantmentRarity.id == groupId
                "target" -> wrapped.targets.any { it.id == groupId }
                else -> true
            }
        }
    }
}
