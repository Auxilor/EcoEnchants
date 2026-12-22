package wiki.ecohub.ecoenchants.types.service

import wiki.ecohub.ecoenchants.api.type.EnchantType
import wiki.ecohub.ecoenchants.types.model.TypeRolls
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import java.util.Objects

class EnchantmentType(
    override val id: String,
    override val format: String,
    override val limit: Int,
    val rolls: TypeRolls,
    override val noGrindstone: Boolean,
    val bookItem: ItemStack?
) : Registrable, EnchantType {
    override val highLevelBias: Double
        get() = rolls.highLevelBias

    override val maxLootLevel: Int
        get() = rolls.maxLootLevel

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
