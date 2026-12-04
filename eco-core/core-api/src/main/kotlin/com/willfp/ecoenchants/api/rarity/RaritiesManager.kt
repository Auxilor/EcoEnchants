package com.willfp.ecoenchants.api.rarity

interface RaritiesManager {
    fun getRarities(): Set<EnchantRarity>

    fun getRarity(id: String): EnchantRarity?
}
