package wiki.ecohub.ecoenchants.enchants.model



/** Finds an enchantment by display name: custom enchantments first, then vanilla ones if they are shown. */
fun <T> resolveByName(
    name: String,
    custom: (String) -> T?,
    vanilla: Map<String, T>,
    showVanilla: Boolean
): T? =
    custom(name) ?: if (showVanilla) vanilla[name.lowercase()] else null
