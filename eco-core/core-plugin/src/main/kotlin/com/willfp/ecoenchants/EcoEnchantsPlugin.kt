package com.willfp.ecoenchants

import com.willfp.ecoenchants.anvil.integration.AnvilRegistration
import com.willfp.ecoenchants.anvil.integration.AnvilRequirementListener
import com.willfp.ecoenchants.anvil.integration.EcoEnchantsAnvilHandler
import com.willfp.ecoenchants.api.EcoEnchantsApi
import com.willfp.ecoenchants.commands.CommandServices
import com.willfp.ecoenchants.commands.ecoEnchantsCommand
import com.willfp.ecoenchants.commands.enchantCommand
import com.willfp.ecoenchants.commands.enchantInfoCommand
import com.willfp.ecoenchants.core.api.DescriptionsApi
import com.willfp.ecoenchants.core.api.EcoEnchantsServices
import com.willfp.ecoenchants.core.api.EnchantsApi
import com.willfp.ecoenchants.core.api.MenusApi
import com.willfp.ecoenchants.core.api.RaritiesApi
import com.willfp.ecoenchants.core.api.TargetsApi
import com.willfp.ecoenchants.core.api.TypesApi
import com.willfp.ecoenchants.core.config.DragAndDropSettings
import com.willfp.ecoenchants.core.config.EnchantsSettings
import com.willfp.ecoenchants.core.config.RarityYml
import com.willfp.ecoenchants.core.config.TargetsYml
import com.willfp.ecoenchants.core.config.TypesYml
import com.willfp.ecoenchants.core.config.VanillaEnchantsYml
import com.willfp.ecoenchants.core.error.LoadReport
import com.willfp.ecoenchants.core.persistence.ItemDataKeys
import com.willfp.ecoenchants.core.persistence.PlayerDataKeys
import com.willfp.ecoenchants.core.placeholders.PlaceholderRegistrar
import com.willfp.ecoenchants.display.BookItemDisplay
import com.willfp.ecoenchants.display.DescriptionToggle
import com.willfp.ecoenchants.display.DisplaySettings
import com.willfp.ecoenchants.display.EnchantDisplay
import com.willfp.ecoenchants.display.EnchantFormatter
import com.willfp.ecoenchants.display.EnchantLoreBuilder
import com.willfp.ecoenchants.display.EnchantSorter
import com.willfp.ecoenchants.dragdrop.integration.EnchantBookDragAndDropHandler
import com.willfp.ecoenchants.enchants.integration.CatalogueReloader
import com.willfp.ecoenchants.enchants.integration.DependencyPrompts
import com.willfp.ecoenchants.enchants.integration.EnchantCategory
import com.willfp.ecoenchants.enchants.integration.EnchantDefinitionReader
import com.willfp.ecoenchants.enchants.integration.EnchantLoader
import com.willfp.ecoenchants.enchants.integration.EnchantPermissions
import com.willfp.ecoenchants.enchants.integration.EnchantPlaceholders
import com.willfp.ecoenchants.enchants.integration.EnchantReloadHooks
import com.willfp.ecoenchants.enchants.integration.HardcodedEnchantMigration
import com.willfp.ecoenchants.enchants.integration.LoreConversionListener
import com.willfp.ecoenchants.enchants.integration.external.CMIIntegration
import com.willfp.ecoenchants.enchants.integration.external.EssentialsIntegration
import com.willfp.ecoenchants.enchants.integration.external.ExternalRegistrations
import com.willfp.ecoenchants.enchants.integration.holders.EnchantFinder
import com.willfp.ecoenchants.enchants.integration.holders.EnchantHolderProvider
import com.willfp.ecoenchants.enchants.integration.vanilla.VanillaEnchantReader
import com.willfp.ecoenchants.enchants.integration.vanilla.VanillaOverrides
import com.willfp.ecoenchants.enchants.service.ApplicabilityService
import com.willfp.ecoenchants.enchants.service.EcoEnchantLevel
import com.willfp.ecoenchants.enchants.service.EcoEnchantLike
import com.willfp.ecoenchants.enchants.service.EnchantCatalogue
import com.willfp.ecoenchants.enchants.service.EnchantDelegates
import com.willfp.ecoenchants.enchants.service.EnchantService
import com.willfp.ecoenchants.enchants.service.GuiEnchantmentService
import com.willfp.ecoenchants.enchants.ui.EnchantInfoSlots
import com.willfp.ecoenchants.enchants.ui.EnchantListRender
import com.willfp.ecoenchants.enchants.ui.EnchantMenus
import com.willfp.ecoenchants.grindstone.integration.GrindstoneListener
import com.willfp.ecoenchants.libreforge.LibreforgeRegistrations
import com.willfp.ecoenchants.loot.integration.LootListener
import com.willfp.ecoenchants.loot.service.LootEnchanter
import com.willfp.ecoenchants.rarities.integration.RarityReader
import com.willfp.ecoenchants.rarities.service.RarityService
import com.willfp.ecoenchants.table.integration.EnchantingTableListener
import com.willfp.ecoenchants.table.service.ExtraItemService
import com.willfp.ecoenchants.table.service.TableEnchantRoller
import com.willfp.ecoenchants.targets.integration.TargetReader
import com.willfp.ecoenchants.targets.service.TargetService
import com.willfp.ecoenchants.types.integration.TypeReader
import com.willfp.ecoenchants.types.service.TypeService
import com.willfp.ecoenchants.villagers.integration.VillagerListener
import com.willfp.ecoenchants.villagers.service.TradeEnchanter
import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.item.enchant.CustomEnchantments
import wiki.ecohub.modules.menus.drag.DragAndDropHandlers
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerHolderPlaceholderProvider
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

    private val libreforge = LibreforgeRegistrations(this, types, enchants, applicability)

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
                libreforge::registerTypeTriggers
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
    private val menus = EnchantMenus(
        this,
        catalogue,
        settings,
        EnchantListRender(configYml, guiEnchantments, enchants, applicability, sorter),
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
        MenusApi(menus, enchants),
        DescriptionsApi(descriptions)
    )

    override fun handleLoad() {
        CustomEnchantments.setVanillaOverrides(VanillaOverrides(vanillaEnchantsYml))
        CustomEnchantments.unfreezeRegistry()
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(enchantCategory)

    override fun handleEnable() {
        server.servicesManager.register(EcoEnchantsApi::class.java, api, this, ServicePriority.Normal)

        libreforge.register()

        registerHolderProvider(holderProvider)

        registerHolderPlaceholderProvider<EcoEnchantLevel> { enchantLevel, _ ->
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
        ExternalProviderLoader("Essentials") { EssentialsIntegration(externals, enchants) },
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
