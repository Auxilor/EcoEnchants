package wiki.ecohub.ecoenchants.enchants.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private fun obtaining(
    discoverable: Boolean? = null,
    discoverableBy: Map<DiscoveryType, Boolean> = emptyMap(),
    byDefault: Boolean = false
) = EnchantObtaining(
    enchantable = false,
    tradeable = false,
    hiddenFromGui = false,
    discoverable = discoverable,
    discoverableBy = discoverableBy,
    discoverableByDefault = byDefault
)

internal class EnchantObtainingTests {
    @Test
    fun switchCoversEveryType() {
        val switchedOff = obtaining(discoverable = false, discoverableBy = mapOf(DiscoveryType.CHESTS to true))

        DiscoveryType.entries.forEach { assertFalse(switchedOff.isDiscoverableThrough(it)) }
    }

    @Test
    fun sectionSetsEachType() {
        val chestsOnly = obtaining(discoverableBy = mapOf(DiscoveryType.CHESTS to true))

        assertTrue(chestsOnly.isDiscoverableThrough(DiscoveryType.CHESTS))
        assertFalse(chestsOnly.isDiscoverableThrough(DiscoveryType.FISHING))
        assertTrue(chestsOnly.isDiscoverable)
    }

    @Test
    fun unsetTypesUseTheDefault() {
        val customDefault = obtaining(discoverableBy = mapOf(DiscoveryType.CHESTS to false), byDefault = true)

        assertFalse(customDefault.isDiscoverableThrough(DiscoveryType.CHESTS))
        assertTrue(customDefault.isDiscoverableThrough(DiscoveryType.RAIDS))
    }

    @Test
    fun nothingSetIsNotDiscoverable() {
        assertFalse(obtaining().isDiscoverable)
    }
}
