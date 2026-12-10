package com.willfp.ecoenchants.display

import com.willfp.ecoenchants.core.persistence.PlayerDataKeys
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.PlayerToggle

/** Each player's `/ecoenchants toggledescriptions` choice. */
class DescriptionToggle(keys: PlayerDataKeys) {
    val toggle = PlayerToggle(keys.descriptionsEnabled)

    fun seesDescriptions(player: Player): Boolean = toggle.isEnabled(player)
}
