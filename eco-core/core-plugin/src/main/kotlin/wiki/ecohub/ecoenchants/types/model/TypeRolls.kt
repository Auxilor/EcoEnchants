package wiki.ecohub.ecoenchants.types.model



/** How the levels of a type's enchantments are rolled when they are obtained. */
data class TypeRolls(
    /** Between 0 and 0.999: how far rolled levels lean towards the maximum level. */
    val highLevelBias: Double,
    /** The highest level loot can give. */
    val maxLootLevel: Int
)
