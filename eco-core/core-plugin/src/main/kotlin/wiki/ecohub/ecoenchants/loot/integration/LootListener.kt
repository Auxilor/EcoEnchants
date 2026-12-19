package wiki.ecohub.ecoenchants.loot.integration

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.loot.model.discoveryTypeOf
import wiki.ecohub.ecoenchants.loot.service.LootEnchanter
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.event.world.LootGenerateEvent
import wiki.ecohub.core.plugin.EcoPlugin

/** Adds custom enchantments to enchantable loot, from chests, mobs, raids and fishing. */
class LootListener(
    private val plugin: EcoPlugin,
    private val settings: EnchantsSettings,
    private val enchanter: LootEnchanter
) : Listener {
    @EventHandler
    fun onGenerate(event: LootGenerateEvent) {
        if (!settings.lootEnabled || plugin.isDisabledIn(event.world)) {
            return
        }

        val discoveryType = discoveryTypeOf(event.lootTable.key.key, event.inventoryHolder is Entity)

        for (itemStack in event.loot) {
            enchanter.enchant(itemStack, discoveryType)
        }
    }

    @EventHandler
    fun onFish(event: PlayerFishEvent) {
        val isEnabled = settings.lootEnabled && !plugin.isDisabledIn(event.player.world)
        val caught = event.caught.takeIf { isEnabled && event.state == PlayerFishEvent.State.CAUGHT_FISH }

        if (caught is Item) {
            enchanter.enchant(caught.itemStack, DiscoveryType.FISHING)
        }
    }
}
