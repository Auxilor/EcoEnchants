package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.enchant.EnchantInfo
import wiki.ecohub.ecoenchants.api.rarity.EnchantRarity
import wiki.ecohub.ecoenchants.api.target.EnchantTarget
import wiki.ecohub.ecoenchants.api.type.EnchantType
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import org.bukkit.enchantments.Enchantment

/** An enchantment as the API hands it out. */
data class EnchantInfoView(val enchant: EcoEnchantLike) : EnchantInfo {
    override val id: String
        get() = (enchant as? EcoEnchant)?.id ?: enchant.enchantment.key.key

    override val enchantment: Enchantment
        get() = enchant.enchantment

    override val maximumLevel: Int
        get() = enchant.maximumLevel

    override val rarity: EnchantRarity
        get() = enchant.enchantmentRarity

    override val type: EnchantType
        get() = enchant.type

    override val targets: Set<EnchantTarget>
        get() = enchant.targets

    override val isObtainableThroughEnchanting: Boolean
        get() = enchant.isObtainableThroughEnchanting

    override val isObtainableThroughTrading: Boolean
        get() = enchant.isObtainableThroughTrading

    override val isObtainableThroughDiscovery: Boolean
        get() = enchant.isObtainableThroughDiscovery
}

/** The enchantment behind an [EnchantInfo], which may have come from outside the API. */
fun EnchantInfo.toEcoEnchant(enchants: EnchantService): EcoEnchantLike =
    (this as? EnchantInfoView)?.enchant ?: enchants.wrap(enchantment)
