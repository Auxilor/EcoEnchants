package com.willfp.ecoenchants.commands

import com.willfp.ecoenchants.display.DescriptionToggle
import com.willfp.ecoenchants.display.DisplaySettings
import com.willfp.ecoenchants.display.EnchantFormatter
import com.willfp.ecoenchants.enchants.service.EnchantCatalogue
import com.willfp.ecoenchants.enchants.service.GuiEnchantmentService
import com.willfp.ecoenchants.enchants.ui.EnchantMenus

/** What the commands call. */
class CommandServices(
    val catalogue: EnchantCatalogue,
    val guiEnchantments: GuiEnchantmentService,
    val menus: EnchantMenus,
    val formatter: EnchantFormatter,
    val descriptions: DescriptionToggle,
    val displaySettings: DisplaySettings
)
