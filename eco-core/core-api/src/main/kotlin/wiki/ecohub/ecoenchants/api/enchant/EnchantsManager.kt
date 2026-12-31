package wiki.ecohub.ecoenchants.api.enchant

import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack

/** The enchantments EcoEnchants knows about. */
interface EnchantsManager {
    /** Every enchantment loaded from `enchants/`. */
    fun getEnchants(): Set<EnchantInfo>

    /** The enchantment with this [id], from `enchants/` or the game; null when there is none. */
    fun getEnchant(id: String): EnchantInfo?

    /** The enchantment from `enchants/` whose display name, without colours, is [name], ignoring case. */
    fun getEnchantByName(name: String): EnchantInfo?

    /** The EcoEnchants view of [enchantment], custom or vanilla. */
    fun getEnchant(enchantment: Enchantment): EnchantInfo

    /**
     * If [enchant] can go on [item] as it is, by targets, conflicts, type limits, the enchantment
     * limit and requirements: the same check anvils and enchanting tables use.
     */
    fun canEnchantItem(enchant: EnchantInfo, item: ItemStack): Boolean

    /** Every enchantment from `enchants/` that can go on [item] as it is. */
    fun getApplicableEnchants(item: ItemStack): List<EnchantInfo>
}
