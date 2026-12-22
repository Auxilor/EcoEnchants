package wiki.ecohub.ecoenchants.display

import wiki.ecohub.ecoenchants.core.persistence.ItemDataKeys
import wiki.ecohub.ecoenchants.targets.service.TargetService
import org.bukkit.Material
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority

private const val HIDDEN = 1

private const val SHOWN = 0

private const val UNSET = -1

/** Writes enchantment names, descriptions and not-met lines into item lore in place of the vanilla list. */
@Suppress("DEPRECATION")
class EnchantDisplay(
    plugin: EcoPlugin,
    private val settings: DisplaySettings,
    private val lore: EnchantLoreBuilder,
    private val bookItems: BookItemDisplay,
    private val targets: TargetService,
    private val dataKeys: ItemDataKeys
) : DisplayModule(plugin, DisplayPriority.HIGH) {
    private val PersistentDataContainer.storedHideState: Int
        get() = this.get(dataKeys.hideState, PersistentDataType.INTEGER) ?: UNSET

    override fun display(context: DisplayContext) {
        val itemStack = context.getItemStack()

        if (!targets.isEnchantable(itemStack) && settings.requireEnchantable) {
            return
        }

        bookItems.apply(itemStack)

        val fast = itemStack.fast()
        val hidesEnchants = context.getVarArgs()[0] == true

        fast.persistentDataContainer.set(
            dataKeys.hideState,
            PersistentDataType.INTEGER,
            if (hidesEnchants) HIDDEN else SHOWN
        )

        fast.addItemFlags(ItemFlag.HIDE_ENCHANTS)
        if (itemStack.type == Material.ENCHANTED_BOOK) {
            fast.hideStoredEnchants()
        }

        if (!hidesEnchants) {
            val enchantLore = lore.build(itemStack, fast.getEnchants(true), context.getPlayer())

            if (settings.enchantmentsBelowLore) {
                context.getLore().append(enchantLore.enchantLines + enchantLore.notMetLines)
            } else {
                context.getLore().prepend(enchantLore.enchantLines)
                context.getLore().append(enchantLore.notMetLines)
            }
        }
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun revert(itemStack: ItemStack) {
        if (!targets.isEnchantable(itemStack) && settings.requireEnchantable) {
            return
        }

        bookItems.revert(itemStack)

        val fast = itemStack.fast()
        val pdc = fast.persistentDataContainer

        if (pdc.storedHideState != HIDDEN) {
            fast.removeItemFlags(ItemFlag.HIDE_ENCHANTS)

            if (itemStack.type == Material.ENCHANTED_BOOK) {
                fast.showStoredEnchants()
            }
        }

        pdc.remove(dataKeys.hideState)
    }

    override fun generateVarArgs(itemStack: ItemStack): Array<Any> {
        val fast = itemStack.fast()

        return when (fast.persistentDataContainer.storedHideState) {
            HIDDEN -> arrayOf(true)
            SHOWN -> arrayOf(false)
            else -> arrayOf(fast.hasItemFlag(ItemFlag.HIDE_ENCHANTS) || fast.areStoredEnchantsHidden)
        }
    }

}
