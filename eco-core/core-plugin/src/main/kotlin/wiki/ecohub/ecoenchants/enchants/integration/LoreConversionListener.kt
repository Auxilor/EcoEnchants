package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.inventory.BlockInventoryHolder
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils

/** Turns enchantments written into lore by other plugins or old versions into real enchantments. */
class LoreConversionListener(
    private val settings: EnchantsSettings,
    private val enchants: EnchantService
) : Listener {
    @EventHandler
    fun loreConverter(event: PlayerItemHeldEvent) {
        if (settings.loreConversionEnabled) {
            convertLore(event.player.inventory.getItem(event.newSlot))
        }
    }

    @EventHandler
    fun aggressiveLoreConverter(event: InventoryOpenEvent) {
        val inventory = event.inventory

        if (settings.loreConversionEnabled &&
            settings.aggressiveLoreConversion &&
            inventory.holder is BlockInventoryHolder
        ) {
            for (itemStack in inventory.contents) {
                convertLore(itemStack)
            }
        }
    }

    private fun convertLore(itemStack: ItemStack?) {
        val meta = itemStack?.itemMeta ?: return
        val lore = itemStack.fast().getLore().toMutableList()

        val matches = lore.mapNotNull { line -> parseLine(line)?.let { line to it } }

        if (matches.isEmpty()) {
            return
        }

        lore.removeAll(matches.map { it.first })

        for ((_, match) in matches) {
            val (enchant, level) = match
            if (meta is EnchantmentStorageMeta) {
                meta.addStoredEnchant(enchant.enchantment, level, true)
            } else {
                meta.addEnchant(enchant.enchantment, level, true)
            }
        }

        itemStack.itemMeta = meta
        itemStack.fast().setLore(lore)
    }

    @Suppress("DEPRECATION")
    private fun parseLine(line: String): Pair<EcoEnchant, Int>? {
        val split = ChatColor.stripColor(line)?.split(" ").orEmpty()

        return when {
            split.isEmpty() -> null
            split.size == 1 -> enchants.getByName(split[0])?.let { it to 1 }
            else -> enchants.getByName(line)?.let { it to 1 } ?: parseNameAndLevel(split)
        }
    }

    private fun parseNameAndLevel(split: List<String>): Pair<EcoEnchant, Int>? {
        val levelString = split.last()
        val level = runCatching { NumberUtils.fromNumeral(levelString.trim { it <= ' ' }) }
            .onFailure { if (it !is IllegalArgumentException) throw it }
            .getOrNull()

        val name = split.toMutableList().apply { remove(levelString) }.joinToString(" ")

        return level?.let { enchants.getByName(name)?.to(it) }
    }
}
