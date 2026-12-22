package wiki.ecohub.ecoenchants.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/** Every key EcoEnchants writes to an item's persistent data container. */
class ItemDataKeys(plugin: EcoPlugin) {
    /** Set on enchanted books whose look was taken from their type or rarity. */
    val bookItemApplied: NamespacedKey = plugin.namespacedKeyFactory.create("book-item-applied")

    /** Kept under its old name so items displayed before the rewrite still revert. */
    val hideState: NamespacedKey = plugin.namespacedKeyFactory.create("ecoenchantlore-skip")
}
