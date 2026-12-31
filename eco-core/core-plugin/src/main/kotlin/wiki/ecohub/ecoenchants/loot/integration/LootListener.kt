package wiki.ecohub.ecoenchants.loot.integration

import org.bukkit.entity.Enemy
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import org.bukkit.entity.Mob
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.event.world.LootGenerateEvent
import org.bukkit.inventory.EntityEquipment
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoenchants.core.config.EnchantsSettings
import wiki.ecohub.ecoenchants.enchants.model.DiscoveryType
import wiki.ecohub.ecoenchants.loot.model.discoveryTypeOf
import wiki.ecohub.ecoenchants.loot.service.LootEnchanter

private const val GUARANTEED_DROP_CHANCE = 1f

// Spigot has no EntityEquipment#getDropChance(EquipmentSlot).
private val DROP_CHANCES: Map<EquipmentSlot, (EntityEquipment) -> Float> = mapOf(
    EquipmentSlot.HAND to EntityEquipment::getItemInMainHandDropChance,
    EquipmentSlot.OFF_HAND to EntityEquipment::getItemInOffHandDropChance,
    EquipmentSlot.HEAD to EntityEquipment::getHelmetDropChance,
    EquipmentSlot.CHEST to EntityEquipment::getChestplateDropChance,
    EquipmentSlot.LEGS to EntityEquipment::getLeggingsDropChance,
    EquipmentSlot.FEET to EntityEquipment::getBootsDropChance
)

/** Adds custom enchantments to enchantable loot, from chests, mobs, raids and fishing. */
class LootListener(
    private val plugin: EcoPlugin,
    private val settings: EnchantsSettings,
    private val enchanter: LootEnchanter
) : Listener {
    @EventHandler
    fun onGenerate(event: LootGenerateEvent) {
        if (!settings.lootEnabled || plugin.isDisabledIn(event.world)) {
            return
        }

        val discoveryType = discoveryTypeOf(event.lootTable.key.key, event.inventoryHolder is Entity)

        for (itemStack in event.loot) {
            enchanter.enchant(itemStack, discoveryType)
        }
    }

    /**
     * Servers do not call [LootGenerateEvent] for mobs, so their drops are enchanted when they die.
     * Items a mob always drops are left alone: it picked them up, so they can belong to a player.
     */
    @EventHandler(ignoreCancelled = true)
    fun onDeath(event: EntityDeathEvent) {
        val mob = (event.entity as? Mob)?.takeUnless { it.carriesOwnedItems() } ?: return

        if (!settings.lootEnabled || plugin.isDisabledIn(mob.world)) {
            return
        }

        for ((index, itemStack) in event.drops.withIndex().toList()) {
            if (!mob.isGuaranteedToDrop(itemStack)) {
                enchanter.enchant(itemStack, DiscoveryType.MOB_DROPS)
                event.drops[index] = itemStack
            }
        }
    }

    @EventHandler
    fun onFish(event: PlayerFishEvent) {
        val isEnabled = settings.lootEnabled && !plugin.isDisabledIn(event.player.world)
        val caught = event.caught.takeIf { isEnabled && event.state == PlayerFishEvent.State.CAUGHT_FISH }

        if (caught is Item) {
            enchanter.enchant(caught.itemStack, DiscoveryType.FISHING)
        }
    }
}

private fun Mob.carriesOwnedItems(): Boolean = this is InventoryHolder && this !is Enemy

private fun Mob.isGuaranteedToDrop(item: ItemStack): Boolean =
    DROP_CHANCES[item.type.equipmentSlot]?.let { chance -> chance(equipment) >= GUARANTEED_DROP_CHANCE } == true
