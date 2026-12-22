package wiki.ecohub.ecoenchants.enchants.integration

import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import wiki.ecohub.core.platform.registerPermission

private const val WILDCARD = "ecoenchants.fromtable.*"

/** Adds the `ecoenchants.fromtable` permission of each enchantment the server doesn't know yet. */
class EnchantPermissions {
    fun registerAll(enchants: Collection<EcoEnchant>) {
        val pluginManager = Bukkit.getPluginManager()

        for (enchant in enchants.filter { pluginManager.getPermission("ecoenchants.fromtable.${it.id}") == null }) {
            val wildcard = pluginManager.getPermission(WILDCARD) ?: Permission(
                WILDCARD,
                "Allows getting all enchantments from an Enchanting Table",
                PermissionDefault.TRUE
            ).also { pluginManager.registerPermission(it) }

            val permission = Permission(
                "ecoenchants.fromtable.${enchant.id}",
                "Allows getting ${enchant.id} from an Enchanting Table",
                PermissionDefault.TRUE
            )

            pluginManager.registerPermission(permission, wildcard)
        }
    }
}
