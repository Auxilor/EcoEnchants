package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.description.DescriptionsManager
import com.willfp.ecoenchants.display.DescriptionToggle
import org.bukkit.OfflinePlayer

class DescriptionsApi(private val descriptions: DescriptionToggle) : DescriptionsManager {
    override fun seesDescriptions(player: OfflinePlayer): Boolean = descriptions.toggle.isEnabled(player)

    override fun setSeesDescriptions(player: OfflinePlayer, enabled: Boolean) {
        descriptions.toggle.set(player, enabled)
    }
}
