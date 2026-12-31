package wiki.ecohub.ecoenchants.enchants.integration.holders

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLevel
import wiki.ecohub.ecoenchants.enchants.service.ecoEnchant
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import wiki.ecohub.rules.holder.slot.SlotType

/** Finds the enchantment levels on an item, for the effects system. */
class EnchantFinder : ItemHolderFinder<EcoEnchantLevel>() {
    override fun find(item: ItemStack): List<EcoEnchantLevel> =
        item.fast().getEnchants().mapNotNull { (enchant, level) -> enchant.ecoEnchant?.getLevel(level) }

    override fun isValidInSlot(holder: EcoEnchantLevel, slot: SlotType): Boolean =
        holder.enchant.targets.map { it.slot }.any { it.isOrContains(slot) }
}
