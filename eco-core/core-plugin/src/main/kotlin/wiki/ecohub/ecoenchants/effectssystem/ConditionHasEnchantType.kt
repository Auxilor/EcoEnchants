package wiki.ecohub.ecoenchants.effectssystem

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.types.service.TypeService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.slot.SlotTypes

class ConditionHasEnchantType(
    private val typeService: TypeService,
    private val enchants: EnchantService
) : Condition<NoCompileData>("has_enchant_type") {
    override val description = "Passes when an item in the slot has enough enchantments of the given type(s)."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Types are the IDs in types.yml, such as normal, curse, spell or special.",
        "The level can be a single integer or a range (e.g. 1-3)."
    )

    override val arguments = arguments {
        require(
            listOf("slot", "slots"),
            "You must specify the slot(s)!",
            description = "The equipment slot(s) to check.",
            type = ArgType.STRING_LIST,
            example = listOf("mainhand")
        )
        require(
            listOf("type", "types"),
            "You must specify the type(s)!",
            description = "The enchantment type(s) to count.",
            type = ArgType.STRING_LIST,
            example = listOf("curse")
        )
        optional(
            "amount",
            description = "The minimum number of matching enchantments on one item. Defaults to 1.",
            type = ArgType.INT,
            default = "1"
        )
        optional(
            "level",
            description = "The level or level range a matching enchantment must have.",
            type = ArgType.STRING,
            example = "1-3"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val livingEntity = dispatcher.get<LivingEntity>() ?: return false
        val types = config.getStrings(pluralPath = "types", singularPath = "type")
            .mapNotNull { typeService.get(it) }
            .toSet()
        val amount = if (config.has("amount")) config.getInt("amount") else 1
        val levels = config.getStringOrNull("level")?.let { parseLevelRange(it) }

        return config.getStrings(pluralPath = "slots", singularPath = "slot")
            .mapNotNull { SlotTypes[it] }
            .flatMap { it.getItems(livingEntity) }
            .any { item ->
                item.enchantments.count { (enchantment, level) ->
                    enchants.wrap(enchantment).type in types && (levels == null || level in levels)
                } >= amount
            }
    }

    private fun parseLevelRange(level: String): IntRange {
        level.toIntOrNull()?.let { return it..it }

        val bounds = level.split("-").mapNotNull { it.trim().toIntOrNull() }

        return if (bounds.size == 2 && bounds[0] <= bounds[1]) bounds[0]..bounds[1] else IntRange.EMPTY
    }
}
