package wiki.ecohub.ecoenchants.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand

internal fun CommandBuilder<CommandSender>.toggleDescriptionsCommand(services: CommandServices) {
    toggleSubcommand(
        name = "toggledescriptions",
        permission = "ecoenchants.command.toggledescriptions",
        toggle = services.descriptions.toggle,
        enabledKey = "enabled-descriptions",
        disabledKey = "disabled-descriptions",
        available = { services.displaySettings.descriptions.enabled },
        unavailableKey = "descriptions-disabled"
    )
}
