package wiki.ecohub.ecoenchants.targets.service

import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/** One target as targets.yml sets it. */
class TargetDefinition(
    val displayName: String,
    val slot: SlotType,
    val items: List<TestableItem>,
    /** Item lookups that matched nothing, so are left out of [items]. */
    val invalidItems: List<String>
)
