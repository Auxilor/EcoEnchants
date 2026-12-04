package com.willfp.ecoenchants.enchants.service

import com.willfp.ecoenchants.enchants.model.EnchantName
import com.willfp.ecoenchants.enchants.model.EnchantObtaining
import com.willfp.ecoenchants.enchants.model.EnchantmentRequirement

/** Everything an enchantment config sets, read once when the config loads. */
class EnchantDefinition(
    val name: EnchantName,
    val maximumLevel: Int,
    /** The `conflicts` entries, which can include `all` or `everything`. */
    val conflictIds: Set<String>,
    val requirements: List<EnchantmentRequirement>,
    val grouping: EnchantGrouping,
    val obtaining: EnchantObtaining
)
