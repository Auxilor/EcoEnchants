package wiki.ecohub.ecoenchants.api

import wiki.ecohub.ecoenchants.api.description.DescriptionsManager
import wiki.ecohub.ecoenchants.api.enchant.EnchantsManager
import wiki.ecohub.ecoenchants.api.menu.MenusManager
import wiki.ecohub.ecoenchants.api.rarity.RaritiesManager
import wiki.ecohub.ecoenchants.api.target.TargetsManager
import wiki.ecohub.ecoenchants.api.type.TypesManager
import org.bukkit.Bukkit

/** The EcoEnchants API, registered with Bukkit's services manager while EcoEnchants is enabled. */
interface EcoEnchantsApi {
    /** Every enchantment in `enchants/`, the vanilla enchantments around them, and what they apply to. */
    val enchants: EnchantsManager

    /** The rarities in `rarity.yml`. */
    val rarities: RaritiesManager

    /** The types in `types.yml`. */
    val types: TypesManager

    /** The targets in `targets.yml`. */
    val targets: TargetsManager

    /** The enchantment GUI and info GUI. */
    val menus: MenusManager

    /** Each player's `/ecoenchants toggledescriptions` choice. */
    val descriptions: DescriptionsManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When EcoEnchants is not enabled.
         */
        @JvmStatic
        fun get(): EcoEnchantsApi =
            Bukkit.getServicesManager().load(EcoEnchantsApi::class.java)
                ?: error("EcoEnchantsApi is not registered - is EcoEnchants enabled?")
    }
}
