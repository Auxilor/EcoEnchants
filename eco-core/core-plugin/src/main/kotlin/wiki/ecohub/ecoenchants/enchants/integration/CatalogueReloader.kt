package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.core.error.LoadReport
import wiki.ecohub.ecoenchants.enchants.service.EnchantCatalogue
import wiki.ecohub.ecoenchants.rarities.integration.RarityReader
import wiki.ecohub.ecoenchants.targets.integration.TargetReader
import wiki.ecohub.ecoenchants.types.integration.TypeReader

/** Reloads rarity.yml, targets.yml and types.yml, which enchantments are read against. */
class CatalogueReloader(
    private val rarityReader: RarityReader,
    private val targetReader: TargetReader,
    private val typeReader: TypeReader,
    private val catalogue: EnchantCatalogue,
    private val report: LoadReport,
    private val onTypesReloaded: () -> Unit
) {
    fun reload() {
        catalogue.rarities.replaceAll(rarityReader.read())
        catalogue.targets.update(targetReader.read(warn = !report.quiet))
        catalogue.types.replaceAll(typeReader.read())
        onTypesReloaded()
        catalogue.enchants.clearVanilla()
    }
}
