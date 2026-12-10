package com.willfp.ecoenchants.enchants.integration.external

import net.Zrips.CMILib.Enchants.CMIEnchantment

class CMIIntegration(registrations: ExternalRegistrations) : EnchantRegistrationIntegration(registrations) {
    override fun registerEnchants() {
        CMIEnchantment.initialize()
        CMIEnchantment.saveEnchants()
    }
}
