package com.willfp.ecoenchants.api.description

import org.bukkit.OfflinePlayer

interface DescriptionsManager {
    /** If [player] sees enchantment descriptions in item lore. */
    fun seesDescriptions(player: OfflinePlayer): Boolean

    /** As `/ecoenchants toggledescriptions` does. */
    fun setSeesDescriptions(player: OfflinePlayer, enabled: Boolean)
}
