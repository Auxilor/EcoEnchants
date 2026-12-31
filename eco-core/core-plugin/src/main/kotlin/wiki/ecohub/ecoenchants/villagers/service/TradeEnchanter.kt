package wiki.ecohub.ecoenchants.villagers.service

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.model.levelFromRoll
import wiki.ecohub.ecoenchants.enchants.model.reduceChance
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.removeEnchantsReplacedBy
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MerchantRecipe
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils

private const val BASE_CHANCE_MULTIPLIER = 0.01

private const val MAX_STACK = 64.0

/** Rolls the custom enchantments villager trades are given. */
class TradeEnchanter(
    private val settings: EnchantsSettings,
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService
) {
    /**
     * Book trades are intentionally limited to exactly one enchantment, so any enchantment
     * the trade originally offered is discarded when a custom one rolls.
     */
    fun enchantedRecipe(original: MerchantRecipe, result: ItemStack): MerchantRecipe {
        val enchantsOnResult = result.fast().getEnchants(true).toMutableMap()
        val added = mutableListOf<Enchantment>()

        val isBook = result.type == Material.ENCHANTED_BOOK
        var multiplier = BASE_CHANCE_MULTIPLIER * if (isBook) settings.villagerBookMultiplier else 1.0
        val levelRoll = original.ingredients[0].amount / MAX_STACK

        val candidates = enchants.all().shuffled().asSequence()
            .filter { it.isObtainableThroughTrading && applicability.canEnchantItem(it, result, enchantsOnResult) }
            .filter { enchant ->
                NumberUtils.randFloat(min = 0.0, max = 1.0) <= enchant.enchantmentRarity.chances.villager * multiplier
            }
            .takeWhile { enchantsOnResult.size < settings.enchantLimit }

        if (isBook) {
            candidates.firstOrNull()?.let { enchantment ->
                val level = rollLevel(enchantment, levelRoll)
                enchantsOnResult.clear()
                enchantsOnResult[enchantment.enchantment] = level
            }
        } else {
            candidates.forEach { enchantment ->
                enchantsOnResult[enchantment.enchantment] = rollLevel(enchantment, levelRoll)
                added += enchantment.enchantment
                multiplier = reduceChance(multiplier, settings.villagerReduction)
            }
        }

        writeEnchants(result, enchantsOnResult, added)

        return MerchantRecipe(
            result,
            original.uses,
            original.maxUses,
            original.hasExperienceReward(),
            original.villagerExperience,
            original.priceMultiplier
        ).apply { ingredients = original.ingredients }
    }

    private fun writeEnchants(result: ItemStack, enchantsOnResult: Map<Enchantment, Int>, added: List<Enchantment>) {
        val meta = result.itemMeta
        if (meta is EnchantmentStorageMeta) {
            meta.storedEnchants.keys.forEach { meta.removeStoredEnchant(it) }
            enchantsOnResult.forEach { (enchant, level) -> meta.addStoredEnchant(enchant, level, true) }
        } else {
            enchantsOnResult.forEach { (enchant, level) ->
                meta.removeEnchant(enchant)
                meta.addEnchant(enchant, level, true)
            }
        }
        meta.removeEnchantsReplacedBy(added)
        result.itemMeta = meta
    }

    private fun rollLevel(enchantment: EcoEnchant, levelRoll: Double): Int {
        val levelPart2 = NumberUtils.triangularDistribution(minimum = 0.0, maximum = 1.0, peak = levelRoll)
        val levelPart3 = NumberUtils.bias(input = levelPart2, bias = enchantment.type.rolls.highLevelBias)

        return levelFromRoll(levelPart3, enchantment.maximumLevel)
    }
}
