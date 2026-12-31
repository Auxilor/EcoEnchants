package wiki.ecohub.ecoenchants.api.type

/** A type from `types.yml`. */
interface EnchantType {
    /** The type's id: its key in `types.yml`. */
    val id: String

    /** The colour codes put before the names of this type's enchantments. */
    val format: String

    /** The most enchantments of this type one item can hold. */
    val limit: Int

    /** `high-level-bias`: between 0 and 1, how far rolled levels lean towards level 1. */
    val highLevelBias: Double

    /** `max-loot-level`: the highest level loot gives this type's enchantments. */
    val maxLootLevel: Int

    /** `no-grindstone`: if grindstones keep this type's enchantments. */
    val noGrindstone: Boolean
}
