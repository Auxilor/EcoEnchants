package wiki.ecohub.ecoenchants.targets.service

import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypeAny

/** The `all` target: every item any other target matches. */
class AllEnchantmentTarget(displayName: () -> String) : EnchantmentTarget {
    override val id = "all"

    override val displayName by lazy(displayName)

    override val slot: SlotType = SlotTypeAny

    @Volatile
    override var items = emptyList<TestableItem>()
        private set

    fun updateItems(others: Collection<EnchantmentTarget>) {
        items = others.filterNot { it == this }.flatMap { it.items }
    }

    override fun equals(other: Any?): Boolean = other is AllEnchantmentTarget

    override fun hashCode(): Int = id.hashCode()
}
