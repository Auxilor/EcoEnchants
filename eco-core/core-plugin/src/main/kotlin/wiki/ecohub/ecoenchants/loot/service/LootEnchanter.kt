package wiki.ecohub.ecoenchants.loot.service

import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.enchants.model.levelFromRoll
import wiki.ecohub.ecoenchants.enchants.model.reduceChance
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.removeEnchantsReplacedBy
import wiki.ecohub.ecoenchants.targets.service.TargetService
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils

private const val BASE_CHANCE_MULTIPLIER = 0.01

private const val MIN_LEVEL_ROLL = 0.7

/** Rolls the custom enchantments loot is given. */
class LootEnchanter(
    private val settings: EnchantsSettings,
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService,
    private val targets: TargetService
) {
    /** Rolls custom enchantments onto [item] if it is enchantable. */
    fun enchant(item: ItemStack, discoveryType: DiscoveryType) {
        if (!targets.isEnchantable(item)) {
            return
        }

        val enchantsOnItem = item.fast().getEnchants(true).toMutableMap()
        val added = mutableListOf<Enchantment>()

        val isBook = item.type == Material.ENCHANTED_BOOK
        var multiplier = if (isBook) BASE_CHANCE_MULTIPLIER * settings.lootBookMultiplier else BASE_CHANCE_MULTIPLIER

        enchants.all().shuffled().asSequence()
            .filter { it.isObtainableThrough(discoveryType) && applicability.canEnchantItem(it, item, enchantsOnItem) }
            .filter { NumberUtils.randFloat(min = 0.0, max = 1.0) <= it.enchantmentRarity.chances.loot * multiplier }
            .takeWhile { enchantsOnItem.size < settings.enchantLimit }
            .forEach { enchantment ->
                enchantsOnItem[enchantment.enchantment] = rollLevel(enchantment)
                added += enchantment.enchantment
                multiplier = reduceChance(multiplier, settings.lootReduction)
            }

        val meta = item.itemMeta
        if (meta is EnchantmentStorageMeta) {
            enchantsOnItem.forEach { (enchant, level) -> meta.addStoredEnchant(enchant, level, true) }
        } else {
            enchantsOnItem.forEach { (enchant, level) -> meta.addEnchant(enchant, level, true) }
        }
        meta.removeEnchantsReplacedBy(added)
        item.itemMeta = meta
    }

    private fun rollLevel(enchantment: EcoEnchant): Int {
        val maxLevel = enchantment.maximumLevel.coerceAtMost(enchantment.type.rolls.maxLootLevel)

        val levelPart1 = NumberUtils.bias(
            input = NumberUtils.randFloat(min = MIN_LEVEL_ROLL, max = 1.0),
            bias = enchantment.type.rolls.highLevelBias
        )
        val levelPart2 = NumberUtils.triangularDistribution(minimum = 0.0, maximum = 1.0, peak = levelPart1)

        return levelFromRoll(levelPart2, maxLevel)
    }
}
