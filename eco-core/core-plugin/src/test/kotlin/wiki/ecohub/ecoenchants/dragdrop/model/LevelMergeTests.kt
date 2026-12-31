package wiki.ecohub.ecoenchants.dragdrop.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class LevelMergeTests {
    @Test
    fun equalLevelsBumpByOne() {
        assertEquals(3, mergeDragAndDropLevel(existing = 2, incoming = 2, maxLevel = 5), "equal -> +1")
    }

    @Test
    fun equalLevelsAtMaxStay() {
        assertEquals(5, mergeDragAndDropLevel(existing = 5, incoming = 5, maxLevel = 5), "equal at max stays")
    }

    @Test
    fun equalLevelsAboveMaxStay() {
        assertEquals(7, mergeDragAndDropLevel(existing = 7, incoming = 7, maxLevel = 5))
    }

    @Test
    fun newOrHigherLevelsAreUpgrades() {
        assertTrue(isDragAndDropUpgrade(existing = null, incoming = 1, maxLevel = 5), "new")
        assertTrue(isDragAndDropUpgrade(existing = 4, incoming = 4, maxLevel = 5), "equal below max")
        assertTrue(isDragAndDropUpgrade(existing = 5, incoming = 6, maxLevel = 5), "higher book")
        assertFalse(isDragAndDropUpgrade(existing = 5, incoming = 5, maxLevel = 5), "equal at max")
        assertFalse(isDragAndDropUpgrade(existing = 7, incoming = 7, maxLevel = 5), "equal above max")
        assertFalse(isDragAndDropUpgrade(existing = 5, incoming = 4, maxLevel = 5), "lower book")
    }

    @Test
    fun differentLevelsTakeHigher() {
        assertEquals(4, mergeDragAndDropLevel(existing = 4, incoming = 2, maxLevel = 5), "existing higher")
        assertEquals(4, mergeDragAndDropLevel(existing = 2, incoming = 4, maxLevel = 5), "incoming higher")
    }
}
