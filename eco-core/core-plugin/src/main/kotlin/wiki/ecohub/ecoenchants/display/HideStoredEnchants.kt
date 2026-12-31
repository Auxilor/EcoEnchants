package wiki.ecohub.ecoenchants.display

import org.bukkit.inventory.ItemFlag
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.rules.holder.get

private val storedEnchantsFlag: ItemFlag
    get() = if (Prerequisite.HAS_PAPER.isMet) ItemFlag.HIDE_STORED_ENCHANTS else ItemFlag.HIDE_ADDITIONAL_TOOLTIP

fun FastItemStack.hideStoredEnchants() {
    addItemFlags(storedEnchantsFlag)
}

fun FastItemStack.showStoredEnchants() {
    removeItemFlags(storedEnchantsFlag)
}

val FastItemStack.areStoredEnchantsHidden: Boolean
    get() = hasItemFlag(storedEnchantsFlag)
