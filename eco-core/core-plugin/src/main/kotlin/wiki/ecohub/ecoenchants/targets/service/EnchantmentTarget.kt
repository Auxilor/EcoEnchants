package wiki.ecohub.ecoenchants.targets.service

import wiki.ecohub.ecoenchants.api.target.EnchantTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

interface EnchantmentTarget : Registrable, EnchantTarget {
    override val id: String
    override val displayName: String
    val slot: SlotType
    val items: List<TestableItem>

    override fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }

    override fun getID(): String = this.id
}
