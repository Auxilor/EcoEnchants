package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.enchants.model.EnchantmentRequirement
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.game.item.enchant.CustomEnchantment
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.slot.SlotType

/** Which enchantments an enchantment conflicts with. */
interface EnchantConflicts {
    /**
     * If this enchantment conflicts with all other enchantments.
     */
    val conflictsWithEverything: Boolean

    /**
     * The conflicts.
     */
    val conflicts: Set<Enchantment>

    /**
     * Get if this enchantment conflicts with [other], only checking one way.
     */
    fun conflictsWithDirectly(other: Enchantment): Boolean
}

/** The enchantments an enchantment needs on the item before it can be applied. */
interface EnchantRequirements {
    /**
     * The required enchantments.
     */
    val required: Set<Enchantment>

    /**
     * The requirements, with minimum levels and whether they are removed on apply.
     */
    val requirements: List<EnchantmentRequirement>

    /**
     * Get if all required enchantments are in [other] at the required levels.
     */
    fun hasRequiredEnchantments(other: Map<Enchantment, Int>): Boolean =
        requirements.all { it.isMetBy(other) }

    /**
     * Get if [other] is removed from the item when this enchantment is applied.
     */
    fun removesOnApply(other: Enchantment): Boolean =
        requirements.any { it.remove && it.matches(other) }
}

/** One of EcoEnchants' own enchantments, registered with the server. */
interface EcoEnchant : KRegistrable, EcoEnchantLike, CustomEnchantment, EnchantConflicts, EnchantRequirements {
    /**
     * The key.
     */
    override val enchantmentKey: NamespacedKey

    /**
     * The max enchantment level.
     */
    override val maximumLevel: Int

    /**
     * The enchantment slots.
     */
    val slots: Set<SlotType>
        get() = targets.map { it.slot }.toSet()

    /**
     * The conditions to use the enchantment.
     */
    val conditions: ConditionList

    override val isObtainableThroughEnchanting: Boolean
        get() = obtaining.enchantable

    override val isObtainableThroughTrading: Boolean
        get() = obtaining.tradeable

    override val isObtainableThroughDiscovery: Boolean
        get() = DiscoveryType.entries.any { isObtainableThrough(it) }

    /**
     * Get a certain [level].
     */
    fun getLevel(level: Int): EcoEnchantLevel

    /**
     * Get if this enchantment conflicts with [other].
     */
    override fun conflictsWith(other: Enchantment): Boolean {
        if (this.conflictsWithDirectly(other)) {
            return true
        }

        return other.ecoEnchant?.conflictsWithDirectly(this.enchantment) == true
    }
}
