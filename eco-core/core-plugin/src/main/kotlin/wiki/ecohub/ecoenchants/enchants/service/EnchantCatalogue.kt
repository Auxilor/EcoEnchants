package wiki.ecohub.ecoenchants.enchants.service

import wiki.ecohub.ecoenchants.rarities.service.RarityService
import wiki.ecohub.ecoenchants.targets.service.TargetService
import wiki.ecohub.ecoenchants.types.service.TypeService

/** The enchantments and the types, rarities and targets they are grouped by. */
class EnchantCatalogue(
    val enchants: EnchantService,
    val types: TypeService,
    val rarities: RarityService,
    val targets: TargetService
)
