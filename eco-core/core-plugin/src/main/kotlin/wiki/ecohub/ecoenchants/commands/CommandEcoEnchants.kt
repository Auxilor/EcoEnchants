package wiki.ecohub.ecoenchants.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoEnchantsCommand(services: CommandServices) = command(
    name = "ecoenchants",
    permission = "ecoenchants.command.ecoenchants"
) {
    reloadSubcommand(
        "ecoenchants.command.reload",
        "count" to { services.catalogue.enchants.all().size }
    )
    toggleDescriptionsCommand(services)
    giveRandomBookCommand(services)
    giveBookCommand(services)
    guiCommand(services)
}
