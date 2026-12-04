package com.willfp.ecoenchants.rarities.service

import com.willfp.ecoenchants.rarities.model.RarityChances
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import java.util.Objects

class EnchantmentRarity(
    val id: String,
    val displayName: String,
    val chances: RarityChances,
    val minimumLevel: Int,
    val bookItem: ItemStack?
) : Registrable {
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
