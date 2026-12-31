package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.enchants.model.EnchantObtaining
import wiki.ecohub.ecoenchants.enchants.model.EnchantmentRequirement
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.targets.service.EnchantmentTarget
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.containsIgnoreCase
import wiki.ecohub.ui.text.toComponent
import java.util.concurrent.ConcurrentHashMap

/** An enchantment from the enchants folder. */
class ConfiguredEnchant(
    override val id: String,
    override val config: Config,
    private val definition: EnchantDefinition,
    override val conditions: ConditionList,
    private val effects: EffectList,
    private val delegates: EnchantDelegates
) : EcoEnchant {
    override lateinit var enchantment: Enchantment
        internal set

    private val levels = ConcurrentHashMap<Int, EcoEnchantLevel>()

    override val enchantmentKey: NamespacedKey = NamespacedKey.minecraft(id)

    override val rawDisplayName: String
        get() = definition.name.raw

    override val nameTranslationKey: String?
        get() = definition.name.translationKey

    override val maximumLevel: Int
        get() = definition.maximumLevel

    override val type: EnchantmentType
        get() = definition.grouping.type

    override val enchantmentRarity: EnchantmentRarity
        get() = definition.grouping.rarity

    override val targets: Set<EnchantmentTarget>
        get() = definition.grouping.targets

    override val obtaining: EnchantObtaining
        get() = definition.obtaining

    override val requirements: List<EnchantmentRequirement>
        get() = definition.requirements

    override val conflictsWithEverything: Boolean
        get() = definition.conflictIds.containsIgnoreCase("all") ||
            definition.conflictIds.containsIgnoreCase("everything")

    override val conflicts by lazy {
        definition.conflictIds
            .mapNotNull { id ->
                @Suppress("DEPRECATION")
                Enchantment.getByKey(NamespacedKey.minecraft(id))
            }
            .toSet()
    }

    override val required by lazy {
        requirements
            .mapNotNull { it.enchantment }
            .toSet()
    }

    override val registryDescription: Component
        get() = nameTranslationKey?.let { Component.translatable(it) } ?: delegates.nameComponent(this, 0)

    override val translationKey: String
        get() = nameTranslationKey ?: "ecoenchants:enchantment.$id"

    override fun displayName(level: Int): Component =
        nameTranslationKey?.let { Component.translatable(it, delegates.name(this, level)) }
            ?: delegates.name(this, level).toComponent()

    override fun canEnchantItem(item: ItemStack): Boolean = delegates.canEnchantItem(this, item)

    override fun getLevel(level: Int): EcoEnchantLevel = levels.computeIfAbsent(level) {
        EcoEnchantLevel(this, it, effects, conditions, delegates.levelKey(id, it))
    }

    override fun conflictsWithDirectly(other: Enchantment): Boolean =
        other.key.key in definition.conflictIds || this.conflictsWithEverything

    override fun equals(other: Any?): Boolean = other is EcoEnchant && this.enchantmentKey == other.enchantmentKey

    override fun hashCode(): Int = this.enchantmentKey.hashCode()
}
