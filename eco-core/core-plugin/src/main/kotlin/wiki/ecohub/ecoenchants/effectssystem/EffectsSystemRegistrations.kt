package wiki.ecohub.ecoenchants.effectssystem

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.types.service.TypeService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.Triggers

/** Every effect, condition and trigger EcoEnchants adds to the effects system. */
class EffectsSystemRegistrations(
    private val plugin: EcoPlugin,
    private val types: TypeService,
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService
) {
    fun register() {
        Effects.register(EffectApplyRandomEnchant(enchants, applicability))
        Effects.register(EffectRemoveThisEnchant)
        Conditions.register(ConditionHasEnchantType(types, enchants))
    }

    /** One `enchant_<type>` trigger per type, registered again whenever types.yml reloads. */
    fun registerTypeTriggers() {
        for (type in types.all()) {
            Triggers.register(TriggerEnchantType(type, plugin, enchants))
        }
    }
}
