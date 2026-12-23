package wiki.ecohub.ecoenchants.enchants.ui

import wiki.ecohub.ecoenchants.api.menu.EnchantGuiFilter
import wiki.ecohub.ecoenchants.core.api.EnchantInfoView
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import org.bukkit.inventory.ItemStack
import java.util.concurrent.CopyOnWriteArrayList

/** The filters added through the API, which pick what the enchant GUI lists for items of other plugins. */
class GuiItemFilters {
    private val filters = CopyOnWriteArrayList<EnchantGuiFilter>()

    fun add(filter: EnchantGuiFilter) {
        filters.addIfAbsent(filter)
    }

    fun remove(filter: EnchantGuiFilter) {
        filters.remove(filter)
    }

    /** The ones of [enchants] to list for [item], or null when no filter takes it. */
    fun pick(item: ItemStack, enchants: List<EcoEnchantLike>): List<EcoEnchantLike>? {
        val filter = filters.firstNotNullOfOrNull { it.filterFor(item) } ?: return null

        return enchants.filter { filter.test(EnchantInfoView(it)) }
    }
}
