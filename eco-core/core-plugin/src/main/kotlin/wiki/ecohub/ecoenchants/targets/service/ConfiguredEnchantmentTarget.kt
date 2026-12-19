package wiki.ecohub.ecoenchants.targets.service

import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.slot.SlotType
import java.util.Objects

/**
 * A target from targets.yml.
 *
 * Kept across reloads and updated in place, because enchantments loaded earlier still hold it.
 */
class ConfiguredEnchantmentTarget(
    override val id: String,
    definition: TargetDefinition
) : EnchantmentTarget {
    @Volatile
    private var definition = definition

    override val displayName: String
        get() = definition.displayName

    override val slot: SlotType
        get() = definition.slot

    override val items: List<TestableItem>
        get() = definition.items

    fun reload(definition: TargetDefinition) {
        this.definition = definition
    }

    override fun equals(other: Any?): Boolean = other is EnchantmentTarget && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
