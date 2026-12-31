package wiki.ecohub.ecoenchants.enchants.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class LevelRollsTests {
    @Test
    fun rollRoundsUp() {
        assertEquals(3, levelFromRoll(0.5, 5))
    }

    @Test
    fun rollIsAtLeastOne() {
        assertEquals(1, levelFromRoll(0.0, 5))
    }

    @Test
    fun rollIsAtMostMax() {
        assertEquals(5, levelFromRoll(1.0, 5))
    }

    @Test
    fun chanceDividedByReduction() {
        assertEquals(0.5, reduceChance(multiplier = 1.0, reduction = 2.0))
    }

    @Test
    fun badReductionKeepsChance() {
        assertEquals(1.0, reduceChance(multiplier = 1.0, reduction = 0.0), "zero")
        assertEquals(1.0, reduceChance(multiplier = 1.0, reduction = -2.0), "negative")
    }
}
