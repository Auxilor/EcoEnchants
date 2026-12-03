package com.willfp.ecoenchants.commands

import com.willfp.ecoenchants.plugin
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.PlayerToggle

private val descriptionsToggle = PlayerToggle(
    PersistentDataKey(
        NamespacedKeyUtils.create(namespace = "ecoenchants", key = "descriptions_enabled"),
        PersistentDataKeyType.BOOLEAN,
        true
    )
)

val Player.seesEnchantmentDescriptions: Boolean
    get() = descriptionsToggle.isEnabled(this)

internal fun CommandBuilder<CommandSender>.toggleDescriptionsCommand() {
    toggleSubcommand(
        name = "toggledescriptions",
        permission = "ecoenchants.command.toggledescriptions",
        toggle = descriptionsToggle,
        enabledKey = "enabled-descriptions",
        disabledKey = "disabled-descriptions",
        available = { plugin.configYml.getBool("display.descriptions.enabled") },
        unavailableKey = "descriptions-disabled"
    )
}
