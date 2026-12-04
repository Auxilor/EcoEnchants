package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.rarity.EnchantRarity
import com.willfp.ecoenchants.api.rarity.RaritiesManager
import com.willfp.ecoenchants.rarities.service.RarityService

class RaritiesApi(private val rarities: RarityService) : RaritiesManager {
    override fun getRarities(): Set<EnchantRarity> = rarities.all()

    override fun getRarity(id: String): EnchantRarity? = rarities.get(id)
}
