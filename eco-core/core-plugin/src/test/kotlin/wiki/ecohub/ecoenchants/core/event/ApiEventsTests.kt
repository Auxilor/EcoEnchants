package wiki.ecohub.ecoenchants.core.event

import wiki.ecohub.ecoenchants.api.event.EnchantBookApplyEvent
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class ApiEventsTests {
    private val player = mockk<Player>()
    private val item = mockk<ItemStack>()

    @Test
    fun applyEventKeepsData() {
        val book = mockk<ItemStack>()
        val event = EnchantBookApplyEvent(player, item, book, emptyMap())

        assertSame(player, event.player)
        assertSame(item, event.item)
        assertSame(book, event.book)
        assertTrue(event.enchantments.isEmpty())
        assertSame(EnchantBookApplyEvent.getHandlerList(), event.handlers)
    }

    @Test
    fun applyEventCancels() {
        val event = EnchantBookApplyEvent(player, item, mockk(), emptyMap())

        assertFalse(event.isCancelled)
        event.isCancelled = true
        assertTrue(event.isCancelled)
    }
}
