package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.enchants.model.EnchantName
import wiki.ecohub.ecoenchants.enchants.model.EnchantObtaining
import wiki.ecohub.ecoenchants.enchants.model.EnchantmentRequirement
import wiki.ecohub.ecoenchants.enchants.service.EnchantDefinition
import wiki.ecohub.ecoenchants.enchants.service.EnchantGrouping
import wiki.ecohub.ecoenchants.rarities.service.RarityService
import wiki.ecohub.ecoenchants.targets.service.TargetService
import wiki.ecohub.ecoenchants.types.service.TypeService
import wiki.ecohub.config.Config
import wiki.ecohub.rules.holder.get
import java.util.logging.Logger

/** Reads the parts of an enchantment config every enchantment, custom or vanilla, shares. */
class EnchantDefinitionReader(
    private val types: TypeService,
    private val rarities: RarityService,
    private val targets: TargetService,
    private val logger: Logger
) {
    fun read(id: String, config: Config): EnchantDefinition = EnchantDefinition(
        name = name(config, "display-name"),
        maximumLevel = config.getInt("max-level"),
        conflictIds = config.getStrings("conflicts").toSet(),
        requirements = requirements(id, config),
        grouping = grouping(config),
        obtaining = readObtaining(config, isCustom = true)
    )

    fun name(config: Config, path: String): EnchantName = EnchantName(
        raw = config.getString(path),
        translationKey = if (config.has("name-translation-key")) config.getString("name-translation-key") else null
    )

    fun grouping(config: Config): EnchantGrouping = EnchantGrouping(
        type = types.get(config.getString("type")) ?: types.fallback(),
        rarity = rarities.get(config.getString("rarity")) ?: rarities.fallback(),
        targets = config.getStrings("targets").mapNotNull { targets.get(it) }.toSet()
    )

    private fun requirements(id: String, config: Config): List<EnchantmentRequirement> =
        config.getStrings("required").map { entry ->
            EnchantmentRequirement.parse(entry) ?: EnchantmentRequirement(entry).also {
                logger.warning(
                    "Invalid requirement '$entry' in enchantment $id, expected id[:level] [remove]. " +
                        "The enchantment can't be applied until this is fixed."
                )
            }
        }
}

/**
 * Custom enchantments are discoverable through anything the `discoverable` section leaves out,
 * vanilla ones through nothing it leaves out.
 */
fun readObtaining(config: Config, isCustom: Boolean): EnchantObtaining = EnchantObtaining(
    enchantable = config.getBoolOrNull("enchantable") == true,
    tradeable = config.getBoolOrNull("tradeable") == true,
    hiddenFromGui = config.getBoolOrNull("hide-from-enchantgui") == true,
    discoverable = config.getBoolOrNull("discoverable"),
    discoverableBy = config.getSubsectionOrNull("discoverable")?.let { section ->
        DiscoveryType.entries
            .filter { type -> section.has(type.configKey) }
            .associateWith { type -> section.getBool(type.configKey) }
    }.orEmpty(),
    discoverableByDefault = isCustom
)
