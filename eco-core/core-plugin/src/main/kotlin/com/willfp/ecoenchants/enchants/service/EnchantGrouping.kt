package com.willfp.ecoenchants.enchants.service

import com.willfp.ecoenchants.rarities.service.EnchantmentRarity
import com.willfp.ecoenchants.targets.service.EnchantmentTarget
import com.willfp.ecoenchants.types.service.EnchantmentType

/** Where an enchantment sits in the type, rarity and target catalogues. */
class EnchantGrouping(
    val type: EnchantmentType,
    val rarity: EnchantmentRarity,
    val targets: Set<EnchantmentTarget>
)
