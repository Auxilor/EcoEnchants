package wiki.ecohub.ecoenchants.enchants.integration.external

import com.earth2me.essentials.Enchantments
import wiki.ecohub.ecoenchants.enchants.service.EcoEnchant
import wiki.ecohub.ecoenchants.enchants.service.EnchantService
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.rules.holder.get

private val enchantmentFields = arrayOf("ENCHANTMENTS", "ALIASENCHANTMENTS")

/** Adds enchantments to Essentials' name lists, as its API renames some vanilla ones. */
@Suppress("UNCHECKED_CAST")
class EssentialsIntegration(
    registrations: ExternalRegistrations,
    private val enchants: EnchantService
) : EnchantRegistrationIntegration(registrations) {
    override fun registerEnchants() {
        for (enchantment in enchants.all()) {
            for (map in enchantmentMaps()) {
                map[enchantment.id] = enchantment.enchantment
                map[enchantment.id.replace(oldValue = "_", newValue = "")] = enchantment.enchantment
            }
        }
    }

    override fun removeEnchant(enchantment: EcoEnchant) {
        for (map in enchantmentMaps()) {
            map.remove(enchantment.id)
            map.remove(enchantment.id.replace(oldValue = "_", newValue = ""))
        }
    }

    private fun enchantmentMaps(): List<MutableMap<String, Enchantment>> = enchantmentFields.map { field ->
        Enchantments::class.java.getDeclaredField(field)
            .apply { isAccessible = true }
            .get(null) as MutableMap<String, Enchantment>
    }
}
