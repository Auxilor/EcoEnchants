package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.enchant.EnchantInfo
import com.willfp.ecoenchants.api.menu.MenusManager
import com.willfp.ecoenchants.enchants.service.EnchantService
import com.willfp.ecoenchants.enchants.ui.EnchantMenus
import org.bukkit.entity.Player

class MenusApi(
    private val menus: EnchantMenus,
    private val enchants: EnchantService
) : MenusManager {
    override fun openEnchantGui(player: Player) {
        menus.openGUI(player)
    }

    override fun openInfoGui(player: Player, enchant: EnchantInfo, level: Int) {
        menus.openInfoGUI(player, enchant.toEcoEnchant(enchants), level)
    }
}
