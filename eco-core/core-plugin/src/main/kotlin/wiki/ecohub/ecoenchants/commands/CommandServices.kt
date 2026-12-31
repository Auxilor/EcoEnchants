package wiki.ecohub.ecoenchants.commands

import wiki.ecohub.ecoenchants.display.DescriptionToggle
import wiki.ecohub.ecoenchants.display.DisplaySettings
import wiki.ecohub.ecoenchants.display.EnchantFormatter
import wiki.ecohub.ecoenchants.enchants.service.EnchantCatalogue
import wiki.ecohub.ecoenchants.enchants.service.GuiEnchantmentService
import wiki.ecohub.ecoenchants.enchants.ui.EnchantMenus

/** What the commands call. */
class CommandServices(
    val catalogue: EnchantCatalogue,
    val guiEnchantments: GuiEnchantmentService,
    val menus: EnchantMenus,
    val formatter: EnchantFormatter,
    val descriptions: DescriptionToggle,
    val displaySettings: DisplaySettings
)
