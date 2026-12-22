package wiki.ecohub.ecoenchants.core.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class LimitsTests {
    @Test
    fun belowOneIsUnlimited() {
        assertEquals(Int.MAX_VALUE, 0.infiniteIfNegative(), "zero")
        assertEquals(Int.MAX_VALUE, (-1).infiniteIfNegative(), "negative")
    }

    @Test
    fun positiveIsKept() {
        assertEquals(3, 3.infiniteIfNegative())
    }
}
