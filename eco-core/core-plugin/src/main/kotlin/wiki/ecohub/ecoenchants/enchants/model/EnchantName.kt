package wiki.ecohub.ecoenchants.enchants.model



data class EnchantName(
    /** The display name before the type format and level are added. */
    val raw: String,
    /** The client translation key to show in place of [raw], if set. */
    val translationKey: String?
)
