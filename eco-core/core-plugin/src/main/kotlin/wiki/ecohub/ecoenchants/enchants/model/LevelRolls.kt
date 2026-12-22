package wiki.ecohub.ecoenchants.enchants.model

import kotlin.math.ceil

/** The level a roll between 0 and 1 gives an enchantment with [maxLevel] levels, at least 1. */
fun levelFromRoll(roll: Double, maxLevel: Int): Int =
    ceil(roll * maxLevel).coerceIn(1.0..maxLevel.toDouble()).toInt()

/** The chance multiplier after an enchantment is rolled: divided by [reduction] if it is positive. */
fun reduceChance(multiplier: Double, reduction: Double): Double =
    multiplier / (reduction.takeIf { it > 0 } ?: 1.0)
