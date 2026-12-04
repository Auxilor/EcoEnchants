package com.willfp.ecoenchants.enchants.integration.external

import com.willfp.ecoenchants.enchants.service.EcoEnchant
import java.util.concurrent.CopyOnWriteArraySet

/** Plugins with their own enchantment lists, told whenever an enchantment is added or removed. */
class ExternalRegistrations {
    private val registered = CopyOnWriteArraySet<EnchantRegistrationIntegration>()

    fun register(integration: EnchantRegistrationIntegration) {
        registered.add(integration)
    }

    fun registerEnchantments() {
        for (integration in registered) {
            runCatching { integration.registerEnchants() }
        }
    }

    fun removeEnchant(enchantment: EcoEnchant) {
        for (integration in registered) {
            runCatching { integration.removeEnchant(enchantment) }
        }
    }
}
