package com.willfp.ecoenchants.api.event

import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired for each enchantment an enchanting table might offer, before its chance is rolled. */
class EnchantingTableChanceGenerateEvent(
    who: Player,
    val item: ItemStack,
    val enchantment: Enchantment,
    /** Between 0 and 1: the chance [enchantment] is offered. */
    var chance: Double
) : PlayerEvent(who) {
    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
