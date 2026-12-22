package wiki.ecohub.ecoenchants.table.integration

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.table.model.extraItemOffers
import wiki.ecohub.ecoenchants.table.service.ExtraItemService
import wiki.ecohub.ecoenchants.table.service.TableEnchantRoller
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.enchantments.EnchantmentOffer
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.enchantment.EnchantItemEvent
import org.bukkit.event.enchantment.PrepareItemEnchantEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.NumberUtils
import kotlin.math.floor

private const val LAPIS_SLOT = 1

private const val MAX_BOOKSHELF_BONUS = 15

private const val BASE_LEVEL_ROLL_MAX = 8

private const val MID_UNBREAKING_ROLL_MAX = 3

/** Adds custom enchantments to enchanting table results, and lets items targets.yml lists be enchanted. */
class EnchantingTableListener(
    private val plugin: EcoPlugin,
    private val settings: EnchantsSettings,
    private val roller: TableEnchantRoller,
    private val extraItems: ExtraItemService
) : Listener {
    @EventHandler
    fun onLeave(event: PlayerQuitEvent) {
        extraItems.takeOffer(event.player.uniqueId)
    }

    @EventHandler
    fun onClose(event: InventoryCloseEvent) {
        if (event.inventory.type == InventoryType.ENCHANTING) {
            extraItems.takeOffer(event.player.uniqueId)
        }
    }

    @EventHandler
    fun onEnchant(event: EnchantItemEvent) {
        if (!settings.tableEnabled || plugin.isDisabledIn(event.enchanter.world)) {
            return
        }

        val item = event.item.clone()
        val isExtraEnchantable = extraItems.isExtraEnchantable(item)

        val accepted = (!isExtraEnchantable || takeLapis(event)) && addEnchants(event, item, isExtraEnchantable)

        if (!accepted) {
            event.isCancelled = true
        } else if (item.type == Material.ENCHANTED_BOOK) {
            plugin.scheduler.onEntity(event.enchanter).run {
                if (!event.isCancelled) {
                    applyStoredEnchants(event)
                }
            }
        }
    }

    @EventHandler
    fun handleExtraItem(event: PrepareItemEnchantEvent) {
        val isExtraItem = settings.tableEnabled &&
            !plugin.isDisabledIn(event.enchanter.world) &&
            extraItems.isExtraEnchantable(event.item)

        if (!isExtraItem) {
            return
        }

        event.isCancelled = false

        val bonus = event.enchantmentBonus.coerceIn(1..MAX_BOOKSHELF_BONUS)
        val baseLevel = NumberUtils.randInt(min = 1, max = BASE_LEVEL_ROLL_MAX) +
            floor(bonus / 2.0) +
            NumberUtils.randInt(min = 0, max = bonus)

        val offers = extraItemOffers(
            baseLevel = baseLevel,
            bonus = bonus,
            maxObtainableLevel = settings.tableMaxObtainableLevel,
            midUnbreakingRoll = NumberUtils.randInt(min = 1, max = MID_UNBREAKING_ROLL_MAX)
        )

        offers.forEachIndexed { index, offer ->
            event.offers[index] = EnchantmentOffer(Enchantment.UNBREAKING, offer.unbreakingLevel, offer.cost)
        }

        extraItems.offer(event.enchanter.uniqueId, offers.map { it.unbreakingLevel })
    }

    private fun takeLapis(event: EnchantItemEvent): Boolean {
        if (event.enchanter.gameMode == GameMode.CREATIVE) {
            return true
        }

        val lapisCost = event.whichButton() + 1
        val lapis = event.inventory.getItem(LAPIS_SLOT)?.takeIf { it.amount >= lapisCost }

        lapis?.let { stack ->
            stack.amount -= lapisCost
            event.inventory.setItem(LAPIS_SLOT, stack)
        }

        return lapis != null
    }

    private fun addEnchants(event: EnchantItemEvent, item: ItemStack, isExtraEnchantable: Boolean): Boolean {
        if (item.type == Material.BOOK) {
            @Suppress("DEPRECATION")
            item.type = Material.ENCHANTED_BOOK
        }

        val toAdd = event.enchantsToAdd
        roller.roll(event.enchanter, item, event.expLevelCost, toAdd)

        if (toAdd.isEmpty() && isExtraEnchantable) {
            extraItems.takeOffer(event.enchanter.uniqueId)?.let { offered ->
                toAdd[Enchantment.UNBREAKING] = offered[event.whichButton()]
            }
        }

        return toAdd.isNotEmpty() || !isExtraEnchantable
    }

    private fun applyStoredEnchants(event: EnchantItemEvent) {
        val postEnchantItem = event.inventory.getItem(0) ?: return
        val meta = postEnchantItem.itemMeta as? EnchantmentStorageMeta ?: return

        if (event.enchantsToAdd.keys.containsAll(meta.storedEnchants.keys + meta.enchants.keys)) {
            for ((enchant, level) in event.enchantsToAdd) {
                meta.addStoredEnchant(enchant, level, true)
            }
            postEnchantItem.itemMeta = meta
        }
    }
}
