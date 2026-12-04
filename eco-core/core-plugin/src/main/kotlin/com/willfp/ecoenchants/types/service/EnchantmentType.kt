package com.willfp.ecoenchants.types.service

import com.willfp.ecoenchants.types.model.TypeRolls
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import java.util.Objects

class EnchantmentType(
    val id: String,
    val format: String,
    /** The most enchantments of this type one item can hold. */
    val limit: Int,
    val rolls: TypeRolls,
    val noGrindstone: Boolean,
    val bookItem: ItemStack?
) : Registrable {
    override fun getID(): String = id

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is EnchantmentType && other.id == this.id
    }

    override fun hashCode(): Int = Objects.hash(id)

    override fun toString(): String = "EnchantmentType{$id}"
}
