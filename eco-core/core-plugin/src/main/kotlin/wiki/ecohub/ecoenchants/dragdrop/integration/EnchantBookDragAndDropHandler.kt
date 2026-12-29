package wiki.ecohub.ecoenchants.dragdrop.integration

import wiki.ecohub.ecoenchants.api.event.EnchantBookApplyEvent
import wiki.ecohub.ecoenchants.core.config.DragAndDropSettings
import wiki.ecohub.ecoenchants.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoenchants.core.event.EventDispatcher
import wiki.ecohub.ecoenchants.dragdrop.model.isDragAndDropUpgrade
import wiki.ecohub.ecoenchants.dragdrop.model.mergeDragAndDropLevel
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.removeEnchantsReplacedBy
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.modules.menus.drag.DragAndDropHandler
import wiki.ecohub.modules.menus.drag.DragAndDropResult

/** Applies the enchantments of a book dragged onto an item, charging each enchantment's price. */
class EnchantBookDragAndDropHandler(
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService,
    private val settings: DragAndDropSettings,
    private val dispatcher: EventDispatcher = BukkitEventDispatcher
) : DragAndDropHandler {
    override val id = "ecoenchants:book"

    override fun matches(cursor: ItemStack, current: ItemStack): Boolean =
        eligibleEnchants(cursor, current).isNotEmpty()

    override fun apply(player: Player, cursor: ItemStack, current: ItemStack): DragAndDropResult {
        val eligible = eligibleEnchants(cursor, current)
        val prices = eligible.map { (enchant, level) ->
            val wrapped = enchants.wrap(enchant)
            PricedEnchant(enchant, level, settings.price(wrapped), settings.priceMultiplier(wrapped, level))
        }

        val canApply = prices.isNotEmpty() &&
            prices.all { it.price.canAfford(player, it.multiplier) } &&
            dispatcher.dispatch(EnchantBookApplyEvent(player, item = current, book = cursor, enchantments = eligible))

        if (canApply) {
            applyAll(player, prices, current)
        }

        return if (canApply) DragAndDropResult.APPLIED else DragAndDropResult.DENIED
    }

    private fun applyAll(player: Player, prices: List<PricedEnchant>, current: ItemStack) {
        val added = mutableListOf<Enchantment>()

        for (priced in prices) {
            priced.price.pay(player, priced.multiplier)

            val existingLevel = getExistingLevel(current, priced.enchant)
            val newLevel = if (existingLevel != null) {
                mergeDragAndDropLevel(
                    existing = existingLevel,
                    incoming = priced.level,
                    maxLevel = priced.enchant.maxLevel
                )
            } else {
                added += priced.enchant
                priced.level
            }

            applyEnchant(current, priced.enchant, newLevel)
        }

        current.removeEnchantsReplacedBy(added)
    }

    private fun eligibleEnchants(cursor: ItemStack, current: ItemStack): Map<Enchantment, Int> {
        val meta = cursor.itemMeta as? EnchantmentStorageMeta ?: return emptyMap()
        val pending = meta.storedEnchants.toMutableMap()
        val eligible = mutableMapOf<Enchantment, Int>()

        generateSequence {
            pending.keys.firstOrNull { enchant -> isEligible(enchant, pending.getValue(enchant), current, eligible) }
        }.forEach { enchant ->
            eligible[enchant] = pending.getValue(enchant)
            pending -= enchant
        }

        return eligible
    }

    private fun isEligible(
        enchant: Enchantment,
        level: Int,
        current: ItemStack,
        eligible: Map<Enchantment, Int>
    ): Boolean {
        val wrapped = enchants.wrap(enchant)
        val isUpgrade = isDragAndDropUpgrade(
            existing = getExistingLevel(current, enchant),
            incoming = level,
            maxLevel = enchant.maxLevel
        )

        return settings.isEnabled(wrapped) && applicability.canEnchantItem(wrapped, current, eligible) && isUpgrade
    }

    private fun getExistingLevel(item: ItemStack, enchant: Enchantment): Int? {
        val meta = item.itemMeta ?: return null
        return if (meta is EnchantmentStorageMeta) {
            meta.getStoredEnchantLevel(enchant).takeIf { meta.hasStoredEnchant(enchant) }
        } else {
            meta.getEnchantLevel(enchant).takeIf { meta.hasEnchant(enchant) }
        }
    }

    private fun applyEnchant(item: ItemStack, enchant: Enchantment, level: Int) {
        val meta = item.itemMeta ?: return
        if (meta is EnchantmentStorageMeta) {
            meta.addStoredEnchant(enchant, level, true)
        } else {
            meta.addEnchant(enchant, level, true)
        }
        item.itemMeta = meta
    }

    private class PricedEnchant(
        val enchant: Enchantment,
        val level: Int,
        val price: ConfiguredPrice,
        val multiplier: Double
    )
}
