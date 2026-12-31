package wiki.ecohub.ecoenchants.table.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class ExtraItemOffersTests {
    @Test
    fun vanillaScaleCosts() {
        val offers = extraItemOffers(baseLevel = 30.0, bonus = 15, maxObtainableLevel = 30, midUnbreakingRoll = 3)

        assertEquals(listOf(10, 21, 30), offers.map { it.cost })
        assertEquals(listOf(1, 3, 3), offers.map { it.unbreakingLevel })
    }

    @Test
    fun lowCostsGiveLowUnbreaking() {
        val offers = extraItemOffers(baseLevel = 3.0, bonus = 1, maxObtainableLevel = 30, midUnbreakingRoll = 3)

        assertEquals(listOf(1, 1, 1), offers.map { it.unbreakingLevel })
    }

    @Test
    fun midRollIsAtLeastTwo() {
        val offers = extraItemOffers(baseLevel = 30.0, bonus = 15, maxObtainableLevel = 30, midUnbreakingRoll = 1)

        assertEquals(2, offers[1].unbreakingLevel)
    }

    @Test
    fun costsCappedAtMax() {
        val offers = extraItemOffers(baseLevel = 30.0, bonus = 15, maxObtainableLevel = 20, midUnbreakingRoll = 3)

        assertEquals(20, offers.maxOf { it.cost })
    }
}
