package wiki.ecohub.ecoenchants.display

import wiki.ecohub.ecoenchants.core.persistence.ItemDataKeys
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.copyModelDataFrom
import wiki.ecohub.game.item.hasAnyModelData
import wiki.ecohub.game.item.removeModelData
import wiki.ecohub.rules.holder.get

/** Gives enchanted books the look their first enchantment's type or rarity sets. */
class BookItemDisplay(
    private val settings: DisplaySettings,
    private val keys: ItemDataKeys,
    private val sorter: EnchantSorter,
    private val wrap: (Enchantment) -> EcoEnchantLike
) {
    private val hasItemComponents: Boolean
        get() = Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet

    fun apply(itemStack: ItemStack) {
        val meta = itemStack.bookMeta() as? EnchantmentStorageMeta

        val bookMeta = meta?.takeUnless { it.hasOwnLook() }
            ?.let { sorter.sortForDisplay(it.storedEnchants.keys).firstOrNull() }
            ?.let { bookItemFor(wrap(it)) }
            ?.itemMeta

        if (meta == null || bookMeta == null) {
            return
        }

        if (hasItemComponents) {
            if (bookMeta.hasItemModel()) {
                meta.itemModel = bookMeta.itemModel
            }

            if (bookMeta.hasTooltipStyle()) {
                meta.tooltipStyle = bookMeta.tooltipStyle
            }
        }

        meta.copyModelDataFrom(bookMeta)

        if (bookMeta.hasEnchantmentGlintOverride()) {
            meta.setEnchantmentGlintOverride(bookMeta.enchantmentGlintOverride)
        }

        meta.persistentDataContainer.set(keys.bookItemApplied, PersistentDataType.BOOLEAN, true)
        itemStack.itemMeta = meta
    }

    fun revert(itemStack: ItemStack) {
        val meta = itemStack.bookMeta()?.takeIf { it.persistentDataContainer.has(keys.bookItemApplied) } ?: return

        if (hasItemComponents) {
            meta.itemModel = null
            meta.tooltipStyle = null
        }

        meta.removeModelData()
        meta.setEnchantmentGlintOverride(null)
        meta.persistentDataContainer.remove(keys.bookItemApplied)
        itemStack.itemMeta = meta
    }

    private fun ItemStack.bookMeta(): ItemMeta? = if (type == Material.ENCHANTED_BOOK) itemMeta else null

    private fun EnchantmentStorageMeta.hasOwnLook(): Boolean =
        hasItemComponents && (hasItemModel() || hasTooltipStyle()) || hasAnyModelData() || hasEnchantmentGlintOverride()

    private fun bookItemFor(enchant: EcoEnchantLike): ItemStack? =
        if (settings.bookItemPrefersRarity) {
            enchant.enchantmentRarity.bookItem ?: enchant.type.bookItem
        } else {
            enchant.type.bookItem ?: enchant.enchantmentRarity.bookItem
        }
}
