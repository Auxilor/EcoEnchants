package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantCatalogue
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.addPagedArea
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.Page
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.rules.holder.get

/** The enchant GUI, its group menu and the `/enchantinfo` menus. */
class EnchantMenus(
    private val plugin: EcoPlugin,
    private val catalogue: EnchantCatalogue,
    private val settings: EnchantsSettings,
    private val render: EnchantListRender,
    private val infoSlots: EnchantInfoSlots,
    private val nameOf: (EcoEnchantLike, Int) -> String
) {
    private val config: Config
        get() = plugin.configYml

    @Volatile
    private var menu: Menu? = null

    @Volatile
    private var groupMenu: Menu? = null

    private val infoMenus = EcoCache.builder<Pair<EcoEnchantLike, Int>, Menu>().build()

    fun reload() {
        infoSlots.reload()
        infoMenus.invalidateAll()

        val mainMenu = buildMainMenu()
        menu = mainMenu
        groupMenu = if (config.getBool("enchant-gui.grouped")) buildGroupMenu(mainMenu) else null
    }

    fun openGUI(player: Player) {
        val groupMenu = groupMenu

        if (config.getBool("enchant-gui.grouped") && groupMenu != null) {
            groupMenu.open(player)
        } else {
            menu?.open(player)
        }
    }

    /** Opens the info menu of [enchant] at [level], or at the default level when [level] is -1. */
    fun openInfoGUI(player: Player, enchant: EcoEnchantLike, level: Int = -1) {
        val effectiveLevel = if (level == -1) {
            defaultLevel(enchant)
        } else {
            level.coerceIn(minimumValue = 1, maximumValue = enchant.maximumLevel)
        }

        infoMenus.get(enchant to effectiveLevel) {
            menu(config.getGUIRows("enchantinfo")) {
                setTitle(nameOf(enchant, effectiveLevel))

                for (location in config.getSlotLocations("enchantinfo.item")) {
                    setSlot(
                        row = location.row,
                        column = location.column,
                        slot = infoSlots.slotFor(enchant, player, effectiveLevel)
                    )
                }

                setMask(config, "enchantinfo")

                addCustomSlots(config, "enchantinfo")
            }
        }.open(player)
    }

    private fun defaultLevel(enchant: EcoEnchantLike): Int =
        if (settings.showMaxLevelInInfo) enchant.maximumLevel else 1

    private fun buildMainMenu(): Menu = menu(config.getGUIRows("enchant-gui")) {
        setTitle(config.getFormattedString("enchant-gui.title"))

        allowChangingHeldItem()

        setMask(config, "enchant-gui")

        for (location in config.getSlotLocations("enchant-gui.info")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot(config.getSubsection("enchant-gui.info").getConfigItem())
            )
        }

        val captiveRow = config.getInt("enchant-gui.item-row")
        val captiveColumn = config.getInt("enchant-gui.item-column")

        setSlot(row = captiveRow, column = captiveColumn, slot = slot(ItemStack(Material.AIR)) { setCaptive(true) })

        onRender { player, menu -> render.render(player, menu, captiveRow, captiveColumn) }

        addPagedArea(EnchantmentScrollPane(config, infoSlots, ::defaultLevel))

        val pageChangeSound = PlayableSound.create(config.getSubsection("enchant-gui.page-change.sound"))

        for (direction in PageChanger.Direction.entries) {
            addPageChanger(config, "enchant-gui.page-change.${direction.name.lowercase()}", direction, pageChangeSound)
        }

        addComponent(closeButton(config.getSubsection("enchant-gui.close-button"), enabledByDefault = false))

        if (config.getBool("enchant-gui.grouped")) {
            addComponent(
                ConfigButton(
                    config.getSubsection("enchant-gui.back-button"),
                    enabledByDefault = false
                ) { player, _, _, menu ->
                    groupMenu?.let { groupGui ->
                        val captiveItems = menu.getCaptiveItems(player)
                        if (captiveItems.isNotEmpty()) {
                            player.giveOrDrop(captiveItems)
                        }
                        groupGui.open(player)
                    }
                }
            )
        }

        onClose { event, menu ->
            val player = event.player as Player
            player.giveOrDrop(menu.getCaptiveItems(player))
        }

        addCustomSlots(config, "enchant-gui")
    }

    private fun buildGroupMenu(mainMenu: Menu): Menu = menu(config.getGUIRows("group-gui")) {
        setTitle(config.getFormattedString("group-gui.title"))

        setMask(config, "group-gui")

        for (group in config.getSubsections("group-gui.groups").filter { isValidGroup(it.getString("id")) }) {
            val groupId = group.getString("id")

            for (location in group.getSlotLocations()) {
                setSlot(
                    row = location.row,
                    column = location.column,
                    slot = slot(group.getConfigItem()) {
                        onLeftClick { event, _ ->
                            val player = event.whoClicked as Player
                            mainMenu.open(player)
                            mainMenu.setState(player, key = GROUP_STATE, value = groupId)
                            mainMenu.setState(player, Page.PAGE_KEY, 1)
                        }
                    }
                )
            }
        }

        addCustomSlots(config, "group-gui")
    }

    private fun isValidGroup(groupId: String): Boolean = when (config.getString("enchant-gui.group-by")) {
        "type" -> catalogue.types.get(groupId) != null
        "rarity" -> catalogue.rarities.get(groupId) != null
        "target" -> catalogue.targets.get(groupId) != null
        else -> false
    }
}
