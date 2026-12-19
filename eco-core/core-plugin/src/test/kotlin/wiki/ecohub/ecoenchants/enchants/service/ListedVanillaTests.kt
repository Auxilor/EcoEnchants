package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.FakeConfig
import org.bukkit.NamespacedKey
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class ListedVanillaTests {
    private val sections = FakeConfig(mapOf("sharpness" to "section"))

    @Test
    fun listedVanillaKey() {
        assertTrue(isListedVanilla(NamespacedKey.minecraft("sharpness"), sections))
    }

    @Test
    fun datapackKeyNotListed() {
        assertFalse(isListedVanilla(NamespacedKey("mypack", "sharpness"), sections))
    }

    @Test
    fun missingSectionNotListed() {
        assertFalse(isListedVanilla(NamespacedKey.minecraft("lunge"), sections))
    }
}
