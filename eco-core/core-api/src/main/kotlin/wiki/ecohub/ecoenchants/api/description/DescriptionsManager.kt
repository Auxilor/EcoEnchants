package wiki.ecohub.ecoenchants.api.description

import org.bukkit.OfflinePlayer

/** Each player's choice to see enchantment descriptions. */
interface DescriptionsManager {
    /** If [player] sees enchantment descriptions in item lore. */
    fun seesDescriptions(player: OfflinePlayer): Boolean

    /** As `/ecoenchants toggledescriptions` does. */
    fun setSeesDescriptions(player: OfflinePlayer, enabled: Boolean)
}
