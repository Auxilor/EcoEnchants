package wiki.ecohub.ecoenchants.types.integration

import wiki.ecohub.ecoenchants.core.config.getBookItem
import wiki.ecohub.ecoenchants.core.config.infiniteIfNegative
import wiki.ecohub.ecoenchants.types.model.TypeRolls
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import wiki.ecohub.config.Config

private const val MAX_HIGH_LEVEL_BIAS = 0.999

/** Reads the types in types.yml. */
class TypeReader(private val typesYml: Config) {
    fun read(): List<EnchantmentType> = typesYml.getSubsections("types").map { config ->
        EnchantmentType(
            id = config.getString("id"),
            format = config.getString("format"),
            limit = config.getInt("limit").infiniteIfNegative(),
            rolls = TypeRolls(
                highLevelBias = config.getDouble("high-level-bias").coerceAtMost(MAX_HIGH_LEVEL_BIAS),
                maxLootLevel = config.getInt("max-loot-level").infiniteIfNegative()
            ),
            noGrindstone = config.getBool("no-grindstone"),
            bookItem = config.getBookItem()
        )
    }
}
