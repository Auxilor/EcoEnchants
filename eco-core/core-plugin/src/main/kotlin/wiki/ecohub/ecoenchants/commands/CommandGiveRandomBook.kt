package wiki.ecohub.ecoenchants.commands

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.rarities.service.EnchantmentRarity
import wiki.ecohub.ecoenchants.types.service.EnchantmentType
import org.bukkit.Bukkit
import org.bukkit.Registry
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.item.builder.EnchantedBookBuilder
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.StringUtils

private const val INCLUDE_VANILLA_INDEX = 4

private const val MAX_LEVEL_INDEX = 3

private const val LEVEL_SUGGESTIONS = 10

internal fun CommandBuilder<CommandSender>.giveRandomBookCommand(services: CommandServices) =
    subcommand(name = "giverandombook", permission = "ecoenchants.command.giverandombook") {
        executes {
            val player = player(0, "requires-player")

            val filter = args.getOrNull(1)?.takeUnless { it == "all" }?.let { filterName ->
                services.catalogue.types.get(filterName)
                    ?: services.catalogue.rarities.get(filterName)
                    ?: fail("no-enchantments-found")
            }

            val minLevel = intOrDefault(index = 2, default = 1)
            val maxLevel = args.getOrNull(MAX_LEVEL_INDEX)?.toIntOrNull() ?: Int.MAX_VALUE

            if (minLevel > maxLevel) {
                fail("invalid-levels")
            }

            val enchantment = getEnchantmentPool(args, services)
                .filter { enchant -> enchant.matchesFilter(filter) && enchant.maximumLevel >= minLevel }
                .randomOrNull()
                ?: fail("no-enchantments-found")

            val level = NumberUtils.randInt(min = minLevel, max = maxLevel.coerceAtMost(enchantment.maximumLevel))

            val item = EnchantedBookBuilder()
                .addStoredEnchantment(enchantment.enchantment, level)
                .build()

            player.runOwned(plugin) {
                player.giveOrDrop(item)
            }

            sender.sendMessage(
                plugin.langYml.getMessage("gave-random-book", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%player%", newValue = player.name)
                    .replace(oldValue = "%enchantment%", newValue = services.formatter.name(enchantment, level))
            )
        }

        completes {
            randomBookCompletions(services, args)
        }
    }

private fun EcoEnchantLike.matchesFilter(filter: Any?): Boolean = when (filter) {
    is EnchantmentRarity -> enchantmentRarity == filter
    is EnchantmentType -> type == filter
    else -> true
}

private fun randomBookCompletions(services: CommandServices, args: List<String>): List<String> = when (args.size) {
    1 -> Bukkit.getOnlinePlayers().map { it.name }
    2 -> listOf("all") + services.catalogue.rarities.all().map { it.id } + services.catalogue.types.all().map { it.id }
    MAX_LEVEL_INDEX -> (1..LEVEL_SUGGESTIONS).map { it.toString() }
    MAX_LEVEL_INDEX + 1 -> levelsFrom(args[2].toIntOrNull() ?: 1)
    INCLUDE_VANILLA_INDEX + 1 -> listOf("true", "false")
    else -> emptyList()
}

private fun levelsFrom(startLevel: Int): List<String> =
    (startLevel..startLevel + LEVEL_SUGGESTIONS).map { it.toString() }

private fun getEnchantmentPool(args: List<String>, services: CommandServices): Collection<EcoEnchantLike> =
    if (args.getOrNull(INCLUDE_VANILLA_INDEX)?.toBoolean() == true) {
        Registry.ENCHANTMENT.map { services.catalogue.enchants.wrap(it) }
    } else {
        services.catalogue.enchants.all()
    }
