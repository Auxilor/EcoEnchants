package wiki.ecohub.ecoenchants.core.config

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem

/** The `book-item` a type or rarity gives enchanted books, if it sets a valid one. */
fun Config.getBookItem(): ItemStack? =
    this.getStringOrNull("book-item")
        ?.let { Items.lookup(it) }
        ?.takeUnless { it is EmptyTestableItem }
        ?.let(TestableItem::getItem)
