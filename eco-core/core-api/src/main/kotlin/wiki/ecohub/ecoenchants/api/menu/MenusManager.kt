package wiki.ecohub.ecoenchants.api.menu

import wiki.ecohub.ecoenchants.api.enchant.EnchantInfo
import org.bukkit.entity.Player

/** Opens the EcoEnchants GUIs. */
interface MenusManager {
    /** Opens the GUI `/ecoenchants gui` opens. */
    fun openEnchantGui(player: Player)

    /**
     * Opens the GUI `/enchantinfo` opens for [enchant].
     *
     * @param player The player to open it for.
     * @param enchant The enchantment to show.
     * @param level The level to show; -1 shows the level `enchantinfo.show-max-level` picks.
     */
    fun openInfoGui(player: Player, enchant: EnchantInfo, level: Int = -1)
}
