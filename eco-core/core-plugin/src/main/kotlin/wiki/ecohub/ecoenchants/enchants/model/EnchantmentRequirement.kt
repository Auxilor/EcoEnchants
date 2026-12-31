package wiki.ecohub.ecoenchants.enchants.model



/**
 * A single entry of the `required` section, in the format `id[:level] [remove]`.
 *
 * For example, `sharpness:2 remove` requires sharpness 2 or higher, and removes
 * sharpness from the item when the enchantment is applied.
 */
data class EnchantmentRequirement(
    val id: String,
    val level: Int = 1,
    val remove: Boolean = false
) {
    /** Get if the enchantment with the key [key] is the required enchantment. */
    fun matches(key: String): Boolean = key.equals(id, ignoreCase = true)

    companion object {
        private const val REMOVE_FLAG = "remove"

        private val whitespace = Regex("\\s+")

        /**
         * Parse a requirement from a config [entry], or null if it is invalid.
         */
        fun parse(entry: String): EnchantmentRequirement? {
            val parts = entry.trim().split(whitespace)
            val idAndLevel = parts.first().split(":", limit = 2)

            val id = idAndLevel[0].lowercase()
            val level = idAndLevel.getOrNull(1)?.toIntOrNull() ?: if (idAndLevel.size == 1) 1 else 0
            val flags = parts.drop(1).map { it.lowercase() }

            val isValid = id.isNotEmpty() && level >= 1 && flags.all { it == REMOVE_FLAG }

            return if (isValid) EnchantmentRequirement(id, level, REMOVE_FLAG in flags) else null
        }
    }
}
