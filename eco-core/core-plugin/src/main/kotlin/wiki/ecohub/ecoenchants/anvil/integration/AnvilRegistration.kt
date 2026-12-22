package wiki.ecohub.ecoenchants.anvil.integration

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.modules.recipe.anvil.AnvilHandlers
import wiki.ecohub.modules.recipe.anvil.AnvilSettings

/** Hands eco the anvil handler with the anvil settings in config.yml, again on every reload. */
class AnvilRegistration(
    private val handler: EcoEnchantsAnvilHandler,
    private val settings: EnchantsSettings
) {
    fun register() {
        AnvilHandlers.register(
            handler,
            AnvilSettings(
                costExponent = settings.anvilCostExponent,
                enchantLimit = settings.rawEnchantLimit,
                useReworkPenalty = settings.anvilUsesReworkPenalty,
                maxRepairCost = settings.anvilMaxRepairCost,
                clampRepairCost = settings.anvilClampsRepairCost,
                colorNameAllowed = { it.hasPermission("ecoenchants.anvil.color") }
            )
        )
    }
}
