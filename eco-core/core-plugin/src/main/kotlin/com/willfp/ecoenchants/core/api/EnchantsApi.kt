package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.enchant.EnchantInfo
import com.willfp.ecoenchants.api.enchant.EnchantsManager
import com.willfp.ecoenchants.enchants.service.ApplicabilityService
import com.willfp.ecoenchants.enchants.service.EnchantService
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack

class EnchantsApi(
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService
) : EnchantsManager {
    override fun getEnchants(): Set<EnchantInfo> = enchants.all().map { EnchantInfoView(it) }.toSet()

    override fun getEnchant(id: String): EnchantInfo? =
        enchants.get(id)?.let { EnchantInfoView(it) }
            ?: Registry.ENCHANTMENT.get(NamespacedKey.minecraft(id.lowercase()))?.let { getEnchant(it) }

    override fun getEnchantByName(name: String): EnchantInfo? = enchants.getByName(name)?.let { EnchantInfoView(it) }

    override fun getEnchant(enchantment: Enchantment): EnchantInfo = EnchantInfoView(enchants.wrap(enchantment))

    override fun canEnchantItem(enchant: EnchantInfo, item: ItemStack): Boolean =
        applicability.canEnchantItem(enchant.toEcoEnchant(enchants), item)

    override fun getApplicableEnchants(item: ItemStack): List<EnchantInfo> =
        applicability.applicableEnchantments(item).map { EnchantInfoView(it) }
}
