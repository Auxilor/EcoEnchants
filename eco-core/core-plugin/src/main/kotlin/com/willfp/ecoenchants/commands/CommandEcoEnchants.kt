package com.willfp.ecoenchants.commands

import com.willfp.ecoenchants.EcoEnchantsPlugin
import com.willfp.ecoenchants.enchant.EcoEnchants
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoEnchantsPlugin.ecoEnchantsCommand() = command(
    name = "ecoenchants",
    permission = "ecoenchants.command.ecoenchants"
) {
    reloadSubcommand(
        "ecoenchants.command.reload",
        "count" to { EcoEnchants.values().size }
    )
    toggleDescriptionsCommand()
    giveRandomBookCommand()
    giveBookCommand()
    guiCommand()
}
