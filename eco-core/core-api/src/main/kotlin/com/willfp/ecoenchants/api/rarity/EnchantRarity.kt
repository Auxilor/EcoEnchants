package com.willfp.ecoenchants.api.rarity

/** A rarity from `rarity.yml`. */
interface EnchantRarity {
    val id: String

    val displayName: String

    /** `table-chance`: the percentage chance an enchanting table picks an enchantment of this rarity. */
    val tableChance: Double

    /** `villager-chance`: the percentage chance a villager trade picks an enchantment of this rarity. */
    val villagerChance: Double

    /** `loot-chance`: the percentage chance loot picks an enchantment of this rarity. */
    val lootChance: Double

    /** `minimum-level`: the lowest enchanting table level that offers this rarity. */
    val minimumLevel: Int
}
