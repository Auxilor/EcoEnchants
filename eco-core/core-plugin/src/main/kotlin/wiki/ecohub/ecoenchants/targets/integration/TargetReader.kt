package wiki.ecohub.ecoenchants.targets.integration

import wiki.ecohub.ecoenchants.targets.service.TargetDefinition
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotTypes
import java.util.logging.Logger

/** Item tags in the default targets.yml that older Minecraft versions do not have, with the version that added them. */
private val newerTags = mapOf("#items_spears" to Prerequisite.hasVersion(major = 1, minor = 21, patch = 11))

/** Reads the targets in targets.yml. */
class TargetReader(
    private val targetsYml: Config,
    private val logger: Logger
) {
    /** @param warn If invalid items are logged, which is skipped during eco's preliminary reload. */
    fun read(warn: Boolean): Map<String, TargetDefinition> {
        val definitions = mutableMapOf<String, TargetDefinition>()

        for (config in targetsYml.getSubsections("targets")) {
            val id = config.getString("id")
            val definition = definition(config)

            if (warn) {
                for (invalid in definition.invalidItems) {
                    logger.warning("Invalid item \"$invalid\" in target \"$id\" in targets.yml, it will be ignored")
                }
            }

            definitions[id] = definition
        }

        return definitions
    }

    /** The `extra-enchantable-items` enchanting tables accept on top of the targets. */
    fun readExtraEnchantableItems(): List<TestableItem> =
        targetsYml.getStrings("extra-enchantable-items").map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }

    private fun definition(config: Config): TargetDefinition {
        val lookups = config.getStrings("items").associateWith { Items.lookup(it) }

        return TargetDefinition(
            config.getFormattedString("display-name"),
            SlotTypes[config.getString("slot")] ?: throw IllegalArgumentException(
                "Invalid slot type: ${config.getString("slot")}, options are ${
                    SlotTypes.values().map { it.id }
                }"
            ),
            lookups.values.filterNot { it is EmptyTestableItem },
            lookups.filterValues { it is EmptyTestableItem }.keys.filter { newerTags[it]?.isMet != false }
        )
    }
}
