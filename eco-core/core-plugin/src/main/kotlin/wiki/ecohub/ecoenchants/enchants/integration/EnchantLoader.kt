package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.core.error.LoadContext
import wiki.ecohub.ecoenchants.core.error.LoadReport
import wiki.ecohub.ecoenchants.core.registry.ConfigLoader
import wiki.ecohub.ecoenchants.enchants.service.ConfiguredEnchant
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantDelegates
import org.bukkit.Bukkit
import wiki.ecohub.config.Config
import wiki.ecohub.config.SilentViolationContext
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.text.containsIgnoreCase

/** Turns one config in the enchants folder into an enchantment, skipping those that need a missing plugin. */
class EnchantLoader(
    private val definitions: EnchantDefinitionReader,
    private val delegates: EnchantDelegates,
    private val prompts: DependencyPrompts,
    private val report: LoadReport
) : ConfigLoader<EcoEnchant> {
    override fun load(id: String, config: Config, context: LoadContext): EcoEnchant? {
        val definition = definitions.read(id, config)
        val conditions = Conditions.compile(config.getSubsections("conditions"), violations(context, "conditions"))

        val installed = Bukkit.getPluginManager().plugins.map { it.name }
        val missingPlugins = config.getStrings("dependencies").filterNot { installed.containsIgnoreCase(it) }.toSet()

        if (missingPlugins.isNotEmpty()) {
            if (!report.quiet) {
                prompts.record(missingPlugins)
            }

            return context.skip()
        }

        val effects = Effects.compile(config.getSubsections("effects"), violations(context, "effects"))

        return ConfiguredEnchant(id, config, definition, conditions, effects, delegates)
    }

    private fun violations(context: LoadContext, section: String): ViolationContext =
        if (report.quiet) SilentViolationContext else context.violationContext.with(section)
}
