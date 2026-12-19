package wiki.ecohub.ecoenchants.dragdrop.model

import org.junit.jupiter.api.Assertions.assertEquals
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
    fun differentLevelsTakeHigher() {
        assertEquals(4, mergeDragAndDropLevel(existing = 4, incoming = 2, maxLevel = 5), "existing higher")
        assertEquals(4, mergeDragAndDropLevel(existing = 2, incoming = 4, maxLevel = 5), "incoming higher")
    }
}
