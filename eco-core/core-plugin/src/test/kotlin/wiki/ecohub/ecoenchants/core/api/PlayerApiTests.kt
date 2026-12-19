package wiki.ecohub.ecoenchants.core.api

import wiki.ecohub.ecoenchants.display.DescriptionToggle
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchantLike
import wiki.ecohub.ecoenchants.enchants.ui.EnchantMenus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.game.entity.player.PlayerToggle

internal class PlayerApiTests {
    @Test
    fun opensEnchantGui() {
        val menus = mockk<EnchantMenus>(relaxed = true)
        val player = mockk<Player>()

        MenusApi(menus, mockk()).openEnchantGui(player)

        verify { menus.openGUI(player) }
    }

    @Test
    fun opensInfoGuiForView() {
        val menus = mockk<EnchantMenus>(relaxed = true)
        val player = mockk<Player>()
        val enchant = mockk<EcoEnchantLike>()

        MenusApi(menus, mockk()).openInfoGui(player, EnchantInfoView(enchant), 3)

        verify { menus.openInfoGUI(player, enchant, 3) }
    }

    @Test
    fun readsAndSetsDescriptions() {
        val saved = mutableMapOf<OfflinePlayer, Boolean>()
        val toggle = PlayerToggle(read = { saved[it] != false }, write = { player, enabled -> saved[player] = enabled })
        val descriptions = mockk<DescriptionToggle>()
        every { descriptions.toggle } returns toggle
        val player = mockk<OfflinePlayer>()
        val api = DescriptionsApi(descriptions)

        assertTrue(api.seesDescriptions(player))
        api.setSeesDescriptions(player, false)
        assertFalse(api.seesDescriptions(player))
    }
}
