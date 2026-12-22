package wiki.ecohub.ecoenchants.display

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.rarities.service.RarityService
import wiki.ecohub.ecoenchants.types.service.TypeService
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.rules.holder.get

/** Sorts enchantments for display in the order the `display.sort` options set. */
class EnchantSorter(
    private val settings: DisplaySettings,
    private val types: TypeService,
    private val rarities: RarityService,
    private val wrap: (Enchantment) -> EcoEnchantLike,
    private val plainName: (EcoEnchantLike) -> String?
) {
    private val alphabetic = EnchantmentSorter { enchantments, _ -> enchantments.sortedBy { plainName(wrap(it)) } }

    @Volatile
    private var sorters = emptyList<EnchantmentSorter>()

    fun reload() {
        sorters = buildList {
            if (settings.sorting.byRarity) {
                val order = settings.sorting.rarityOrder.mapNotNull { rarities.get(it) }
                add(groupedSorter(order) { wrap(it).enchantmentRarity })
            }

            if (settings.sorting.byType) {
                add(groupedSorter(settings.sorting.typeOrder.mapNotNull { types.get(it) }) { wrap(it).type })
            }

            if (settings.sorting.byLength) {
                add(EnchantmentSorter { enchantments, _ -> enchantments.sortedBy { plainName(wrap(it))?.length ?: 0 } })
            }
        }
    }

    fun sortForDisplay(enchantments: Collection<Enchantment>): List<Enchantment> {
        val sorters = sorters
        return sorters.firstOrAlphabetic().sort(enchantments, sorters.drop(1))
    }

    private fun <G> groupedSorter(order: List<G>, groupOf: (Enchantment) -> G) =
        EnchantmentSorter { enchantments, children ->
            val sorted = children.firstOrAlphabetic().sort(enchantments, children.drop(1))
            order.flatMap { group -> sorted.filter { groupOf(it) == group } }
        }

    private fun List<EnchantmentSorter>.firstOrAlphabetic(): EnchantmentSorter = firstOrNull() ?: alphabetic
}

/** One step of the display sort, which hands the rest of the order to its children. */
fun interface EnchantmentSorter {
    fun sort(enchantments: Collection<Enchantment>, children: List<EnchantmentSorter>): List<Enchantment>
}
