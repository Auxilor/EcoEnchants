package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import org.bukkit.plugin.PluginManager
import org.bukkit.plugin.SimplePluginManager
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.registerPermission

private const val TABLE_NODE = "ecoenchants.fromtable"

/** Adds the `ecoenchants.fromtable` permission of each enchantment the server doesn't know yet. */
class EnchantPermissions {
    /**
     * Registers the permissions together. Every other way to add them recalculates the permissions of
     * all players once per enchantment.
     */
    fun registerAll(enchants: Collection<EcoEnchant>) {
        val pluginManager = Bukkit.getPluginManager()
        val permissions = enchants.asSequence()
            .map { it.id }
            .filter { pluginManager.getPermission("$TABLE_NODE.$it") == null }
            .map { id ->
                Permission(
                    "$TABLE_NODE.$id",
                    "Allows getting $id from an Enchanting Table",
                    PermissionDefault.TRUE
                )
            }
            .toList()

        if (permissions.isEmpty()) {
            return
        }

        val wildcard = pluginManager.getPermission("$TABLE_NODE.*") ?: Permission(
            "$TABLE_NODE.*",
            "Allows getting all enchantments from an Enchanting Table",
            PermissionDefault.TRUE
        ).also { pluginManager.registerPermission(it) }

        wildcard.children += permissions.associate { it.name to true }
        pluginManager.registerTogether(permissions)
    }

    @Suppress("DEPRECATION")
    private fun PluginManager.registerTogether(permissions: List<Permission>) {
        if (Platform.current.isPaper) {
            addPermissions(permissions)
        } else if (this is SimplePluginManager) {
            permissions.forEach { addPermission(it, false) }
            dirtyPermissibles()
        }
    }
}
