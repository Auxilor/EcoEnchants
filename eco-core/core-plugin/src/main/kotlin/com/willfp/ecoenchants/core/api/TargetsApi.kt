package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.target.EnchantTarget
import com.willfp.ecoenchants.api.target.TargetsManager
import com.willfp.ecoenchants.targets.service.TargetService
import org.bukkit.inventory.ItemStack

class TargetsApi(private val targets: TargetService) : TargetsManager {
    override fun getTargets(): Set<EnchantTarget> = targets.all()

    override fun getTarget(id: String): EnchantTarget? = targets.get(id)

    override fun isEnchantable(item: ItemStack): Boolean = targets.isEnchantable(item)
}
