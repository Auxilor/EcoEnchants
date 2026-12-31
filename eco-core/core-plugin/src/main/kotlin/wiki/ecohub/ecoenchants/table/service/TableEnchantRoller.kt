package wiki.ecohub.ecoenchants.table.service

import wiki.ecohub.ecoenchants.api.event.EnchantingTableChanceGenerateEvent
import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoenchants.core.event.EventDispatcher
import wiki.ecohub.ecoenchants.enchants.model.levelFromRoll
import wiki.ecohub.ecoenchants.enchants.model.reduceChance
import wiki.ecohub.ecoenchants.enchants.service.ApplicabilityService
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.enchants.service.removeReplacedBy
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.randDouble

private const val BASE_CHANCE_MULTIPLIER = 0.01

/** Rolls the custom enchantments an enchanting table adds to an item. */
class TableEnchantRoller(
    private val enchants: EnchantService,
    private val applicability: ApplicabilityService,
    private val settings: EnchantsSettings,
    private val dispatcher: EventDispatcher = BukkitEventDispatcher
) {
    /** Adds rolled enchantments to [toAdd], for an enchant costing [cost] levels. */
    fun roll(player: Player, item: ItemStack, cost: Int, toAdd: MutableMap<Enchantment, Int>) {
        val isBook = item.type == Material.ENCHANTED_BOOK
        var multiplier = if (isBook) BASE_CHANCE_MULTIPLIER * settings.tableBookMultiplier else BASE_CHANCE_MULTIPLIER

        enchants.all().shuffled().asSequence()
            .filter { it.isObtainableThroughEnchanting && applicability.canEnchantItem(it, item, toAdd) }
            .filter { player.hasPermission("ecoenchants.fromtable.${it.id}") }
            .filter { passesChance(player, item, it, it.enchantmentRarity.chances.table * multiplier) }
            .filter { it.enchantmentRarity.minimumLevel <= cost }
            .takeWhile { toAdd.size < settings.tableCap && toAdd.size < settings.enchantLimit }
            .forEach { enchantment ->
                multiplier = reduceChance(multiplier, settings.tableReduction)

                toAdd[enchantment.enchantment] = rollLevel(enchantment, cost)
                if (!isBook) {
                    toAdd.removeReplacedBy(enchantment.enchantment)
                }
            }
    }

    private fun passesChance(player: Player, item: ItemStack, enchantment: EcoEnchant, baseChance: Double): Boolean {
        val chanceEvent = EnchantingTableChanceGenerateEvent(player, item, enchantment.enchantment, baseChance)
        dispatcher.dispatch(chanceEvent)

        return NumberUtils.randFloat(min = 0.0, max = 1.0) <= chanceEvent.chance
    }

    private fun rollLevel(enchantment: EcoEnchant, cost: Int): Int {
        val bias = enchantment.type.rolls.highLevelBias

        val levelPart1 = if (bias > 0) {
            randDouble(min = 0.0, max = 1.0)
        } else {
            cost / settings.tableMaxObtainableLevel.toDouble()
        }

        val levelPart2 = NumberUtils.triangularDistribution(minimum = 0.0, maximum = 1.0, peak = levelPart1)

        return levelFromRoll(NumberUtils.bias(levelPart2, bias), enchantment.maximumLevel)
    }
}
