package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.rarity.EnchantRarity
import wiki.ecohub.ecoenchants.api.rarity.RaritiesManager
import wiki.ecohub.ecoenchants.rarities.service.RarityService

class RaritiesApi(private val rarities: RarityService) : RaritiesManager {
    override fun getRarities(): Set<EnchantRarity> = rarities.all()

    override fun getRarity(id: String): EnchantRarity? = rarities.get(id)
}
