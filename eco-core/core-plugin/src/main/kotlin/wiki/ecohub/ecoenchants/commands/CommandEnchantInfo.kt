package wiki.ecohub.ecoenchants.commands

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import org.bukkit.entity.Player
import org.bukkit.util.StringUtil
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.enchantInfoCommand(services: CommandServices) =
    playerCommand(name = "enchantinfo", permission = "ecoenchants.command.enchantinfo") {
        executes {
            openEnchantInfo(services)
        }

        completes {
            enchantInfoCompletions(services)
        }
    }

private fun CommandContext<Player>.openEnchantInfo(services: CommandServices) {
    if (args.isEmpty()) {
        fail("missing-enchant")
    }

    val level = if (args.size > 1) args.last().toIntOrNull() else null
    val searchName = (if (level != null) args.dropLast(1) else args).joinToString(" ")
    val enchantment = services.guiEnchantments.getByName(searchName)?.takeIf { sender.canSee(it) }

    if (enchantment == null) {
        reply("not-found", "name" to searchName)
    } else {
        services.menus.openInfoGUI(sender, enchantment, level ?: -1)
    }
}

private fun CommandContext<Player>.enchantInfoCompletions(services: CommandServices): List<String> {
    val matched = if (args.size > 1) {
        services.guiEnchantments.getByName(args.dropLast(1).joinToString(" "))?.takeIf { sender.canSee(it) }
    } else {
        null
    }

    return if (matched != null) {
        val levels = (1..matched.maximumLevel).map { it.toString() }
        StringUtil.copyPartialMatches(args.last(), levels, mutableListOf())
    } else {
        nameCompletions(services, sender, args)
    }
}

private fun Player.canSee(enchant: EcoEnchantLike): Boolean =
    !enchant.isHiddenFromGui || hasPermission("ecoenchants.seehidden")

private fun nameCompletions(services: CommandServices, sender: Player, args: List<String>): List<String> {
    val names = services.guiEnchantments.values()
        .filter { sender.canSee(it) }
        .mapNotNull { services.formatter.plainName(it) }

    val completions = StringUtil.copyPartialMatches(args.joinToString(" "), names, mutableListOf())
    val prefix = args.dropLast(1).joinToString(" ") + " "

    return if (args.size > 1) {
        completions.filter { it.startsWith(prefix, ignoreCase = true) }.map { it.substring(prefix.length) }
    } else {
        completions
    }
}
