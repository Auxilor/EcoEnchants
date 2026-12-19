package wiki.ecohub.ecoenchants.loot.model

import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType

/** How generated loot was discovered: raid rewards first, then mob drops, otherwise chests. */
fun discoveryTypeOf(lootTableKey: String, isFromEntity: Boolean): DiscoveryType = when {
    "hero_of_the_village" in lootTableKey -> DiscoveryType.RAIDS
    isFromEntity -> DiscoveryType.MOB_DROPS
    else -> DiscoveryType.CHESTS
}
