package wiki.ecohub.ecoenchants

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.ecoenchants.anvil.integration.AnvilRegistration
import wiki.ecohub.ecoenchants.anvil.integration.AnvilRequirementListener
import wiki.ecohub.ecoenchants.anvil.integration.EcoEnchantsAnvilHandler
import wiki.ecohub.ecoenchants.api.EcoEnchantsApi
import wiki.ecohub.ecoenchants.commands.CommandServices
import wiki.ecohub.ecoenchants.commands.ecoEnchantsCommand
import wiki.ecohub.ecoenchants.commands.enchantCommand
import wiki.ecohub.ecoenchants.commands.enchantInfoCommand
import wiki.ecohub.ecoenchants.core.api.DescriptionsApi
import wiki.ecohub.ecoenchants.core.api.EcoEnchantsServices
import wiki.ecohub.ecoenchants.core.api.EnchantsApi
import wiki.ecohub.ecoenchants.core.api.MenusApi
import wiki.ecohub.ecoenchants.core.api.RaritiesApi
import wiki.ecohub.ecoenchants.core.api.TargetsApi
import wiki.ecohub.ecoenchants.core.api.TypesApi
import wiki.ecohub.ecoenchants.core.config.DragAndDropSettings
import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.core.config.RarityYml
import wiki.ecohub.ecoenchants.core.config.TargetsYml
import wiki.ecohub.ecoenchants.core.config.TypesYml
import wiki.ecohub.ecoenchants.core.config.VanillaEnchantsYml
import wiki.ecohub.ecoenchants.core.error.LoadReport
import wiki.ecohub.ecoenchants.core.persistence.ItemDataKeys
import wiki.ecohub.ecoenchants.core.persistence.PlayerDataKeys
import wiki.ecohub.ecoenchants.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecoenchants.display.BookItemDisplay
import wiki.ecohub.ecoenchants.display.DescriptionToggle
import wiki.ecohub.ecoenchants.display.DisplaySettings
import wiki.ecohub.ecoenchants.display.EnchantDisplay
import wiki.ecohub.ecoenchants.display.EnchantFormatter
import wiki.ecohub.ecoenchants.display.EnchantLoreBuilder
import wiki.ecohub.ecoenchants.display.EnchantSorter
import wiki.ecohub.ecoenchants.dragdrop.integration.EnchantBookDragAndDropHandler
import wiki.ecohub.ecoenchants.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecoenchants.enchants.integration.CatalogueReloader
import wiki.ecohub.ecoenchants.enchants.integration.DependencyPrompts
import wiki.ecohub.ecoenchants.enchants.integration.EnchantCategory
import wiki.ecohub.ecoenchants.enchants.integration.EnchantDefinitionReader
import wiki.ecohub.ecoenchants.enchants.integration.EnchantLoader
import wiki.ecohub.ecoenchants.enchants.integration.EnchantPermissions
import wiki.ecohub.ecoenchants.enchants.integration.EnchantPlaceholders
import wiki.ecohub.ecoenchants.enchants.integration.EnchantReloadHooks
import wiki.ecohub.ecoenchants.enchants.integration.HardcodedEnchantMigration
import wiki.ecohub.ecoenchants.enchants.integration.LoreConversionListener
import wiki.ecohub.ecoenchants.enchants.integration.external.CMIIntegration
import wiki.ecohub.ecoenchants.enchants.integration.external.EssentialsIntegration
import wiki.ecohub.ecoenchants.enchants.integration.external.ExternalRegistrations
import wiki.ecohub.ecoenchants.enchants.integration.holders.EnchantFinder
import wiki.ecohub.ecoenchants.enchants.integration.holders.EnchantHolderProvider
import wiki.ecohub.ecoenchants.enchants.integration.vanilla.VanillaEnchantReader
import wiki.ecohub.ecoenchants.enchants.integration.vanilla.VanillaOverrides
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLevel
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.service.EnchantCatalogue
import wiki.ecohub.ecoenchants.enchants.service.EnchantDelegates
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.GuiEnchantmentService
import wiki.ecohub.ecoenchants.enchants.ui.EnchantInfoSlots
import wiki.ecohub.ecoenchants.enchants.ui.EnchantListRender
import wiki.ecohub.ecoenchants.enchants.ui.EnchantMenus
import wiki.ecohub.ecoenchants.enchants.ui.GuiItemFilters
import wiki.ecohub.ecoenchants.grindstone.integration.GrindstoneListener
import wiki.ecohub.ecoenchants.loot.integration.LootListener
import wiki.ecohub.ecoenchants.loot.service.LootEnchanter
import wiki.ecohub.ecoenchants.rarities.integration.RarityReader
import wiki.ecohub.ecoenchants.rarities.service.RarityService
import wiki.ecohub.ecoenchants.table.integration.EnchantingTableListener
import wiki.ecohub.ecoenchants.table.service.ExtraItemService
import wiki.ecohub.ecoenchants.table.service.TableEnchantRoller
import wiki.ecohub.ecoenchants.targets.integration.TargetReader
import wiki.ecohub.ecoenchants.targets.service.TargetService
import wiki.ecohub.ecoenchants.types.integration.TypeReader
import wiki.ecohub.ecoenchants.types.service.TypeService
import wiki.ecohub.ecoenchants.villagers.integration.VillagerListener
import wiki.ecohub.ecoenchants.villagers.service.TradeEnchanter
import wiki.ecohub.game.item.enchant.CustomEnchantments
import wiki.ecohub.modules.menus.drag.DragAndDropHandlers
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerHolderPlaceholders
import wiki.ecohub.rules.holder.registerHolderProvider
import wiki.ecohub.ui.display.DisplayModule

class EcoEnchantsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val itemDataKeys = ItemDataKeys(this)

    private val targetsYml = TargetsYml(this)
    private val rarityYml = RarityYml(this)
    private val typesYml = TypesYml(this)
    private val vanillaEnchantsYml = VanillaEnchantsYml(this)

    private val settings = EnchantsSettings(this)
    private val displaySettings = DisplaySettings(this)
    private val dragAndDrop = DragAndDropSettings()

    private val types = TypeService()
    private val rarities = RarityService()
    private val targets = TargetService { langYml.getFormattedString("all") }
    private val typeReader = TypeReader(typesYml)
    private val rarityReader = RarityReader(rarityYml)
    private val targetReader = TargetReader(targetsYml, logger)

    private val formatter = EnchantFormatter(displaySettings)
    private val definitions = EnchantDefinitionReader(types, rarities, targets, logger)
    private val prompts = DependencyPrompts(logger)
    private val externals = ExternalRegistrations()

    private val enchants = EnchantService(VanillaEnchantReader(vanillaEnchantsYml, definitions)::read)
    private val applicability = ApplicabilityService(enchants, settings)
    private val catalogue = EnchantCatalogue(enchants, types, rarities, targets)

    private val delegates = object : EnchantDelegates {
        override fun name(enchant: EcoEnchantLike, level: Int): String = formatter.name(enchant, level)

        override fun nameComponent(enchant: EcoEnchantLike, level: Int): Component =
            formatter.nameComponent(enchant, level)

        override fun canEnchantItem(enchant: EcoEnchantLike, item: ItemStack): Boolean =
            applicability.canEnchantItem(enchant, item)

        override fun levelKey(id: String, level: Int): NamespacedKey = createNamespacedKey("${id}_$level")
    }

    private val effectsSystem = EffectsSystemRegistrations(this, types, enchants, applicability)

    private val enchantCategory = EnchantCategory(
        EnchantLoader(definitions, delegates, prompts, report),
        enchants,
        EnchantReloadHooks(
            HardcodedEnchantMigration(this),
            prompts,
            externals,
            CatalogueReloader(
                rarityReader,
                targetReader,
                typeReader,
                catalogue,
                report,
                effectsSystem::registerTypeTriggers
            ),
            formatter::plainName
        ),
        report
    )
    private val guiEnchantments = GuiEnchantmentService(enchants, settings, vanillaEnchantsYml, formatter::plainName)
    private val sorter = EnchantSorter(displaySettings, types, rarities, enchants::wrap, formatter::plainName)
    private val extraItems = ExtraItemService()
    private val descriptions = DescriptionToggle(PlayerDataKeys())
    private val permissions = EnchantPermissions()

    private val anvil = AnvilRegistration(EcoEnchantsAnvilHandler(enchants, applicability), settings)
    private val dragAndDropHandler = EnchantBookDragAndDropHandler(enchants, applicability, dragAndDrop)
    private val holderProvider = EnchantHolderProvider(this, EnchantFinder())
    private val guiFilters = GuiItemFilters()
    private val menus = EnchantMenus(
        this,
        catalogue,
        settings,
        EnchantListRender(configYml, guiEnchantments, enchants, applicability, sorter, guiFilters),
        EnchantInfoSlots(this, formatter, enchants, settings, dragAndDrop, vanillaEnchantsYml),
        formatter::name
    )
    private val commandServices =
        CommandServices(catalogue, guiEnchantments, menus, formatter, descriptions, displaySettings)
    private val api = EcoEnchantsServices(
        EnchantsApi(enchants, applicability),
        RaritiesApi(rarities),
        TypesApi(types),
        TargetsApi(targets),
        MenusApi(menus, enchants, guiFilters),
        DescriptionsApi(descriptions)
    )

    override fun handleLoad() {
        CustomEnchantments.setVanillaOverrides(VanillaOverrides(vanillaEnchantsYml))
        CustomEnchantments.unfreezeRegistry()
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(enchantCategory)

    override fun handleEnable() {
        server.servicesManager.register(EcoEnchantsApi::class.java, api, this, ServicePriority.Normal)

        effectsSystem.register()

        registerHolderProvider(holderProvider)

        registerHolderPlaceholders<EcoEnchantLevel> { enchantLevel, _ ->
            listOf(
                NamedValue("level", enchantLevel.level),
            )
        }

        anvil.register()

        DragAndDropHandlers.register(dragAndDropHandler)
    }

    override fun handleAfterLoad() {
        report.quiet = false

        CustomEnchantments.unfreezeRegistry()
    }

    override fun handleReload() {
        formatter.reload()
        sorter.reload()
        extraItems.replaceItems(targetReader.readExtraEnchantableItems())
        guiEnchantments.reload()
        menus.reload()

        anvil.register()
        permissions.registerAll(enchants.all())
        placeholderRegistrar.registerAll(
            listOf(EnchantPlaceholders(enchants, { formatter.name(it, 0) }, descriptions::seesDescriptions))
        )

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleDisable() {
        DragAndDropHandlers.unregisterAll("ecoenchants")
    }

    override fun loadListeners(): List<Listener> = listOf(
        VillagerListener(this, settings, TradeEnchanter(settings, enchants, applicability), targets),
        EnchantingTableListener(this, settings, TableEnchantRoller(enchants, applicability, settings), extraItems),
        LootListener(this, settings, LootEnchanter(settings, enchants, applicability, targets)),
        LoreConversionListener(settings, enchants),
        GrindstoneListener(this, enchants),
        AnvilRequirementListener(this, enchants)
    )

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "EcoEnchants enchantments in `/enchant`")
        ExternalProviderLoader("Essentials") { EssentialsIntegration(externals, enchants) },
        @IntegrationInfo(description = "EcoEnchants enchantments in `/enchant`")
        ExternalProviderLoader("CMI") { CMIIntegration(externals) }
    )

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoEnchantsCommand(commandServices),
        enchantInfoCommand(commandServices),
        enchantCommand(commandServices)
    )

    override fun loadDisplayModules(): List<DisplayModule> {
        if (!displaySettings.enabled) {
            return emptyList()
        }

        return listOf(
            EnchantDisplay(
                this,
                displaySettings,
                EnchantLoreBuilder(displaySettings, formatter, sorter, enchants, descriptions, dragAndDrop),
                BookItemDisplay(displaySettings, itemDataKeys, sorter, enchants::wrap),
                targets,
                itemDataKeys
            )
        )
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_enchants") { enchants.all().size },
        EcoMetricsChart.SingleLine("total_rarities") { rarities.all().size },
        EcoMetricsChart.SingleLine("total_targets") { targets.all().size },
        EcoMetricsChart.SingleLine("total_types") { types.all().size },
        EcoMetricsChart.SimplePie("display_enabled") {
            if (displaySettings.enabled) "enabled" else "disabled"
        }
    )
}
