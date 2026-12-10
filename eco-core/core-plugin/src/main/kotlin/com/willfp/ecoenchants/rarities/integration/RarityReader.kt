package com.willfp.ecoenchants.rarities.integration

import com.willfp.ecoenchants.core.config.getBookItem
import com.willfp.ecoenchants.rarities.model.RarityChances
import com.willfp.ecoenchants.rarities.service.EnchantmentRarity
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
