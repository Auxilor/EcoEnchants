package wiki.ecohub.ecoenchants.villagers.integration

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.targets.service.TargetService
import wiki.ecohub.ecoenchants.villagers.service.TradeEnchanter
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.VillagerAcquireTradeEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.NumberUtils

private const val PERCENT = 100.0

/** Adds custom enchantments to enchantable villager trades. */
class VillagerListener(
    private val plugin: EcoPlugin,
    private val settings: EnchantsSettings,
    private val enchanter: TradeEnchanter,
    private val targets: TargetService
) : Listener {
    @EventHandler
    fun onTrade(event: VillagerAcquireTradeEvent) {
        if (!settings.villagersEnabled || plugin.isDisabledIn(event.entity.world)) {
            return
        }

        val result = event.recipe.result.clone()

        val enchantsTrade = targets.isEnchantable(result) &&
            NumberUtils.randFloat(min = 0.0, max = PERCENT) >= settings.villagerPassThroughChance

        if (enchantsTrade) {
            event.recipe = enchanter.enchantedRecipe(event.recipe, result)
        }
    }
}
