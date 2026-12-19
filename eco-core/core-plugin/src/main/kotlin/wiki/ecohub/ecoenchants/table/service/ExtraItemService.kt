package wiki.ecohub.ecoenchants.table.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Items targets.yml makes enchantable in a table, and the unbreaking levels each player was offered for one. */
class ExtraItemService {
    private val offeredLevels = ConcurrentHashMap<UUID, List<Int>>()

    @Volatile
    private var items = emptyList<TestableItem>()

    fun replaceItems(items: List<TestableItem>) {
        this.items = items
    }

    fun isExtraEnchantable(item: ItemStack): Boolean = items.any { it.matches(item) }

    fun offer(player: UUID, unbreakingLevels: List<Int>) {
        offeredLevels[player] = unbreakingLevels
    }

    /** The levels offered to [player], forgotten once taken. */
    fun takeOffer(player: UUID): List<Int>? = offeredLevels.remove(player)
}
