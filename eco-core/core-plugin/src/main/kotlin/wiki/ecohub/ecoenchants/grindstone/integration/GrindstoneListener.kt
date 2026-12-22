package wiki.ecohub.ecoenchants.grindstone.integration

import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import wiki.ecohub.ecoenchants.grindstone.model.enchantsKeptByGrindstone
import org.bukkit.Location
import org.bukkit.entity.Entity
import org.bukkit.entity.ExperienceOrb
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.GrindstoneInventory
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.fast

private const val RESULT_SLOT = 2

private const val ORB_SEARCH_RADIUS = 0.5

private const val ORB_MAX_AGE = 2

/** Keeps enchantments whose type has `no-grindstone` set, and stops grindstones giving experience for them. */
@Suppress("DEPRECATION")
class GrindstoneListener(
    private val plugin: EcoPlugin,
    private val enchants: EnchantService
) : Listener {
    @EventHandler
    fun preGrindstone(event: InventoryClickEvent) {
        val inventory = event.view.topInventory as? GrindstoneInventory ?: return

        plugin.scheduler.onEntity(event.whoClicked).run {
            keepEnchants(inventory, event)
        }
    }

    @EventHandler
    fun postGrindstone(event: InventoryClickEvent) {
        val inventory = event.clickedInventory as? GrindstoneInventory
        val location = inventory?.takeIf { event.slot == RESULT_SLOT && it.hasEnchantedResult() }?.location ?: return

        plugin.scheduler.atLocation(location).runLater(1) {
            removeGrindstoneOrbs(location)
        }
    }

    private fun removeGrindstoneOrbs(location: Location) {
        val world = location.world ?: return
        val center = location.clone().add(ORB_SEARCH_RADIUS, ORB_SEARCH_RADIUS, ORB_SEARCH_RADIUS)

        world.getNearbyEntities(center, ORB_SEARCH_RADIUS, ORB_SEARCH_RADIUS, ORB_SEARCH_RADIUS) { entity ->
            entity is ExperienceOrb && entity.ticksLived <= ORB_MAX_AGE && entity.isFromGrindstone()
        }.forEach { orb -> removeOwned(orb) }
    }

    private fun removeOwned(entity: Entity) {
        plugin.scheduler.onEntity(entity).run {
            entity.remove()
        }
    }

    private fun keepEnchants(inventory: GrindstoneInventory, event: InventoryClickEvent) {
        val topEnchants = inventory.getItem(0)?.run { fast().getEnchants(true) }.orEmpty()
        val bottomEnchants = inventory.getItem(1)?.run { fast().getEnchants(true) }.orEmpty()

        val toKeep = enchantsKeptByGrindstone(top = topEnchants, bottom = bottomEnchants) { enchant ->
            enchants.wrap(enchant).type.noGrindstone
        }

        val result = inventory.getItem(RESULT_SLOT)
        val meta = result?.takeUnless { event.isCancelled || toKeep.isEmpty() }?.itemMeta ?: return

        if (meta is EnchantmentStorageMeta) {
            meta.storedEnchants.keys.toList().forEach { meta.removeStoredEnchant(it) }
            toKeep.forEach { (enchant, level) -> meta.addStoredEnchant(enchant, level, true) }
        } else {
            meta.enchants.keys.toList().forEach { meta.removeEnchant(it) }
            toKeep.forEach { (enchant, level) -> meta.addEnchant(enchant, level, true) }
        }

        result.itemMeta = meta
    }
}

private fun GrindstoneInventory.hasEnchantedResult(): Boolean =
    getItem(RESULT_SLOT)?.run { fast().getEnchants(true).isNotEmpty() } == true

private fun ExperienceOrb.isFromGrindstone(): Boolean =
    !Prerequisite.HAS_PAPER.isMet || spawnReason == ExperienceOrb.SpawnReason.GRINDSTONE
