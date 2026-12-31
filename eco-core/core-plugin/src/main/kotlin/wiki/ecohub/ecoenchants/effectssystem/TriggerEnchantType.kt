package wiki.ecohub.ecoenchants.effectssystem

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.enchantment.EnchantItemEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class TriggerEnchantType(
    private val type: EnchantmentType,
    private val plugin: EcoPlugin,
    private val enchants: EnchantService
) : Trigger("enchant_${type.id}") {
    override val description = "Fires when the player applies this enchantment type to an item in an enchanting table."

    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that was enchanted",
        TriggerParameter.VALUE to "The experience level cost of the enchantment",
        TriggerParameter.TEXT to "The ID of the enchantment type that was applied"
    )

    override var isEnabled = true

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handleLevelling(event: EnchantItemEvent) {
        val player = event.enchanter

        plugin.scheduler.onEntity(player).runLater({
            if (
                event.item.fast().getEnchants(true).keys
                    .map { enchants.wrap(it) }
                    .any { it.type == type }
            ) {
                this.dispatch(
                    player.toDispatcher(),
                    TriggerData(
                        player = player,
                        location = player.location,
                        item = event.item,
                        value = event.expLevelCost.toDouble(),
                        text = type.id
                    )
                )
            }
        }, 2)
    }
}
