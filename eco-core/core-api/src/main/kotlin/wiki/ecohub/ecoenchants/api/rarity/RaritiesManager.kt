package wiki.ecohub.ecoenchants.api.rarity

/** The rarities loaded from `rarity.yml`. */
interface RaritiesManager {
    /** Every loaded rarity. */
    fun getRarities(): Set<EnchantRarity>

    /** The rarity with this [id]; null when there is none. */
    fun getRarity(id: String): EnchantRarity?
}
