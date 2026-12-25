package wiki.ecohub.ecoenchants.commands

import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.util.StringUtil
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.text.StringUtils

private const val DEFAULT_TAB_COMPLETE_MAX_LEVEL = 5

internal fun EcoPlugin.enchantCommand(services: CommandServices) =
    command(name = "enchant", permission = "ecoenchants.command.enchant") {
        executes {
            val player = sender as? Player
                ?: argument(0, missingKey = "invalid-player", invalidKey = "invalid-player") { Bukkit.getPlayer(it) }
            val enchantArgs = if (sender is Player) args else args.drop(1)
            val enchant = enchantArgs.getOrNull(0)?.let { findEnchantment(it) } ?: fail("invalid-enchantment")
            val level = enchantArgs.getOrNull(1)?.toIntOrNull() ?: 1

            player.runOwned(plugin) {
                val messageKey = setEnchantInHand(player, enchant, level)

                sender.sendMessage(
                    plugin.langYml.getMessage(messageKey, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                        .replace(
                            oldValue = "%enchant%",
                            newValue = services.formatter.name(services.catalogue.enchants.wrap(enchant), 0)
                        )
                        .replace(oldValue = "%player%", newValue = PlayerUtils.getSavedDisplayName(player))
                )
            }
        }

        completes {
            enchantCompletions(sender, args)
        }
    }

private fun setEnchantInHand(player: Player, enchant: Enchantment, level: Int): String {
    val item = player.inventory.itemInMainHand
    val meta = item.itemMeta ?: return "must-hold-item"

    if (level > 0) {
        if (meta is EnchantmentStorageMeta) {
            meta.addStoredEnchant(enchant, level, true)
        }
        meta.addEnchant(enchant, level, true)
    } else {
        if (meta is EnchantmentStorageMeta) {
            meta.removeStoredEnchant(enchant)
        }
        meta.removeEnchant(enchant)
    }

    item.itemMeta = meta

    return if (level > 0) "added-enchant" else "removed-enchant"
}

private fun enchantCompletions(sender: CommandSender, args: List<String>): List<String> {
    val completions = mutableListOf<String>()
    val enchantArgs = if (sender is Player) args else args.drop(1)

    when (enchantArgs.size) {
        1 -> {
            @Suppress("DEPRECATION")
            StringUtil.copyPartialMatches(enchantArgs[0], Enchantment.values().map { it.key.key }, completions)
        }

        2 -> {
            val maxLevel = findEnchantment(enchantArgs[0])?.maxLevel ?: DEFAULT_TAB_COMPLETE_MAX_LEVEL
            StringUtil.copyPartialMatches(enchantArgs[1], (0..maxLevel).map { it.toString() }, completions)
        }

        else -> {}
    }

    return completions
}

@Suppress("DEPRECATION")
private fun findEnchantment(id: String): Enchantment? = Enchantment.getByKey(NamespacedKey.minecraft(id.lowercase()))
