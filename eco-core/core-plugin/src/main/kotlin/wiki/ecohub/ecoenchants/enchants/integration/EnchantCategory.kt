package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.core.error.LoadContext
import wiki.ecohub.ecoenchants.core.error.LoadReport
import wiki.ecohub.ecoenchants.enchants.integration.external.ExternalRegistrations
import wiki.ecohub.ecoenchants.enchants.service.ConfiguredEnchant
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.enchant.CustomEnchantments

/** What the enchants folder does around each reload, beyond loading its configs. */
class EnchantReloadHooks(
    val migration: HardcodedEnchantMigration,
    val prompts: DependencyPrompts,
    val externals: ExternalRegistrations,
    val catalogues: CatalogueReloader,
    /** The plain display name enchantments are found by in lore and commands. */
    val plainName: (EcoEnchant) -> String?
)

/**
 * The enchants folder. Preloaded, because enchantments join the server registry before it freezes.
 */
class EnchantCategory(
    private val loader: EnchantLoader,
    private val enchants: EnchantService,
    private val hooks: EnchantReloadHooks,
    private val report: LoadReport
) : NativeConfigCategory("enchants", "enchant") {
    override val shouldPreload = true

    override fun clear(plugin: EcoPlugin) {
        for (enchant in enchants.all()) {
            CustomEnchantments.unregister(enchant)
            hooks.externals.removeEnchant(enchant)
        }

        enchants.clear()
    }

    override fun beforeReload(plugin: EcoPlugin) {
        hooks.migration.migrate()

        CustomEnchantments.unfreezeRegistry()

        hooks.catalogues.reload()
    }

    override fun afterReload(plugin: EcoPlugin) {
        hooks.prompts.send()

        CustomEnchantments.freezeRegistry()

        report.recordLoaded("enchantments", enchants.all().size)
    }

    override fun acceptConfig(plugin: EcoPlugin, id: String, config: Config) {
        if (!config.has("effects")) {
            return
        }

        val context = LoadContext(ViolationContext(plugin, "enchantment $id"), report)
        val enchant = loader.load(id, config, context) ?: return

        (enchant as? ConfiguredEnchant)?.enchantment = CustomEnchantments.register(enchant)
        enchants.register(enchant, hooks.plainName(enchant))
        hooks.externals.registerEnchantments()
    }
}
