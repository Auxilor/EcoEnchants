package wiki.ecohub.ecoenchants.rarities.integration

import wiki.ecohub.ecoenchants.core.config.getBookItem
import wiki.ecohub.ecoenchants.rarities.model.RarityChances
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.config.Config

/** Reads the rarities in rarity.yml. */
class RarityReader(private val rarityYml: Config) {
    fun read(): List<EnchantmentRarity> = rarityYml.getSubsections("rarities").map { config ->
        @Suppress("DEPRECATION")
        EnchantmentRarity(
            id = config.getString("id"),
            displayName = config.getFormattedString("display-name"),
            chances = RarityChances(
                table = config.getDouble("table-chance"),
                villager = config.getDouble("villager-chance"),
                loot = config.getDouble("loot-chance")
            ),
            minimumLevel = config.getInt("minimum-level"),
            bookItem = config.getBookItem()
        )
    }
}
