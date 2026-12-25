package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.enchants.model.DescriptionPlaceholder
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.enchants.model.EnchantObtaining
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder

/** Where an enchantment can be obtained, and the flags derived from it. */
interface EnchantObtainable {
    /**
     * Where the enchantment can be obtained.
     */
    val obtaining: EnchantObtaining

    /**
     * If the enchantment is hidden from the enchant GUI.
     */
    val isHiddenFromGui: Boolean
        get() = obtaining.hiddenFromGui

    /**
     * If the enchantment is enchantable.
     */
    val isObtainableThroughEnchanting: Boolean
        get() = obtaining.enchantable

    /**
     * If the enchantment is tradeable.
     */
    val isObtainableThroughTrading: Boolean
        get() = obtaining.tradeable

    /**
     * If the enchantment is discoverable via a given [type].
     */
    fun isObtainableThrough(type: DiscoveryType): Boolean = obtaining.isDiscoverableThrough(type)

    /**
     * If the enchantment is discoverable via any method.
     */
    val isObtainableThroughDiscovery: Boolean
        get() = obtaining.isDiscoverable
}

/** An enchantment EcoEnchants shows and hands out: one of its own, or a vanilla one listed in vanillaenchants.yml. */
interface EcoEnchantLike : EnchantObtainable {
    /**
     * The config.
     */
    val config: Config

    /**
     * The max enchantment level.
     */
    val maximumLevel: Int

    /**
     * The bukkit enchantment.
     */
    val enchantment: Enchantment

    /**
     * The raw display name.
     */
    val rawDisplayName: String

    /**
     * The (optional) name translation key
     */
    val nameTranslationKey: String?

    /**
     * The enchantment type.
     */
    val type: EnchantmentType

    /**
     * The enchantment rarity.
     */
    val enchantmentRarity: EnchantmentRarity

    /**
     * The enchantment targets.
     */
    val targets: Set<EnchantmentTarget>

    /**
     * How many levels each level counts as when pricing an anvil merge.
     */
    val anvilCost: Int
        get() = config.getIntOrNull("anvil-cost")?.coerceAtLeast(1) ?: 1

    /**
     * Get the raw description for the enchantment.
     */
    fun getRawDescription(level: Int, player: Player?): List<String> {
        val uncompiledPlaceholders = config.getSubsection("placeholders").getKeys(false).associateWith {
            config.getString("placeholders.$it")
        }.toMutableMap()

        uncompiledPlaceholders["placeholder"] = config.getString("placeholder")

        val placeholders = uncompiledPlaceholders.map { (id, expression) ->
            DescriptionPlaceholder(
                id,
                NumberUtils.evaluateExpression(
                    expression,
                    placeholderContext(
                        player = player,
                        injectable = LevelInjectable(level)
                    )
                )
            )
        }

        val rawDescription: List<String> = when (val descriptionValue = config["description"]) {
            is String -> listOf(descriptionValue)
            is List<*> -> descriptionValue.filterIsInstance<String>()
            else -> emptyList()
        }

        return rawDescription.map { line ->
            placeholders.fold(line) { replaced, placeholder ->
                replaced.replace(oldValue = "%${placeholder.id}%", newValue = NumberUtils.format(placeholder.value))
            }
        }
    }
}

/** Gives description expressions `%level%`. */
private class LevelInjectable(private val level: Int) : PlaceholderInjectable {
    override fun getPlaceholderInjections(): List<InjectablePlaceholder> =
        listOf(StaticPlaceholder("level") { level.toString() })

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

    override fun clearInjectedPlaceholders() = Unit
}
