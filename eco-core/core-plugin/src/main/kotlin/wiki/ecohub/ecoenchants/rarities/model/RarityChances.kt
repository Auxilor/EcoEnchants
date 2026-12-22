package wiki.ecohub.ecoenchants.rarities.model



/** The base chances, as percentages, that an enchantment of a rarity is picked when it is obtained. */
data class RarityChances(
    val table: Double,
    val villager: Double,
    val loot: Double
)
