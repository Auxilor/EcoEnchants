package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType

/** Where an enchantment sits in the type, rarity and target catalogues. */
class EnchantGrouping(
    val type: EnchantmentType,
    val rarity: EnchantmentRarity,
    val targets: Set<EnchantmentTarget>
)
