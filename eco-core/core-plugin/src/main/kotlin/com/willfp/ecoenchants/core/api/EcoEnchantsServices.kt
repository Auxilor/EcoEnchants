package com.willfp.ecoenchants.core.api

import com.willfp.ecoenchants.api.EcoEnchantsApi
import com.willfp.ecoenchants.api.description.DescriptionsManager
import com.willfp.ecoenchants.api.enchant.EnchantsManager
import com.willfp.ecoenchants.api.menu.MenusManager
import com.willfp.ecoenchants.api.rarity.RaritiesManager
import com.willfp.ecoenchants.api.target.TargetsManager
import com.willfp.ecoenchants.api.type.TypesManager

/** The API, as registered with the services manager. */
class EcoEnchantsServices(
    override val enchants: EnchantsManager,
    override val rarities: RaritiesManager,
    override val types: TypesManager,
    override val targets: TargetsManager,
    override val menus: MenusManager,
    override val descriptions: DescriptionsManager
) : EcoEnchantsApi
