package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.enchant.EnchantInfo
import wiki.ecohub.ecoenchants.api.menu.EnchantGuiFilter
import wiki.ecohub.ecoenchants.api.menu.MenusManager
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.ui.EnchantMenus
import wiki.ecohub.ecoenchants.enchants.ui.GuiItemFilters
import org.bukkit.entity.Player

class MenusApi(
    private val menus: EnchantMenus,
    private val enchants: EnchantService,
    private val filters: GuiItemFilters
) : MenusManager {
    override fun openEnchantGui(player: Player) {
        menus.openGUI(player)
    }

    override fun openInfoGui(player: Player, enchant: EnchantInfo, level: Int) {
        menus.openInfoGUI(player, enchant.toEcoEnchant(enchants), level)
    }

    override fun addGuiFilter(filter: EnchantGuiFilter) {
        filters.add(filter)
    }

    override fun removeGuiFilter(filter: EnchantGuiFilter) {
        filters.remove(filter)
    }
}
