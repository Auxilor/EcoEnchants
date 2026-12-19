package wiki.ecohub.ecoenchants.core.event

import org.bukkit.Bukkit
import org.bukkit.event.Cancellable
import org.bukkit.event.Event

/** Fires plugin events, so that each one can be tested without a running server. */
fun interface EventDispatcher {
    /** @return True if the event was not cancelled and the caller may go ahead. */
    fun dispatch(event: Event): Boolean
}

/** The real dispatcher, used everywhere outside tests. */
object BukkitEventDispatcher : EventDispatcher {
    override fun dispatch(event: Event): Boolean {
        Bukkit.getPluginManager().callEvent(event)
        return event !is Cancellable || !event.isCancelled
    }
}
