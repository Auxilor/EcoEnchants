package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.target.EnchantTarget
import wiki.ecohub.ecoenchants.api.target.TargetsManager
import wiki.ecohub.ecoenchants.targets.service.TargetService
import org.bukkit.inventory.ItemStack

class TargetsApi(private val targets: TargetService) : TargetsManager {
    override fun getTargets(): Set<EnchantTarget> = targets.all()

    override fun getTarget(id: String): EnchantTarget? = targets.get(id)

    override fun isEnchantable(item: ItemStack): Boolean = targets.isEnchantable(item)
}
