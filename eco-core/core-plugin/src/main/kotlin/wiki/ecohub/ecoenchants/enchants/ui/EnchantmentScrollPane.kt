package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.modules.menus.component.PagedAreaComponent
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.getSlotArea

/** The paged area of the enchant GUI, showing the enchantments its render picked for the player. */
class EnchantmentScrollPane(
    config: Config,
    private val infoSlots: EnchantInfoSlots,
    private val displayLevel: (EcoEnchantLike) -> Int
) : PagedAreaComponent<EcoEnchantLike>(config.getSlotArea("enchant-gui.enchant-area")) {
    private val defaultSlot = slot(config.getSubsection("enchant-gui.empty-item").getConfigItem())

    override fun getEntries(player: Player, menu: Menu): List<EcoEnchantLike> =
        menu.getState<List<EcoEnchantLike>>(player, ENCHANTS_STATE).orEmpty()

    override fun getEntrySlot(player: Player, menu: Menu, entry: EcoEnchantLike): Slot =
        infoSlots.slotFor(entry, player, displayLevel(entry))

    override fun getEmptySlot(player: Player, menu: Menu): Slot = defaultSlot
}
