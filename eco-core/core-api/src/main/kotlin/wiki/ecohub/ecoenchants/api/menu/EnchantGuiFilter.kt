package wiki.ecohub.ecoenchants.api.menu

import wiki.ecohub.ecoenchants.api.enchant.EnchantInfo
import org.bukkit.inventory.ItemStack
import java.util.function.Predicate

/**
 * Picks the enchantments the enchant GUI lists when a player puts an item in it, for items that enchantments
 * do not go on themselves.
 */
fun interface EnchantGuiFilter {
    /**
     * Gets which enchantments to list for an item.
     *
     * Called every time the GUI renders with an item in it, so keep it fast.
     *
     * @param item The item in the GUI.
     * @return Which enchantments to list, or null to leave the item to other filters and EcoEnchants.
     */
    fun filterFor(item: ItemStack): Predicate<EnchantInfo>?
}
