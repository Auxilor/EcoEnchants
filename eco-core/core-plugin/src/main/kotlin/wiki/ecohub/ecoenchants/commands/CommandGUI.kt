package wiki.ecohub.ecoenchants.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.guiCommand(services: CommandServices) =
    playerSubcommand(name = "gui", permission = "ecoenchants.command.gui") {
        executes {
            services.menus.openGUI(sender)
        }
    }
