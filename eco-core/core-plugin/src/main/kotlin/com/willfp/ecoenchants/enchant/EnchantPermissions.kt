package com.willfp.ecoenchants.enchant

import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault

private const val TABLE_NODE = "ecoenchants.fromtable"

/**
 * Register the enchanting table permissions of [enchantIds] with one recalculation of player permissions.
 *
 * The wildcard's children are set directly, because [Permission.addParent] recalculates every player for each child.
 */
internal fun registerTablePermissions(enchantIds: Collection<String>) {
    val pluginManager = Bukkit.getPluginManager()

    val permissions = enchantIds
        .filter { pluginManager.getPermission("$TABLE_NODE.$it") == null }
        .map { Permission("$TABLE_NODE.$it", "Allows getting $it from an Enchanting Table", PermissionDefault.TRUE) }

    if (permissions.isEmpty()) {
        return
    }

    val registeredWildcard = pluginManager.getPermission("$TABLE_NODE.*")
    val wildcard = registeredWildcard ?: Permission(
        "$TABLE_NODE.*",
        "Allows getting all enchantments from an Enchanting Table",
        PermissionDefault.TRUE
    )
    wildcard.children.putAll(permissions.associate { it.name to true })

    pluginManager.addPermissions(if (registeredWildcard == null) permissions + wildcard else permissions)
}
