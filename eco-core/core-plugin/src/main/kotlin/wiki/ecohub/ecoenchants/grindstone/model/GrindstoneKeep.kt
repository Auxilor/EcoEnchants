package wiki.ecohub.ecoenchants.grindstone.model



/**
 * The enchantments a grindstone keeps: those [keeps] accepts from either input, at the higher level.
 */
fun <E> enchantsKeptByGrindstone(top: Map<E, Int>, bottom: Map<E, Int>, keeps: (E) -> Boolean): Map<E, Int> {
    val toKeep = top.filterKeys(keeps).toMutableMap()

    for ((enchant, level) in bottom.filterKeys(keeps)) {
        toKeep[enchant] = maxOf(a = level, b = toKeep[enchant] ?: 0)
    }

    return toKeep
}
