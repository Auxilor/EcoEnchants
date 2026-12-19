package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.api.EcoEnchantsApi
import wiki.ecohub.ecoenchants.api.description.DescriptionsManager
import wiki.ecohub.ecoenchants.api.enchant.EnchantsManager
import wiki.ecohub.ecoenchants.api.menu.MenusManager
import wiki.ecohub.ecoenchants.api.rarity.RaritiesManager
import wiki.ecohub.ecoenchants.api.target.TargetsManager
import wiki.ecohub.ecoenchants.api.type.TypesManager

/** The API, as registered with the services manager. */
class EcoEnchantsServices(
    override val enchants: EnchantsManager,
    override val rarities: RaritiesManager,
    override val types: TypesManager,
    override val targets: TargetsManager,
    override val menus: MenusManager,
    override val descriptions: DescriptionsManager
) : EcoEnchantsApi
