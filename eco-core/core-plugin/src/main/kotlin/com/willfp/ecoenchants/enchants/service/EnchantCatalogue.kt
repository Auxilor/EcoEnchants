package com.willfp.ecoenchants.enchants.service

import com.willfp.ecoenchants.rarities.service.RarityService
import com.willfp.ecoenchants.targets.service.TargetService
import com.willfp.ecoenchants.types.service.TypeService

/** The enchantments and the types, rarities and targets they are grouped by. */
class EnchantCatalogue(
    val enchants: EnchantService,
    val types: TypeService,
    val rarities: RarityService,
    val targets: TargetService
)
