package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.FakeConfig
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class ReadObtainingTests {
    @Test
    fun vanillaMissingKeysAreFalse() {
        val obtaining = readObtaining(FakeConfig(), isCustom = false)

        assertFalse(obtaining.enchantable)
        assertFalse(obtaining.tradeable)
        assertFalse(obtaining.hiddenFromGui)
        assertFalse(obtaining.isDiscoverable)
    }

    @Test
    fun customMissingKeysDiscover() {
        val obtaining = readObtaining(FakeConfig(), isCustom = true)

        DiscoveryType.entries.forEach { assertTrue(obtaining.isDiscoverableThrough(it)) }
    }

    @Test
    fun discoverableSwitchForAll() {
        val obtaining = readObtaining(FakeConfig(mapOf("discoverable" to true)), isCustom = false)

        DiscoveryType.entries.forEach { assertTrue(obtaining.isDiscoverableThrough(it)) }
    }

    @Test
    fun sectionPerDiscoveryType() {
        val config = FakeConfig(mapOf("discoverable.chests" to true, "discoverable.fishing" to false))
        val obtaining = readObtaining(config, isCustom = false)

        assertTrue(obtaining.isDiscoverableThrough(DiscoveryType.CHESTS))
        assertFalse(obtaining.isDiscoverableThrough(DiscoveryType.FISHING))
        assertFalse(obtaining.isDiscoverableThrough(DiscoveryType.MOB_DROPS))
    }

    @Test
    fun readsSwitches() {
        val config = FakeConfig(mapOf("tradeable" to true, "enchantable" to false, "hide-from-enchantgui" to true))
        val obtaining = readObtaining(config, isCustom = true)

        assertTrue(obtaining.tradeable)
        assertFalse(obtaining.enchantable)
        assertTrue(obtaining.hiddenFromGui)
    }
}
