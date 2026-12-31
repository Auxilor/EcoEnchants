package wiki.ecohub.ecoenchants.table.model

import kotlin.math.ceil

private const val VANILLA_MAX_COST = 30.0

private const val MID_UNBREAKING_MIN_COST = 15

private const val TOP_UNBREAKING_TWO_COST = 10

private const val TOP_UNBREAKING_THREE_COST = 20

/** One enchanting table button for an item targets.yml makes enchantable: unbreaking at a level, for a cost. */
data class ExtraItemOffer(
    val unbreakingLevel: Int,
    val cost: Int
)

/**
 * The three buttons for an extra enchantable item, as vanilla works them out, scaled to
 * [maxObtainableLevel].
 *
 * @param baseLevel The vanilla base level rolled from the bookshelf [bonus].
 * @param bonus The bookshelf bonus, between 1 and 15.
 * @param maxObtainableLevel The highest level an enchanting table offers.
 * @param midUnbreakingRoll A roll between 1 and 3 for the middle button's unbreaking level.
 */
fun extraItemOffers(
    baseLevel: Double,
    bonus: Int,
    maxObtainableLevel: Int,
    midUnbreakingRoll: Int
): List<ExtraItemOffer> {
    val levelScale = ceil(maxObtainableLevel / VANILLA_MAX_COST).toInt()

    val bottomCost = (ceil((baseLevel / 3).coerceAtLeast(1.0)).toInt() * levelScale).coerceAtMost(maxObtainableLevel)
    val midCost = (((baseLevel * 2 / 3).toInt() + 1) * levelScale).coerceAtMost(maxObtainableLevel)
    val topCost = (baseLevel.coerceAtLeast(bonus * 2.0).toInt() * levelScale).coerceAtMost(maxObtainableLevel)

    val midUnbreaking = if (midCost < MID_UNBREAKING_MIN_COST) 1 else maxOf(a = 2, b = midUnbreakingRoll)

    val topUnbreaking = when {
        topCost < TOP_UNBREAKING_TWO_COST -> 1
        topCost < TOP_UNBREAKING_THREE_COST -> 2
        else -> 3
    }

    return listOf(
        ExtraItemOffer(unbreakingLevel = 1, cost = bottomCost),
        ExtraItemOffer(unbreakingLevel = midUnbreaking, cost = midCost),
        ExtraItemOffer(unbreakingLevel = topUnbreaking, cost = topCost)
    )
}
