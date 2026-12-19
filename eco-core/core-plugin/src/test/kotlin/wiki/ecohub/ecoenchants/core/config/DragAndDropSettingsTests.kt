package wiki.ecohub.ecoenchants.core.config

import wiki.ecohub.ecoenchants.fakeEnchant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class DragAndDropSettingsTests {
    private val settings = DragAndDropSettings()

    @Test
    fun multiplierDefaultsToOne() {
        assertEquals(1.0, settings.priceMultiplier(fakeEnchant(), 5))
    }

    @Test
    fun disabledWhenKeyMissing() {
        assertFalse(settings.isEnabled(fakeEnchant()))
    }

    @Test
    fun enabledWhenKeyTrue() {
        assertTrue(settings.isEnabled(fakeEnchant(mapOf("drag-and-drop.enabled" to true))))
    }
}
