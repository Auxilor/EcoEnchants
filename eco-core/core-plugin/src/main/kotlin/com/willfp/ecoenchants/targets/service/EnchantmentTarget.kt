package com.willfp.ecoenchants.targets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

interface EnchantmentTarget : Registrable {
    val id: String
    val displayName: String
    val slot: SlotType
    val items: List<TestableItem>

    fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }

    override fun getID(): String = this.id
}
