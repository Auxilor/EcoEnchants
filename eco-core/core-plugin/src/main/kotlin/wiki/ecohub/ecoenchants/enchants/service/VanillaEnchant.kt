package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.enchants.model.EnchantName
import wiki.ecohub.ecoenchants.enchants.model.EnchantObtaining
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.config.Config
import wiki.ecohub.rules.holder.get
import java.util.Objects

/** A vanilla enchantment, with the type, rarity and name vanillaenchants.yml gives it. */
class VanillaEnchant(
    override val enchantment: Enchantment,
    override val config: Config,
    private val name: EnchantName,
    private val grouping: EnchantGrouping,
    override val obtaining: EnchantObtaining
) : EcoEnchantLike {
    override val maximumLevel: Int
        get() = enchantment.maxLevel

    override val rawDisplayName: String
        get() = name.raw

    override val nameTranslationKey: String?
        get() = name.translationKey

    override val type: EnchantmentType
        get() = grouping.type

    override val enchantmentRarity: EnchantmentRarity
        get() = grouping.rarity

    override val targets: Set<EnchantmentTarget>
        get() = grouping.targets

    override fun equals(other: Any?): Boolean = other is VanillaEnchant && this.enchantment == other.enchantment

    override fun hashCode(): Int = Objects.hash(this.enchantment)
}
