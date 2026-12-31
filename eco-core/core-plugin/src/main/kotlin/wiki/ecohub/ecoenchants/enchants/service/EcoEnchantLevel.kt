package wiki.ecohub.ecoenchants.enchants.service

import org.bukkit.NamespacedKey
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder
import java.util.Objects

/** One level of an enchantment, as the effects system holds it. */
class EcoEnchantLevel(
    val enchant: EcoEnchant,
    val level: Int,
    override val effects: EffectList,
    override val conditions: ConditionList,
    override val id: NamespacedKey
) : Holder {
    override fun equals(other: Any?): Boolean = other is EcoEnchantLevel && this.id == other.id

    override fun toString(): String = id.toString()

    override fun hashCode(): Int = Objects.hash(this.id)
}
