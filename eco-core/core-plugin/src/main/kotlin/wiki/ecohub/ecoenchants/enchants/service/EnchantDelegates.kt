package wiki.ecohub.ecoenchants.enchants.service

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

/** What an enchantment hands its server-facing answers to, so it keeps no rules of its own. */
interface EnchantDelegates {
    /** The formatted name of [enchant] at [level]. */
    fun name(enchant: EcoEnchantLike, level: Int): String

    /** The formatted name of [enchant] at [level], with its colour on the root for the vanilla numeral. */
    fun nameComponent(enchant: EcoEnchantLike, level: Int): Component

    /** If [enchant] can be applied to [item]. */
    fun canEnchantItem(enchant: EcoEnchantLike, item: ItemStack): Boolean

    /** The holder key of one level of an enchantment. */
    fun levelKey(id: String, level: Int): NamespacedKey
}
