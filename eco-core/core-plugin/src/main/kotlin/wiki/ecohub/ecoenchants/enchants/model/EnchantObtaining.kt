package wiki.ecohub.ecoenchants.enchants.model

import wiki.ecohub.rules.holder.get

/** Where an enchantment can be obtained, and if the enchant GUI hides it. */
data class EnchantObtaining(
    val enchantable: Boolean,
    val tradeable: Boolean,
    val hiddenFromGui: Boolean,
    /** `discoverable` set as one switch for every [DiscoveryType], or null if it is a section or missing. */
    val discoverable: Boolean?,
    /** The keys set in the `discoverable` section. */
    val discoverableBy: Map<DiscoveryType, Boolean>,
    /** If a [DiscoveryType] the config does not mention is discoverable. */
    val discoverableByDefault: Boolean
) {
    fun isDiscoverableThrough(type: DiscoveryType): Boolean =
        discoverable ?: discoverableBy[type] ?: discoverableByDefault

    val isDiscoverable: Boolean
        get() = DiscoveryType.entries.any { isDiscoverableThrough(it) }
}
