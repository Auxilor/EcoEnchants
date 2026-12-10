package com.willfp.ecoenchants.enchants.integration.external

import com.willfp.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider

/** A plugin with its own enchantment list, which joins [registrations] once it loads. */
abstract class EnchantRegistrationIntegration(
    private val registrations: ExternalRegistrations
) : ExternalProvider {
    abstract fun registerEnchants()

    open fun removeEnchant(enchantment: EcoEnchant) {}

    override fun onLoad(plugin: BaseEcoPlugin) {
        registrations.register(this)
    }
}
