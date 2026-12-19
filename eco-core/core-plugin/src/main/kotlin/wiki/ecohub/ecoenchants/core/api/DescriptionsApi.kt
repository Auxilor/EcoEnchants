package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.description.DescriptionsManager
import wiki.ecohub.ecoenchants.display.DescriptionToggle
import org.bukkit.OfflinePlayer

class DescriptionsApi(private val descriptions: DescriptionToggle) : DescriptionsManager {
    override fun seesDescriptions(player: OfflinePlayer): Boolean = descriptions.toggle.isEnabled(player)

    override fun setSeesDescriptions(player: OfflinePlayer, enabled: Boolean) {
        descriptions.toggle.set(player, enabled)
    }
}
