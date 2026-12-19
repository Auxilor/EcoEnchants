package wiki.ecohub.ecoenchants.api.event

import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired before the enchantments of a book dragged onto an item are paid for and applied. */
class EnchantBookApplyEvent(
    who: Player,
    /** The item the book was dropped on. */
    val item: ItemStack,
    /** The enchanted book that was dragged. */
    val book: ItemStack,
    /** The enchantments of [book] that can go on [item], at the book's levels. */
    val enchantments: Map<Enchantment, Int>
) : PlayerEvent(who), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = HANDLERS

    /** Holds the handler list. */
    companion object {
        private val HANDLERS = HandlerList()

        /** The handlers listening for this event. */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
