package wiki.ecohub.ecoenchants.effectssystem

import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLevel
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.rules.trigger.TriggerData

object EffectRemoveThisEnchant : Effect<NoCompileData>("remove_this_enchant") {
    override val description = "Removes the enchantment running this effect from its item."

    override val categories = setOf("inventory")

    override val isPermanent = false

    override val additionalInfo = listOf(
        "Only works in an EcoEnchants enchantment.",
        "Use it with a trigger such as death to make an enchantment single use, for example with keep_inventory."
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val enchantLevel = data.holder.holder as? EcoEnchantLevel
        val item = data.holder.getProvider<ItemStack>()
        val meta = item?.itemMeta

        if (enchantLevel != null && item != null && meta != null) {
            if (meta is EnchantmentStorageMeta) {
                meta.removeStoredEnchant(enchantLevel.enchant.enchantment)
            } else {
                meta.removeEnchant(enchantLevel.enchant.enchantment)
            }

            item.itemMeta = meta
        }

        return enchantLevel != null && item != null && meta != null
    }
}
