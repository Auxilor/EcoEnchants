package wiki.ecohub.ecoenchants.rarities.service

import wiki.ecohub.ecoenchants.api.rarity.EnchantRarity
import wiki.ecohub.ecoenchants.rarities.model.RarityChances
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import java.util.Objects

class EnchantmentRarity(
    override val id: String,
    override val displayName: String,
    val chances: RarityChances,
    override val minimumLevel: Int,
    val bookItem: ItemStack?
) : Registrable, EnchantRarity {
    override val tableChance: Double
        get() = chances.table

    override val villagerChance: Double
        get() = chances.villager

    override val lootChance: Double
        get() = chances.loot

    override fun getID(): String = id

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is EnchantmentRarity && other.id == this.id
    }

    override fun hashCode(): Int = Objects.hash(id)

    override fun toString(): String = "EnchantmentRarity{$id}"
}
