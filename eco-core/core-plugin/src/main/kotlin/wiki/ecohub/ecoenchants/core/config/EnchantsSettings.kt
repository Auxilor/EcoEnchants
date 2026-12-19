package wiki.ecohub.ecoenchants.core.config

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.get

/**
 * The config.yml options the obtaining and combining mechanics read while the server runs.
 *
 * Every value is read on access, so a reload takes effect at once.
 */
class EnchantsSettings(private val plugin: EcoPlugin) {
    private val config: Config
        get() = plugin.configYml

    /** `anvil.enchant-limit` as written, for eco's anvil, which treats values below one itself. */
    val rawEnchantLimit: Int
        get() = config.getInt("anvil.enchant-limit")

    val enchantLimit: Int
        get() = rawEnchantLimit.infiniteIfNegative()

    val anvilCostExponent: Double
        get() = config.getDouble("anvil.cost-exponent")

    val anvilUsesReworkPenalty: Boolean
        get() = config.getBool("anvil.use-rework-penalty")

    val anvilMaxRepairCost: Int
        get() = config.getInt("anvil.max-repair-cost")

    val anvilClampsRepairCost: Boolean
        get() = config.getBool("anvil.clamp-repair-cost")

    val tableEnabled: Boolean
        get() = config.getBool("enchanting-table.enabled")

    val tableBookMultiplier: Double
        get() = config.getDouble("enchanting-table.book-multiplier")

    val tableCap: Int
        get() = config.getInt("enchanting-table.cap")

    val tableMaxObtainableLevel: Int
        get() = config.getInt("enchanting-table.maximum-obtainable-level")

    val tableReduction: Double
        get() = config.getDouble("enchanting-table.reduction")

    val lootEnabled: Boolean
        get() = config.getBool("loot.enabled")

    val lootBookMultiplier: Double
        get() = config.getDouble("loot.book-multiplier")

    val lootReduction: Double
        get() = config.getDouble("loot.reduction")

    val villagersEnabled: Boolean
        get() = config.getBool("villager.enabled")

    val villagerPassThroughChance: Double
        get() = config.getDouble("villager.pass-through-chance")

    val villagerBookMultiplier: Double
        get() = config.getDouble("villager.book-multiplier")

    val villagerReduction: Double
        get() = config.getDouble("villager.reduction")

    val loreConversionEnabled: Boolean
        get() = config.getBool("lore-conversion.enabled")

    val aggressiveLoreConversion: Boolean
        get() = config.getBool("lore-conversion.aggressive")

    val showVanillaInGui: Boolean
        get() = config.getBoolOrNull("enchant-gui.show-vanilla") != false

    val showMaxLevelInInfo: Boolean
        get() = config.getBool("enchantinfo.item.show-max-level")
}
